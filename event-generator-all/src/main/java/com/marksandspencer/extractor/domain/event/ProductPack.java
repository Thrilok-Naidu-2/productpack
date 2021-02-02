package com.marksandspencer.extractor.domain.event;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;

import com.marksandspencer.extractor.domain.PackVersion;
import com.marksandspencer.extractor.domain.enums.TradeItemFormat;
import com.marksandspencer.utils.json.serializer.CustomInstantIsoDeserializer;
import com.marksandspencer.utils.json.serializer.CustomInstantIsoSerializer;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Field;

import java.time.Instant;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class ProductPack {

    @JsonProperty
    @Id
    @Field(value = "_id")
    private String packID;

    @JsonProperty
    @Indexed(name = "product_id_index", background = true)
    private String productId;

    @JsonProperty
    private TradeItemFormat tradeItemFormat;

    @JsonProperty
    private int quantityUnits;

    @JsonProperty
    private List<PackVersion> packVersion;

    @JsonProperty
    @JsonSerialize(using = CustomInstantIsoSerializer.class)
    @JsonDeserialize(using = CustomInstantIsoDeserializer.class)
    private Instant lastUpdatedSource;

    public String getPackID() {
        return packID;
    }

    public void setPackID(final String packID) {
        this.packID = packID;
    }

    public String getProductId() {
        return productId;
    }

    public void setProductId(final String productId) {
        this.productId = productId;
    }

    public TradeItemFormat getTradeItemFormat() {
        return tradeItemFormat;
    }

    public void setTradeItemFormat(TradeItemFormat tradeItemFormat) {
        this.tradeItemFormat = tradeItemFormat;
    }

    public int getQuantityUnits() {
        return quantityUnits;
    }

    public void setQuantityUnits(final int quantityUnits) {
        this.quantityUnits = quantityUnits;
    }

    public List<PackVersion> getPackVersion() {
        return packVersion;
    }

    public void setPackVersion(final List<PackVersion> packVersion) {
        this.packVersion = packVersion;
    }

    public Instant getLastUpdatedSource() {
        return lastUpdatedSource;
    }

    public void setLastUpdatedSource(final Instant lastUpdatedSource) {
        this.lastUpdatedSource = lastUpdatedSource;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }

        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        final ProductPack productPack = (ProductPack) o;

        return new EqualsBuilder()
                .append(packID, productPack.packID)
                .append(productId, productPack.productId)
                .append(tradeItemFormat, productPack.tradeItemFormat)
                .append(quantityUnits, productPack.quantityUnits)
                .append(packVersion, productPack.packVersion)
                .append(lastUpdatedSource, productPack.lastUpdatedSource)
                .isEquals();
    }


    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(packID)
                .append(productId)
                .append(tradeItemFormat)
                .append(quantityUnits)
                .append(packVersion)
                .append(lastUpdatedSource)
                .toHashCode();
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this)
                .append("packID", packID)
                .append("productId", productId)
                .append("tradeItemFormat", tradeItemFormat)
                .append("quantityUnits", quantityUnits)
                .append("packVersion", packVersion)
                .append("lastUpdatedSource", lastUpdatedSource)
                .toString();
    }


}
