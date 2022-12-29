package com.marksandspencer.extractor.domain.persistence;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.time.Instant;

@Document(collection = "#{@applicationConfig.getFilteredProductPackEventCollectionName()}")
public class FilteredProductPackEvent {

    @JsonProperty
    @Id
    @Field(value = "_id")
    private String idocNo;

    private FilteredIdWithReason filteredIdWithReason;

    public String getIdocNo() {
        return idocNo;
    }

    public void setIdocNo(String idocNo) {
        this.idocNo = idocNo;
    }

    public FilteredIdWithReason getFilteredIdWithReason() {
        return filteredIdWithReason;
    }

    public void setFilteredIdWithReasons(FilteredIdWithReason filteredIdWithReason) {
        this.filteredIdWithReason = filteredIdWithReason;
    }

    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    public static class FilteredIdWithReason {

        @JsonProperty
        String productId;

        public String getProductId() {
            return productId;
        }

        public void setProductId(String productId) {
            this.productId = productId;
        }
    }

}