package com.marksandspencer.extractor.domain.persistence;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.marksandspencer.utils.json.serializer.CustomInstantIsoDeserializer;
import com.marksandspencer.utils.json.serializer.CustomInstantIsoSerializer;
import com.marksandspencer.utils.json.serializer.CustomLocalDateIsoDeserializer;
import com.marksandspencer.utils.json.serializer.CustomLocalDateIsoSerializer;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.List;

@Document(collection = "#{@applicationConfig.getProductPackDataIntegrityResultCollectionName()}")
@JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
public class DataIntegrityResult {

    @JsonProperty
    @JsonSerialize(using = CustomInstantIsoSerializer.class)
    @JsonDeserialize(using = CustomInstantIsoDeserializer.class)
    private Instant startTime;

    @JsonProperty
    @JsonSerialize(using = CustomInstantIsoSerializer.class)
    @JsonDeserialize(using = CustomInstantIsoDeserializer.class)
    private Instant endTime;

    @JsonProperty
    @Id
    private String sourceTransactionId;

    @JsonProperty
    private String offset;

    @JsonProperty
    private List<String> missingProductPackEvents;

    @JsonProperty
    private int missingProductPackEventsCount;

    @JsonProperty
    private String interfaceType;

    @JsonProperty
    @Indexed(name = "lastUpdated_1", background = true)
    @LastModifiedDate
    @JsonSerialize(using = CustomLocalDateIsoSerializer.class)
    @JsonDeserialize(using = CustomLocalDateIsoDeserializer.class)
    private Instant lastUpdated;

    @JsonProperty
    @Indexed(name = "lastUpdatedSource_1", background = true)
    @JsonDeserialize(using = CustomInstantIsoDeserializer.class)
    @JsonSerialize(using = CustomInstantIsoSerializer.class)
    private Instant lastUpdatedSource;

    public String getSourceTransactionId() {
        return sourceTransactionId;
    }

    public void setSourceTransactionId(final String sourceTransactionId) {
        this.sourceTransactionId = sourceTransactionId;
    }

    public Instant getStartTime() {
        return startTime;
    }

    public String getInterfaceType() {
        return interfaceType;
    }

    public void setStartTime(final Instant startTime) {
        this.startTime = startTime;
    }

    public Instant getEndTime() {
        return endTime;
    }

    public void setEndTime(final Instant endTime) {
        this.endTime = endTime;
    }

    public Instant getLastUpdated() {
        return lastUpdated;
    }

    public void setLastUpdated(final Instant lastUpdated) {
        this.lastUpdated = lastUpdated;
    }

    public Instant getLastUpdatedSource() {
        return lastUpdatedSource;
    }

    public void setLastUpdatedSource(final Instant lastUpdatedSource) {
        this.lastUpdatedSource = lastUpdatedSource;
    }

    public String getOffset() {
        return offset;
    }

    public void setInterfaceType(String interfaceType) {
        this.interfaceType = interfaceType;
    }

    public void setOffset(final String offset) {
        this.offset = offset;
    }

    public List<String> getMissingProductPackEvents() {
        return missingProductPackEvents;
    }

    public void setMissingProductPackEvents(List<String> missingProductPackEvents) {
        this.missingProductPackEvents = missingProductPackEvents;
    }

    public int getMissingProductPackEventsCount() {
        return missingProductPackEventsCount;
    }

    public void setMissingProductPackEventsCount(int missingProductPackEventsCount) {
        this.missingProductPackEventsCount = missingProductPackEventsCount;
    }

    @Override
    public String toString() {
        return "DataIntegrityResult{"
                + ", startTime=" + startTime
                + ", endTime=" + endTime
                + ", sourceTransactionId='" + sourceTransactionId + '\''
                + ", offset='" + offset + '\''
                + ", missingProductPackEvents='" + missingProductPackEvents + '\''
                + ", missingProductPackEventsCount='" + missingProductPackEventsCount + '\''
                + ", lastUpdated=" + lastUpdated
                + ", lastUpdatedSource=" + lastUpdatedSource
                + '}';
    }

}
