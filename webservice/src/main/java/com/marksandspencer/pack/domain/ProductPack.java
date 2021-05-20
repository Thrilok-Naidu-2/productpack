package com.marksandspencer.pack.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.marksandspencer.pack.domain.enums.AssortmentListType;
import com.marksandspencer.pack.domain.enums.TradeItemFormat;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
@JsonIgnoreProperties(value = {"lastUpdatedSource"})
@Document(collection = "#{@applicationConfig.getPackCollectionName()}")
public class ProductPack {

    @JsonProperty
    @Id
    private String packID;

    @JsonProperty
    private String productId;

    @JsonProperty
    private TradeItemFormat tradeItemFormat;

    @JsonProperty
    private int quantityUnits;

    @JsonProperty
    private AssortmentListType assortmentListType;

    @JsonProperty
    @JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
    private List<PackVersion> packVersion;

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

    public void setTradeItemFormat(final TradeItemFormat tradeItemFormat) {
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

    public AssortmentListType getAssortmentListType() {
        return assortmentListType;
    }

    public void setAssortmentListType(AssortmentListType assortmentListType) {
        this.assortmentListType = assortmentListType;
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
                .append(assortmentListType, productPack.assortmentListType)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(packID)
                .append(productId)
                .append(tradeItemFormat)
                .append(packVersion)
                .append(assortmentListType)
                .toHashCode();

    }

    @Override
    public String toString() {
        return new ToStringBuilder(this)
                .append("packID", packID)
                .append("productId", productId)
                .append("tradeItemFormat", tradeItemFormat)
                .append("packVersion", packVersion)
                .append("assortmentListType", assortmentListType)
                .toString();

    }

    public static class PackVersion {

        @JsonProperty
        private int version;

        @JsonProperty
        @JsonInclude(JsonInclude.Include.NON_NULL)
        private String depth;

        @JsonProperty
        @JsonInclude(JsonInclude.Include.NON_NULL)
        private String height;

        @JsonProperty
        @JsonInclude(JsonInclude.Include.NON_NULL)
        private String width;

        @JsonProperty
        @JsonInclude(JsonInclude.Include.NON_NULL)
        private String unitsOfDimension;

        @JsonProperty
        @JsonInclude(JsonInclude.Include.NON_NULL)
        private String netWeight;

        @JsonProperty
        @JsonInclude(JsonInclude.Include.NON_NULL)
        private String grossWeight;

        @JsonProperty
        @JsonInclude(JsonInclude.Include.NON_NULL)
        private String unitsOfWeight;

        @JsonProperty
        @JsonInclude(JsonInclude.Include.NON_NULL)
        private String volume;

        @JsonProperty
        @JsonInclude(JsonInclude.Include.NON_NULL)
        private String unitsOfVolume;

        @JsonProperty
        @JsonInclude(JsonInclude.Include.NON_EMPTY)
        private Barcodes barcodes;

        public int getVersion() {
            return version;
        }

        public void setVersion(final int version) {
            this.version = version;
        }

        public String getDepth() {
            return depth;
        }

        public void setDepth(final String depth) {
            this.depth = depth;
        }

        public String getHeight() {
            return height;
        }

        public void setHeight(final String height) {
            this.height = height;
        }

        public String getWidth() {
            return width;
        }

        public void setWidth(final String width) {
            this.width = width;
        }

        public String getUnitsOfDimension() {
            return unitsOfDimension;
        }

        public void setUnitsOfDimension(final String unitsOfDimension) {
            this.unitsOfDimension = unitsOfDimension;
        }

        public String getNetWeight() {
            return netWeight;
        }

        public void setNetWeight(final String netWeight) {
            this.netWeight = netWeight;
        }

        public String getGrossWeight() {
            return grossWeight;
        }

        public void setGrossWeight(final String grossWeight) {
            this.grossWeight = grossWeight;
        }

        public String getUnitsOfWeight() {
            return unitsOfWeight;
        }

        public void setUnitsOfWeight(final String unitsOfWeight) {
            this.unitsOfWeight = unitsOfWeight;
        }

        public String getVolume() {
            return volume;
        }

        public void setVolume(final String volume) {
            this.volume = volume;
        }

        public String getUnitsOfVolume() {
            return unitsOfVolume;
        }

        public void setUnitsOfVolume(final String unitsOfVolume) {
            this.unitsOfVolume = unitsOfVolume;
        }

        public Barcodes getBarcodes() {
            return barcodes;
        }

        public void setBarCodes(final Barcodes barcodes) {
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

            final PackVersion packVersion = (PackVersion) o;

            return new EqualsBuilder()
                    .append(version, packVersion.version)
                    .append(depth, packVersion.depth)
                    .append(height, packVersion.height)
                    .append(width, packVersion.width)
                    .append(unitsOfDimension, packVersion.unitsOfDimension)
                    .append(netWeight, packVersion.netWeight)
                    .append(grossWeight, packVersion.grossWeight)
                    .append(unitsOfVolume, packVersion.unitsOfVolume)
                    .append(volume, packVersion.volume)
                    .append(unitsOfWeight, packVersion.unitsOfWeight)
                    .append(barcodes, packVersion.barcodes)
                    .isEquals();
        }

        @Override
        public int hashCode() {
            return new HashCodeBuilder(17, 37)
                    .append(version)
                    .append(depth)
                    .append(height)
                    .append(width)
                    .append(unitsOfDimension)
                    .append(netWeight)
                    .append(grossWeight)
                    .append(volume)
                    .append(unitsOfVolume)
                    .append(unitsOfWeight)
                    .append(barcodes)
                    .toHashCode();
        }

        @Override
        public String toString() {
            return new ToStringBuilder(this)
                    .append("version", version)
                    .append("depth", depth)
                    .append("height", height)
                    .append("width", width)
                    .append("unitsOfDimension", unitsOfDimension)
                    .append("netWeight", netWeight)
                    .append("grossWeight", grossWeight)
                    .append("unitsOfWeight", unitsOfWeight)
                    .append("volume", volume)
                    .append("unitsOfVolume", unitsOfVolume)
                    .append("barCodes", barcodes)
                    .toString();
        }
    }

    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    public static class Barcodes {

        @JsonProperty
        private List<String> outerPackGtin;

        @JsonProperty
        @JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
        private List<BarcodeByType> barcodeByType;

        public List<String> getOuterPackGtin() {
            return outerPackGtin;
        }

        public void setOuterPackGtin(List<String> outerPackGtin) {
            this.outerPackGtin = outerPackGtin;
        }

        public List<BarcodeByType> getBarcodeByType() {
            return barcodeByType;
        }

        public void setBarcodeByType(final List<BarcodeByType> barcodeByType) {
            this.barcodeByType = barcodeByType;
        }

        @Override
        public boolean equals(final Object o) {
            if (this == o) {
                return true;
            }

            if (!(o instanceof Barcodes)) {
                return false;
            }

            final Barcodes barcodes = (Barcodes) o;

            return new EqualsBuilder()
                    .append(getOuterPackGtin(), barcodes.getOuterPackGtin())
                    .append(getBarcodeByType(), barcodes.getBarcodeByType())
                    .isEquals();
        }

        @Override
        public int hashCode() {
            return new HashCodeBuilder(17, 37)
                    .append(getOuterPackGtin())
                    .append(getBarcodeByType())
                    .toHashCode();
        }

        @Override
        public String toString() {
            return new ToStringBuilder(this)
                    .append("outerPackGtin", outerPackGtin)
                    .append("barcodeByType", barcodeByType)
                    .toString();
        }
    }
}


