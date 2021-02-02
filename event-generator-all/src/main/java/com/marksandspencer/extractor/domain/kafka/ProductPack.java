package com.marksandspencer.extractor.domain.kafka;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.marksandspencer.extractor.domain.PackVersion;
import com.marksandspencer.extractor.domain.enums.TradeItemFormat;
import com.marksandspencer.utils.json.serializer.CustomInstantIsoDeserializer;
import com.marksandspencer.utils.json.serializer.CustomInstantIsoSerializer;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.index.Indexed;


import java.time.Instant;
import java.util.List;


public class ProductPack {

	@JsonProperty("_id")
	private String packId;

	@JsonProperty
	@Indexed(name = "product_id_index", background = true)
	private String productId;

	@JsonProperty
	@JsonInclude(JsonInclude.Include.NON_EMPTY)
	private TradeItemFormat tradeItemFormat;

	@JsonProperty
	private int quantityUnits;

	@JsonProperty
	@JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
	private List<PackVersion> packVersion;

	@JsonProperty
	@JsonSerialize(using = CustomInstantIsoSerializer.class)
	@JsonDeserialize(using = CustomInstantIsoDeserializer.class)
	private Instant lastUpdatedSource;


	@JsonProperty
	private String messageId;

	@JsonProperty
	private String offset;

	@JsonProperty
	private String partition;

	@JsonProperty
	private String sourceTransactionId;

	@JsonProperty
	@LastModifiedDate
	@JsonSerialize(using = CustomInstantIsoSerializer.class)
	private Instant lastUpdated;

	public String getPackId() {
		return packId;
	}

	public void setPackId(final String packId) {
		this.packId = packId;
	}

	public String getProductId() {
		return productId;
	}

	public void setProductId(final String productId) {
		this.productId = productId;
	}

	public TradeItemFormat getTradeItemFormat() {
		return tradeItemFormat;
	}

	public void setTradeItemFormat(final TradeItemFormat tradeItemFormat) {
		this.tradeItemFormat = tradeItemFormat;
	}

	public int getQuantityUnits() {
		return quantityUnits;
	}

	public void setQuantityUnits(final int quantityUnits) {
		this.quantityUnits = quantityUnits;
	}

	public List<PackVersion> getPackVersion() {
		return packVersion;
	}

	public void setPackVersion(final List<PackVersion> packVersion) {
		this.packVersion = packVersion;
	}

	public Instant getLastUpdatedSource() {
		return lastUpdatedSource;
	}

	public void setLastUpdatedSource(final Instant lastUpdatedSource) {
		this.lastUpdatedSource = lastUpdatedSource;
	}

	@Override
	public boolean equals(final Object o) {
		if (this == o) {
			return true;
		}

		if (o == null || getClass() != o.getClass()) {
			return false;
		}

		final ProductPack productPack = (ProductPack) o;

		return new EqualsBuilder()
				.append(packId, productPack.packId)
				.append(productId, productPack.productId)
				.append(tradeItemFormat, productPack.tradeItemFormat)
				.append(quantityUnits, productPack.quantityUnits)
				.append(packVersion, productPack.packVersion)
				.isEquals();
	}

	public String getMessageId() {
		return messageId;
	}

	public void setMessageId(final String messageId) {
		this.messageId = messageId;
	}

	public String getOffset() {
		return offset;
	}

	public void setOffset(final String offset) {
		this.offset = offset;
	}

	public String getPartition() {
		return partition;
	}

	public void setPartition(String partition) {
		this.partition = partition;
	}

	public String getSourceTransactionId() {
		return sourceTransactionId;
	}

	public void setSourceTransactionId(final String sourceTransactionId) {
		this.sourceTransactionId = sourceTransactionId;
	}

	public Instant getLastUpdated() {
		return lastUpdated;
	}

	public void setLastUpdated(final Instant lastUpdated) {
		this.lastUpdated = lastUpdated;
	}


}


