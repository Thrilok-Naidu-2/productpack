package com.marksandspencer.extractor.factory;


import com.marksandspencer.extractor.domain.persistence.DataIntegrityResult;
import com.marksandspencer.helper.product.DataReconciliationHelper;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class DataIntegrityResultFactory {

	private static final String VARIANT_PRODUCT_CATEGORY = "02";

	private static final String SOURCE_TRANSACTION_ID = "0000001260934274";

	public static List<DataIntegrityResult> createDataIntegrityResultsList() {

		List<DataIntegrityResult> dataIntegrityResults = new ArrayList<>();
		dataIntegrityResults.add(createDataIntegrityResult("ZMDB_ARTMAS05", "0000001261199301"));
		dataIntegrityResults.add(createDataIntegrityResult("ZMDB_ARTMAS05", "0000001261199302"));
		return dataIntegrityResults;

	}

	private static DataIntegrityResult createDataIntegrityResult(String iDocType, String idocNum) {

		DataIntegrityResult dataIntegrityResult = new DataIntegrityResult();
		dataIntegrityResult.setStartTime(DataReconciliationHelper.getInstantForDateTime("04.07.2018 00:00:00", "dd.MM.yyyy HH:mm:ss"));
		dataIntegrityResult.setEndTime(DataReconciliationHelper.getInstantForDateTime("04.07.2018 01:00:00", "dd.MM.yyyy HH:mm:ss"));
		dataIntegrityResult.setSourceTransactionId(iDocType + "_" + idocNum);
		return dataIntegrityResult;

	}

}
