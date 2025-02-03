package com.marksandspencer.extractor.domain.persistence;

import com.fasterxml.jackson.annotation.JsonProperty;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;

import java.time.LocalDate;

public class Tarrif {

    @JsonProperty
    private LocalDate startDate;

    @JsonProperty
    private LocalDate endDate;

    @JsonProperty
    private String tariffCode;

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(final LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(final LocalDate endDate) {
        this.endDate = endDate;
    }

    public String getTariffCode() {
        return tariffCode;
    }

    public void setTariffCode(final String tariffCode) {
        this.tariffCode = tariffCode;
    }

    @Override
    public boolean equals(final Object object) {
        if (this == object) {
            return true;
        }

        if (!(object instanceof Tarrif)) {
            return false;
        }

        final Tarrif tariff = (Tarrif) object;

        return new EqualsBuilder()
                .append(getStartDate(), tariff.getStartDate())
                .append(getEndDate(), tariff.getEndDate())
                .append(getTariffCode(), tariff.getTariffCode())
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(getStartDate())
                .append(getEndDate())
                .append(getTariffCode())
                .toHashCode();
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this)
                .append("startDate", startDate)
                .append("endDate", endDate)
                .append("tariffCode", tariffCode)
                .toString();
    }
}