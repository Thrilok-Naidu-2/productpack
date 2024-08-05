package com.marksandspencer.extractor.domain.persistence;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import com.marksandspencer.utils.logging.LoggingConstants;

import java.util.HashMap;
import java.util.Map;

public enum AssortmentListType {
    C_AND_H("ClothingAndHome"),
    FOODS("Foods"),
    OUTLET("Outlet"),
    NOT_DEFINED(LoggingConstants.STRING_NOT_DEFINED);

    private String value;

    private static final Map<String, AssortmentListType> CONSTANTS = new HashMap<String, AssortmentListType>(4);

    static {
        for (AssortmentListType c : values()) {
            CONSTANTS.put(c.value, c);
        }
    }

    AssortmentListType(final String value) {
        this.value = value;
    }

    /**
     * Map the string values of ProductType types to the enum.
     *
     * @param value
     *         string name of the state
     * @return State enum matching the ProductType type
     */
    @JsonCreator
    public static AssortmentListType fromValue(final String value) {
        final AssortmentListType constant = CONSTANTS.get(value);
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