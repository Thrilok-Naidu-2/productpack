package com.marksandspencer.extractor.parser;

import com.marksandspencer.extractor.domain.enums.BarcodeEnum;
import com.marksandspencer.extractor.domain.enums.BarcodeType;
import com.marksandspencer.extractor.domain.enums.TradeItemFormat;
import com.marksandspencer.extractor.domain.kafka.I0016Message;
import com.marksandspencer.extractor.domain.kafka.ProductPackConstants;
import com.marksandspencer.extractor.domain.persistence.AssortmentListType;
import com.marksandspencer.extractor.domain.persistence.ProductPack;
import com.marksandspencer.extractor.util.I0016MessageCreator;
import com.marksandspencer.utils.logging.LoggingConstants;
import com.marksandspencer.utils.xstream.CommonUtils;
import org.hamcrest.collection.IsEmptyCollection;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Instant;
import java.util.List;

import static com.marksandspencer.utils.logging.LoggingConstants.INSTANT_NOT_DEFINED;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

public class I0016UpdateParserTest {

    private static final String DIS = "DIS";

    private static final String UPC = "12312312";

    private final String barcodeLong1 = "12312312312312";

    private final String barcodeLong2 = "12311111111321";

    private I0016UpdateParser i0016UpdateParser = new I0016UpdateParser();

    private static final String PACK_ID = "111111220000000898DIS";

    private static final String PRODUCT_ID = "111111220000000898";

    private static final int ONE = 1;

    private static final int ZERO = 0;

    private static final String ONE_POINT_ZERO = "1.000";

    private static final String FOUR_HUNDRED_POINT_ZERO = "400.0000";

    private static final String UoDISO = "CMT";

    private static final String WEIGHT_UoM_ISO = "KGM";

    private static final String VOLUME_UoM_ISO = "CMQ";


    @BeforeEach
    public void setUp() {
        ReflectionTestUtils.setField(i0016UpdateParser, "commonUtils", new CommonUtils());
    }


    @Test
    public void shouldSetProductPack() {
        final I0016Message sapMessage = createSapMessageForPack(ProductPackConstants.UOM_DIS);
        final List<ProductPack> resultProductPackList = i0016UpdateParser.parseMessageToProductPack(sapMessage);
        validateProductPackRequiredAttributes(resultProductPackList);
    }

    @Test
    public void shouldNotSetProductPackWhereUoMIsKG() {
        final I0016Message sapMessage = createSapMessageForPack(ProductPackConstants.UOM_KG);
        final List<ProductPack> resultProductPackList = i0016UpdateParser.parseMessageToProductPack(sapMessage);
        assertThat(resultProductPackList, IsEmptyCollection.empty());
    }

    @Test
    public void shouldNotSetProductPackWhereUoMIsEA() {
        final I0016Message sapMessage = createSapMessageForPack(ProductPackConstants.UOM_EA);
        final List<ProductPack> resultProductPackList = i0016UpdateParser.parseMessageToProductPack(sapMessage);
        assertThat(resultProductPackList, IsEmptyCollection.empty());
    }

    @Test
    public void shouldNotSetProductPackWhereUoMIsPOR() {
        final I0016Message sapMessage = createSapMessageForPack(ProductPackConstants.UOM_POR);
        final List<ProductPack> resultProductPackList = i0016UpdateParser.parseMessageToProductPack(sapMessage);
        assertThat(resultProductPackList, IsEmptyCollection.empty());
    }

    private I0016Message createSapMessageForPack(final String uomName) {
        final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();
        final List<I0016Message.Uom> list = I0016MessageCreator.createUomListForPack(uomName);
        sapMessage.getPayload().getArticleHeader().getArticle().get(0).setBaseUoM(DIS);
        sapMessage.getPayload().getArticleHeader().getArticle().get(0).setPoUoM(DIS);
        sapMessage.getPayload().getArticleHeader().getArticle().get(0).setUomList(list);
        final List<I0016Message.FoodsTrayWeight> foodsTrayWeight = I0016MessageCreator.createFoodTrayWeight();
        sapMessage.getPayload().getArticleHeader().getArticle().get(0).setFoodsTrayWeight(foodsTrayWeight);
        return sapMessage;
    }

    private void validateProductPackRequiredAttributes(final List<ProductPack> resultProductPackList) {
        assertEquals(PACK_ID, resultProductPackList.get(0).getPackID());
        assertEquals(PRODUCT_ID, resultProductPackList.get(0).getProductId());
        assertEquals(TradeItemFormat.DISPLAY_PACK, resultProductPackList.get(0).getTradeItemFormat());
        assertEquals(ONE, resultProductPackList.get(0).getQuantityUnits());
        assertEquals(AssortmentListType.C_AND_H, resultProductPackList.get(0).getAssortmentListType());
        validateProductPackVersionAttributes(resultProductPackList.get(0).getPackVersion());
    }

    private void validateProductPackVersionAttributes(final List<ProductPack.PackVersion> packVersion) {
        assertEquals(ZERO, packVersion.get(0).getVersion());
        assertEquals(ONE_POINT_ZERO, packVersion.get(0).getDepth());
        assertEquals(ONE_POINT_ZERO, packVersion.get(0).getHeight());
        assertEquals(ONE_POINT_ZERO, packVersion.get(0).getWidth());
        assertEquals(UoDISO, packVersion.get(0).getUnitsOfDimension());
        assertEquals(FOUR_HUNDRED_POINT_ZERO, packVersion.get(0).getNetWeight());
        assertEquals(FOUR_HUNDRED_POINT_ZERO, packVersion.get(0).getGrossWeight());
        assertEquals(WEIGHT_UoM_ISO, packVersion.get(0).getUnitsOfWeight());
        assertEquals(ONE_POINT_ZERO, packVersion.get(0).getVolume());
        assertEquals(VOLUME_UoM_ISO, packVersion.get(0).getUnitsOfVolume());
        assertEquals(barcodeLong1, packVersion.get(0).getBarcodes().getOuterPackGtin().get(0));
        assertEquals(barcodeLong2, packVersion.get(0).getBarcodes().getOuterPackGtin().get(1));
        assertEquals(BarcodeType.BRANDED_OUTER_PACKS, packVersion.get(0).getBarcodes().getBarcodeByType().get(0).getBarcodeType());
        assertEquals(barcodeLong1, packVersion.get(0).getBarcodes().getBarcodeByType().get(0).getOuterPackGtin());
        assertEquals(BarcodeType.MANDS_OUTER_PACKS, packVersion.get(0).getBarcodes().getBarcodeByType().get(1).getBarcodeType());
        assertEquals(barcodeLong2, packVersion.get(0).getBarcodes().getBarcodeByType().get(1).getOuterPackGtin());
    }

    @Test
    public void shouldNotSetPackIdForProductWhereUoMIsKG() {
        final I0016Message sapMessage = createSapMessageForPack(ProductPackConstants.UOM_KG);
        final List<ProductPack> resultProductPackList = i0016UpdateParser.parseMessageToProductPack(sapMessage);
        assertThat(resultProductPackList, IsEmptyCollection.empty());
    }

    @Test
    public void shouldNotSetPackIdForProductWhereUoMIsEA() {
        final I0016Message sapMessage = createSapMessageForPack(ProductPackConstants.UOM_EA);
        final List<ProductPack> resultProductPackList = i0016UpdateParser.parseMessageToProductPack(sapMessage);
        assertThat(resultProductPackList, IsEmptyCollection.empty());
    }

    @Test
    public void shouldNotSetPackIdForProductWhereUoMIsPOR() {
        final I0016Message sapMessage = createSapMessageForPack(ProductPackConstants.UOM_POR);
        final List<ProductPack> resultProductPackList = i0016UpdateParser.parseMessageToProductPack(sapMessage);
        assertThat(resultProductPackList, IsEmptyCollection.empty());
    }

    @Test
    public void shouldSetMessageId() {
        String messageId = "58C5FE66B1B62510E10080000A9020E9";
        parseAndAssertMessageId(messageId, messageId);
    }

    @Test
    public void shouldSetToNotDefinedIfMessageIdIsMissing() {
        parseAndAssertMessageId(null, LoggingConstants.STRING_NOT_DEFINED);
    }

    private void parseAndAssertMessageId(String receivedValue, String parsedValue) {
        final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();

        sapMessage.getHeader().setMessageId(receivedValue);

        List<ProductPack> packs = i0016UpdateParser.parseMessageToProductPack(sapMessage);

        assertEquals(1, packs.size());
        assertEquals(parsedValue, packs.get(0).getMessageId());
    }

    @Test
    public void shouldSetSourceTransactionId() {
        String sourceTransactionId = "0000000011600594";
        parseAndAssertSourceTransactionId(sourceTransactionId, sourceTransactionId);
    }

    @Test
    public void shouldSetToNotDefinedIfSourceTransactionIdIsMissing() {
        parseAndAssertSourceTransactionId(null, LoggingConstants.STRING_NOT_DEFINED);
    }

    @Test
    public void shouldSetSourceTransactionIdToNotDefinedIfIntegrationExtensionIsMissing() {
        final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();

        sapMessage.getHeader().setIntegrationExtension(null);

        List<ProductPack> packs = i0016UpdateParser.parseMessageToProductPack(sapMessage);

        assertEquals(1, packs.size());
        assertEquals(LoggingConstants.STRING_NOT_DEFINED, packs.get(0).getSourceTransactionId());
    }

    private void parseAndAssertSourceTransactionId(String receivedValue, String parsedValue) {
        final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();

        sapMessage.getHeader().getIntegrationExtension().setiDocNum(receivedValue);

        List<ProductPack> packs = i0016UpdateParser.parseMessageToProductPack(sapMessage);

        assertEquals(1, packs.size());
        assertEquals(parsedValue, packs.get(0).getSourceTransactionId());
    }

    @Test
    public void shouldNotSetLastUpdated() {
        final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();

        List<ProductPack> packs = i0016UpdateParser.parseMessageToProductPack(sapMessage);

        assertEquals(1, packs.size());
        assertNull(packs.get(0).getLastUpdated());
    }


    @Test
    public void shouldSetLastUpdatedSource() {
        String lastUpdatedSource = "2017-03-15T13:23:03";
        Instant parsedLastUpdatedSource = Instant.parse(lastUpdatedSource + "Z");
        parseAndAssertLastUpdatedSource(lastUpdatedSource, parsedLastUpdatedSource);
    }

    @Test
    public void shouldSetToNotDefinedIfLastUpdatedSourceIsMissing() {
        parseAndAssertLastUpdatedSource(null, INSTANT_NOT_DEFINED);
    }

    @Test
    public void shouldSetBarcodesUpc() {
        final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();

        sapMessage.getPayload().getArticleHeader().getArticle().get(0).getUomList().get(0).setMainIntlArticleNo(UPC);
        List<ProductPack> packs = i0016UpdateParser.parseMessageToProductPack(sapMessage);

        assertEquals(1, packs.size());
        assertEquals("12312312", packs.get(0).getBarcodes().get(BarcodeEnum.UPC));
    }

    private void parseAndAssertLastUpdatedSource(String receivedValue, Instant parsedValue) {
        final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();

        sapMessage.getHeader().setCreatedAt(receivedValue);

        List<ProductPack> packs = i0016UpdateParser.parseMessageToProductPack(sapMessage);

        assertEquals(1, packs.size());
        assertEquals(parsedValue, packs.get(0).getLastUpdatedSource());
    }

}