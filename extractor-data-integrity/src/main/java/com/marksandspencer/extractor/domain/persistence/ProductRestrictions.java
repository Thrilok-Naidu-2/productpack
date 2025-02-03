package com.marksandspencer.extractor.domain.persistence;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;

import java.util.List;

/**
 * Class for the ProductRestrictions object which is a new view that holds attributes for restrictions.
 */
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class ProductRestrictions {

    @JsonProperty
    @JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
    private List<AgeRestriction> ageRestriction;

    public List<AgeRestriction> getAgeRestriction() {
        return ageRestriction;
    }

    public void setAgeRestriction(List<AgeRestriction> ageRestriction) {
        this.ageRestriction = ageRestriction;
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }

        if (object == null || getClass() != object.getClass()) {
            return false;
        }

        ProductRestrictions that = (ProductRestrictions) object;

        return new EqualsBuilder()
                .append(ageRestriction, that.ageRestriction)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(ageRestriction)
                .toHashCode();
    }

    @Override
    public String toString() {
        return "ProductRestrictions{"
                + " ageRestriction=" + ageRestriction
                + '}';
    }

    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    public static class AgeRestriction {

        @JsonProperty
        private String country;

        @JsonProperty
        private Integer value;

        public String getCountry() {
            return country;
        }

        public void setCountry(String country) {
            this.country = country;
        }

        public Integer getValue() {
            return value;
        }

        public void setValue(Integer value) {
            this.value = value;
        }

        @Override
        public boolean equals(Object object) {
            if (this == object) {
                return true;
            }

            if (object == null || getClass() != object.getClass()) {
                return false;
            }

            AgeRestriction that = (AgeRestriction) object;

            return new EqualsBuilder()
                    .append(value, that.value)
                    .append(country, that.country)
                    .isEquals();
        }

        @Override
        public int hashCode() {
            return new HashCodeBuilder(17, 37)
                    .append(country)
                    .append(value)
                    .toHashCode();
        }

        @Override
        public String toString() {
            return "AgeRestriction{"
                    + "country='" + country + '\''
                    + ", value=" + value
                    + '}';
        }
    }

}