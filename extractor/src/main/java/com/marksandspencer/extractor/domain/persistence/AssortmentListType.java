package com.marksandspencer.extractor.domain.persistence;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import com.marksandspencer.utils.enumconverters.EnumCustomConvertable;
import com.marksandspencer.utils.enumconverters.EnumMapping;
import com.marksandspencer.utils.logging.LoggingConstants;

public enum AssortmentListType implements EnumCustomConvertable {
	C_AND_H("ClothingAndHome"),
	FOODS("Foods"),
	OUTLET("Outlet"),
	NOT_DEFINED(LoggingConstants.STRING_NOT_DEFINED);

	private String value;

	AssortmentListType(final String value) {
		this.value = value;
	}

	/**
	 * Map the string values of AssortmentListType to the enum.
	 *
	 * @param value
	 * 		string name of the AssortmentListType
	 * @return enum matching the AssortmentListType assortmentListType
	 */
	@JsonCreator
	public static AssortmentListType fromValue(final String value) {
		return EnumMapping.getEnum(AssortmentListType.class, value);
	}

	@Override
	public String toString() {
		return this.value;
	}

	@JsonValue
	public String value() {
		return this.value;
	}
}