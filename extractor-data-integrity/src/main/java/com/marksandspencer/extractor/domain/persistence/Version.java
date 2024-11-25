package com.marksandspencer.extractor.domain.persistence;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.marksandspencer.utils.json.serializer.CustomLocalDateIsoDeserializer;
import com.marksandspencer.utils.json.serializer.CustomLocalDateIsoSerializer;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.springframework.data.mongodb.core.index.Indexed;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class Version implements Cloneable {

    private Integer version;

    private String depth;

    private String height;

    private String width;

    private String unitsOfDimension;

    private String volume;

    private String unitsOfVolume;

    private String grossWeight;

    private Integer unitNetWeight;

    private Integer drainedWeight;

    private String unitsOfWeight;

    private Barcodes barcodes;

    private ComparativePricing comparativePricing;

    @JsonProperty
    @JsonSerialize(using = CustomLocalDateIsoSerializer.class)
    @JsonDeserialize(using = CustomLocalDateIsoDeserializer.class)
    private LocalDate repStartDate;

    @JsonProperty
    @JsonSerialize(using = CustomLocalDateIsoSerializer.class)
    @JsonDeserialize(using = CustomLocalDateIsoDeserializer.class)
    private LocalDate repEndDate;

    public Version() {
    }

    public Version(Version version) {
        this.version = version.version;
        this.depth = version.depth;
        this.height = version.height;
        this.width = version.width;
        this.unitsOfDimension = version.unitsOfDimension;
        this.volume = version.volume;
        this.unitsOfVolume = version.unitsOfVolume;
        this.grossWeight = version.grossWeight;
        this.unitNetWeight = version.unitNetWeight;
        this.drainedWeight = version.drainedWeight;
        this.unitsOfWeight = version.unitsOfWeight;
        this.barcodes = new Barcodes(version.barcodes);
        this.comparativePricing = new ComparativePricing(version.comparativePricing);
        this.repStartDate = version.repStartDate;
        this.repEndDate = version.repEndDate;
    }

    public Integer getVersion() {
        return version;
    }

    public void setVersion(Integer version) {
        this.version = version;
    }

    public String getDepth() {
        return depth;
    }

    public void setDepth(String depth) {
        this.depth = depth;
    }

    public String getHeight() {
        return height;
    }

    public void setHeight(String height) {
        this.height = height;
    }

    public String getWidth() {
        return width;
    }

    public void setWidth(String width) {
        this.width = width;
    }

    public String getUnitsOfDimension() {
        return unitsOfDimension;
    }

    public void setUnitsOfDimension(String unitsOfDimension) {
        this.unitsOfDimension = unitsOfDimension;
    }

    public String getVolume() {
        return volume;
    }

    public void setVolume(String volume) {
        this.volume = volume;
    }

    public String getUnitsOfVolume() {
        return unitsOfVolume;
    }

    public void setUnitsOfVolume(String unitsOfVolume) {
        this.unitsOfVolume = unitsOfVolume;
    }

    public String getGrossWeight() {
        return grossWeight;
    }

    public void setGrossWeight(String grossWeight) {
        this.grossWeight = grossWeight;
    }

    public Integer getUnitNetWeight() {
        return unitNetWeight;
    }

    public void setUnitNetWeight(Integer unitNetWeight) {
        this.unitNetWeight = unitNetWeight;
    }

    public Integer getDrainedWeight() {
        return drainedWeight;
    }

    public void setDrainedWeight(Integer drainedWeight) {
        this.drainedWeight = drainedWeight;
    }

    public String getUnitsOfWeight() {
        return unitsOfWeight;
    }

    public void setUnitsOfWeight(String unitsOfWeight) {
        this.unitsOfWeight = unitsOfWeight;
    }

    public Barcodes getBarcodes() {
        return barcodes;
    }

    public void setBarcodes(Barcodes barcodes) {
        this.barcodes = barcodes;
    }

    public ComparativePricing getComparativePricing() {
        return comparativePricing;
    }

    public void setComparativePricing(ComparativePricing comparativePricing) {
        this.comparativePricing = comparativePricing;
    }

    public LocalDate getRepStartDate() {
        return repStartDate;
    }

    public void setRepStartDate(LocalDate repStartDate) {
        this.repStartDate = repStartDate;
    }

    public LocalDate getRepEndDate() {
        return repEndDate;
    }

    public void setRepEndDate(LocalDate repEndDate) {
        this.repEndDate = repEndDate;
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }

        if (object == null || getClass() != object.getClass()) {
            return false;
        }

        Version version1 = (Version) object;

        return new EqualsBuilder()
                .append(version, version1.version)
                .append(unitNetWeight, version1.unitNetWeight)
                .append(drainedWeight, version1.drainedWeight)
                .append(unitsOfWeight, version1.unitsOfWeight)
                .append(depth, version1.depth)
                .append(height, version1.height)
                .append(width, version1.width)
                .append(unitsOfDimension, version1.unitsOfDimension)
                .append(volume, version1.volume)
                .append(unitsOfVolume, version1.unitsOfVolume)
                .append(grossWeight, version1.grossWeight)
                .append(barcodes, version1.barcodes)
                .append(comparativePricing, version1.comparativePricing)
                .append(repStartDate, version1.repStartDate)
                .append(repEndDate, version1.repEndDate)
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
                .append(volume)
                .append(unitsOfVolume)
                .append(grossWeight)
                .append(unitNetWeight)
                .append(drainedWeight)
                .append(unitsOfWeight)
                .append(barcodes)
                .append(comparativePricing)
                .append(repStartDate)
                .append(repEndDate)
                .toHashCode();
    }

    @Override
    public String toString() {
        return "Version{"
                + "version=" + version
                + ", depth='" + depth + '\''
                + ", height='" + height + '\''
                + ", width='" + width + '\''
                + ", unitsOfDimension='" + unitsOfDimension + '\''
                + ", volume='" + volume + '\''
                + ", unitsOfVolume='" + unitsOfVolume + '\''
                + ", grossWeight='" + grossWeight + '\''
                + ", unitNetWeight=" + unitNetWeight
                + ", drainedWeight=" + drainedWeight
                + ", unitsOfWeight=" + unitsOfWeight
                + ", barcodes=" + barcodes
                + ", comparativePricing=" + comparativePricing
                + ", repStartDate=" + repStartDate
                + ", repEndDate=" + repEndDate
                + '}';
    }

    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    public static class Barcodes implements Cloneable {

        @Indexed(name = "shortCode_1", background = true)
        @JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
        private List<String> shortCode;

        @Indexed(name = "ean13_1", background = true)
        @JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
        private List<String> ean13;

        @Indexed(name = "ean8_1", background = true)
        @JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
        private List<String> ean8;

        @Indexed(name = "upc_1", background = true)
        @JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
        private List<String> upc;

        @Indexed(name = "upcA_1", background = true)
        @JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
        private List<String> upcA;

        public Barcodes() {
        }

        public Barcodes(Barcodes barcodes) {
            this.shortCode = copyList(barcodes.shortCode);
            this.ean13 = copyList(barcodes.ean13);
            this.ean8 = copyList(barcodes.ean8);
            this.upc = copyList(barcodes.upc);
            this.upcA = copyList(barcodes.upcA);
        }

        public List<String> getShortCode() {
            return shortCode;
        }

        public void setShortCode(List<String> shortCode) {
            this.shortCode = shortCode;
        }

        public List<String> getEan13() {
            return ean13;
        }

        public void setEan13(List<String> ean13) {
            this.ean13 = ean13;
        }

        public List<String> getEan8() {
            return ean8;
        }

        public void setEan8(List<String> ean8) {
            this.ean8 = ean8;
        }

        public List<String> getUpc() {
            return upc;
        }

        public void setUpc(List<String> upc) {
            this.upc = upc;
        }

        public List<String> getUpcA() {
            return upcA;
        }

        public void setUpcA(List<String> upcA) {
            this.upcA = upcA;
        }

        @Override
        public boolean equals(Object object) {
            if (this == object) {
                return true;
            }

            if (object == null || getClass() != object.getClass()) {
                return false;
            }

            Barcodes barcodes = (Barcodes) object;

            return new EqualsBuilder()
                    .append(shortCode, barcodes.shortCode)
                    .append(ean13, barcodes.ean13)
                    .append(ean8, barcodes.ean8)
                    .append(upc, barcodes.upc)
                    .append(upcA, barcodes.upcA)
                    .isEquals();
        }

        @Override
        public int hashCode() {
            return new HashCodeBuilder(17, 37)
                    .append(shortCode)
                    .append(ean13)
                    .append(ean8)
                    .append(upc)
                    .append(upcA)
                    .toHashCode();
        }

        @Override
        public String toString() {
            return new ToStringBuilder(this)
                    .append("shortCode", shortCode)
                    .append("ean13", ean13)
                    .append("ean8", ean8)
                    .append("upc", upc)
                    .append("upcA", upcA)
                    .toString();
        }
    }

    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    public static class ComparativePricing implements Cloneable {

        private Double value;

        private String unitsOfComparison;

        public ComparativePricing() {
        }

        public ComparativePricing(ComparativePricing comparativePricing) {
            this.value = comparativePricing.value;
            this.unitsOfComparison = comparativePricing.unitsOfComparison;
        }

        public Double getValue() {
            return value;
        }

        public void setValue(Double value) {
            this.value = value;
        }

        public String getUnitsOfComparison() {
            return unitsOfComparison;
        }

        public void setUnitsOfComparison(String unitsOfComparison) {
            this.unitsOfComparison = unitsOfComparison;
        }

        @Override
        public boolean equals(Object object) {
            if (this == object) {
                return true;
            }

            if (object == null || getClass() != object.getClass()) {
                return false;
            }

            ComparativePricing that = (ComparativePricing) object;

            return new EqualsBuilder()
                    .append(value, that.value)
                    .append(unitsOfComparison, that.unitsOfComparison)
                    .isEquals();
        }

        @Override
        public int hashCode() {
            return new HashCodeBuilder(17, 37)
                    .append(value)
                    .append(unitsOfComparison)
                    .toHashCode();
        }

        @Override
        public String toString() {
            return "ComparativePricing{"
                    + "value=" + value
                    + ", unitsOfComparison='" + unitsOfComparison + '\''
                    + '}';
        }
    }

    @Override
    public Object clone() throws CloneNotSupportedException {
        return super.clone();
    }

    public static List<String> copyList(List list) {
        if (list != null) {
            return new ArrayList<>(list);
        }
        return null;
    }
}