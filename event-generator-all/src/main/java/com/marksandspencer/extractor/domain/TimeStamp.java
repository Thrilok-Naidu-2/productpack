package com.marksandspencer.extractor.domain;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

import java.util.Objects;

@JsonPropertyOrder({
        "t"
        })
public class TimeStamp {

    @JsonProperty("t")
    private String time;

    public String getT() {
        return time;
    }

    public void setT(String time) {
        this.time = time;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        TimeStamp timeStamp = (TimeStamp) o;
        return Objects.equals(time, timeStamp.time);
    }

    @Override
    public int hashCode() {
        return Objects.hash(time);
    }

    @Override
    public String toString() {
        return "TimeStamp{"
                + "time='" + time + '\''
                + '}';
    }
}
