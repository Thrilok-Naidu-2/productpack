package com.marksandspencer.extractor.domain.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.HashMap;
import java.util.Map;

public enum BarcodeEnum {
    UPC("UPC");

    private String value;

    private static final Map<String, BarcodeEnum> CONSTANTS = new HashMap<String, BarcodeEnum>(4);

    static {
        for (BarcodeEnum c : values()) {
            CONSTANTS.put(c.value, c);
        }
    }

    BarcodeEnum(final String value) {
        this.value = value;
    }

    @JsonCreator
    public static BarcodeEnum fromValue(final String value) {
        final BarcodeEnum constant = CONSTANTS.get(value);
        if (constant == null) {
            throw new IllegalArgumentException(value);
        } else {
            return constant;
        }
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