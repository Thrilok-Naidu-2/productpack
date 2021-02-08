package com.marksandspencer.extractor.domain;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;

import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class PackVersion {

    @JsonProperty
    private int version;

    @JsonProperty
    private String depth;

    @JsonProperty
    private String height;

    @JsonProperty
    private String width;

    @JsonProperty
    private String unitsOfDimension;

    @JsonProperty
    private String netWeight;

    @JsonProperty
    private String grossWeight;

    @JsonProperty
    private String unitsOfWeight;

    @JsonProperty
    private String volume;

    @JsonProperty
    private String unitsOfVolume;

    @JsonProperty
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

    public void setBarcodes(final Barcodes barcodes) {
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
                .append("volume", volume)
                .append("unitsOfVolume", unitsOfVolume)
                .append("unitsOfWeight", unitsOfWeight)
                .append("barcodes", barcodes)
                .toString();
    }


    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class Barcodes {

        @JsonProperty
        @JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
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

            if (o == null || getClass() != o.getClass()) {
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
