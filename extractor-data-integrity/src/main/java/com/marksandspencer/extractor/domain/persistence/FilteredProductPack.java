package com.marksandspencer.extractor.domain.persistence;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.util.List;

@Document(collection = "#{@applicationConfig.getFilteredProductPackCollectionName()}")
public class FilteredProductPack {

    @JsonProperty
    @Id
    @Field(value = "_id")
    private String idocNo;

    private List<FilteredIdWithReason> filteredIdWithReason;

    @JsonProperty
    private String status;

    public String getIdocNo() {
        return idocNo;
    }

    public void setIdocNo(String idocNo) {
        this.idocNo = idocNo;
    }

    public List<FilteredIdWithReason> getFilteredIdWithReason() {
        return filteredIdWithReason;
    }

    public void setFilteredIdWithReason(List<FilteredIdWithReason> filteredIdWithReason) {
        this.filteredIdWithReason = filteredIdWithReason;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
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