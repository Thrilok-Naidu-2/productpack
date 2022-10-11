package com.marksandspencer.extractor.domain.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import com.marksandspencer.utils.enumconverters.EnumCustomConvertable;
import com.marksandspencer.utils.enumconverters.EnumMapping;

public enum BarcodeEnum implements EnumCustomConvertable {
    UPC("UPC");

    private String value;

    BarcodeEnum(final String value) {
        this.value = value;
    }

    /**
     * Map the string values of Barcode type to the enum.
     *
     * @param value
     * 		string name of the barcode type
     * @return State enum matching the barcode type
     */
    @JsonCreator
    public static BarcodeEnum fromValue(final String value) {
        return EnumMapping.getEnum(BarcodeEnum.class, value);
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