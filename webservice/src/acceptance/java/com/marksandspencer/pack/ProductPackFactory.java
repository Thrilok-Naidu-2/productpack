package com.marksandspencer.pack;

import com.marksandspencer.pack.domain.BarcodeByType;
import com.marksandspencer.pack.domain.ProductPack;
import com.marksandspencer.pack.domain.enums.BarcodeType;
import com.marksandspencer.pack.domain.enums.TradeItemFormat;
import org.springframework.data.domain.PageImpl;

import java.util.ArrayList;
import java.util.List;

public class ProductPackFactory {

    public static final String DEFAULT_PRODUCT_ID = "1234";

    public static final String PACK_ID = "123123123123123123";

    public static final String HEIGHT = "70.000";

    public static final String NET_WEIGHT = "100.00";

    public static final String GROSS_WEIGHT = "108.00";

    public static final String UPC = "29333080";

    private ProductPackFactory() {}


    public static List<ProductPack> getProductPacksList() {

        final List<ProductPack> productPacks = new ArrayList<>();

        final ProductPack list_one = new ProductPack();

        list_one.setPackID("000000000060110794DIS");
        list_one.setProductId("1235");
        list_one.setTradeItemFormat(TradeItemFormat.OUTER_PACK);
        list_one.setQuantityUnits(1);
        final List<ProductPack.PackVersion> packVersionListOne = new ArrayList<>();
        final ProductPack.PackVersion packVersionOne = new ProductPack.PackVersion();
        packVersionOne.setVersion(0);
        packVersionOne.setDepth("180.000");
        packVersionOne.setHeight(HEIGHT);
        packVersionOne.setWidth("90.000");
        packVersionOne.setUnitsOfDimension("MMT");
        packVersionOne.setNetWeight(NET_WEIGHT);
        packVersionOne.setGrossWeight(GROSS_WEIGHT);
        packVersionOne.setUnitsOfWeight("GRM");
        packVersionOne.setVolume("73728000.00");
        packVersionOne.setUnitsOfVolume("MMQ");
        final ProductPack.Barcodes barcodesOne = new ProductPack.Barcodes();
        barcodesOne.setOuterPackGtin(getGTINList());
        packVersionOne.setBarCodes(barcodesOne);
        packVersionListOne.add(packVersionOne);
        list_one.setPackVersion(packVersionListOne);
        ProductPack.BarcodesEnum barcodesEnumOne = new ProductPack.BarcodesEnum();
        barcodesEnumOne.setUpc(UPC);
        list_one.setBarcodes(barcodesEnumOne);

        final ProductPack list_two = new ProductPack();

        list_two.setPackID("000000000060110794DIS");
        list_two.setProductId("1235");
        list_two.setTradeItemFormat(TradeItemFormat.DISPLAY_PACK);
        list_two.setQuantityUnits(1);
        final List<ProductPack.PackVersion> packVersionListTwo = new ArrayList<>();
        final ProductPack.PackVersion packVersionTwo = new ProductPack.PackVersion();
        packVersionTwo.setVersion(1);
        packVersionTwo.setDepth("190.000");
        packVersionTwo.setHeight(HEIGHT);
        packVersionTwo.setWidth("100.000");
        packVersionTwo.setUnitsOfDimension("MMT");
        packVersionTwo.setNetWeight(NET_WEIGHT);
        packVersionTwo.setGrossWeight(GROSS_WEIGHT);
        packVersionTwo.setUnitsOfWeight("KGM");
        packVersionTwo.setVolume("73728.00");
        packVersionTwo.setUnitsOfVolume("MMQ");
        final ProductPack.Barcodes barcodesTwo = new ProductPack.Barcodes();
        barcodesTwo.setOuterPackGtin(getGTINList());
        packVersionTwo.setBarCodes(barcodesTwo);
        packVersionListTwo.add(packVersionTwo);
        list_two.setPackVersion(packVersionListTwo);
        ProductPack.BarcodesEnum barcodesEnumTwo = new ProductPack.BarcodesEnum();
        barcodesEnumTwo.setUpc(UPC);
        list_two.setBarcodes(barcodesEnumTwo);

        productPacks.add(list_one);
        productPacks.add(list_two);

        return productPacks;
    }

    public static List<String> getGTINList() {
        final List<String> gTINList = new ArrayList<>();
        gTINList.add("12312312312312");
        gTINList.add("00000000000031");
        gTINList.add("45645645645645");
        gTINList.add("00000000000032");
        return gTINList;
    }

    /**
     * Default Product pack.
     *
     * @return default mock product pack object
     */
    public static ProductPack getProductPack() {
        return getProductPack(DEFAULT_PRODUCT_ID);
    }


    /**
     * The fields of Product pack with mock data added in.
     *
     * @return mocked product pack   object
     */

    private static ProductPack getProductPack(String productId) {

        final ProductPack productPack = new ProductPack();

        productPack.setProductId(productId);
        productPack.setPackID(PACK_ID);
        productPack.setTradeItemFormat(TradeItemFormat.OUTER_PACK);
        productPack.setQuantityUnits(1);
        final List<ProductPack.PackVersion> packVersion = new ArrayList<>();
        final ProductPack.PackVersion packVersions = new ProductPack.PackVersion();
        packVersions.setVersion(0);
        packVersions.setDepth("180.000");
        packVersions.setHeight(HEIGHT);
        packVersions.setWidth("90.000");
        packVersions.setUnitsOfDimension("MMT");
        packVersions.setNetWeight(NET_WEIGHT);
        packVersions.setGrossWeight(GROSS_WEIGHT);
        packVersions.setUnitsOfWeight("GRM");
        packVersions.setVolume("73728000.00");
        packVersions.setUnitsOfVolume("MMQ");
        final ProductPack.Barcodes barcodes = new ProductPack.Barcodes();
        barcodes.setBarcodeByType(getBacrcodeByType());
        barcodes.setOuterPackGtin(getGTINList());
        packVersions.setBarCodes(barcodes);
        packVersion.add(packVersions);
        productPack.setPackVersion(packVersion);
        ProductPack.BarcodesEnum barcodesEnum = new ProductPack.BarcodesEnum();
        barcodesEnum.setUpc(UPC);
        productPack.setBarcodes(barcodesEnum);
        return productPack;
    }

    private static List<BarcodeByType> getBacrcodeByType() {
        List<BarcodeByType> barcodeByTypeList = new ArrayList<>();

        BarcodeByType barcodeByType = new BarcodeByType();
        barcodeByType.setBarcodeType(BarcodeType.BRANDED_OUTER_PACKS);
        barcodeByType.setOuterPackGtin("12312312312312");

        BarcodeByType barcodeByType1 = new BarcodeByType();
        barcodeByType1.setBarcodeType(BarcodeType.MANDS_OUTER_PACKS);
        barcodeByType1.setOuterPackGtin("00000000000031");

        BarcodeByType barcodeByType2 = new BarcodeByType();
        barcodeByType2.setBarcodeType(BarcodeType.BRANDED_OUTER_PACKS);
        barcodeByType2.setOuterPackGtin("45645645645645");

        BarcodeByType barcodeByType3 = new BarcodeByType();
        barcodeByType3.setBarcodeType(BarcodeType.MANDS_OUTER_PACKS);
        barcodeByType3.setOuterPackGtin("00000000000032");

        barcodeByTypeList.add(barcodeByType);
        barcodeByTypeList.add(barcodeByType1);
        barcodeByTypeList.add(barcodeByType2);
        barcodeByTypeList.add(barcodeByType3);

        return barcodeByTypeList;
    }

    public static PageImpl<ProductPack> getProductPackList() {

        List<ProductPack> productPackListings = getProductPacksList();

        final PageImpl<ProductPack> pageProductPackListings;
        pageProductPackListings = new PageImpl<>(productPackListings);

        return pageProductPackListings;
    }

    public static List<String> getProductPackIdsList() {
        List<String> productPackList = new ArrayList<>();
        productPackList.add("000000020052873001");
        return productPackList;
    }

}
