package com.marksandspencer.dataextract.controller;

import com.marksandspencer.dataextract.domain.ProductPackRequest;
import com.marksandspencer.dataextract.domain.response.DataExtractResponse;
import com.marksandspencer.dataextract.domain.status.DataExtractStatus;
import com.marksandspencer.dataextract.exception.ApplicationNameHeaderMissing;
import com.marksandspencer.dataextract.helper.ProductPackRequestBuilder;
import com.marksandspencer.dataextract.service.DataExtractService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.ResponseStatus;

import java.util.UUID;

public abstract class AbstractExtractController {

    public static final String ERROR_MESSAGE_HEAD = "Internal Server Error. Reference: ";

    public static final String APPLICATION_NAME_MISSING = "Sorry, your request is missing the 'Application-Name' header.";

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    protected final DataExtractService dataExtractService;

    protected final ResponseBuilder responseBuilder;

    protected final ProductPackRequestBuilder productPackRequestBuilder;

    protected AbstractExtractController(
            DataExtractService dataExtractService,
            ResponseBuilder responseBuilder,
            ProductPackRequestBuilder productPackRequestBuilder) {
        this.dataExtractService = dataExtractService;
        this.responseBuilder = responseBuilder;
        this.productPackRequestBuilder = productPackRequestBuilder;
    }

    protected ResponseEntity<DataExtractResponse> getDataExtract(final ProductPackRequest productPackRequest) {
        final DataExtractStatus dataExtractStatus = dataExtractService.extractData(productPackRequest);
        final DataExtractResponse response = responseBuilder.createResponse(dataExtractStatus, productPackRequest.getExtractName());
        final HttpStatus statusCode = responseBuilder.selectStatusCode(dataExtractStatus);
        return new ResponseEntity<>(response, statusCode);
    }

    @ExceptionHandler({ ApplicationNameHeaderMissing.class})
    @ResponseStatus(value = HttpStatus.BAD_REQUEST)
    @ResponseBody
    public ResponseEntity<DataExtractResponse> handleApplicationHeaderMissing(ApplicationNameHeaderMissing exception) {
        UUID uuid = UUID.randomUUID();

        logger.error(APPLICATION_NAME_MISSING + uuid, exception);

        DataExtractResponse dataExtractResponse = responseBuilder.createErrorResponse(APPLICATION_NAME_MISSING);

        return new ResponseEntity<>(dataExtractResponse, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(Throwable.class)
    public ResponseEntity<DataExtractResponse> genericExceptionHandler(Throwable throwable) {
        UUID uuid = UUID.randomUUID();

        logger.error("Caught by generic exception handler. Reference: " + uuid, throwable);

        DataExtractResponse dataExtractResponse = responseBuilder.createErrorResponse(ERROR_MESSAGE_HEAD + uuid);

        return new ResponseEntity<>(dataExtractResponse, HttpStatus.INTERNAL_SERVER_ERROR);
    }

}
