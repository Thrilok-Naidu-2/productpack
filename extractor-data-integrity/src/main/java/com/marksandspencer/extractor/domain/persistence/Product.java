package com.marksandspencer.extractor.domain.persistence;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.marksandspencer.extractor.domain.enums.ProductCategory;
import com.marksandspencer.extractor.domain.persistence.ProductEnums.TextDescType;
import com.marksandspencer.utils.json.serializer.CustomInstantIsoDeserializer;
import com.marksandspencer.utils.json.serializer.CustomInstantIsoSerializer;
import com.marksandspencer.utils.json.serializer.CustomLocalDateIsoDeserializer;
import com.marksandspencer.utils.json.serializer.CustomLocalDateIsoSerializer;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

// This annotation says to save these variables only if the are not empty
// This means not empty string and not null
@JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
@JsonPropertyOrder({
        "productId",
        "messageId",
        "sourceTransactionId",
        "offset",
        "partition",
        "lastUpdated",
        "lastUpdatedSource",
        "createdOn",
        "productCategory",
        "parentProductId",
        "legacyProductId",
        "merchandiseCat",
        "barcodes",
        "status",
        "priceBandCategoryDesc",
        "assortmentListType",
        "productType",
        "strokeNumber",
        "hierarchyLevel8",
        "colourCode",
        "colourDesc",
        "outletProduct",
        "customs",
        "productDescriptions",
        "size",
        "legacySize",
        "colours",
        "isEcomExclusive",
        "season",
        "baseTradeItemFormat",
        "demandPlanning",
        "version",
        "tax",
        "groups",
        "strokeDesc",
        "storeDisplaySales",
        "hierarchies",
        "freshChilled",
        "suspendedDate",
        "suppliers",
        "deliveryData",
        "productHierarchies",
        "hazardousMaterialNumber",
        "hazardousMaterialDescription"
})
// This is the annotation for MongoDB
@Document(collection = "#{@applicationConfig.getProductCollectionName()}")
@CompoundIndexes({
        @CompoundIndex(def = "{'colourCode':1, 'strokeNumber':1}", name = "colourCode_1_strokeNumber_1"),
        @CompoundIndex(def = "{'colourCode':1, 'outletProduct':1, 'strokeNumber':1}", name = "colourCode_1_outletProduct_1_strokeNumber_1"),
        @CompoundIndex(def = "{'hierarchyLevel8':1, 'outletProduct':1, 'strokeNumber':1}", name = "hierarchyLevel8_1_outletProduct_1_strokeNumber_1"),
        @CompoundIndex(def = "{'legacySize.primarySizeRange':1, 'legacySize.primarySizeIndex':1}", name = "legacySize.primarySizeRange_1_legacySize.primarySizeIndex_1"),
        @CompoundIndex(def = "{'legacySize.secondarySizeRange':1, 'legacySize.secondarySizeIndex':1}", name = "legacySize.secondarySizeRange_1_legacySize.secondarySizeIndex_1"),
        @CompoundIndex(def = "{'barcodes.UPC':1}", name = "barcodes.UPC_1", background = true)
})
public class Product {

    /**
     * Please note the attributes below are currently not comprehensive of
     * the entire product object.
     */
    @JsonProperty
    @Id
    private String productId;

    @JsonProperty
    private String messageId;

    @JsonProperty
    private String sourceTransactionId;

    @JsonProperty
    private String offset;

    @JsonProperty
    private String partition;

    @JsonProperty
    @LastModifiedDate
    @JsonSerialize(using = CustomInstantIsoSerializer.class)
    @JsonDeserialize(using = CustomInstantIsoDeserializer.class)
    private Instant lastUpdated;

    @JsonProperty
    @JsonSerialize(using = CustomInstantIsoSerializer.class)
    @JsonDeserialize(using = CustomInstantIsoDeserializer.class)
    @Indexed(name = "lastUpdatedSource_1", background = true)
    private Instant lastUpdatedSource;

    @JsonProperty
    @JsonSerialize(using = CustomLocalDateIsoSerializer.class)
    @JsonDeserialize(using = CustomLocalDateIsoDeserializer.class)
    private LocalDate createdOn;

    @JsonProperty
    private String parentProductId;

    @JsonProperty
    private String legacyProductId;

    @JsonProperty
    private ProductEnums.ProductType productType;

    @JsonProperty
    private String merchandiseCat;

    @JsonProperty
    private ProductEnums.ProductCategory productCategory;

    @JsonProperty
    private Map<ProductEnums.BarcodeType, String> barcodes;

    @JsonProperty
    private String status;

    @JsonProperty
    private String brandId;

    @JsonProperty
    private String brandDesc;

    @JsonProperty
    private String priceBandCategoryDesc;

    @JsonProperty
    @Indexed(name = "assortmentListType_1", background = true)
    private ProductEnums.AssortmentListType assortmentListType;

    @JsonProperty
    private Boolean barcodeIndicator;

    @JsonProperty
    @Indexed(name = "strokeNumber_1", background = true)
    private String strokeNumber;

    @JsonProperty
    private String hierarchyLevel8;

    @JsonProperty
    private String colourDesc;

    @JsonProperty
    @Indexed(name = "colourCode_1", background = true)
    private String colourCode;

    @JsonProperty
    @JsonSerialize(using = CustomLocalDateIsoSerializer.class)
    @JsonDeserialize(using = CustomLocalDateIsoDeserializer.class)
    private LocalDate suspendedDate;

    /**
     * Will set the default as 'N', aka products are not outlet unless they have any value in this SAP field.
     */
    @JsonProperty
    private String outletProduct;

    @JsonProperty
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private Customs customs;

    @JsonProperty
    @Indexed(name = "productDescription_1", background = true)
    @JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
    private List<Product.Description> productDescriptions;

    @JsonProperty
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private ConsumerInformation consumerInformation;

    @JsonProperty
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private ProductRestrictions productRestrictions;

    @JsonProperty
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private Size size;

    @JsonProperty
    private LegacySize legacySize;

    private List<Colour> colours;

    @JsonProperty
    private Boolean isEcomExclusive;

    @JsonProperty
    @JsonDeserialize(as = ProductSeason.class)
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private ProductSeason season;

    @JsonProperty
    private ProductEnums.BaseTradeItemFormat baseTradeItemFormat;

    @JsonProperty
    @JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
    private List<Version> version;

    @JsonProperty
    @JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
    private List<DemandPlanning> demandPlanning;

    @JsonProperty
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private ProductLife productLife;

    @JsonProperty
    @JsonInclude(value = JsonInclude.Include.NON_DEFAULT, content = JsonInclude.Include.NON_DEFAULT)
    private ProductGroups groups;

    @JsonProperty
    @JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
    private List<Tax> tax;

    @JsonProperty
    @JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
    private List<StrokeDescription> strokeDesc;

    @JsonProperty
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private StoreDisplaySales storeDisplaySales;

    @JsonProperty
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private FreshChilled freshChilled;

    @JsonProperty
    private List<Supplier> suppliers;

    @JsonProperty
    @JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
    private List<Pack> pack;

    @JsonProperty
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private ProductProperties properties;

    @JsonProperty
    @JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
    private DeliveryData deliveryData;

    @JsonProperty
    @JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
    @Indexed(name = "boms_1", background = true)
    private List<BillOfMaterial> boms;

    @JsonProperty
    private Hierarchies hierarchies;

    public DeliveryData getDeliveryData() {
        return deliveryData;
    }

    public void setDeliveryData(DeliveryData deliveryData) {
        this.deliveryData = deliveryData;
    }

    @JsonProperty
    @JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
    private List<ProductHierarchy> productHierarchies;

    public List<Pack> getPack() {
        return pack;
    }

    public void setPack(List<Pack> pack) {
        this.pack = pack;
    }

    public String getProductId() {
        return productId;
    }

    public void setProductId(final String productId) {
        this.productId = productId;
    }

    public LocalDate getCreatedOn() {
        return createdOn;
    }

    public void setCreatedOn(final LocalDate createdOn) {
        this.createdOn = createdOn;
    }

    public Instant getLastUpdated() {
        return lastUpdated;
    }

    public void setLastUpdated(final Instant lastUpdated) {
        this.lastUpdated = lastUpdated;
    }

    public Instant getLastUpdatedSource() {
        return lastUpdatedSource;
    }

    public void setLastUpdatedSource(final Instant lastUpdatedSource) {
        this.lastUpdatedSource = lastUpdatedSource;
    }

    public String getOffset() {
        return offset;
    }

    public void setOffset(final String offset) {
        this.offset = offset;
    }

    public String getPartition() {
        return partition;
    }

    public void setPartition(String partition) {
        this.partition = partition;
    }

    public String getSourceTransactionId() {
        return sourceTransactionId;
    }

    public void setSourceTransactionId(final String sourceTransactionId) {
        this.sourceTransactionId = sourceTransactionId;
    }

    public String getMessageId() {
        return messageId;
    }

    public void setMessageId(final String messageId) {
        this.messageId = messageId;
    }

    public String getParentProductId() {
        return parentProductId;
    }

    public void setParentProductId(final String parentProductId) {
        this.parentProductId = parentProductId;
    }

    public String getLegacyProductId() {
        return legacyProductId;
    }

    public void setLegacyProductId(final String legacyProductId) {
        this.legacyProductId = legacyProductId;
    }

    public ProductEnums.ProductType getProductType() {
        return productType;
    }

    public void setProductType(final ProductEnums.ProductType productType) {
        this.productType = productType;
    }

    public String getMerchandiseCat() {
        return merchandiseCat;
    }

    public void setMerchandiseCat(final String merchandiseCat) {
        this.merchandiseCat = merchandiseCat;
    }

    public ProductEnums.ProductCategory getProductCategory() {
        return productCategory;
    }

    public void setProductCategory(final ProductEnums.ProductCategory productCategory) {
        this.productCategory = productCategory;
    }

    public Map<ProductEnums.BarcodeType, String> getBarcodes() {
        return barcodes;
    }

    public void setBarcodes(final Map<ProductEnums.BarcodeType, String> barcode) {
        this.barcodes = barcode;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(final String status) {
        this.status = status;
    }

    public String getStrokeNumber() {
        return strokeNumber;
    }

    public void setStrokeNumber(final String strokeNumber) {
        this.strokeNumber = strokeNumber;
    }

    public String getHierarchyLevel8() {
        return hierarchyLevel8;
    }

    public void setHierarchyLevel8(final String hierarchyLevel8) {
        this.hierarchyLevel8 = hierarchyLevel8;
    }

    public String getColourCode() {
        return colourCode;
    }

    public void setColourCode(final String colourCode) {
        this.colourCode = colourCode;
    }

    public String getOutletProduct() {
        return outletProduct;
    }

    public void setOutletProduct(final String outletProduct) {
        this.outletProduct = outletProduct;
    }

    public Customs getCustoms() {
        return customs;
    }

    public void setCustoms(final Customs customs) {
        this.customs = customs;
    }

    public List<Description> getProductDescriptions() {
        return productDescriptions;
    }

    public void setProductDescriptions(final List<Description> productDescriptions) {
        this.productDescriptions = productDescriptions;
    }

    public ConsumerInformation getConsumerInformation() {
        return consumerInformation;
    }

    public void setConsumerInformation(final ConsumerInformation consumerInformation) {
        this.consumerInformation = consumerInformation;
    }

    public ProductRestrictions getProductRestrictions() {
        return productRestrictions;
    }

    public void setProductRestrictions(final ProductRestrictions productRestrictions) {
        this.productRestrictions = productRestrictions;
    }

    public Size getSize() {
        return size;
    }

    public void setSize(final Size size) {
        this.size = size;
    }

    public String getColourDesc() {
        return colourDesc;
    }

    public void setColourDesc(final String colourDesc) {
        this.colourDesc = colourDesc;
    }

    public ProductEnums.AssortmentListType getAssortmentListType() {
        return assortmentListType;
    }

    public void setAssortmentListType(final ProductEnums.AssortmentListType assortmentListType) {

        this.assortmentListType = assortmentListType;

    }

    public Boolean isEcomExclusive() {
        return isEcomExclusive;
    }

    public void setEcomExclusive(final Boolean isEcomExclusive) {
        this.isEcomExclusive = isEcomExclusive;
    }

    public Boolean isBarcodeIndicator() {
        return barcodeIndicator;
    }

    public void setBarcodeIndicator(final Boolean barcodeIndicator) {
        this.barcodeIndicator = barcodeIndicator;
    }

    public ProductLife getProductLife() {
        return productLife;
    }

    public void setProductLife(final ProductLife productLife) {
        this.productLife = productLife;
    }

    public List<DemandPlanning> getDemandPlanning() {
        return demandPlanning;
    }

    public void setDemandPlanning(List<DemandPlanning> demandPlanning) {
        this.demandPlanning = demandPlanning;
    }

    public List<Version> getVersion() {
        return version;
    }

    public void setVersion(List<Version> version) {
        this.version = version;
    }

    public ProductGroups getGroups() {
        return groups;
    }

    public void setGroups(ProductGroups groups) {
        this.groups = groups;
    }

    public List<Tax> getTax() {
        return tax;
    }

    public void setTax(List<Tax> tax) {
        this.tax = tax;
    }

    public List<StrokeDescription> getStrokeDesc() {
        return strokeDesc;
    }

    public void setStrokeDesc(List<StrokeDescription> strokeDesc) {
        this.strokeDesc = strokeDesc;
    }

    public StoreDisplaySales getStoreDisplaySales() {
        return storeDisplaySales;
    }

    public void setStoreDisplaySales(StoreDisplaySales storeDisplaySales) {
        this.storeDisplaySales = storeDisplaySales;
    }

    public FreshChilled getFreshChilled() {
        return freshChilled;
    }

    public void setFreshChilled(final FreshChilled freshChilled) {
        this.freshChilled = freshChilled;
    }

    public LocalDate getSuspendedDate() {
        return suspendedDate;
    }

    public void setSuspendedDate(final LocalDate suspendedDate) {
        this.suspendedDate = suspendedDate;
    }

    public ProductSeason getSeason() {
        return season;
    }

    public void setSeason(final ProductSeason season) {
        this.season = season;
    }

    public ProductEnums.BaseTradeItemFormat getBaseTradeItemFormat() {
        return baseTradeItemFormat;
    }

    public void setBaseTradeItemFormat(final ProductEnums.BaseTradeItemFormat baseTradeItemFormat) {
        this.baseTradeItemFormat = baseTradeItemFormat;
    }

    public List<Colour> getColours() {
        return colours;
    }

    public void setColours(List<Colour> colours) {
        this.colours = colours;
    }

    public LegacySize getLegacySize() {
        return legacySize;
    }

    public void setLegacySize(LegacySize legacySize) {
        this.legacySize = legacySize;
    }

    public List<Supplier> getSuppliers() {
        return suppliers;
    }

    public void setSuppliers(final List<Supplier> suppliers) {
        this.suppliers = suppliers;
    }

    public ProductProperties getProperties() {
        return properties;
    }

    public void setProperties(ProductProperties properties) {
        this.properties = properties;
    }

    public List<BillOfMaterial> getBoms() {
        return boms;
    }

    public void setBoms(final List<BillOfMaterial> boms) {
        this.boms = boms;
    }

    public Hierarchies getHierarchies() {
        return hierarchies;
    }

    public void setHierarchies(Hierarchies hierarchies) {
        this.hierarchies = hierarchies;
    }

    public List<ProductHierarchy> getProductHierarchies() {
        return productHierarchies;
    }

    public void setProductHierarchies(List<ProductHierarchy> productHierarchies) {
        this.productHierarchies = productHierarchies;
    }

    public String getBrandId() {
        return brandId;
    }

    public void setBrandId(final String brandId) {
        this.brandId = brandId;
    }

    public String getBrandDesc() {
        return brandDesc;
    }

    public void setBrandDesc(final String brandDesc) {
        this.brandDesc = brandDesc;
    }

    public String getPriceBandCategoryDesc() {
        return priceBandCategoryDesc;
    }

    public void setPriceBandCategoryDesc(final String priceBandCategoryDesc) {
        this.priceBandCategoryDesc = priceBandCategoryDesc;
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }

        if (object == null || getClass() != object.getClass()) {
            return false;
        }

        Product product = (Product) object;

        return new EqualsBuilder()
                .append(barcodeIndicator, product.barcodeIndicator)
                .append(isEcomExclusive, product.isEcomExclusive)
                .append(productId, product.productId)
                .append(messageId, product.messageId)
                .append(sourceTransactionId, product.sourceTransactionId)
                .append(offset, product.offset)
                .append(partition, product.partition)
                .append(lastUpdatedSource, product.lastUpdatedSource)
                .append(createdOn, product.createdOn)
                .append(parentProductId, product.parentProductId)
                .append(legacyProductId, product.legacyProductId)
                .append(productType, product.productType)
                .append(merchandiseCat, product.merchandiseCat)
                .append(productCategory, product.productCategory)
                .append(barcodes, product.barcodes)
                .append(status, product.status)
                .append(brandId, product.brandId)
                .append(brandDesc, product.brandDesc)
                .append(priceBandCategoryDesc, product.priceBandCategoryDesc)
                .append(assortmentListType, product.assortmentListType)
                .append(strokeNumber, product.strokeNumber)
                .append(hierarchyLevel8, product.hierarchyLevel8)
                .append(colourDesc, product.colourDesc)
                .append(colourCode, product.colourCode)
                .append(suspendedDate, product.suspendedDate)
                .append(outletProduct, product.outletProduct)
                .append(customs, product.customs)
                .append(productDescriptions, product.productDescriptions)
                .append(consumerInformation, product.consumerInformation)
                .append(productRestrictions, product.productRestrictions)
                .append(size, product.size)
                .append(legacySize, product.legacySize)
                .append(colours, product.colours)
                .append(season, product.season)
                .append(baseTradeItemFormat, product.baseTradeItemFormat)
                .append(version, product.version)
                .append(demandPlanning, product.demandPlanning)
                .append(productLife, product.productLife)
                .append(groups, product.groups)
                .append(tax, product.tax)
                .append(strokeDesc, product.strokeDesc)
                .append(storeDisplaySales, product.storeDisplaySales)
                .append(freshChilled, product.freshChilled)
                .append(suppliers, product.suppliers)
                .append(pack, product.pack)
                .append(properties, product.properties)
                .append(hierarchies, product.hierarchies)
                .append(boms, product.boms)
                .append(deliveryData, product.deliveryData)
                .append(productHierarchies, product.productHierarchies)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(productId)
                .append(messageId)
                .append(sourceTransactionId)
                .append(offset)
                .append(partition)
                .append(lastUpdatedSource)
                .append(createdOn)
                .append(parentProductId)
                .append(legacyProductId)
                .append(productType)
                .append(merchandiseCat)
                .append(productCategory)
                .append(barcodes)
                .append(status)
                .append(brandId)
                .append(brandDesc)
                .append(priceBandCategoryDesc)
                .append(assortmentListType)
                .append(barcodeIndicator)
                .append(strokeNumber)
                .append(hierarchyLevel8)
                .append(colourDesc)
                .append(colourCode)
                .append(suspendedDate)
                .append(outletProduct)
                .append(customs)
                .append(productDescriptions)
                .append(consumerInformation)
                .append(productRestrictions)
                .append(size)
                .append(legacySize)
                .append(colours)
                .append(isEcomExclusive)
                .append(season)
                .append(baseTradeItemFormat)
                .append(version)
                .append(demandPlanning)
                .append(productLife)
                .append(groups)
                .append(tax)
                .append(strokeDesc)
                .append(storeDisplaySales)
                .append(freshChilled)
                .append(suppliers)
                .append(pack)
                .append(properties)
                .append(hierarchies)
                .append(boms)
                .append(deliveryData)
                .append(productHierarchies)
                .toHashCode();
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this)
                .append("productId", productId)
                .append("messageId", messageId)
                .append("sourceTransactionId", sourceTransactionId)
                .append("offset", offset)
                .append("partition", partition)
                .append("lastUpdated", lastUpdated)
                .append("lastUpdatedSource", lastUpdatedSource)
                .append("createdOn", createdOn)
                .append("parentProductId", parentProductId)
                .append("legacyProductId", legacyProductId)
                .append("productType", productType)
                .append("merchandiseCat", merchandiseCat)
                .append("productCategory", productCategory)
                .append("barcodes", barcodes)
                .append("status", status)
                .append("brandId", brandId)
                .append("brandDesc", brandDesc)
                .append("priceBandCategoryDesc", priceBandCategoryDesc)
                .append("assortmentListType", assortmentListType)
                .append("barcodeIndicator", barcodeIndicator)
                .append("strokeNumber", strokeNumber)
                .append("hierarchyLevel8", hierarchyLevel8)
                .append("colourDesc", colourDesc)
                .append("colourCode", colourCode)
                .append("suspendedDate", suspendedDate)
                .append("outletProduct", outletProduct)
                .append("customs", customs)
                .append("productDescriptions", productDescriptions)
                .append("consumerInformation", consumerInformation)
                .append("productRestrictions", productRestrictions)
                .append("size", size)
                .append("isEcomExclusive", isEcomExclusive)
                .append("season", season)
                .append("baseTradeItemFormat", baseTradeItemFormat)
                .append("version", version)
                .append("demandPlanning", demandPlanning)
                .append("productLife", productLife)
                .append("groups", groups)
                .append("tax", tax)
                .append("strokeDesc", strokeDesc)
                .append("storeDisplaySales", storeDisplaySales)
                .append("colours", colours)
                .append("legacySize", legacySize)
                .append("freshChilled", freshChilled)
                .append("suppliers", suppliers)
                .append("properties", properties)
                .append("hierarchies", hierarchies)
                .append("boms", boms)
                .append("deliveryData", deliveryData)
                .append("productHierarchies", productHierarchies)
                .toString();
    }

    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    public static class DemandPlanning {

        @JsonProperty
        private String country;

        @JsonProperty
        private ProductEnums.DemandPlanningStatus demandPlanningStatus;

        @JsonProperty
        @JsonSerialize(using = CustomLocalDateIsoSerializer.class)
        @JsonDeserialize(using = CustomLocalDateIsoDeserializer.class)
        private LocalDate activationDate;

        @JsonProperty
        @JsonSerialize(using = CustomLocalDateIsoSerializer.class)
        @JsonDeserialize(using = CustomLocalDateIsoDeserializer.class)
        private LocalDate activeForOrderingStart;

        @JsonProperty
        @JsonSerialize(using = CustomLocalDateIsoSerializer.class)
        @JsonDeserialize(using = CustomLocalDateIsoDeserializer.class)
        private LocalDate activeForOrderingEnd;

        @JsonProperty
        private String salesProfile;

        @JsonProperty
        private String salesProfileDesc;

        public LocalDate getActiveForOrderingStart() {
            return activeForOrderingStart;
        }

        public void setActiveForOrderingStart(final LocalDate activeForOrderingStart) {
            this.activeForOrderingStart = activeForOrderingStart;
        }

        public LocalDate getActiveForOrderingEnd() {
            return activeForOrderingEnd;
        }

        public void setActiveForOrderingEnd(final LocalDate activeForOrderingEnd) {
            this.activeForOrderingEnd = activeForOrderingEnd;
        }

        public String getCountry() {
            return country;
        }

        public void setCountry(String country) {
            this.country = country;
        }

        public ProductEnums.DemandPlanningStatus getDemandPlanningStatus() {
            return demandPlanningStatus;
        }

        public void setDemandPlanningStatus(ProductEnums.DemandPlanningStatus demandPlanningStatus) {
            this.demandPlanningStatus = demandPlanningStatus;
        }

        public LocalDate getActivationDate() {
            return activationDate;
        }

        public void setActivationDate(LocalDate activationDate) {
            this.activationDate = activationDate;
        }

        public String getSalesProfile() {
            return salesProfile;
        }

        public void setSalesProfile(String salesProfile) {
            this.salesProfile = salesProfile;
        }

        public String getSalesProfileDesc() {
            return salesProfileDesc;
        }

        public void setSalesProfileDesc(String salesProfileDesc) {
            this.salesProfileDesc = salesProfileDesc;
        }

        @Override
        public String toString() {
            final StringBuffer sb = new StringBuffer("DemandPlanning{");
            sb.append("country='").append(country).append('\'');
            sb.append(", demandPlanningStatus=").append(demandPlanningStatus);
            sb.append(", activationDate=").append(activationDate);
            sb.append(", salesProfile='").append(salesProfile).append('\'');
            sb.append(", salesProfileDesc='").append(salesProfileDesc).append('\'');
            sb.append(", activeForOrderingStart='").append(activeForOrderingStart).append('\'');
            sb.append(", activeForOrderingEnd='").append(activeForOrderingEnd).append('\'');

            sb.append('}');
            return sb.toString();
        }
    }

    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    public static class Description {

        @JsonProperty
        @JsonInclude(JsonInclude.Include.NON_EMPTY)
        private TextDescType textDescType;

        @JsonProperty
        private String textDesc;

        @JsonProperty
        private String textLanguage;

        public TextDescType getTextDescType() {
            return textDescType;
        }

        public void setTextDescType(final TextDescType textDescType) {
            this.textDescType = textDescType;
        }

        public String getTextDesc() {
            return textDesc;
        }

        public void setTextDesc(final String textDesc) {
            this.textDesc = textDesc;
        }

        public String getTextLanguage() {
            return textLanguage;
        }

        public void setTextLanguage(final String textLanguage) {
            this.textLanguage = textLanguage;
        }


        @Override
        public boolean equals(final Object object) {
            if (this == object) {
                return true;
            }
            if (!(object instanceof Description)) {
                return false;
            }

            final Description that = (Description) object;

            if (getTextDescType() != that.getTextDescType()) {
                return false;
            }
            if (!getTextDesc().equals(that.getTextDesc())) {
                return false;
            }
            return getTextLanguage().equals(that.getTextLanguage());
        }

        @Override
        public int hashCode() {
            int result = getTextDescType().hashCode();
            result = 31 * result + getTextDesc().hashCode();
            result = 31 * result + getTextLanguage().hashCode();
            return result;
        }

        @Override
        public String toString() {
            return "Description{"
                    + "textDescType="
                    + textDescType
                    + ", textDesc='" + textDesc + '\''
                    + ", textLanguage='" + textLanguage + '\''
                    + '}';
        }
    }

    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    public static class ProductLife {

        @JsonProperty
        private ProductEnums.PeriodIndicatorEnum periodIndicator;

        @JsonProperty
        private String totalShelfLife;

        public ProductEnums.PeriodIndicatorEnum getPeriodIndicator() {
            return periodIndicator;
        }

        public void setPeriodIndicator(final ProductEnums.PeriodIndicatorEnum periodIndicator) {
            this.periodIndicator = periodIndicator;
        }

        public String getTotalShelfLife() {
            return totalShelfLife;
        }

        public void setTotalShelfLife(final String totalShelfLife) {
            this.totalShelfLife = totalShelfLife;
        }

        @Override
        public boolean equals(final Object object) {
            if (this == object) {
                return true;
            }

            if (object == null || getClass() != object.getClass()) {
                return false;
            }

            final ProductLife that = (ProductLife) object;

            return new EqualsBuilder()
                    .append(periodIndicator, that.periodIndicator)
                    .append(totalShelfLife, that.totalShelfLife)
                    .isEquals();
        }

        @Override
        public int hashCode() {
            return new HashCodeBuilder(17, 37)
                    .append(periodIndicator)
                    .append(totalShelfLife)
                    .toHashCode();
        }


        @Override
        public String toString() {
            return new ToStringBuilder(this)
                    .append("periodIndicator", periodIndicator)
                    .append("totalShelfLife", totalShelfLife)
                    .toString();
        }
    }

    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    public static class Size {

        @JsonProperty
        private String primarySizeDesc;

        @JsonProperty
        private Integer primarySizePosition;

        @JsonProperty
        private String secondarySizeDesc;

        @JsonProperty
        private Integer secondarySizePosition;

        public Size() {
        }

        public Size(final String primarySizeDesc, final Integer primarySizePosition, final String secondarySizeDesc, final Integer secondarySizePosition) {
            this.primarySizeDesc = primarySizeDesc;
            this.primarySizePosition = primarySizePosition;
            this.secondarySizeDesc = secondarySizeDesc;
            this.secondarySizePosition = secondarySizePosition;
        }

        public String getPrimarySizeDesc() {
            return primarySizeDesc;
        }

        public void setPrimarySizeDesc(final String primarySizeDesc) {
            this.primarySizeDesc = primarySizeDesc;
        }

        public Integer getPrimarySizePosition() {
            return primarySizePosition;
        }

        public void setPrimarySizePosition(final Integer primarySizePosition) {
            this.primarySizePosition = primarySizePosition;
        }

        public String getSecondarySizeDesc() {
            return secondarySizeDesc;
        }

        public void setSecondarySizeDesc(final String secondarySizeDesc) {
            this.secondarySizeDesc = secondarySizeDesc;
        }

        public Integer getSecondarySizePosition() {
            return secondarySizePosition;
        }

        public void setSecondarySizePosition(final Integer secondarySizePosition) {
            this.secondarySizePosition = secondarySizePosition;
        }


        @Override
        public boolean equals(final Object object) {
            if (this == object) {
                return true;
            }

            if (object == null || getClass() != object.getClass()) {
                return false;
            }

            final Size size = (Size) object;

            return new EqualsBuilder()
                    .append(primarySizePosition, size.primarySizePosition)
                    .append(primarySizeDesc, size.primarySizeDesc)
                    .append(secondarySizeDesc, size.secondarySizeDesc)
                    .append(secondarySizePosition, size.secondarySizePosition)
                    .isEquals();
        }

        @Override
        public int hashCode() {
            return new HashCodeBuilder(17, 37)
                    .append(primarySizeDesc)
                    .append(primarySizePosition)
                    .append(secondarySizeDesc)
                    .append(secondarySizePosition)
                    .toHashCode();
        }

        @Override
        public String toString() {
            return new ToStringBuilder(this)
                    .append("primarySizeDesc", primarySizeDesc)
                    .append("primarySizePosition", primarySizePosition)
                    .append("secondarySizeDesc", secondarySizeDesc)
                    .append("secondarySizePosition", secondarySizePosition)
                    .toString();
        }
    }

    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    public static class ConsumerInformation {

        @JsonProperty
        private Double alcoholPercentage;

        @JsonProperty
        private Double numberOfServings;

        public Double getAlcoholPercentage() {
            return alcoholPercentage;
        }

        public void setAlcoholPercentage(final Double alcoholPercentage) {
            this.alcoholPercentage = alcoholPercentage;
        }

        public Double getNumberOfServings() {
            return numberOfServings;
        }

        public void setNumberOfServings(Double numberOfServings) {
            this.numberOfServings = numberOfServings;
        }

        @Override
        public String toString() {
            return new ToStringBuilder(this)
                    .append("alcoholPercentage", alcoholPercentage)
                    .append("numberOfServings", numberOfServings)
                    .toString();
        }

        @Override
        public boolean equals(Object object) {
            if (this == object) {
                return true;
            }

            if (object == null || getClass() != object.getClass()) {
                return false;
            }

            ConsumerInformation that = (ConsumerInformation) object;

            return new EqualsBuilder()
                    .append(alcoholPercentage, that.alcoholPercentage)
                    .append(numberOfServings, that.numberOfServings)
                    .isEquals();
        }

        @Override
        public int hashCode() {
            return new HashCodeBuilder(17, 37)
                    .append(alcoholPercentage)
                    .append(numberOfServings)
                    .toHashCode();
        }
    }

    public static class Pack {

        @JsonProperty
        private String packID;

        @Override
        public boolean equals(Object object) {
            if (this == object) {
                return true;
            }
            if (object == null || getClass() != object.getClass()) {
                return false;
            }

            Pack pack = (Pack) object;

            return packID != null ? packID.equals(pack.packID) : pack.packID == null;
        }

        @Override
        public int hashCode() {
            return packID != null ? packID.hashCode() : 0;
        }

        public String getPackID() {

            return packID;
        }

        public void setPackID(String packID) {
            this.packID = packID;
        }

        @Override
        public String toString() {
            return "Pack{"
                    + "packID='" + packID + '\''
                    + '}';
        }
    }
}