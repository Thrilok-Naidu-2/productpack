package com.marksandspencer.pack.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.marksandspencer.pack.domain.enums.AssortmentListType;
import com.marksandspencer.pack.domain.enums.TradeItemFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.time.Instant;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
@JsonIgnoreProperties(value = {"lastUpdatedSource"})
@Document(collection = "#{@applicationConfig.getPackCollectionName()}")
public class ProductPack {

    @JsonProperty
    @Schema(description = "Unique ID of the pack type which would be used for ordering and stock keeping. Suppliers with their own barcodes may deliver with a different STIG. "
            + "Mapping  I0016/ArticleHeader/Article/ArticleNo concatenated with I0016/ArticleHeader/Article/UoM/UoM (e.g. 000000021200085001DIS) where UOM not equal to KG, EA or POR")
    @Id
    private String packID;

    @JsonProperty
    @Schema(description = "Unique identifier of the physical product in the units that stock is accounted for and demand calculated. Mapping I0016/ArticleHeader/Article/ArticleNo")
    private String productId;

    @JsonProperty
    @Schema(description = "Display or replenishment pack as defined in source system.  Mapping I0016/ArticleHeader/Article/UoM/UoM, DIS is DisplayPack, O0* is Outerpack, I0* is inner pack. If value is POR, EA, KG then ignore, as this is portion within a consumable product")
    private TradeItemFormat tradeItemFormat;

    @JsonProperty
    @Schema(description = "Number of consumer units in the pack. Depending on the  Pack type this could be  the consumable item or another pack. I0016/ArticleHeader/Article/UoM/UoMToBaseUoMNumerator")
    private int quantityUnits;

    @JsonProperty
    @Schema(description = "AssortmentListType. A = C&H, B=Food, C=Outlet")
    private AssortmentListType assortmentListType;

    @JsonProperty
    @JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
    private List<PackVersion> packVersion;

    @JsonProperty
    @Schema(description = "Defines the legacy barcode(to be removed). Please refer to version/barcodes. The length of the barcode is determined by the barcode category. Mapping is from I0016/ArticleHeader/Article/UoM/EAN/IntlArticleNo where UoM is the baseUoM.")
    private BarcodesEnum barcodes;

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

    public BarcodesEnum getBarcodes() {
        return barcodes;
    }

    public void setBarcodes(BarcodesEnum barcodes) {
        this.barcodes = barcodes;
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
                .append(barcodes, productPack.barcodes)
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
                .append(barcodes)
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
                .append("barcodes", barcodes)
                .append("assortmentListType", assortmentListType)
                .toString();

    }

    public static class PackVersion {

        @JsonProperty
        @Schema(description = "Defines version of the pack in case multiple versions are available.")
        private int version;

        @JsonProperty
        @JsonInclude(JsonInclude.Include.NON_NULL)
        @Schema(description = "The depth of a given product. This is used to determine how products are to be displayed. Mapped from I0016/ArticleHeader/Article/UoM/Length, where UOM.UoM = PackID")
        private String depth;

        @JsonProperty
        @JsonInclude(JsonInclude.Include.NON_NULL)
        @Schema(description = "The height of a given product. This is used to determine how products are to be displayed. Mapped from I0016/ArticleHeader/Article/UoM/Height, where UOM.UoM = PackID")
        private String height;

        @JsonProperty
        @JsonInclude(JsonInclude.Include.NON_NULL)
        @Schema(description = "The width of a given product. This is used to determine how products are to be displayed. Mapped from I0016/ArticleHeader/Article/UoM/Width, where UOM.UoM = PackID")
        private String width;

        @JsonProperty
        @JsonInclude(JsonInclude.Include.NON_NULL)
        @Schema(description = "ISO 3 digit dimension code for height, width, depth. Mapped from I0016/ArticleHeader/Article/UoM/UoDISO")
        private String unitsOfDimension;

        @JsonProperty
        @JsonInclude(JsonInclude.Include.NON_NULL)
        @Schema(description = "The weight of a given product. This is used to determine how products are to be displayed. Mapped from I0016/ArticleHeader/Article/FoodsTrayWeight/VendorNetWeight, for the packID (UoM) defined by Article/POUoM and current date")
        private String netWeight;

        @JsonProperty
        @JsonInclude(JsonInclude.Include.NON_NULL)
        @Schema(description = "The weight of a given product. This is used to determine how products are to be displayed. For foods: Mapped from I0016/ArticleHeader/Article/FoodsTrayWeight/VendorGrossWeight, "
                + "for the packID (UoM) defined by Article/POUoM and current date. For CnH: Mapped from I0016/ArticleHeader/Article/UoM/GrossWeight, where UOM.UoM = PackID")
        private String grossWeight;

        @JsonProperty
        @JsonInclude(JsonInclude.Include.NON_NULL)
        @Schema(description = "ISO 3 digit dimension code for height, width, depth. Mapped from I0016/ArticleHeader/Article/UoM/WeightUoMISO, where UOM.UoM = Article.BaseUoM")
        private String unitsOfWeight;

        @JsonProperty
        @JsonInclude(JsonInclude.Include.NON_NULL)
        @Schema(description = "The volume of a given product. This is used to determine how products are to be displayed. Mapped from I0016/ArticleHeader/Article/UoM/Volume, where UOM.UoM = Article.BaseUoM")
        private String volume;

        @JsonProperty
        @JsonInclude(JsonInclude.Include.NON_NULL)
        @Schema(description = "ISO 3 digit dimension code for height, width, depth. Mapped from I0016/ArticleHeader/Article/UoM/VolumeUOMISO, where UOM.UoM = Article.BaseUoM")
        private String unitsOfVolume;

        @JsonProperty
        @JsonInclude(JsonInclude.Include.NON_EMPTY)
        @Schema(description = "Ideally STIG but any barcode on the packaging used to identify the product trade pack")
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

    @JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
    public static class BarcodesEnum {

        /**
         * The UPC is set with only 8 digits.
         */
        @JsonProperty(value = "upc")
        @Schema(description = "Defines the UPC. Mapping is from I0016/ArticleHeader/Article/UOM/EAN.IntlArticleNo when I0016/ArticleHeader/Article/UOM/EAN. IntlArticleNoCat is one of Z1, Z2, Z9, ZA, ZF.")
        @Field(value = "UPC")
        private String upc;

        public String getUpc() {
            return upc;
        }

        public void setUpc(String upc) {
            this.upc = upc;
        }

        @Override
        public boolean equals(final Object o) {
            if (this == o) {
                return true;
            }

            if (!(o instanceof BarcodesEnum)) {
                return false;
            }

            final BarcodesEnum barcodesEnum = (BarcodesEnum) o;

            return new EqualsBuilder()
                    .append(getUpc(), barcodesEnum.getUpc())
                    .isEquals();
        }

        @Override
        public int hashCode() {
            return new HashCodeBuilder(17, 37)
                    .append(getUpc())
                    .toHashCode();
        }

        @Override
        public String toString() {
            return new ToStringBuilder(this)
                    .append("upc", upc)
                    .toString();
        }
    }

    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    public static class Barcodes {

        @JsonProperty
        @Schema(description = "Defines the type of barcode - GTIN. Mapping  is from I0016/ArticleHeader/Article/UoM/EAN/IntlArticleNoCat where UoM is UnitDef and ZW, ZX, ZY, ZZ, ZU are gTIN")
        private List<String> outerPackGtin;

        @JsonProperty
        @JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
        @Schema(description = "Defines the barcode type and GTIN associated, based on the IntlArticleNoCat")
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


