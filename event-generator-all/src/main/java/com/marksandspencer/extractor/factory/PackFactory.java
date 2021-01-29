package com.marksandspencer.extractor.factory;

import com.marksandspencer.extractor.domain.FullDocument;
import com.marksandspencer.extractor.domain.PackVersion;
import com.marksandspencer.extractor.domain.ProductPack;
import com.marksandspencer.extractor.domain.enums.TradeItemFormat;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Component
public class PackFactory {

    private static final String DEFAULT_PRODUCT_ID = "000000020026058002";

    private static final String DEFAULT_PACK_ID = "000000020026058002DIS";

    private static final String DEFAULT_IDOC_NO = "0000001973169098";

    public static ProductPack getProductPack() {
        final ProductPack productPack = new ProductPack();
        productPack.setProductId(DEFAULT_PRODUCT_ID);
        productPack.setPackID(DEFAULT_PACK_ID);

        productPack.setTradeItemFormat(TradeItemFormat.DISPLAY_PACK);
        productPack.setQuantityUnits(1);
        List<PackVersion> versions = new ArrayList<>(1);
        PackVersion version = new PackVersion();
        version.setVersion(0);
        version.setDepth("10");
        version.setHeight("20");
        version.setWidth("0.000");
        version.setUnitsOfDimension("MMT");
        version.setGrossWeight("0.000");
        versions.add(version);
        productPack.setPackVersion(versions);

        final Instant instant = Instant.parse("2020-09-08T15:32:14Z");
        productPack.setLastUpdatedSource(instant);
        return productPack;
    }

    public static FullDocument getFullDocument() {
        final FullDocument fullDocument = new FullDocument();
        fullDocument.setProductId(DEFAULT_PRODUCT_ID);
        fullDocument.setPackId(DEFAULT_PACK_ID);
        fullDocument.setSourceTransactionId(DEFAULT_IDOC_NO);

        fullDocument.setTradeItemFormat(TradeItemFormat.DISPLAY_PACK);
        fullDocument.setQuantityUnits(1);
        List<PackVersion> versions = new ArrayList<>(1);
        PackVersion version = new PackVersion();
        version.setDepth("10");
        version.setHeight("20");
        versions.add(version);
        fullDocument.setPackVersion(versions);

        final Instant instant = Instant.parse("2020-03-14T13:23:03Z");
        fullDocument.setLastUpdatedSource(instant);
        return fullDocument;
    }

}
