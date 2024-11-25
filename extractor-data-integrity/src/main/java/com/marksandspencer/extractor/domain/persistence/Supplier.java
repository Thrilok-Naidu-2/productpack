package com.marksandspencer.extractor.domain.persistence;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;

import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class Supplier implements Comparable<Supplier> {

    @JsonProperty
    private String supplierID;

    @JsonProperty
    private List<Factory> factories;

    public String getSupplierID() {
        return supplierID;
    }

    public void setSupplierID(final String supplierID) {
        this.supplierID = supplierID;
    }

    public List<Factory> getFactories() {
        return factories;
    }

    public void setFactories(final List<Factory> factories) {
        this.factories = factories;
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(supplierID)
                .append(factories)
                .toHashCode();
    }

    @Override
    public boolean equals(final Object obj) {
        if (this == obj) {
            return true;
        }

        if (!(obj instanceof Supplier)) {
            return false;
        }

        final Supplier that = (Supplier) obj;

        return new EqualsBuilder()
                .append(supplierID, that.supplierID)
                .append(factories, that.factories)
                .isEquals();
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this)
                .append("supplierID", supplierID)
                .append("factories", factories)
                .toString();
    }

    @Override
    public int compareTo(Supplier supplier) {
        return this.getSupplierID().compareTo(supplier.getSupplierID());
    }

    public static class Factory {

        @JsonProperty
        private String factoryID;

        @JsonProperty
        private Boolean primaryFactory;

        public String getFactoryID() {
            return factoryID;
        }

        public void setFactoryID(final String factoryID) {
            this.factoryID = factoryID;
        }

        public Boolean isPrimaryFactory() {
            return primaryFactory;
        }

        public void setPrimaryFactory(final Boolean primaryFactory) {
            this.primaryFactory = primaryFactory;
        }

        @Override
        public boolean equals(final Object obj) {
            if (this == obj) {
                return true;
            }

            if (!(obj instanceof Factory)) {
                return false;
            }

            final Factory that = (Factory) obj;

            return new EqualsBuilder()
                    .append(factoryID, that.factoryID)
                    .append(primaryFactory, that.primaryFactory)
                    .isEquals();
        }

        @Override
        public int hashCode() {
            return new HashCodeBuilder(17, 37)
                    .append(factoryID)
                    .append(primaryFactory)
                    .toHashCode();
        }


        @Override
        public String toString() {
            return new ToStringBuilder(this)
                    .append("factoryID", factoryID)
                    .append("primaryFactory", primaryFactory)
                    .toString();
        }
    }


}