package com.marksandspencer.extractor.domain.kafka;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyDescription;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.marksandspencer.extractor.domain.ClusterTime;
import com.marksandspencer.extractor.domain.Id;

import java.util.Objects;

@JsonPropertyOrder({
        "id",
        "clusterTime",
        "fullDocument"
        })
public class RawProductPackEvent {

    @JsonProperty("_id")
    @JsonPropertyDescription("id")
    private Id id;

    @JsonProperty("clusterTime")
    private ClusterTime clusterTime;

    @JsonProperty("fullDocument")
    @JsonPropertyDescription("mongo document")
    private ProductPack productPack;


    public ProductPack getProductPack() {
        return productPack;
    }

    public void setProductPack(ProductPack productPack) {
        this.productPack = productPack;
    }

    public Id getId() {
        return id;
    }

    public void setId(Id id) {
        this.id = id;
    }

    public ClusterTime getClusterTime() {
        return clusterTime;
    }

    public void setClusterTime(ClusterTime clusterTime) {
        this.clusterTime = clusterTime;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        RawProductPackEvent that = (RawProductPackEvent) o;
        return Objects.equals(id, that.id)
                && Objects.equals(clusterTime, that.clusterTime)
                && Objects.equals(productPack, that.productPack);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, clusterTime, productPack);
    }

    @Override
    public String toString() {
        return "RawProductPackEvent{"
                + "id=" + id
                + ", clusterTime=" + clusterTime
                + ", productPack=" + productPack
                + '}';
    }
}
