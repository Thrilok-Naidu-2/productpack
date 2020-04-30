package com.marksandspencer.extractor.util;

import com.marksandspencer.extractor.domain.kafka.I0016Message;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class I0016MessageCreator {

    private static final String BARCODE_LONG1 = "12312312312312";

    private static final String BARCODE_LONG2 = "12311111111321";

    private static final String CREATED_ON = "20110217";

    private static final String CREATED_AT = "2017-03-14T13:23:03";

    private static final String MESSAGE_ID = "58C5FE66B1B62510E10080000A9020E8";

    private static final String IDOC_NUM = "0000000011600593";

    private static final String ONE_POINT_ZERO = "1.000";

    private static final String FOUR_HUNDRED_POINT_ZERO = "400.0000";

    private static final String UoDISO = "CMT";

    private static final String WEIGHT_UoM_ISO = "KGM";

    private static final String VOLUME_UoM_ISO = "CMQ";

    private static final String DIS = "DIS";

    public static I0016Message createBareMinimumI0016Message() {
        return createBareMinimumI0016MessageWithGivenArticleNumber("111111220000000898");
    }

    public static I0016Message createBareMinimumI0016MessageWithGivenArticleNumber(String articleNo) {
        final I0016Message message = new I0016Message();

        final I0016Message.Header header = new I0016Message.Header();
        header.setMessageId(MESSAGE_ID);
        header.setCreatedAt(CREATED_AT);
        message.setHeader(header);

        final I0016Message.IntegrationExtension integrationExtension = new I0016Message.IntegrationExtension();
        integrationExtension.setiDocNum(IDOC_NUM);
        header.setIntegrationExtension(integrationExtension);

        final I0016Message.Payload payload = new I0016Message.Payload();
        message.setPayload(payload);

        final I0016Message.ArticleHeader articleHeader = new I0016Message.ArticleHeader();
        payload.setArticleHeader(articleHeader);

        final List<I0016Message.Article> articleList = new ArrayList<>(1);
        final I0016Message.Article article = createBareMinimumArticle(articleNo);
        articleList.add(article);
        articleHeader.setArticle(articleList);

        return message;
    }

    public static I0016Message.Article createBareMinimumArticle(String articleNo) {
        final I0016Message.Article article = new I0016Message.Article();
        article.setArticleCategory("02");
        article.setCreationStatus("05");
        article.setArticleNo(articleNo);
        article.setAssortmentListType("A");
        article.setFoodsTrayWeight(createFoodTrayWeight());
        article.setBaseUoM(DIS);
        article.setPoUoM(DIS);
        article.setUomList(createUomListForPack(DIS));
        article.setCreatedOn(CREATED_ON);
        return article;
    }

    public static List<I0016Message.Uom> createUomListForPack(final String uomName) {
        final List<I0016Message.Uom> uomList = new ArrayList<>(1);
        final I0016Message.Uom uom = new I0016Message.Uom();
        final List<I0016Message.Ean> eanlist = new ArrayList<>();
        final I0016Message.Ean ean1 = new I0016Message.Ean();
        final I0016Message.Ean ean2 = new I0016Message.Ean();
        uom.setUomName(uomName);
        uom.setUomToBaseUoMNumerator("1");
        uom.setLength(ONE_POINT_ZERO);
        uom.setWidth(ONE_POINT_ZERO);
        uom.setHeight(ONE_POINT_ZERO);
        uom.setVolume(ONE_POINT_ZERO);
        uom.setGrossWeight(FOUR_HUNDRED_POINT_ZERO);
        uom.setUoDiso(UoDISO);
        uom.setWeightUoMiso(WEIGHT_UoM_ISO);
        uom.setVolumeUoMiso(VOLUME_UoM_ISO);
        ean1.setIntlArticleNo(BARCODE_LONG1);
        ean1.setIntlArticleNoCat("ZZ");
        ean2.setIntlArticleNo(BARCODE_LONG2);
        ean2.setIntlArticleNoCat("ZU");
        eanlist.add(ean1);
        eanlist.add(ean2);
        uom.setEan(eanlist);
        uomList.add(uom);
        return uomList;
    }

    public static List<I0016Message.FoodsTrayWeight> createFoodTrayWeight() {
        List<I0016Message.FoodsTrayWeight> foodsTrayWeightList = new ArrayList<I0016Message.FoodsTrayWeight>();
        I0016Message.FoodsTrayWeight foodsTrayWeight1 = new I0016Message.FoodsTrayWeight();
        foodsTrayWeight1.setVendorNetWeight(ONE_POINT_ZERO);
        foodsTrayWeight1.setStartDate("20121010");
        foodsTrayWeight1.setEndDate("20180407");
        I0016Message.FoodsTrayWeight foodsTrayWeight2 = new I0016Message.FoodsTrayWeight();
        foodsTrayWeight2.setVendorNetWeight(FOUR_HUNDRED_POINT_ZERO);
        foodsTrayWeight2.setStartDate("20180408");
        foodsTrayWeight2.setEndDate("99991231");
        foodsTrayWeightList.add(foodsTrayWeight1);
        foodsTrayWeightList.add(foodsTrayWeight2);
        return foodsTrayWeightList;
    }

    public static I0016Message.Article createBareMinimumArticleForDeletionByStatus(String creationStatus) {
        final I0016Message.Article article = new I0016Message.Article();
        article.setArticleCategory("02");
        article.setCreationStatus(creationStatus);
        article.setArticleNo("123456789");
        article.setAssortmentListType("A");
        article.setFoodsTrayWeight(createFoodTrayWeight());
        article.setBaseUoM(DIS);
        article.setPoUoM(DIS);
        article.setUomList(setUomList());
        article.setCreatedOn(CREATED_ON);
        return article;
    }

    public static I0016Message.Article createBareMinimumArticleForDeletionByUPC(List<I0016Message.Uom> uomList) {
        final I0016Message.Article article = new I0016Message.Article();
        article.setArticleCategory("02");
        article.setCreationStatus("05");
        article.setArticleNo("123456789");
        article.setAssortmentListType("A");
        article.setFoodsTrayWeight(createFoodTrayWeight());
        article.setBaseUoM(DIS);
        article.setPoUoM(DIS);
        article.setUomList(uomList);
        article.setCreatedOn(CREATED_ON);
        return article;
    }

    public static List<I0016Message.Uom> setUomList() {
        final List<I0016Message.Uom> uomList = new ArrayList<>();
        final I0016Message.Uom uom = new I0016Message.Uom();
        final I0016Message.Ean ean = new I0016Message.Ean();
        ean.setIntlArticleNo("12345678");
        ean.setIntlArticleNoCat("ZA");
        uom.setEan(Arrays.asList(ean));
        uomList.add(uom);
        return uomList;
    }

}
