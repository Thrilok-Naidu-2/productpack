package com.marksandspencer.pack.validation;

import com.github.fge.jsonschema.core.exceptions.ProcessingException;
import com.github.fge.jsonschema.core.report.ProcessingReport;
import com.marksandspencer.pack.domain.enums.TradeItemFormat;
import com.marksandspencer.pack.exception.ServerException;
import com.marksandspencer.pack.exception.ValidationException;
import com.marksandspencer.utils.json.util.ValidationJsonUtils;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.EnumSet;

@Service
public class ProductPackValidationService implements ValidationService {
	@Override
	public void validateJsonRequest(final Object object, final String schemaPath) {
		try {
			final ProcessingReport report = ValidationJsonUtils.getJsonValidationReport(object, "resource:" + schemaPath);
			if (!report.isSuccess()) {
				throw new ValidationException(report.toString());
			}
		} catch (final IOException | ProcessingException e) {
			throw new ServerException("Unable to load json schema");
		}
	}

	@Override
	public void validateTradeItemFormat(final String tradeItemFormat) {
		EnumSet<TradeItemFormat> validate = EnumSet.of(TradeItemFormat.INNER_PACK, TradeItemFormat.OUTER_PACK, TradeItemFormat.DISPLAY_PACK, TradeItemFormat.NOT_DEFINED);
		boolean valid;
		try {
			valid = !validate.contains(TradeItemFormat.fromValue(tradeItemFormat));
		} catch (Exception e) {
			valid = false;
			throw new ValidationException("Entered tradeItemFormat is Invalid");
		}
	}
}
