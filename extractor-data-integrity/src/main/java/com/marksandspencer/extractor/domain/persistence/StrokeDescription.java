package com.marksandspencer.extractor.domain.persistence;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;

/**
 * Class for the StrokeDescription object which is a new view that holds attributes for stroke description.
 */
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class StrokeDescription {

    @JsonProperty
    private String language;

    @JsonProperty
    private String description;

    public String getLanguage() {
        return language;
    }

    public void setLanguage(String language) {
        this.language = language;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    @Override
    public boolean equals(final Object object) {
        if (this == object) {
            return true;
        }

        if (object == null || getClass() != object.getClass()) {
            return false;
        }

        final StrokeDescription strokeDescription = (StrokeDescription) object;

        return new EqualsBuilder()
                .append(language, strokeDescription.language)
                .append(description, strokeDescription.description)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(language)
                .append(description)
                .toHashCode();
    }

    @Override
    public String toString() {
        return "StrokeDescription{"
                + "language='" + language + '\''
                + "description='" + description + '\''
                + '}';
    }
}