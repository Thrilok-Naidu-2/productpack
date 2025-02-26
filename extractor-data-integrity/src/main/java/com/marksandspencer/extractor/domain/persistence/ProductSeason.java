package com.marksandspencer.extractor.domain.persistence;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class ProductSeason {

    @JsonProperty
    private String season;

    @JsonProperty
    private String year;

    public String getSeason() {
        return season.toString();
    }

    public void setSeason(final String season) {
        this.season = season;
    }

    public String getYear() {
        return year;
    }

    public void setYear(final String year) {
        this.year = year;
    }

    public ProductSeason(final String season, final String year) {
        this.season = season;
        this.year = year;
    }

    @Override
    public String toString() {
        return "ProductSeason{"
                + "season='" + season + '\''
                + ", year='" + year + '\''
                + '}';
    }

    @Override
    public boolean equals(final Object object) {
        if (this == object) {
            return true;
        }
        if (object == null || getClass() != object.getClass()) {
            return false;
        }

        final ProductSeason that = (ProductSeason) object;

        if (season != null ? !season.equals(that.season) : that.season != null) {
            return false;
        }
        return year != null ? year.equals(that.year) : that.year == null;
    }

    @Override
    public int hashCode() {
        int result = season != null ? season.hashCode() : 0;
        result = 31 * result + (year != null ? year.hashCode() : 0);
        return result;
    }

}