package com.marksandspencer.extractor.domain.enums;


import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonValue;
import com.marksandspencer.utils.enumconverters.EnumCustomConvertable;
import com.marksandspencer.utils.enumconverters.EnumMapping;
import com.marksandspencer.utils.logging.LoggingConstants;

@JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
public enum ProductCategory implements EnumCustomConvertable {
    SINGLE_ART("SingleArticle"),
    SALES_SET("SalesSet"),
    VARIANT_ART("VariantArticle"),
    NOT_DEFINED(LoggingConstants.STRING_NOT_DEFINED);

    private String value;


    ProductCategory(final String value) {
        this.value = value;
    }

    /**
     * Map the string values of ProductType types to the enum.
     *
     * @param value string name of the state
     * @return State enum matching the ProductType type
     */
    @JsonCreator
    public static ProductCategory fromValue(final String value) {
        return EnumMapping.getEnum(ProductCategory.class, value);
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
