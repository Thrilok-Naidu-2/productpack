package com.marksandspencer.extractor.domain.persistence;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.marksandspencer.extractor.domain.enums.RecordTypeDescriptionEnum;
import com.marksandspencer.extractor.domain.enums.RecordTypeEnum;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;

import java.util.List;

public class Tariffs {

    @JsonProperty
    private String function;

    @JsonProperty
    private String countryCode;

    @JsonProperty
    private RecordTypeEnum recordType;

    @JsonProperty
    private RecordTypeDescriptionEnum recordTypeDescription;

    @JsonProperty
    private List<Tarrif> tariff;

    public String getFunction() {
        return function;
    }

    public void setFunction(final String function) {
        this.function = function;
    }

    public String getCountryCode() {
        return countryCode;
    }

    public void setCountryCode(final String countryCode) {
        this.countryCode = countryCode;
    }

    public RecordTypeEnum getRecordType() {
        return recordType;
    }

    public void setRecordType(final RecordTypeEnum recordType) {
        this.recordType = recordType;
    }

    public RecordTypeDescriptionEnum getRecordTypeDescription() {
        return recordTypeDescription;
    }

    public void setRecordTypeDescription(final RecordTypeDescriptionEnum recordTypeDescription) {
        this.recordTypeDescription = recordTypeDescription;
    }

    public List<Tarrif> getTariff() {
        return tariff;
    }

    public void setTariff(final List<Tarrif> tariff) {
        this.tariff = tariff;
    }

    @Override
    public boolean equals(final Object object) {
        if (this == object) {
            return true;
        }

        if (!(object instanceof Tariffs)) {
            return false;
        }

        final Tariffs tariffs = (Tariffs) object;

        return new EqualsBuilder()
                .append(getFunction(), tariffs.getFunction())
                .append(getCountryCode(), tariffs.getCountryCode())
                .append(getRecordType(), tariffs.getRecordType())
                .append(getRecordTypeDescription(), tariffs.getRecordTypeDescription())
                .append(getTariff(), tariffs.getTariff())
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(getFunction())
                .append(getCountryCode())
                .append(getRecordType())
                .append(getRecordTypeDescription())
                .append(getTariff())
                .toHashCode();
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this)
                .append("function", function)
                .append("countryCode", countryCode)
                .append("recordType", recordType)
                .append("recordTypeDescription", recordTypeDescription)
                .append("tariff", tariff)
                .toString();
    }
}