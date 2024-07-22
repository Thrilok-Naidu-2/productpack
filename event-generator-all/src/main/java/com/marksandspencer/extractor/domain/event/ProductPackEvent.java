package com.marksandspencer.extractor.domain.event;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.marksandspencer.utils.json.serializer.CustomInstantIsoDeserializer;
import com.marksandspencer.utils.json.serializer.CustomInstantIsoSerializer;

import java.time.Instant;
import java.util.Objects;

@JsonPropertyOrder(value = {"id",
        "datacontenttype",
        "source",
        "specversion",
        "subject",
        "time",
        "type",
        "data",
        "idoc"
        })

public class ProductPackEvent {


    private String id;

    private String datacontenttype;

    private String source;

    private String specversion;

    private String subject;

    @JsonSerialize(using = CustomInstantIsoSerializer.class)
    @JsonDeserialize(using = CustomInstantIsoDeserializer.class)
    private Instant time;

    private String type;

    private ProductPack data;

    private String idoc;


    public ProductPack getData() {
        return data;
    }

    public void setData(ProductPack data) {
        this.data = data;
    }

    public String getDatacontenttype() {
        return datacontenttype;
    }

    public void setDatacontenttype(String datacontenttype) {
        this.datacontenttype = datacontenttype;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }

    public String getSpecversion() {
        return specversion;
    }

    public void setSpecversion(String specversion) {
        this.specversion = specversion;
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public Instant getTime() {
        return time;
    }

    public void setTime(Instant time) {
        this.time = time;
    }

    public String getIdoc() {
        return idoc;
    }

    public void setIdoc(String idoc) {
        this.idoc = idoc;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        ProductPackEvent that = (ProductPackEvent) o;
        return data.equals(that.data)
                && datacontenttype.equals(that.datacontenttype)
                && id.equals(that.id)
                && source.equals(that.source)
                && specversion.equals(that.specversion)
                && subject.equals(that.subject)
                && time.equals(that.time)
                && idoc.equals(that.idoc)
                && type.equals(that.type);
    }

    @Override
    public int hashCode() {
        return Objects.hash(data, datacontenttype, id, source, specversion, subject, time, idoc, type);
    }

    @Override
    public String toString() {
        return "ProductPackEvent{"
                + "data='" + data + '\''
                + ", datacontenttype='" + datacontenttype + '\''
                + ", id='" + id + '\''
                + ", source='" + source + '\''
                + ", specversion='" + specversion + '\''
                + ", subject='" + subject + '\''
                + ", time=" + time
                + ", idoc='" + idoc + '\''
                + ", type='" + type + '\''
                + '}';
    }
}