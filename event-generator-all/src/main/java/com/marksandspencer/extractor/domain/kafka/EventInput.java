package com.marksandspencer.extractor.domain.kafka;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyDescription;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.marksandspencer.extractor.domain.FullDocument;
import com.marksandspencer.extractor.domain.Id;

import java.util.Objects;

@JsonPropertyOrder({
        "id",
        "fullDocument"
        })
public class EventInput {

    @JsonProperty("_id")
    @JsonPropertyDescription("id")
    private Id id;

    @JsonProperty("fullDocument")
    @JsonPropertyDescription("mongo document")
    private FullDocument fullDocument;

    public FullDocument getFullDocument() {
        return fullDocument;
    }

    public void setFullDocument(FullDocument fullDocument) {
        this.fullDocument = fullDocument;
    }

    public Id getId() {
        return id;
    }

    public void setId(Id id) {
        this.id = id;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        EventInput that = (EventInput) o;
        return Objects.equals(id, that.id)
                && Objects.equals(fullDocument, that.fullDocument);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, fullDocument);
    }

    @Override
    public String toString() {
        return "EventInput{"
                + "id=" + id
                + ", fullDocument=" + fullDocument
                + '}';
    }
}
