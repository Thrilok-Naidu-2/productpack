package com.marksandspencer.extractor.domain.persistence;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;

/**
 * Class for the FreshChilled object which is a new view that holds attributes for fresh chilled.
 */
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class FreshChilled {

    @JsonProperty
    private Boolean tillcard;

    @JsonProperty
    private Boolean typeCode;

    @JsonProperty
    private ProductEnums.CatchweightType catchweightType;

    public Boolean isTillcard() {
        return tillcard;
    }

    public void setTillcard(final Boolean tillcard) {
        this.tillcard = tillcard;
    }

    public Boolean isTypeCode() {
        return typeCode;
    }

    public void setTypeCode(final Boolean typeCode) {
        this.typeCode = typeCode;
    }

    public ProductEnums.CatchweightType getCatchweightType() {
        return catchweightType;
    }

    public void setCatchweightType(final ProductEnums.CatchweightType catchweightType) {
        this.catchweightType = catchweightType;
    }

    @Override
    public boolean equals(final Object object) {
        if (this == object) {
            return true;
        }

        if (object == null || getClass() != object.getClass()) {
            return false;
        }

        final FreshChilled freshChilled = (FreshChilled) object;

        return new EqualsBuilder()
                .append(tillcard, freshChilled.tillcard)
                .append(typeCode, freshChilled.typeCode)
                .append(catchweightType, freshChilled.catchweightType)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(tillcard)
                .append(typeCode)
                .append(catchweightType)
                .toHashCode();
    }

    @Override
    public String toString() {
        return "FreshChilled{"
                + "tillcard='" + tillcard + '\''
                + "typeCode='" + typeCode + '\''
                + "catchweightType='" + catchweightType + '\''
                + '}';
    }
}
