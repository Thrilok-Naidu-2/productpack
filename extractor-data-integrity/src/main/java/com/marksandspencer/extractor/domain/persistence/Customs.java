package com.marksandspencer.extractor.domain.persistence;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;

import java.util.List;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class Customs {

    @JsonProperty
    private String commodityCode;

    private List<Tariffs> tariffs;

    public String getCommodityCode() {
        return commodityCode;
    }

    public void setCommodityCode(final String commodityCode) {
        this.commodityCode = commodityCode;
    }

    public List<Tariffs> getTariffs() {
        return tariffs;
    }

    public void setTariffs(final List<Tariffs> tariffs) {
        this.tariffs = tariffs;
    }

    @Override
    public boolean equals(final Object object) {
        if (this == object) {
            return true;
        }

        if (!(object instanceof Customs)) {
            return false;
        }

        final Customs customs = (Customs) object;

        return new EqualsBuilder()
                .append(getCommodityCode(), customs.getCommodityCode())
                .append(getTariffs(), customs.getTariffs())
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(getCommodityCode())
                .append(getTariffs())
                .toHashCode();
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this)
                .append("commodityCode", commodityCode)
                .append("tariffs", tariffs)
                .toString();
    }
}