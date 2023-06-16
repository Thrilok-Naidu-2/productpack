package com.marksandspencer.extractor.domain.persistence;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

//import java.time.Instant;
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

    @JsonProperty
    private String startTime;

    @JsonProperty
    private  String endTime;

    @JsonProperty
    private String lastUpdated;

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

    public String getStartTime() {
        return startTime;
    }

    public void setStartTime(String startTime) {
        this.startTime = startTime;
    }

    public String getEndTime() {
        return endTime;
    }

    public void setEndTime(String endTime) {
        this.endTime = endTime;
    }

    public String getLastUpdated() {
        return lastUpdated;
    }

    public void setLastUpdated(String lastUpdated) {
        this.lastUpdated = lastUpdated;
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