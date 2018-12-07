package com.marksandspencer.pack.validation;

public interface ValidationService {

	void validateJsonRequest(final Object object, final String schemaPath);

	void validateTradeItemFormat(final String tradeItemFormat );
}
