package com.marksandspencer.extractor.domain.persistence;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.marksandspencer.extractor.domain.enums.ProductCategory;
import com.marksandspencer.utils.json.serializer.CustomInstantIsoDeserializer;
import com.marksandspencer.utils.json.serializer.CustomInstantIsoSerializer;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.time.Instant;

/**
 * This class holds the full details of the location objects.
 */
@JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
/*
 The @Field annotations are the field names in the Mongo database we want to interact with.
 */
// This is the annotation for MongoDB
@Document(collection = "#{@applicationConfig.getProductPackCollectionName()}")
public class ProductPack {

    @JsonProperty
    private String messageId;

    @JsonProperty
    private String offset;

    @JsonProperty
    @LastModifiedDate
    @JsonSerialize(using = CustomInstantIsoSerializer.class)
    @JsonDeserialize(using = CustomInstantIsoDeserializer.class)
    private Instant lastUpdated;

    @JsonProperty
    @Id
    @Field(value = "_id")
    private String packId;

    @JsonProperty
    @JsonDeserialize(using = CustomInstantIsoDeserializer.class)
    @JsonSerialize(using = CustomInstantIsoSerializer.class)
    private Instant lastUpdatedSource;

    @JsonProperty
    private String productId;

    @JsonProperty
    private String sourceTransactionId;

    @JsonProperty
    private String status;

    @JsonProperty
    private ProductCategory productCategory;


    public String getMessageId() {
        return messageId;
    }

    public void setMessageId(String messageId) {
        this.messageId = messageId;
    }

    public String getOffset() {
        return offset;
    }

    public void setOffset(String offset) {
        this.offset = offset;
    }

    public Instant getLastUpdated() {
        return lastUpdated;
    }

    public void setLastUpdated(Instant lastUpdated) {
        this.lastUpdated = lastUpdated;
    }

    public String getPackId() {
        return packId;
    }

    public void setPackId(String packId) {
        this.packId = packId;
    }

    public String getSourceTransactionId() {
        return sourceTransactionId;
    }

    public void setSourceTransactionId(String sourceTransactionId) {
        this.sourceTransactionId = sourceTransactionId;
    }

    public String getProductId() {
        return productId;
    }

    public void setProductId(String productId) {
        this.productId = productId;
    }

    public Instant getLastUpdatedSource() {
        return lastUpdatedSource;
    }

    public void setLastUpdatedSource(Instant lastUpdatedSource) {
        this.lastUpdatedSource = lastUpdatedSource;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public ProductCategory getProductCategory() {
        return productCategory;
    }

    public void setProductCategory(ProductCategory productCategory) {
        this.productCategory = productCategory;
    }

    @Override
    public String toString() {
        return "ProductPack {"
                + "messageId='" + messageId + '\''
                + ", offset='" + offset + '\''
                + ", lastUpdated=" + lastUpdated
                + ", packId='" + packId + '\''
                + ", sourceTransactionId=" + sourceTransactionId + '\''
                + ", productId='" + productId + '\''
                + ", status='" + status + '\''
                + ", productCategory='" + productCategory + '\''
                + ", lastUpdatedSource=" + lastUpdatedSource
                + '}';
    }


    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        ProductPack productPack = (ProductPack) o;

        if (!messageId.equals(productPack.messageId)) {
            return false;
        }
        if (!offset.equals(productPack.offset)) {
            return false;
        }
        if (!lastUpdated.equals(productPack.lastUpdated)) {
            return false;
        }
        if (!packId.equals(productPack.packId)) {
            return false;
        }
        if (!sourceTransactionId.equals(productPack.sourceTransactionId)) {
            return false;
        }
        if (!lastUpdatedSource.equals(productPack.lastUpdatedSource)) {
            return false;
        }
        return productId != null ? productId.equals(productPack.productId) : productPack.productId == null;
    }

    @Override
    public int hashCode() {
        int result = messageId.hashCode();
        result = 31 * result + offset.hashCode();
        result = 31 * result + lastUpdated.hashCode();
        result = 31 * result + packId.hashCode();
        result = 31 * result + lastUpdatedSource.hashCode();
        result = 31 * result + productId.hashCode();
        result = 31 * result + sourceTransactionId.hashCode();
        return result;
    }
}
