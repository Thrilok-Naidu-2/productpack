package com.marksandspencer.extractor.domain.persistence;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.util.List;

@JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
@JsonPropertyOrder({
        "_id",
        "filteredIdWithReason",
        "lastUpdated"
        })

@Document(collection = "#{@applicationConfig.getFilteredProductPackCollectionName()}")
public class FilteredProductPack {

    @JsonProperty
    @Id
    @Field(value = "_id")
    private String idocNo;

    @Indexed(name = "lastUpdated_1", background = true)
    private String lastUpdated;

    private List<FilteredIdWithReason> filteredIdWithReason;

    public String getIdocNo() {
        return idocNo;
    }

    public void setIdocNo(String idocNo) {
        this.idocNo = idocNo;
    }

    public String getLastUpdated() {
        return lastUpdated;
    }

    public void setLastUpdated(String lastUpdated) {
        this.lastUpdated = lastUpdated;
    }

    public List<FilteredIdWithReason> getFilteredIdWithReason() {
        return filteredIdWithReason;
    }

    public void setFilteredIdWithReasons(List<FilteredIdWithReason> filteredIdWithReason) {
        this.filteredIdWithReason = filteredIdWithReason;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }

        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        final FilteredProductPack filteredProductPack = (FilteredProductPack) o;

        return new EqualsBuilder()
                .append(getIdocNo(), filteredProductPack.getIdocNo())
                .append(getLastUpdated(), filteredProductPack.getLastUpdated())
                .append(getFilteredIdWithReason(), filteredProductPack.getFilteredIdWithReason())
                .isEquals();
    }

    @Override
    public String toString() {
        return "FilteredProductPack{"
                + "idocNo='" + idocNo + '\''
                + "lastUpdated='" + lastUpdated + '\''
                + "filteredIdWithReason='" + filteredIdWithReason + '\''
                + '}';
    }


    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(idocNo)
                .append(lastUpdated)
                .append(filteredIdWithReason)
                .toHashCode();
    }

    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    public static class FilteredIdWithReason {

        @JsonProperty
        String productId;

        @JsonProperty
        String reason;

        public String getProductId() {
            return productId;
        }

        public void setProductId(String productId) {
            this.productId = productId;
        }

        public String getReason() {
            return reason;
        }

        public void setReason(String reason) {
            this.reason = reason;
        }

        @Override
        public boolean equals(final Object o) {
            if (this == o) {
                return true;
            }

            if (o == null || getClass() != o.getClass()) {
                return false;
            }

            final FilteredIdWithReason filteredIdWithReason = (FilteredIdWithReason) o;

            return new EqualsBuilder()
                    .append(getProductId(), filteredIdWithReason.getProductId())
                    .append(getReason(), filteredIdWithReason.getReason())
                    .isEquals();
        }

        @Override
        public String toString() {
            return "FilteredIdWithReason{"
                    + "productId='" + productId + '\''
                    + "reason='" + reason + '\''
                    + '}';
        }


        @Override
        public int hashCode() {
            return new HashCodeBuilder(17, 37)
                    .append(productId)
                    .append(reason)
                    .toHashCode();
        }

    }

}
