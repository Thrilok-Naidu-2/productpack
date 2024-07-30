package com.marksandspencer.extractor.parser;

import com.marksandspencer.extractor.domain.enums.BarcodeEnum;
import com.marksandspencer.extractor.domain.enums.BarcodeType;
import com.marksandspencer.extractor.domain.enums.TradeItemFormat;
import com.marksandspencer.extractor.domain.kafka.I0016Message;
import com.marksandspencer.extractor.domain.kafka.ProductPackConstants;
import com.marksandspencer.extractor.domain.persistence.AssortmentListType;
import com.marksandspencer.extractor.domain.persistence.BarcodeByType;
import com.marksandspencer.extractor.domain.persistence.FilteredProductPack;
import com.marksandspencer.extractor.domain.persistence.ProductPack;
import com.marksandspencer.extractor.logging.ProductLoggingConstants;
import com.marksandspencer.extractor.repository.FilteredProductPackRepository;
import com.marksandspencer.helper.product.ParserUtils;
import com.marksandspencer.utils.datetime.DateUtils;
import com.marksandspencer.utils.logging.LoggingConstants;
import com.marksandspencer.utils.xstream.CommonUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static com.marksandspencer.utils.xstream.CommonUtils.notEmptyCollection;


@Component
public class I0016UpdateParser {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Autowired
    private CommonUtils commonUtils;

    private List<FilteredProductPack.FilteredIdWithReason> filteredIdWithReasonList = new ArrayList<>();

    private static final String CATEGORY_MISMATCH = "Article category mismatch.";

    @Autowired
    private FilteredProductPackRepository filteredProductPackRepository;

    public List<ProductPack> parseMessageToProductPack(final I0016Message i0016Message) {
        List<ProductPack> productPacks = new ArrayList<>();
        try {
            FilteredProductPack filteredProductPack = new FilteredProductPack();
            final List<I0016Message.Article> articles = ParserUtils.getArticlesFromI0016Message(i0016Message);
            productPacks = articles.stream().filter(article -> isArticleToUpdate(article)).map(article -> parseArticleToProductPack(i0016Message, article)).flatMap(List::stream).collect(Collectors.toList());

            if (filteredIdWithReasonList.size() >= 1) {
                filteredProductPack.setIdocNo(getSourceTransactionId(i0016Message));
                filteredProductPack.setFilteredIdWithReasons(filteredIdWithReasonList);
                filteredProductPackRepository.save(filteredProductPack);
                filteredIdWithReasonList.clear();
            }

            return productPacks;
        } catch (Exception e) {
            logger.warn("Articles could not be parsed", e);
        }
        return productPacks;
    }

    private List<ProductPack> parseArticleToProductPack(final I0016Message message, final I0016Message.Article article) {
        List<ProductPack> productPack = new ArrayList<>();
        try {
            productPack = createProductPack(message, article);
            return productPack;
        } catch (Exception e) {
            logger.warn("Article could not be parsed", e);
        } finally {
            MDC.remove(ProductLoggingConstants.LOGGING_FIELD_PACKID);
        }
        return productPack;
    }

    private Instant getLastUpdatedSource(final I0016Message i0016Message) {
        String createdAt = i0016Message.getHeader() != null ? i0016Message.getHeader().getCreatedAt() : null;
        return (Instant) commonUtils.requiredFieldConversion(createdAt, "CreatedAt", Instant.class);
    }

    /**
     * Assortment List Type is a required attribute so we want to set a default value and log if it is missing.
     *
     * @param assortmentListType
     *         from the xml in a code form that we will map
     * @return an enum value
     */
    private AssortmentListType parseAssortmentListType(final String assortmentListType) {
        if (StringUtils.isBlank(assortmentListType) || ProductPackConstants.assortmentListTypeMap.get(assortmentListType) == null) {
            LoggingConstants.logRequiredAttributeMsg("AssortmentListType");
            return AssortmentListType.NOT_DEFINED;
        }

        return ProductPackConstants.assortmentListTypeMap.get(assortmentListType);
    }

    private boolean isArticleToUpdate(final I0016Message.Article article) {
        FilteredProductPack.FilteredIdWithReason filteredIdWithReason = new FilteredProductPack.FilteredIdWithReason();
        MDC.put(ProductLoggingConstants.LOGGING_FIELD_PRODUCTID, article.getArticleNo());
        if (ParserUtils.articleShouldBeSaved(article, filteredIdWithReason)) {
            if (ParserUtils.isArticleCategoryToProcess(article.getArticleCategory())) {
                return true;
            } else {
                filteredIdWithReason.setProductId(article.getArticleNo());
                filteredIdWithReason.setReason(CATEGORY_MISMATCH);
                filteredIdWithReasonList.add(filteredIdWithReason);
                return false;
            }
        } else {
            filteredIdWithReasonList.add(filteredIdWithReason);
            logger.info("Product Pack should not be saved due to filters.");
            MDC.remove(ProductLoggingConstants.LOGGING_FIELD_PRODUCTID);
            return false;
        }
    }

    public int convertToInteger(final String number) {
        if (number != null) {
            try {
                return Integer.parseInt(number);
            } catch (NumberFormatException e) {
                return LoggingConstants.INT_NOT_DEFINED;
            }
        }
        return LoggingConstants.INT_NOT_DEFINED;
    }

    /**
     * required fields
     * "packID",
     * "productId",
     * "tradeItemFormat",
     * "quantityUnits",
     * "packVersion.version"
     */
    private List<ProductPack> createProductPack(final I0016Message i0016Message, final I0016Message.Article article) {
        List<ProductPack> productPacks = new ArrayList<ProductPack>();
        for (final I0016Message.Uom uom : article.getUomList()) {
            if (doesUomHaveDisplayOrReplenishmentPackDetails(uom)) {
                ProductPack productPack = new ProductPack();
                productPack.setPackID((String) commonUtils.requiredFieldConversion(article.getArticleNo() + uom.getUomName(), "packID"));
                productPack.setProductId((String) commonUtils.requiredFieldConversion(article.getArticleNo(), "productId"));
                productPack.setTradeItemFormat(createTradeItemFormat(uom.getUomName()));
                productPack.setQuantityUnits((Integer) commonUtils.requiredFieldConversion((uom.getUomToBaseUoMNumerator()), "quantityUnits", Integer.class));
                productPack.setAssortmentListType(parseAssortmentListType(article.getAssortmentListType()));
                productPack.setPackVersion(createPackVersions(uom, parseAssortmentListType(article.getAssortmentListType()), article.getFoodsTrayWeight(), article.getBaseUoM(), article.getPoUoM()));
                productPack.setBarcodes(findBarcodes(article));
                productPack.setLastUpdatedSource(getLastUpdatedSource(i0016Message));
                productPack.setSourceTransactionId(getSourceTransactionId(i0016Message));
                productPack.setMessageId(getMessageId(i0016Message));
                productPack.setOffset(MDC.get("offset"));
                productPack.setPartition(MDC.get("partition"));
                productPacks.add(productPack);
            }
        }
        return productPacks;
    }

    private Map<BarcodeEnum, String> findBarcodes(final I0016Message.Article article) {
        final Map<BarcodeEnum, String> barcodes = new HashMap<>();
        if (notEmptyCollection(article.getUomList())) {
            for (final I0016Message.Uom uom : article.getUomList()) {
                if (StringUtils.equals(article.getBaseUoM(), uom.getUomName()) && uom.getMainIntlArticleNo() != null) {
                    barcodes.put(BarcodeEnum.UPC, uom.getMainIntlArticleNo());
                }
            }
        }
        return barcodes;
    }

    private String getMessageId(final I0016Message i0016Message) {
        String messageId = i0016Message.getHeader() != null ? i0016Message.getHeader().getMessageId() : null;
        return (String) commonUtils.requiredFieldConversion(messageId, "MessageId");
    }

    private TradeItemFormat createTradeItemFormat(final String uomName) {
        TradeItemFormat tradeItemFormat = TradeItemFormat.NOT_DEFINED;
        if (ProductPackConstants.UOM_DIS.equals(uomName)) {
            tradeItemFormat = TradeItemFormat.DISPLAY_PACK;
        } else if (uomName.matches(ProductPackConstants.UOM_OUTER)) {
            tradeItemFormat = TradeItemFormat.OUTER_PACK;
        } else if (uomName.matches(ProductPackConstants.UOM_INNER)) {
            tradeItemFormat = TradeItemFormat.INNER_PACK;
        }
        return tradeItemFormat;
    }

    private List<ProductPack.PackVersion> createPackVersions(I0016Message.Uom uom, AssortmentListType assortmentListType, List<I0016Message.FoodsTrayWeight> foodsTrayWeight, String baseUoM, String poUoM) {
        ProductPack.PackVersion packVersion = new ProductPack.PackVersion();
        packVersion.setVersion(0);
        packVersion.setDepth(uom.getLength());
        packVersion.setHeight(uom.getHeight());
        packVersion.setWidth(uom.getWidth());
        packVersion.setUnitsOfDimension(uom.getUoDiso());
        extracted(uom, foodsTrayWeight, poUoM, packVersion);
        extracted(uom, assortmentListType, foodsTrayWeight, poUoM, packVersion);
        if (baseUoM != null && baseUoM.equalsIgnoreCase(uom.getUomName())) {
            packVersion.setUnitsOfWeight(uom.getWeightUoMiso());
            packVersion.setVolume(uom.getVolume());
            packVersion.setUnitsOfVolume(uom.getVolumeUoMiso());
        }
        packVersion.setBarcodes(createProductPackBarcode(uom));
        List<ProductPack.PackVersion> productPackVersions = new ArrayList<ProductPack.PackVersion>();
        productPackVersions.add(packVersion);
        return productPackVersions;
    }

    private boolean isFoodsTrayWeightToParse(I0016Message.FoodsTrayWeight foodsTrayWeight) {
        LocalDate startDate;
        LocalDate endDate;
        LocalDate currentDate = LocalDate.now();
        startDate = DateUtils.parseStringIntoLocalDate(foodsTrayWeight.getStartDate());
        endDate = DateUtils.parseStringIntoLocalDate(foodsTrayWeight.getEndDate());
        return DateUtils.compareTimestamp(DateUtils.parseLocalDateToInstant(startDate), DateUtils.parseLocalDateToInstant(currentDate))
                && DateUtils.compareTimestamp(DateUtils.parseLocalDateToInstant(currentDate), DateUtils.parseLocalDateToInstant(endDate));
    }

    private String getSourceTransactionId(final I0016Message i0016Message) {
        String sourceTransactionId = i0016Message.getHeader() != null && i0016Message.getHeader().getIntegrationExtension() != null ? i0016Message.getHeader().getIntegrationExtension().getiDocNum() : null;
        return (String) commonUtils.requiredFieldConversion(sourceTransactionId, "IDocNum");
    }

    private ProductPack.Barcodes createProductPackBarcode(I0016Message.Uom uom) {
        List<BarcodeByType> barcodeByTypeList = new ArrayList<>();
        BarcodeByType barcodeByType;
        ProductPack.Barcodes productPackBarcode = null;
        List<String> gtins = new ArrayList<String>();
        if (uom.getEan() != null) {
            productPackBarcode = new ProductPack.Barcodes();
            extracted(uom, barcodeByTypeList, productPackBarcode, gtins);
        }
        return productPackBarcode;
    }

    private void extracted(I0016Message.Uom uom, List<BarcodeByType> barcodeByTypeList, ProductPack.Barcodes productPackBarcode, List<String> gtins) {
        BarcodeByType barcodeByType;
        for (final I0016Message.Ean ean : uom.getEan()) {
            if (ProductPackConstants.INTL_ARTICLE_NO_CAT_LIST.contains(ean.getIntlArticleNoCat())) {
                gtins.add(ean.getIntlArticleNo());
            }
            if (ProductPackConstants.BRANDED_OUTER_PACKS_INTL_ARTICLE_NO_CAT_LIST.contains(ean.getIntlArticleNoCat())) {
                barcodeByType = new BarcodeByType();
                barcodeByType.setBarcodeType(BarcodeType.BRANDED_OUTER_PACKS);
                barcodeByType.setOuterPackGtin(ean.getIntlArticleNo());
                barcodeByTypeList.add(barcodeByType);
            }
            if (ProductPackConstants.MANDS_OUTER_PACKS_INTL_ARTICLE_NO_CAT_LIST.contains(ean.getIntlArticleNoCat())) {
                barcodeByType = new BarcodeByType();
                barcodeByType.setBarcodeType(BarcodeType.MANDS_OUTER_PACKS);
                barcodeByType.setOuterPackGtin(ean.getIntlArticleNo());
                barcodeByTypeList.add(barcodeByType);
            }
            if (!ProductPackConstants.BRANDED_OUTER_PACKS_INTL_ARTICLE_NO_CAT_LIST.contains(ean.getIntlArticleNoCat())
                    && !ProductPackConstants.MANDS_OUTER_PACKS_INTL_ARTICLE_NO_CAT_LIST.contains(ean.getIntlArticleNoCat())) {
                barcodeByType = new BarcodeByType();
                barcodeByType.setBarcodeType(BarcodeType.NOT_DEFINED);
                barcodeByType.setOuterPackGtin(ean.getIntlArticleNo());
                barcodeByTypeList.add(barcodeByType);
            }
            productPackBarcode.setBarcodeByType(barcodeByTypeList);
            productPackBarcode.setOuterPackGtin(gtins);
        }
    }

    private void extracted(I0016Message.Uom uom, AssortmentListType assortmentListType, List<I0016Message.FoodsTrayWeight> foodsTrayWeight, String poUoM, ProductPack.PackVersion packVersion) {
        if (assortmentListType.equals(AssortmentListType.FOODS)) {
            if (foodsTrayWeight != null && foodsTrayWeight.size() > 0) {
                for (I0016Message.FoodsTrayWeight foodsTrayWeightItem : foodsTrayWeight) {
                    if (isFoodsTrayWeightToParse(foodsTrayWeightItem) && poUoM != null && poUoM.equalsIgnoreCase(uom.getUomName())) {
                        packVersion.setGrossWeight(foodsTrayWeightItem.getVendorGrossWeight());
                    }
                }
            }
        } else if (assortmentListType.equals(AssortmentListType.C_AND_H)) {
            packVersion.setGrossWeight(uom.getGrossWeight());
        }
    }

    private void extracted(I0016Message.Uom uom, List<I0016Message.FoodsTrayWeight> foodsTrayWeight, String poUoM, ProductPack.PackVersion packVersion) {
        if (foodsTrayWeight != null && foodsTrayWeight.size() > 0) {
            for (I0016Message.FoodsTrayWeight foodsTrayWeightItem : foodsTrayWeight) {
                if (isFoodsTrayWeightToParse(foodsTrayWeightItem) && poUoM != null && poUoM.equalsIgnoreCase(uom.getUomName())) {
                    packVersion.setNetWeight(foodsTrayWeightItem.getVendorNetWeight());
                }
            }
        }
    }

    private boolean doesUomHaveDisplayOrReplenishmentPackDetails(final I0016Message.Uom uom) {
        return uom.getUomName() != null && !uom.getUomName().equalsIgnoreCase(ProductPackConstants.UOM_KG) && !uom.getUomName().equalsIgnoreCase(ProductPackConstants.UOM_EA) && !uom.getUomName().equalsIgnoreCase(ProductPackConstants.UOM_POR);

    }

}