package com.marksandspencer.extractor.domain.kafka;

import com.marksandspencer.extractor.domain.persistence.AssortmentListType;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;



public class ProductPackConstants {

    private ProductPackConstants() {}

    public static final Map<String, AssortmentListType> assortmentListTypeMap;

    public static final List<String> STATUS_CODES_AVAILABLE = new ArrayList<>(Arrays.asList("03", "04", "05", "06", "07"));

    public static final List<String> STATUS_CODES_DELETE = new ArrayList<>(Collections.singletonList("08"));

    public static final List<String> UPC_BARCODE_INTL_ARTICLE_NOCAT_LIST = new ArrayList<>(Arrays.asList("Z1", "Z2", "Z9", "ZA", "ZF", "ZW", "ZX", "ZY", "ZZ", "ZU"));

    static {

        final Map<String, AssortmentListType> assortmentListTypes = new HashMap<>();
        assortmentListTypes.put("A", AssortmentListType.C_AND_H);
        assortmentListTypes.put("B", AssortmentListType.FOODS);
        assortmentListTypes.put("C", AssortmentListType.OUTLET);
        assortmentListTypeMap = Collections.unmodifiableMap(assortmentListTypes);
    }

    public static final String UOM_KG = "KG";

    public static final String UOM_EA = "EA";

    public static final String UOM_POR = "POR";

    public static final String UOM_DIS = "DIS";

    public static final String UOM_OUTER = "O(.*)";

    public static final String UOM_INNER = "I(.*)";

    public static final List<String> INTL_ARTICLE_NO_CAT_LIST =  new ArrayList<>(Arrays.asList("ZW", "ZX", "ZY", "ZZ", "ZU"));  // Added for MFS-4130

    public static final List<String> BRANDED_OUTER_PACKS_INTL_ARTICLE_NO_CAT_LIST =  new ArrayList<>(Arrays.asList("ZW", "ZX", "ZY", "ZZ"));  // Added for MFS-4130

    public static final List<String> MANDS_OUTER_PACKS_INTL_ARTICLE_NO_CAT_LIST =  new ArrayList<>(Arrays.asList("ZU"));  // Added for MFS-4130

}
