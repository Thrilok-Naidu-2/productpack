package com.marksandspencer.extractor.domain.kafka;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.marksandspencer.extractor.domain.ProductPack;
import com.marksandspencer.utils.json.serializer.CustomInstantIsoDeserializer;
import com.marksandspencer.utils.json.serializer.CustomInstantIsoSerializer;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.Objects;

@JsonPropertyOrder(value = {"data",
		"dataContentType",
		"id",
		"source",
		"specVersion",
		"subject",
		"time",
		"idoc",
		"type"})
@Document(collection = "FailedProductEvents")
public class EventOutput {


	private ProductPack data;

	private String dataContentType;

	@Id
	private String id;

	private String source;

	private String specVersion;

	private String subject;

	@JsonSerialize(using = CustomInstantIsoSerializer.class)
	@JsonDeserialize(using = CustomInstantIsoDeserializer.class)
	private Instant time;

	private String idoc;

	private String type;

	public ProductPack getData() {
		return data;
	}

	public void setData(ProductPack data) {
		this.data = data;
	}

	public String getDataContentType() {
		return dataContentType;
	}

	public void setDataContentType(String dataContentType) {
		this.dataContentType = dataContentType;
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

	public String getSpecVersion() {
		return specVersion;
	}

	public void setSpecVersion(String specVersion) {
		this.specVersion = specVersion;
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
		if (this == o) return true;
		if (o == null || getClass() != o.getClass()) return false;
		EventOutput that = (EventOutput) o;
		return data.equals(that.data)
				&& dataContentType.equals(that.dataContentType)
				&& id.equals(that.id)
				&& source.equals(that.source)
				&& specVersion.equals(that.specVersion)
				&& subject.equals(that.subject)
				&& time.equals(that.time)
				&& idoc.equals(that.idoc)
				&& type.equals(that.type);
	}

	@Override
	public int hashCode() {
		return Objects.hash(data, dataContentType, id, source, specVersion, subject, time, idoc, type);
	}

	@Override
	public String toString() {
		return "ProductStatusEvent{"
				+ "data='" + data + '\''
				+ ", datacontenttype='" + dataContentType + '\''
				+ ", id='" + id + '\''
				+ ", source='" + source + '\''
				+ ", specversion='" + specVersion + '\''
				+ ", subject='" + subject + '\''
				+ ", time=" + time
				+ ", idoc='" + idoc + '\''
				+ ", type='" + type + '\''
				+ '}';
	}
}