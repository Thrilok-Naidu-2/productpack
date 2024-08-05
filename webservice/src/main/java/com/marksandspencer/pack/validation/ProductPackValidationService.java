package com.marksandspencer.pack.validation;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.marksandspencer.pack.exception.ValidationException;
import com.marksandspencer.utils.json.util.JsonValidationUtils;
import com.networknt.schema.ValidationMessage;
import org.springframework.stereotype.Service;

import java.util.Set;

@Service
public class ProductPackValidationService implements ValidationService {
    @Override
    public void validateJsonRequest(final Object object, final String schemaDirectory, final String schemaName) {
        JsonValidationUtils jsonValidationUtils = new JsonValidationUtils(schemaDirectory, new ObjectMapper());
        Set<ValidationMessage> validationMessages = jsonValidationUtils.validateObjectAgainstSchema(object, schemaName);
        if (validationMessages.size() != 0) {
            throw new ValidationException(validationMessages.toString());
        }
    }
}

