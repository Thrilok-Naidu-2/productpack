package com.marksandspencer.extractor.domain.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonValue;
import com.marksandspencer.utils.enumconverters.EnumCustomConvertable;
import com.marksandspencer.utils.enumconverters.EnumMapping;


@JsonInclude(JsonInclude.Include.NON_EMPTY)
public enum HazardousMaterialDescriptionEnum implements EnumCustomConvertable {

    NAIL_POLISH("Nail Polish Class 3"),
    PERFUME("Perfume Class 3"),
    OXIDISING("Oxidising"),
    AEROSOL("Aerosol"),
    HARMFUL_IRRITANT("Harmful / Irritant"),
    HIGHLY_FLAMMABLE("Highly Flammable"),
    CORROSIVE("Corrosive"),
    LITHIUM_ION_BATTERIES("Lithium Ion batteries"),
    NOT_DEFINED("NotDefined");

    private String value;


    HazardousMaterialDescriptionEnum(final String value) {
        this.value = value;
    }

    /**
     * Map the string values of HazardousMaterialNumber types to the enum.
     *
     * @param value
     *         string name of the HazardousMaterialNumber
     * @return HazardousMaterialNumberDescription enum matching the HazardousMaterialNumber type
     */
    @JsonCreator
    public static HazardousMaterialDescriptionEnum fromValue(final String value) {
        return EnumMapping.getEnum(HazardousMaterialDescriptionEnum.class, value);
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