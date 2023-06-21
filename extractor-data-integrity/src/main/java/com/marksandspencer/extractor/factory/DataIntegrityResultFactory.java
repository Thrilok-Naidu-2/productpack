package com.marksandspencer.extractor.factory;

import com.marksandspencer.extractor.domain.enums.ProductCategory;
import com.marksandspencer.extractor.domain.persistence.DataIntegrityResult;
import com.marksandspencer.extractor.domain.persistence.FilteredProductPack;
import com.marksandspencer.extractor.domain.persistence.ProductPack;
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

    private static final String DATA_INTEGRITY_ID = "0000001972329534";

    private static final String INTERFACE_NAME = "I0882";

    public static final Instant startTime = DataReconciliationHelper.getInstantForDateTime("12.09.2018 00:00:00", "dd.MM.yyyy HH:mm:ss");

    public static final Instant endTime = DataReconciliationHelper.getInstantForDateTime("13.09.2018 01:00:00", "dd.MM.yyyy HH:mm:ss");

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

    public static List<ProductPack> createProductPackData() {
        List<ProductPack> productPackList = new ArrayList<>();
        ProductPack productPack = createVariantProduct(SOURCE_TRANSACTION_ID, "000000020031060001");
        ProductPack productPack1 = createVariantProduct(SOURCE_TRANSACTION_ID, "000000020031060002");

        ProductPack productPack2 = createSingleOrSSArticle("0000001260934292", "000000000021106191");
        ProductPack productPack3 = createSingleOrSSArticle("0000001260934279", "000000000060019394");
        productPack3.setLastUpdatedSource(retrieveTimeStamp("20200615000000"));

        productPackList.add(productPack);
        productPackList.add(productPack1);
        productPackList.add(productPack2);
        productPackList.add(productPack3);

        return productPackList;
    }

    public static FilteredProductPack createProductPactFilteredData() {

        FilteredProductPack filteredProductPack = new FilteredProductPack();
        filteredProductPack.setIdocNo("0000001260934290");
        filteredProductPack.setStatus("08");
        FilteredProductPack.FilteredIdWithReason filteredIdWithReason = new FilteredProductPack.FilteredIdWithReason();
        filteredIdWithReason.setProductId("000000000060020933");
        List<FilteredProductPack.FilteredIdWithReason> filteredIdWithReasonList = new ArrayList<>();
        filteredIdWithReasonList.add(filteredIdWithReason);
        filteredProductPack.setFilteredIdWithReason(filteredIdWithReasonList);

        return filteredProductPack;
    }

    public static List<DataIntegrityResult> createDataIntegrityResultForScheduler() {

        List<DataIntegrityResult> results = new ArrayList<>();
        results.add(createDataIntegrityResultForScheduler("ZMDB_ARTMAS06", "0000001261199303"));
        results.add(createDataIntegrityResultForScheduler("ZMDB_ARTMAS06", "0000001261199304"));
        return results;

    }

    private static DataIntegrityResult createDataIntegrityResultForScheduler(String iDocType, String idocNum) {

        DataIntegrityResult filteredResult = new DataIntegrityResult();
        filteredResult.setStartTime(Instant.parse(String.valueOf(startTime)));
        filteredResult.setEndTime(Instant.parse(String.valueOf(endTime)));
        filteredResult.setSourceTransactionId("0000001260934274");
        return filteredResult;

    }

    private static ProductPack createVariantProduct(String idoc, String productId) {
        ProductPack productPack = new ProductPack();
        productPack.setProductId(productId);
        productPack.setSourceTransactionId(idoc);
        productPack.setStatus("05");
        productPack.setProductCategory(ProductCategory.VARIANT_ART);
        productPack.setLastUpdatedSource(retrieveTimeStamp("20180615000000"));
        return productPack;
    }


    private static ProductPack createSingleOrSSArticle(String idoc, String productId) {
        ProductPack productPack = new ProductPack();
        productPack.setProductId(productId);
        productPack.setSourceTransactionId(idoc);
        productPack.setStatus("05");
        productPack.setProductCategory(ProductCategory.SINGLE_ART);
        productPack.setLastUpdatedSource(retrieveTimeStamp("20180615000000"));
        return productPack;
    }

    private static Instant retrieveTimeStamp(String createdTimeStamp) {
        LocalDateTime localDateTime = DateTimeFormatter.ofPattern("yyyyMMddHHmmss").parse(createdTimeStamp, LocalDateTime::from);
        return localDateTime.toInstant(ZoneOffset.UTC);
    }

}
