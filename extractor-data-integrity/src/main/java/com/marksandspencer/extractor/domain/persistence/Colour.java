package com.marksandspencer.extractor.domain.persistence;

import com.fasterxml.jackson.annotation.JsonInclude;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.springframework.data.mongodb.core.index.Indexed;

import java.util.List;


/**
 * Class for the Colour object which is a new view  that holds attributes for Product Colour.
 */

@JsonInclude(JsonInclude.Include.NON_NULL)
public class Colour {

    private ProductEnums.ColourChart chart;

    @Indexed(name = "code_1", background = true)
    private String code;

    @JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
    private List<ColourDescription> descriptions;

    public Colour() {
    }

    public Colour(final ProductEnums.ColourChart chart, final String code, final List<ColourDescription> descriptions) {
        this.chart = chart;
        this.code = code;
        this.descriptions = descriptions;
    }

    public ProductEnums.ColourChart getChart() {
        return chart;
    }

    public void setChart(ProductEnums.ColourChart chart) {
        this.chart = chart;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public List<ColourDescription> getDescriptions() {
        return descriptions;
    }

    public void setDescriptions(List<ColourDescription> descriptions) {
        this.descriptions = descriptions;
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }

        if (object == null || getClass() != object.getClass()) {
            return false;
        }

        Colour colour = (Colour) object;

        return new EqualsBuilder()
                .append(chart, colour.chart)
                .append(code, colour.code)
                .append(descriptions, colour.descriptions)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(chart)
                .append(code)
                .append(descriptions)
                .toHashCode();
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this)
                .append("chart", chart)
                .append("code", code)
                .append("descriptions", descriptions)
                .toString();
    }
}