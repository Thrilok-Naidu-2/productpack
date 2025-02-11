package com.marksandspencer.extractor.processor;

import com.marksandspencer.extractor.configuration.ApplicationConfig;
import com.marksandspencer.extractor.domain.kafka.I0882Message;
import com.marksandspencer.extractor.domain.persistence.ArticleFromSap;
import com.marksandspencer.extractor.domain.persistence.DataIntegrityResult;
import com.marksandspencer.extractor.domain.persistence.FilteredProductPack;
import com.marksandspencer.extractor.domain.persistence.Product;
import com.marksandspencer.extractor.domain.persistence.ProductPack;
import com.marksandspencer.extractor.kafka.ksql.ProductPackKsqlRepo;
import com.marksandspencer.extractor.repository.FilteredProductPackEventRepository;
import com.marksandspencer.extractor.repository.ProductPackRepository;
import com.marksandspencer.extractor.repository.ProductRepository;
import com.marksandspencer.helper.product.DataReconciliationHelper;
import com.marksandspencer.helper.product.ParserUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
@Qualifier("ProductPackDataIntegrityProcessor")
public class ProductPackDataIntegrityProcessor implements DataIntegrityProcessor {

    @Autowired
    ProductPackRepository productPackRepository;

    @Autowired
    ApplicationConfig applicationConfig;

    @Autowired
    ProductRepository productRepository;

    @Autowired
    FilteredProductPackEventRepository filteredProductPackEventRepository;

    @Autowired
    private ProductPackKsqlRepo productPackKsqlRepo;

    public static final List<String> STATUS_CODES_AVAILABLE = new ArrayList<>(Arrays.asList("03", "04", "05", "06", "07", "08"));


    public ProductPackDataIntegrityProcessor(ProductPackRepository productPackRepository, ProductPackKsqlRepo productPackKsqlRepo, FilteredProductPackEventRepository filteredProductPackEventRepository, ProductRepository productRepository, ApplicationConfig applicationConfig) {
        this.productPackRepository = productPackRepository;
        this.productPackKsqlRepo = productPackKsqlRepo;
        this.filteredProductPackEventRepository = filteredProductPackEventRepository;
        this.productRepository = productRepository;
        this.applicationConfig = applicationConfig;
    }

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    /**
     * For Product Interface, Idocs list and Article list has been fetched from Mongo and compared with I0882 data.
     */
    @Override
    public DataIntegrityResult getDataIntegrityResult(final I0882Message.MdInterface mdInterface, Instant startTime, Instant endTime) {

        DataIntegrityResult dataIntegrityResult = new DataIntegrityResult();

        boolean shouldEnableEventStreamRecon = applicationConfig.isShouldEnableEventStreamRecon();

        if (shouldEnableEventStreamRecon) {
            reconcileEventsDetails(mdInterface, startTime, endTime, dataIntegrityResult);
        }
        dataIntegrityResult.setLastUpdated(Instant.now());

        return dataIntegrityResult;
    }

    private static ArticleFromSap getArticles(I0882Message.MdInterfaceItem mdInterfaceItem) {
        ArticleFromSap article = new ArticleFromSap();
        List<String> articlesList = new ArrayList<>();

        article.setIdocNumber(mdInterfaceItem.getiDocNum());
        article.setCreatedTimeStamp(DataReconciliationHelper.getInstantForDateTime(mdInterfaceItem.getiDocCreationDate() + mdInterfaceItem.getiDocCreationTime(), "yyyyMMddHHmmss"));
        if (STATUS_CODES_AVAILABLE.contains(mdInterfaceItem.getCreationStatus()) && ParserUtils.isArticleCategoryValidToProcess(mdInterfaceItem.getArticleCategory())) {
            articlesList.add(mdInterfaceItem.getArticleNumber());
            article.setArticles(articlesList);
        } else if (null != mdInterfaceItem.getMdArtVariants()) {
            articlesList = mdInterfaceItem.getMdArtVariants().stream().filter(mdArtVariant -> STATUS_CODES_AVAILABLE.contains(mdArtVariant.getCreationStatus())).map(I0882Message.MdArtVariant::getVariantArticle).collect(Collectors.toList());
            article.setArticles(articlesList);
        } else {
            article.setArticles(Collections.EMPTY_LIST);
        }
        return article;
    }


    /**
     * Below method compare Idoc numbers of SAP and DB and store the delta in Reconciliation DB.
     */

    private void reconcileEventsDetails(final I0882Message.MdInterface mdInterface, final Instant startTime, final Instant endTime, final DataIntegrityResult dataIntegrityResult) {

        long windowStart = startTime.toEpochMilli();
        long windowEnd = endTime.toEpochMilli();
        Map<String, List<String>> streamData = productPackKsqlRepo.getValidProductPackEvents(windowStart, windowEnd);
        logger.debug("streamData:: {}", streamData);

        List<ArticleFromSap> fullArticleListFromSap = mdInterface.getMdInterfaceItems().stream().map(ProductPackDataIntegrityProcessor::getArticles).collect(Collectors.toList());
        logger.debug("fullArticleListFromSap:: " + fullArticleListFromSap);

        Map<String, List<String>> fullArticleMap = new HashMap<>();
        for (ArticleFromSap articleFromSap : fullArticleListFromSap) {
            fullArticleMap.put(articleFromSap.getIdocNumber(), articleFromSap.getArticles().stream().distinct().collect(Collectors.toList()));
        }
        logger.debug("fullArticleMap:: {}", fullArticleMap);

        Map<String, List<String>> productPackMap = new HashMap<>();
        List<String> productIdList = new ArrayList<>();
        for (ArticleFromSap articleFromSap : fullArticleListFromSap) {
            logger.debug("Article: {}, Idoc: {}", articleFromSap.getProductId(), articleFromSap.getIdocNumber());
            List<ProductPack> productPackList = productPackRepository.findAllBySourceTransactionId(articleFromSap.getIdocNumber());
            logger.debug("ProductPackList Size: {}", productPackList.size());
            for (ProductPack productPack : productPackList) {
                logger.info("Product Pack: {}", productPack.getProductId());
                productIdList.add(productPack.getProductId());
            }
            productPackMap.put(articleFromSap.getIdocNumber(), productIdList.stream().distinct().collect(Collectors.toList()));
        }
        logger.debug("productPackMap :: {}", productPackMap);


        Map<String, List<String>> filteredProductPackMap = new HashMap<>();
        for (ArticleFromSap articleFromSap : fullArticleListFromSap) {
            FilteredProductPack filteredProductPack = filteredProductPackEventRepository.findByIdocNo(articleFromSap.getIdocNumber());
            List<String> filteredProductIdList = new ArrayList<>();
            if (null != filteredProductPack && null != filteredProductPack.getFilteredIdWithReason()) {
                for (FilteredProductPack.FilteredIdWithReason filteredIdWithReason : filteredProductPack.getFilteredIdWithReason()) {
                    filteredProductIdList.add(filteredIdWithReason.getProductId());
                }
                filteredProductPackMap.put(filteredProductPack.getIdocNo(), filteredProductIdList);
            }
        }
        logger.debug("filteredProductPackEventsList :: {}", filteredProductPackMap);


        Map<String, List<String>> productsWithNoPackIdMap = new HashMap<>();
        List<String> productIdWithNoPackIdList = new ArrayList<>();
        for (ArticleFromSap articleFromSap : fullArticleListFromSap) {
            Product product = productRepository.findById(articleFromSap.getProductId()).orElse(null);
            if (product != null && product.getPack() == null) {
                logger.info("product.getProductId() details " + product.getProductId());
                productIdWithNoPackIdList.add(product.getProductId());
                logger.info("productIdWithNoPackIdList = " + productIdWithNoPackIdList);
                productsWithNoPackIdMap.put(articleFromSap.getIdocNumber(), productIdWithNoPackIdList);
            }
        }
        logger.debug("ProductsWithNoPackDetails :: {}", productsWithNoPackIdMap);

        List<String> missingProductPackEvents = retrieveMissingProductPackEventsInEs(fullArticleMap, streamData, productPackMap, filteredProductPackMap, productsWithNoPackIdMap);

        dataIntegrityResult.setMissingProductPackEvents(missingProductPackEvents);
        if (!CollectionUtils.isEmpty(missingProductPackEvents)) {
            dataIntegrityResult.setMissingProductPackEventsCount(missingProductPackEvents.size());
        }
    }

    private List<String> retrieveMissingProductPackEventsInEs(Map<String, List<String>> fullArticleMap, Map<String, List<String>> streamData, Map<String, List<String>> productPackMap, Map<String, List<String>> filteredProductPackMap, Map<String, List<String>> productsWithNoPackIdMap) {
        List<String> missingProductPackEventsInEs = new ArrayList<>();

        extracted(fullArticleMap, streamData);
        extracted1(fullArticleMap, productPackMap);
        extracted2(fullArticleMap, productsWithNoPackIdMap);

        if (!CollectionUtils.isEmpty(filteredProductPackMap)) {
            for (Map.Entry<String, List<String>> entry : fullArticleMap.entrySet()) {
                for (Map.Entry<String, List<String>> entry1 : filteredProductPackMap.entrySet()) {
                    if (entry.getKey().equals(entry1.getKey())) {
                        entry.getValue().removeAll(entry1.getValue());
                    }
                }
            }
        }



        for (Map.Entry<String, List<String>> entry : fullArticleMap.entrySet()) {
            List<String> fullArticleMapList = entry.getValue();
            missingProductPackEventsInEs.addAll(fullArticleMapList);
        }

        logger.debug("Missing ProductPackEvent Ids : {}", missingProductPackEventsInEs);

        return missingProductPackEventsInEs;
    }

    private void extracted1(Map<String, List<String>> fullArticleMap, Map<String, List<String>> productPackMap) {
        if (!CollectionUtils.isEmpty(productPackMap)) {
            for (Map.Entry<String, List<String>> entry : fullArticleMap.entrySet()) {
                for (Map.Entry<String, List<String>> entry1 : productPackMap.entrySet()) {
                    if (entry.getKey().equals(entry1.getKey())) {
                        entry.getValue().removeAll(entry1.getValue());
                    }
                }
            }

        }
    }

    private void extracted2(Map<String, List<String>> fullArticleMap, Map<String, List<String>> productsWithNoPackIdMap) {
        if (!CollectionUtils.isEmpty(productsWithNoPackIdMap)) {
            for (Map.Entry<String, List<String>> entry : fullArticleMap.entrySet()) {
                for (Map.Entry<String, List<String>> entry1 : productsWithNoPackIdMap.entrySet()) {
                    if (entry.getKey().equals(entry1.getKey())) {
                        entry.getValue().removeAll(entry1.getValue());
                    }
                }
            }
        }
    }

    private void extracted(Map<String, List<String>> fullArticleMap, Map<String, List<String>> streamData) {
        if (!CollectionUtils.isEmpty(streamData)) {
            for (Map.Entry<String, List<String>> entry : fullArticleMap.entrySet()) {
                for (Map.Entry<String, List<String>> entry1 : streamData.entrySet()) {
                    if (entry.getKey().equals(entry1.getKey())) {
                        entry.getValue().removeAll(entry1.getValue());
                    }
                }
            }
        }
    }
}


