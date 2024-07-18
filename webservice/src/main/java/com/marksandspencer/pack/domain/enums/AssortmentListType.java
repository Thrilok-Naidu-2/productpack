package com.marksandspencer.pack.domain.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonValue;
import com.marksandspencer.utils.enumconverters.EnumCustomConvertable;
import com.marksandspencer.utils.enumconverters.EnumMapping;
import com.marksandspencer.utils.logging.LoggingConstants;

@JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
public enum AssortmentListType implements EnumCustomConvertable {
    C_AND_H("ClothingAndHome"),
    FOODS("Foods"),
    OUTLET("Outlet"),
    NOT_DEFINED(LoggingConstants.STRING_NOT_DEFINED);

    private String value;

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
        return EnumMapping.getEnum(AssortmentListType.class, value);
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