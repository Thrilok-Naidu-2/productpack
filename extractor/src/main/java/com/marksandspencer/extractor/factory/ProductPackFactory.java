package com.marksandspencer.extractor.factory;


import com.marksandspencer.extractor.domain.enums.TradeItemFormat;
import com.marksandspencer.extractor.domain.persistence.ProductPack;

import java.util.ArrayList;
import java.util.List;


public class ProductPackFactory {

    private ProductPackFactory() {}

    private static final String DEFAULT_PRODUCT_ID = "1234";

    private static final String PRODUCT_ID_PREFIX = "7";

    private static final String PRODUCT_PACK_ID_PREFIX = "9";

    private static final String ZERO_POINT_ZERO = "0.000";

    public static ProductPack getDefaultProductPack() {
        return ProductPackFactory.getProductPack(DEFAULT_PRODUCT_ID);
    }

    public static ProductPack getUpdatedProductPack() {
        return ProductPackFactory.getProductPack_updated(DEFAULT_PRODUCT_ID);
    }

    private static ProductPack getProductPack(final String id) {
        final ProductPack productPack = new ProductPack();
        productPack.setProductId(PRODUCT_ID_PREFIX + id);
        productPack.setPackID(PRODUCT_PACK_ID_PREFIX + id);
        productPack.setTradeItemFormat(TradeItemFormat.DISPLAY_PACK);
        productPack.setQuantityUnits(1);

        ProductPack.PackVersion packVersion = new ProductPack.PackVersion();
        packVersion.setVersion(1);
        packVersion.setDepth(ZERO_POINT_ZERO);
        packVersion.setHeight(ZERO_POINT_ZERO);
        packVersion.setWidth(ZERO_POINT_ZERO);
        packVersion.setGrossWeight(ZERO_POINT_ZERO);
        packVersion.setUnitsOfWeight("KGM");

        List<ProductPack.PackVersion> packVersions = new ArrayList<>();
        packVersions.add(packVersion);
        productPack.setPackVersion(packVersions);

        return productPack;
    }

    private static ProductPack getProductPack_updated(final String id) {
        final ProductPack productPack = new ProductPack();
        productPack.setProductId(PRODUCT_ID_PREFIX + id);
        productPack.setPackID(PRODUCT_PACK_ID_PREFIX + id);
        productPack.setTradeItemFormat(TradeItemFormat.DISPLAY_PACK);
        productPack.setQuantityUnits(3);

        ProductPack.PackVersion packVersion = new ProductPack.PackVersion();
        packVersion.setVersion(1);
        packVersion.setDepth("2.000");
        packVersion.setHeight(ZERO_POINT_ZERO);
        packVersion.setWidth("1.000");
        packVersion.setGrossWeight(ZERO_POINT_ZERO);
        packVersion.setUnitsOfWeight("KGM");

        List<ProductPack.PackVersion> packVersions = new ArrayList<>();
        packVersions.add(packVersion);
        productPack.setPackVersion(packVersions);

        return productPack;
    }
}
