package com.marksandspencer.pack.domain.wrappers.request;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;

import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlType;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder( {
		"productPackIds"})
@XmlType(propOrder = {
		"productPackIds"})
@XmlRootElement(name = "productPackIds")
public class ProductPackIdsWrapper {

	@JsonPropertyOrder("productPackIds")
	private List<String> productPackIds;

	public List<String> getProductPackIds() {
		return productPackIds;
	}

	public void setProductPackIds(final List<String> productPackIds) {
		this.productPackIds = productPackIds;
	}


	public ProductPackIdsWrapper() {
	}

	public ProductPackIdsWrapper(final List<String> productPackIds) {
		this.productPackIds = productPackIds;
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) {
			return true;
		}

		if (o == null || getClass() != o.getClass()) {
			return false;
		}

		ProductPackIdsWrapper that = (ProductPackIdsWrapper) o;

		return new EqualsBuilder()
				.append(productPackIds, that.productPackIds)
				.isEquals();
	}

	@Override
	public int hashCode() {
		return new HashCodeBuilder(17, 37)
				.append(productPackIds)
				.toHashCode();
	}

	@Override
	public String toString() {
		return "ProductPackIdsWrapper{"
				+ "productPackIds=" + productPackIds
				+ '}';
	}


}
