package com.marksandspencer.extractor.factory;

import com.marksandspencer.extractor.domain.PackVersion;
import com.marksandspencer.extractor.domain.enums.AssortmentListType;
import com.marksandspencer.extractor.domain.enums.BarcodeEnum;
import com.marksandspencer.extractor.domain.enums.TradeItemFormat;
import com.marksandspencer.extractor.domain.kafka.ProductPack;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class PackFactory {

    private PackFactory() {}

    private static final String DEFAULT_PRODUCT_ID = "000000020026058002";

    private static final String DEFAULT_PACK_ID = "000000020026058002DIS";

    private static final String DEFAULT_IDOC_NO = "0000001973169098";

    public static com.marksandspencer.extractor.domain.event.ProductPack getProductPack() {
        final com.marksandspencer.extractor.domain.event.ProductPack productPack = new com.marksandspencer.extractor.domain.event.ProductPack();
        productPack.setProductId(DEFAULT_PRODUCT_ID);
        productPack.setPackID(DEFAULT_PACK_ID);

        productPack.setTradeItemFormat(TradeItemFormat.DISPLAY_PACK);
        productPack.setAssortmentListType(AssortmentListType.FOODS);
        productPack.setQuantityUnits(1);
        PackVersion version = new PackVersion();
        version.setVersion(0);
        version.setDepth("10");
        version.setHeight("20");
        version.setWidth("0.000");
        version.setUnitsOfDimension("MMT");
        version.setGrossWeight("0.000");
        List<PackVersion> versions = new ArrayList<>(1);
        versions.add(version);
        productPack.setPackVersion(versions);
        Map<BarcodeEnum, String> barcodeEnumStringMap = new HashMap<>();
        barcodeEnumStringMap.put(BarcodeEnum.UPC, "29333080");
        productPack.setBarcodes(barcodeEnumStringMap);
        return productPack;
    }

    public static ProductPack getFullDocument() {
        final ProductPack productPack = new ProductPack();
        productPack.setProductId(DEFAULT_PRODUCT_ID);
        productPack.setPackId(DEFAULT_PACK_ID);
        productPack.setSourceTransactionId(DEFAULT_IDOC_NO);

        productPack.setTradeItemFormat(TradeItemFormat.DISPLAY_PACK);
        productPack.setQuantityUnits(1);
        List<PackVersion> versions = new ArrayList<>(1);
        PackVersion version = new PackVersion();
        version.setDepth("10");
        version.setHeight("20");
        versions.add(version);
        productPack.setPackVersion(versions);
        Map<BarcodeEnum, String> barcodeEnumStringMap = new HashMap<>();
        barcodeEnumStringMap.put(BarcodeEnum.UPC, "29333080");
        productPack.setBarcodes(barcodeEnumStringMap);
        return productPack;
    }

}
