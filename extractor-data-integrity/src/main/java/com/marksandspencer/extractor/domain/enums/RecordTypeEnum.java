package com.marksandspencer.extractor.domain.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonValue;
import com.marksandspencer.utils.enumconverters.EnumCustomConvertable;
import com.marksandspencer.utils.enumconverters.EnumMapping;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public enum RecordTypeEnum implements EnumCustomConvertable {

    TARIFF_01("TARIFF01"),
    TARIFF_02("TARIFF02"),
    TARIFF_03("TARIFF03"),
    NOT_DEFINED("NotDefined");

    private final String value;


    RecordTypeEnum(String value) {
        this.value = value;
    }

    @JsonCreator
    public static RecordTypeEnum fromValue(final String value) {
        return EnumMapping.getEnum(RecordTypeEnum.class, value);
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