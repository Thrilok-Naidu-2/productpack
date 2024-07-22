package com.marksandspencer.dataextract.testutils;

import com.marksandspencer.dataextract.domain.ProductPack;
import com.marksandspencer.dataextract.domain.ProductPackEnums;

import java.util.ArrayList;
import java.util.List;


public class ProductPackFactory {

    private static final String DEFAULT_PRODUCT_ID = "1234";

    private static final String PRODUCT_ID_PREFIX = "7";

    private static final String PRODUCT_PACK_ID_PREFIX = "9";

    public static List<ProductPack> getProductPacksList() {
        final List<ProductPack> list = new ArrayList<>();
        list.add(ProductPackFactory.getProductPack(DEFAULT_PRODUCT_ID));
        list.add(ProductPackFactory.getProductPack("5678"));
        return list;
    }

    public static ProductPack getDefaultProductPack() {
        return ProductPackFactory.getProductPack(DEFAULT_PRODUCT_ID);
    }

    private static ProductPack getProductPack(final String id) {
        final ProductPack productPack = new ProductPack();
        productPack.setProductId(PRODUCT_ID_PREFIX + id);
        productPack.setPackID(PRODUCT_PACK_ID_PREFIX + id);
        productPack.setTradeItemFormat(ProductPackEnums.TradeItemFormat.DISPLAY_PACK);
        productPack.setQuantityUnits(1);

        ProductPack.PackVersion packVersion = new ProductPack.PackVersion();
        packVersion.setVersion(1);
        packVersion.setDepth("0.000");
        packVersion.setHeight("0.000");
        packVersion.setWidth("0.000");
        packVersion.setGrossWeight("0.000");
        packVersion.setUnitsOfWeight("KGM");

        List<ProductPack.PackVersion> packVersions = new ArrayList<>();
        packVersions.add(packVersion);
        productPack.setPackVersion(packVersions);

        return productPack;
    }

}
