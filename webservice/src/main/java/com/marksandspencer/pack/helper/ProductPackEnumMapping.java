package com.marksandspencer.pack.helper;

import com.marksandspencer.pack.domain.enums.TradeItemFormat;
import com.marksandspencer.utils.enumconverters.EnumMapping;
import org.springframework.stereotype.Component;

import java.util.function.Function;

import static java.util.Arrays.stream;
import static java.util.stream.Collectors.toMap;

@Component
public class ProductPackEnumMapping implements EnumMapping {

    static {
        CONSTANTS.put(TradeItemFormat.class,
                stream(TradeItemFormat.values()).collect(toMap(TradeItemFormat::value, Function.identity())));
    }

}
