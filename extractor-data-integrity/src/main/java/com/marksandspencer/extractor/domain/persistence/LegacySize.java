package com.marksandspencer.extractor.domain.persistence;

import com.fasterxml.jackson.annotation.JsonInclude;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class LegacySize {

    private String primarySizeRange;

    private Integer primarySizeIndex;

    private String secondarySizeRange;

    private Integer secondarySizeIndex;

    public LegacySize() {
    }

    public LegacySize(final String primarySizeRange, final Integer primarySizeIndex, final String secondarySizeRange, final Integer secondarySizeIndex) {
        this.primarySizeRange = primarySizeRange;
        this.primarySizeIndex = primarySizeIndex;
        this.secondarySizeRange = secondarySizeRange;
        this.secondarySizeIndex = secondarySizeIndex;
    }

    public String getPrimarySizeRange() {
        return primarySizeRange;
    }

    public void setPrimarySizeRange(String primarySizeRange) {
        this.primarySizeRange = primarySizeRange;
    }

    public Integer getPrimarySizeIndex() {
        return primarySizeIndex;
    }

    public void setPrimarySizeIndex(Integer primarySizeIndex) {
        this.primarySizeIndex = primarySizeIndex;
    }

    public String getSecondarySizeRange() {
        return secondarySizeRange;
    }

    public void setSecondarySizeRange(String secondarySizeRange) {
        this.secondarySizeRange = secondarySizeRange;
    }

    public Integer getSecondarySizeIndex() {
        return secondarySizeIndex;
    }

    public void setSecondarySizeIndex(Integer secondarySizeIndex) {
        this.secondarySizeIndex = secondarySizeIndex;
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }

        if (object == null || getClass() != object.getClass()) {
            return false;
        }

        LegacySize that = (LegacySize) object;

        return new EqualsBuilder()
                .append(primarySizeIndex, that.primarySizeIndex)
                .append(primarySizeRange, that.primarySizeRange)
                .append(secondarySizeRange, that.secondarySizeRange)
                .append(secondarySizeIndex, that.secondarySizeIndex)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(primarySizeRange)
                .append(primarySizeIndex)
                .append(secondarySizeRange)
                .append(secondarySizeIndex)
                .toHashCode();
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this)
                .append("primarySizeRange", primarySizeRange)
                .append("primarySizeIndex", primarySizeIndex)
                .append("secondarySizeRange", secondarySizeRange)
                .append("secondarySizeIndex", secondarySizeIndex)
                .toString();
    }
}