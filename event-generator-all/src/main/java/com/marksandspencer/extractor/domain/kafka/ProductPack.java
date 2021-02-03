package com.marksandspencer.extractor.domain.kafka;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.marksandspencer.extractor.domain.PackVersion;
import com.marksandspencer.extractor.domain.enums.TradeItemFormat;
import org.springframework.data.mongodb.core.index.Indexed;


import java.util.List;
import java.util.Objects;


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
	private String lastUpdatedSource;

	@JsonProperty
	private String messageId;

	@JsonProperty
	private String offset;

	@JsonProperty
	private String partition;

	@JsonProperty
	private String sourceTransactionId;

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

	public String getLastUpdatedSource() {
		return lastUpdatedSource;
	}

	public void setLastUpdatedSource(String lastUpdatedSource) {
		this.lastUpdatedSource = lastUpdatedSource;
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

	@Override
	public boolean equals(Object o) {
		if (this == o) return true;
		if (o == null || getClass() != o.getClass()) return false;
		ProductPack that = (ProductPack) o;
		return quantityUnits == that.quantityUnits
				&& Objects.equals(packId, that.packId)
				&& Objects.equals(productId, that.productId)
				&& tradeItemFormat == that.tradeItemFormat
				&& Objects.equals(packVersion, that.packVersion)
				&& Objects.equals(lastUpdatedSource, that.lastUpdatedSource)
				&& Objects.equals(messageId, that.messageId)
				&& Objects.equals(offset, that.offset)
				&& Objects.equals(partition, that.partition)
				&& Objects.equals(sourceTransactionId, that.sourceTransactionId);
	}

	@Override
	public int hashCode() {
		return Objects.hash(packId, productId, tradeItemFormat, quantityUnits, packVersion, lastUpdatedSource,
				messageId, offset, partition, sourceTransactionId);
	}

	@Override
	public String toString() {
		return "ProductPack{"
				+ "packId='" + packId + '\''
				+ ", productId='" + productId + '\''
				+ ", tradeItemFormat=" + tradeItemFormat
				+ ", quantityUnits=" + quantityUnits
				+ ", packVersion=" + packVersion
				+ ", lastUpdatedSource='" + lastUpdatedSource + '\''
				+ ", messageId='" + messageId + '\''
				+ ", offset='" + offset + '\''
				+ ", partition='" + partition + '\''
				+ ", sourceTransactionId='" + sourceTransactionId + '\''
				+ '}';
	}
}


