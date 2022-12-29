package com.marksandspencer.extractor.processor;

import com.marksandspencer.extractor.configuration.ApplicationConfig;
import com.marksandspencer.extractor.domain.kafka.I0882Message;
import com.marksandspencer.extractor.domain.persistence.ArticleFromSap;
import com.marksandspencer.extractor.domain.persistence.DataIntegrityResult;
import com.marksandspencer.extractor.domain.persistence.FilteredProductPackEvent;
import com.marksandspencer.extractor.kafka.ksql.ProductPackValidEventPullQuery;
import com.marksandspencer.extractor.repository.FilteredProductPackEventRepository;
import com.marksandspencer.extractor.repository.ProductPackRepository;
import com.marksandspencer.helper.product.DataReconciliationHelper;
import com.marksandspencer.helper.product.ParserUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Map;
import java.util.HashMap;
import java.util.Set;

import java.util.function.Function;
import java.util.stream.Collectors;

@Component
@Qualifier("ProductPackDataIntegrityProcessor")
public class ProductPackDataIntegrityProcessor implements DataIntegrityProcessor {

	@Autowired
	ProductPackRepository productPackRepository;

	@Autowired
	ApplicationConfig applicationConfig;

	@Autowired
	FilteredProductPackEventRepository filteredProductPackEventRepository;

	@Autowired
	private ProductPackValidEventPullQuery productPackValidEventPullQuery;

	public static String dateFormat = "yyyyMMddHHmmss";

	public static final List<String> STATUS_CODES_AVAILABLE = new ArrayList<>(Arrays.asList("03", "04", "05", "06", "07", "08"));


	public ProductPackDataIntegrityProcessor(ProductPackRepository productPackRepository, ProductPackValidEventPullQuery productPackValidEventPullQuery, FilteredProductPackEventRepository filteredProductPackEventRepository, ApplicationConfig applicationConfig) {
		this.productPackRepository = productPackRepository;
		this.productPackValidEventPullQuery = productPackValidEventPullQuery;
		this.filteredProductPackEventRepository = filteredProductPackEventRepository;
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
			article.setIdocNumber(mdInterfaceItem.getiDocNum());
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
		Map<String, List<String>> streamData = productPackValidEventPullQuery.getValidProductPackEvents(windowStart, windowEnd);
		logger.debug("streamData::"  + streamData);
		List<ArticleFromSap> fullArticleListFromSap = mdInterface.getMdInterfaceItems().stream().map(ProductPackDataIntegrityProcessor::getArticles).collect(Collectors.toList());
		List<String> missingProductPackEvents = new ArrayList<>();
		List<FilteredProductPackEvent> filteredProductPackEventsList = new ArrayList<>();
		filteredProductPackEventsList = filteredProductPackEventRepository.findProductPackByLastUpdatedBetween(startTime, endTime);
		logger.debug("filteredProductPackEvents"  + filteredProductPackEventsList);

		missingProductPackEvents = retrieveMissingProductPackEventsInEs(streamData, fullArticleListFromSap, filteredProductPackEventsList);

		dataIntegrityResult.setMissingProductPackEvents(missingProductPackEvents);
	}

	private List<String> retrieveMissingProductPackEventsInEs(Map<String, List<String>> streamData, List<ArticleFromSap> fullArticleListFromSap, List<FilteredProductPackEvent> filteredProductPackEventsList) {
		Map<String, List<String>> missingProductPackEventsInEs = new HashMap<>();
		fullArticleListFromSap.removeAll(streamData);
		fullArticleListFromSap.removeAll(filteredProductPackEventsList.stream().map(sapsite -> sapsite.getFilteredIdWithReason().getProductId()).distinct().collect(Collectors.toList()));
		missingProductPackEventsInEs = fullArticleListFromSap;
		logger.debug("Missing ProductPackEvent Ids : " + missingProductPackEventsInEs);

		return missingProductPackEventsInEs;
	}

}
