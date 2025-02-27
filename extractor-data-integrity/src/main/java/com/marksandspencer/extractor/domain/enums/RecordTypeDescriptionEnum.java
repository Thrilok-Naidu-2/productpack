package com.marksandspencer.extractor.domain.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonValue;
import com.marksandspencer.utils.enumconverters.EnumCustomConvertable;
import com.marksandspencer.utils.enumconverters.EnumMapping;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public enum RecordTypeDescriptionEnum implements EnumCustomConvertable {

    COMMODITY_CODE("CommodityCode"),
    MEURSING_CODE("MeursingCode"),
    EXCISE_DUTY("ExciseDutyCode"),
    NOT_DEFINED("NotDefined");

    private final String value;

    RecordTypeDescriptionEnum(String value) {
        this.value = value;
    }

    @JsonCreator
    public static RecordTypeDescriptionEnum fromValue(final String value) {
        return EnumMapping.getEnum(RecordTypeDescriptionEnum.class, value);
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