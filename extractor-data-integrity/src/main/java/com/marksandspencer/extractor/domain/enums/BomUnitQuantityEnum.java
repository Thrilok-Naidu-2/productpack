package com.marksandspencer.extractor.domain.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonValue;
import com.marksandspencer.utils.enumconverters.EnumCustomConvertable;
import com.marksandspencer.utils.enumconverters.EnumMapping;
import com.marksandspencer.utils.logging.LoggingConstants;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public enum BomUnitQuantityEnum implements EnumCustomConvertable {

    P1("P1"),
    EA("EA"),
    GR("GR"),
    ML("ML"),
    POR("POR"),
    ND(LoggingConstants.STRING_SHORT_NOT_DEFINED);

    private String value;


    BomUnitQuantityEnum(final String value) {
        this.value = value;
    }

    /**
     * Map the string values of BomUnitQuantity types to the enum.
     *
     * @param value
     *         string name of the UnitQuantity
     * @return UnitQuantity enum matching the BomUnitQuantity type
     */
    @JsonCreator
    public static BomUnitQuantityEnum fromValue(final String value) {
        return EnumMapping.getEnum(BomUnitQuantityEnum.class, value);
    }


    @JsonValue
    public String value() {
        return value;
    }

    @Override
    public String toString() {
        return value;
    }
}