package com.marksandspencer.dataextract.helper;

import com.marksandspencer.dataextract.domain.ProductPackEnums;


import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

import static java.util.Arrays.stream;
import static java.util.stream.Collectors.toMap;

public class EnumMapping {
    private static final Map<Class, Map<String, ? extends EnumCustomConvertable>> CONSTANTS = new HashMap<>();

    static {
        CONSTANTS.put(ProductPackEnums.TradeItemFormat.class,
                stream(ProductPackEnums.TradeItemFormat.values()).collect(toMap(ProductPackEnums.TradeItemFormat::value, Function.identity())));

    }

    public static <T> T getEnum(Class<T> enumType, String value) {
        if (value == null) {
            return null;
        }
        final T enumObject = (T) CONSTANTS.get(enumType).get(value);
        if (enumObject == null) {
            throw new IllegalArgumentException(value);
        } else {
            return enumObject;
        }
    }

}