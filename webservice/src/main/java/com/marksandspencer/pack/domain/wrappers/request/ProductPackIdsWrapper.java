package com.marksandspencer.pack.domain.wrappers.request;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;

import jakarta.xml.bind.annotation.XmlRootElement;
import jakarta.xml.bind.annotation.XmlType;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder( {
        "productIds"})
@XmlType(propOrder = {
        "productIds"})
@XmlRootElement(name = "productIds")
public class ProductPackIdsWrapper {

    @JsonPropertyOrder("productIds")
    private List<String> productIds;

    public void setProductIds(final List<String> productIds) {
        this.productIds = productIds;
    }

    public List<String> getProductIds() {
        return productIds;
    }

    public ProductPackIdsWrapper() {
    }

    public ProductPackIdsWrapper(final List<String> productIds) {
        this.productIds = productIds;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }

        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        ProductPackIdsWrapper that = (ProductPackIdsWrapper) o;

        return new EqualsBuilder()
                .append(productIds, that.productIds)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(productIds)
                .toHashCode();
    }

    @Override
    public String toString() {
        return "ProductPackIdsWrapper{"
                + "productIds=" + productIds
                + '}';
    }


}
