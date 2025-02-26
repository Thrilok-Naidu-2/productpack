package com.marksandspencer.extractor.domain.persistence;

import com.fasterxml.jackson.annotation.JsonInclude;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;

import java.util.List;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class Tax {

    private String country;

    @JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
    private List<OutputTax> outputTax;

    @JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
    private List<SplitTaxRate> splitTaxRate;

    private String inputTaxIndicator;

    private String agencyCode;

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public List<OutputTax> getOutputTax() {
        return outputTax;
    }

    public void setOutputTax(List<OutputTax> outputTax) {
        this.outputTax = outputTax;
    }

    public List<SplitTaxRate> getSplitTaxRate() {
        return splitTaxRate;
    }

    public void setSplitTaxRate(List<SplitTaxRate> splitTaxRate) {
        this.splitTaxRate = splitTaxRate;
    }

    public String getInputTaxIndicator() {
        return inputTaxIndicator;
    }

    public void setInputTaxIndicator(String inputTaxIndicator) {
        this.inputTaxIndicator = inputTaxIndicator;
    }

    public String getAgencyCode() {
        return agencyCode;
    }

    public void setAgencyCode(String agencyCode) {
        this.agencyCode = agencyCode;
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }

        if (object == null || getClass() != object.getClass()) {
            return false;
        }

        Tax tax = (Tax) object;

        return new EqualsBuilder()
                .append(country, tax.country)
                .append(outputTax, tax.outputTax)
                .append(splitTaxRate, tax.splitTaxRate)
                .append(inputTaxIndicator, tax.inputTaxIndicator)
                .append(agencyCode, tax.agencyCode)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(country)
                .append(outputTax)
                .append(splitTaxRate)
                .append(inputTaxIndicator)
                .append(agencyCode)
                .toHashCode();
    }

    @Override
    public String toString() {
        return "Tax{"
                + "country='" + country + '\''
                + ", outputTax=" + outputTax
                + ", splitTaxRate=" + splitTaxRate
                + ", inputTaxIndicator='" + inputTaxIndicator
                + '\'' + ", agencyCode='" + agencyCode
                + '\''
                + '}';
    }

    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    public static class OutputTax {

        private Integer outputTaxType;

        private String category;

        private String classification;

        public Integer getOutputTaxType() {
            return outputTaxType;
        }

        public void setOutputTaxType(Integer outputTaxType) {
            this.outputTaxType = outputTaxType;
        }

        public String getCategory() {
            return category;
        }

        public void setCategory(String category) {
            this.category = category;
        }

        public String getClassification() {
            return classification;
        }

        public void setClassification(String classification) {
            this.classification = classification;
        }

        @Override
        public boolean equals(Object object) {
            if (this == object) {
                return true;
            }

            if (object == null || getClass() != object.getClass()) {
                return false;
            }

            OutputTax outputTax = (OutputTax) object;

            return new EqualsBuilder()
                    .append(outputTaxType, outputTax.outputTaxType)
                    .append(category, outputTax.category)
                    .append(classification, outputTax.classification)
                    .isEquals();
        }

        @Override
        public int hashCode() {
            return new HashCodeBuilder(17, 37)
                    .append(outputTaxType)
                    .append(category)
                    .append(classification)
                    .toHashCode();
        }

        @Override
        public String toString() {
            return "OutputTax{"
                    + "outputTaxType=" + outputTaxType
                    + ", category='" + category + '\''
                    + ", classification='" + classification + '\''
                    + '}';
        }
    }

    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    public static class SplitTaxRate {

        private String categoryValue;

        private String classificationValue;

        private Double percentage;

        public String getCategoryValue() {
            return categoryValue;
        }

        public void setCategoryValue(String categoryValue) {
            this.categoryValue = categoryValue;
        }

        public String getClassificationValue() {
            return classificationValue;
        }

        public void setClassificationValue(String classificationValue) {
            this.classificationValue = classificationValue;
        }

        public Double getPercentage() {
            return percentage;
        }

        public void setPercentage(Double percentage) {
            this.percentage = percentage;
        }

        @Override
        public boolean equals(Object object) {
            if (this == object) {
                return true;
            }

            if (object == null || getClass() != object.getClass()) {
                return false;
            }

            SplitTaxRate that = (SplitTaxRate) object;

            return new EqualsBuilder()
                    .append(percentage, that.percentage)
                    .append(categoryValue, that.categoryValue)
                    .append(classificationValue, that.classificationValue)
                    .isEquals();
        }

        @Override
        public int hashCode() {
            return new HashCodeBuilder(17, 37)
                    .append(categoryValue)
                    .append(classificationValue)
                    .append(percentage)
                    .toHashCode();
        }

        @Override
        public String toString() {
            return "SplitTaxRate{"
                    + "categoryValue='" + categoryValue
                    + '\'' + ", classificationValue='"
                    + classificationValue + '\''
                    + ", percentage=" + percentage
                    + '}';
        }
    }

}