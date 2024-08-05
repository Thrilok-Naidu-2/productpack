package com.marksandspencer.extractor.domain.kafka;

import com.marksandspencer.extractor.domain.enums.AssortmentListType;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public class ProductPackConstants {

    private ProductPackConstants() {}

    public static final Map<String, AssortmentListType> assortmentListTypeMap;

    static {
        final Map<String, AssortmentListType> assortmentListTypes = new HashMap<>();
        assortmentListTypes.put("C_AND_H", AssortmentListType.C_AND_H);
        assortmentListTypes.put("FOODS", AssortmentListType.FOODS);
        assortmentListTypes.put("OUTLET", AssortmentListType.OUTLET);
        assortmentListTypeMap = Collections.unmodifiableMap(assortmentListTypes);
    }
}