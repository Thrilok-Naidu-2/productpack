package com.marksandspencer.extractor.domain.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import com.marksandspencer.utils.enumconverters.EnumCustomConvertable;
import com.marksandspencer.utils.enumconverters.EnumMapping;
import com.marksandspencer.utils.logging.LoggingConstants;

public enum BarcodeType implements EnumCustomConvertable {

    BRANDED_OUTER_PACKS("brandedOuterPacks"),
    MANDS_OUTER_PACKS("mandsOuterPacks"),
    NOT_DEFINED(LoggingConstants.STRING_NOT_DEFINED);


    private String value;

    BarcodeType(final String value) {
        this.value = value;
    }

    @JsonCreator
    public static BarcodeType fromValue(final String value) {
        return EnumMapping.getEnum(BarcodeType.class, value);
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
