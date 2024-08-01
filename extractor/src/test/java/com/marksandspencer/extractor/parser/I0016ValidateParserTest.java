package com.marksandspencer.extractor.parser;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.fge.jsonschema.core.exceptions.ProcessingException;
import com.github.fge.jsonschema.core.report.ProcessingReport;
import com.marksandspencer.extractor.domain.kafka.I0016Message;
import com.marksandspencer.extractor.domain.persistence.ProductPack;
import com.marksandspencer.extractor.util.I0016MessageCreator;
import com.marksandspencer.utils.json.util.JsonValidationUtils;
import com.marksandspencer.utils.json.util.ValidationJsonUtils;
import com.marksandspencer.utils.xstream.CommonUtils;
import com.networknt.schema.ValidationMessage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.io.IOException;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;


public class I0016ValidateParserTest {

    private JsonValidationUtils jsonValidationUtils = new JsonValidationUtils("contract/raml/responses/", new ObjectMapper());

    //private ValidationJsonUtils validationJsonUtils = new ValidationJsonUtils("resource:/contract/raml/responses/product-pack.schema.json");

    private I0016UpdateParser i0016UpdateParser = new I0016UpdateParser();

    @BeforeEach
    public void setUp() {
        ReflectionTestUtils.setField(i0016UpdateParser, "commonUtils", new CommonUtils());
    }

    @Test
    public void testValidatedProductPack() throws IOException, ProcessingException {
        final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();
        final List<ProductPack> resultProductPackList = i0016UpdateParser.parseMessageToProductPack(sapMessage);
        Set<ValidationMessage> validationMessages = jsonValidationUtils.validateObjectAgainstSchema(resultProductPackList.get(0), "product-pack.schema.json");
        assertEquals(1, resultProductPackList.size());
        assertEquals(0, validationMessages.size());
    }

    /**
     * required fields
     * "packID",
     * "productId",
     * "tradeItemFormat",
     * "quantityUnits",
     * "packVersion.version"
     * As per code required fields will be always not null. Hence requuired field missing tests cannot be written
     */

    private String getReportResponse(final ProcessingReport result) {
        final String[] resultString = {""};

        result.iterator().forEachRemaining(processingMessage -> resultString[0] = resultString[0].concat(processingMessage.getMessage().concat("\n")));

        return resultString[0];
    }
}
