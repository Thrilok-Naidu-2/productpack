package com.marksandspencer.pack.domain.enums;


import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import com.marksandspencer.utils.enumconverters.EnumCustomConvertable;
import com.marksandspencer.utils.enumconverters.EnumMapping;
import com.marksandspencer.utils.logging.LoggingConstants;

import java.util.function.Function;

import static java.util.Arrays.stream;
import static java.util.stream.Collectors.toMap;

public enum TradeItemFormat implements EnumCustomConvertable {

    INNER_PACK("InnerPack"),
    OUTER_PACK("OuterPack"),
    DISPLAY_PACK("DisplayPack"),
    NOT_DEFINED(LoggingConstants.STRING_NOT_DEFINED);

    private String value;

    static {
        EnumMapping.CONSTANTS.put(TradeItemFormat.class,
                stream(values()).collect(toMap(TradeItemFormat::value, Function.identity())));
    }

    TradeItemFormat(final String value) {
        this.value = value;
    }

    /**
     * Map the string values of TradeItemFormat types to the enum.
     *
     * @param value string name of the tradeItemFormat
     * @return enum matching the TradeItemFormat tradeItemFormat
     */
    @JsonCreator
    public static TradeItemFormat fromValue(final String value) {
        return EnumMapping.getEnum(TradeItemFormat.class, value);
    }

    @Override
    public String toString() {
        return this.value;
    }

    @JsonValue
    public String value() {
        return this.value;
    }
}
