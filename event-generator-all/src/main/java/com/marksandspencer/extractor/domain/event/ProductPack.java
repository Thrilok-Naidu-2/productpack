package com.marksandspencer.extractor.domain.event;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.marksandspencer.extractor.domain.PackVersion;
import com.marksandspencer.extractor.domain.enums.AssortmentListType;
import com.marksandspencer.extractor.domain.enums.BarcodeEnum;
import com.marksandspencer.extractor.domain.enums.TradeItemFormat;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;

import java.util.List;
import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class ProductPack {

    @JsonProperty
    private String packID;

    @JsonProperty
    private String productId;

    @JsonProperty
    private TradeItemFormat tradeItemFormat;

    @JsonProperty
    private AssortmentListType assortmentListType;

    @JsonProperty
    private int quantityUnits;

    @JsonProperty
    private List<PackVersion> packVersion;

    @JsonProperty
    private Map<BarcodeEnum, String> barcodes;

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

    public AssortmentListType getAssortmentListType() {
        return assortmentListType;
    }

    public void setAssortmentListType(AssortmentListType assortmentListType) {
        this.assortmentListType = assortmentListType;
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

    public Map<BarcodeEnum, String> getBarcodes() {
        return barcodes;
    }

    public void setBarcodes(Map<BarcodeEnum, String> barcodes) {
        this.barcodes = barcodes;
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
                .append(assortmentListType, productPack.assortmentListType)
                .append(quantityUnits, productPack.quantityUnits)
                .append(packVersion, productPack.packVersion)
                .append(barcodes, productPack.barcodes)
                .isEquals();
    }


    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(packID)
                .append(productId)
                .append(tradeItemFormat)
                .append(assortmentListType)
                .append(quantityUnits)
                .append(packVersion)
                .append(barcodes)
                .toHashCode();
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this)
                .append("packID", packID)
                .append("productId", productId)
                .append("tradeItemFormat", tradeItemFormat)
                .append("assortmentListType", assortmentListType)
                .append("quantityUnits", quantityUnits)
                .append("packVersion", packVersion)
                .append("barcodes", barcodes)
                .toString();
    }


}
