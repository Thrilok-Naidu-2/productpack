package com.marksandspencer.extractor.domain.persistence;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;

import java.time.LocalDate;

@JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
public class DeliveryData {

    @JsonProperty
    private String deliveryMethod;

    @JsonProperty
    private DeliveryMethodEnums.DeliveryType delMethDesc;

    @JsonProperty
    private String futureDeliveryMethod;

    @JsonProperty
    private DeliveryMethodEnums.FutureDeliveryType futDelMethDesc;

    @JsonProperty

    private LocalDate futDelMethDate;


    public String getDeliveryMethod() {
        return deliveryMethod;
    }

    public void setDeliveryMethod(String deliveryMethod) {
        this.deliveryMethod = deliveryMethod;
    }

    public String getFutureDeliveryMethod() {
        return futureDeliveryMethod;
    }

    public void setFutureDeliveryMethod(String futureDeliveryMethod) {
        this.futureDeliveryMethod = futureDeliveryMethod;
    }

    public LocalDate getFutDelMethDate() {
        return futDelMethDate;
    }

    public void setFutDelMethDate(LocalDate futDelMethDate) {
        this.futDelMethDate = futDelMethDate;
    }

    public DeliveryMethodEnums.DeliveryType getDelMethDesc() {
        return delMethDesc;
    }

    public void setDelMethDesc(DeliveryMethodEnums.DeliveryType delMethDesc) {
        this.delMethDesc = delMethDesc;
    }

    public DeliveryMethodEnums.FutureDeliveryType getFutDelMethDesc() {
        return futDelMethDesc;
    }

    public void setFutDelMethDesc(DeliveryMethodEnums.FutureDeliveryType futDelMethDesc) {
        this.futDelMethDesc = futDelMethDesc;
    }

    @Override
    public boolean equals(final Object object) {
        if (this == object) {
            return true;
        }

        if (object == null || getClass() != object.getClass()) {
            return false;
        }

        final DeliveryData deliverydata = (DeliveryData) object;

        return new EqualsBuilder()
                .append(deliveryMethod, deliverydata.deliveryMethod)
                .append(delMethDesc, deliverydata.delMethDesc)
                .append(futureDeliveryMethod, deliverydata.futureDeliveryMethod)
                .append(futDelMethDesc, deliverydata.futDelMethDesc)
                .append(futDelMethDate, deliverydata.futDelMethDate)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(deliveryMethod)
                .append(delMethDesc)
                .append(futureDeliveryMethod)
                .append(futDelMethDesc)
                .append(futDelMethDate)
                .toHashCode();
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this)
                .append("deliveryMethod", deliveryMethod)
                .append("delMethDesc", delMethDesc)
                .append("futureDeliveryMethod", futureDeliveryMethod)
                .append("futDelMethDesc", futDelMethDesc)
                .append("futDelMethDate", futDelMethDate)
                .toString();
    }
}