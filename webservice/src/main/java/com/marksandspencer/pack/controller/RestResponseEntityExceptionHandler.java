package com.marksandspencer.pack.controller;

import com.marksandspencer.pack.domain.response.MessageResponse;
import com.marksandspencer.pack.exception.NoPackFoundException;
import com.marksandspencer.pack.exception.ServerException;
import com.marksandspencer.pack.exception.ValidationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.NoHandlerFoundException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;
import org.springframework.web.util.WebUtils;

import java.util.UUID;

@ControllerAdvice
public class RestResponseEntityExceptionHandler extends ResponseEntityExceptionHandler {

    public static final String ERROR_REFERENCE = "Error Reference: ";

    private final Logger log = LoggerFactory.getLogger(this.getClass());

    private static final String ERROR_LOG_FOR_INVALID_PACKID = "No enum constant com.marksandspencer.pack.domain.enums.TradeItemFormat.invalid_tradeItem_Format";

    private static final String COLON = "  :  ";

    @ExceptionHandler(Exception.class)
    public ResponseEntity<MessageResponse> handleException(final Exception ex) {
        String errorRef = logError(ex);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        return new ResponseEntity<>(new MessageResponse(HttpStatus.INTERNAL_SERVER_ERROR.getReasonPhrase() + COLON + errorRef), headers, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @ExceptionHandler(NoPackFoundException.class)
    public ResponseEntity<MessageResponse> noPackFoundExceptionHandler(final NoPackFoundException ex) {
        String errorRef = logInfo(ex);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        return new ResponseEntity<>(new MessageResponse(ex.getMessage() + COLON + errorRef), headers, HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(value = { ValidationException.class })
    protected ResponseEntity<MessageResponse> handleSchemaValidationExceptions(ValidationException ex) {
        String errorRef = logInfo(ex);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        return new ResponseEntity<>(new MessageResponse(ex.getMessage()  + COLON + errorRef), headers, HttpStatus.BAD_REQUEST);
    }

    @Override
    protected ResponseEntity<Object> handleNoHandlerFoundException(NoHandlerFoundException ex, HttpHeaders headers, HttpStatusCode statusCode, WebRequest request) {
        HttpHeaders customHeaders = new HttpHeaders();
        customHeaders.setContentType(MediaType.APPLICATION_JSON);

        String errorRef = logInfo(ex);
        return new ResponseEntity<>(new MessageResponse(ex.getMessage() + COLON + errorRef), customHeaders, HttpStatus.NOT_FOUND);

    }

    @ExceptionHandler(value = { ServerException.class })
    protected ResponseEntity<MessageResponse> handleServerException(ServerException ex) {
        String errorRef = logInfo(ex);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        return new ResponseEntity<>(new MessageResponse(ex.getMessage()  + COLON + errorRef), headers, HttpStatus.INTERNAL_SERVER_ERROR);
    }


    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<MessageResponse> handleMethodArgumentTypeMismatchException(final Exception ex) {
        String errorRef = ERROR_REFERENCE + UUID.randomUUID();
        String methodName = ex.getMessage();
        String detailedMessage = ex.getCause().getCause().getMessage();
        String invalidTypeInput = methodName.substring(methodName.indexOf("] for value ") + 12);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        if (detailedMessage.contains(ERROR_LOG_FOR_INVALID_PACKID)) {
            return noPackFoundExceptionHandler(new NoPackFoundException("Invalid TradeItemFormat. No Product found with the entered id " + invalidTypeInput));
        } else {
            return new ResponseEntity<>(new MessageResponse(HttpStatus.BAD_REQUEST.getReasonPhrase() + COLON + errorRef), headers, HttpStatus.BAD_REQUEST);
        }
    }

    private String logError(Exception ex) {
        String errorRef = ERROR_REFERENCE + UUID.randomUUID();
        log.error(errorRef, ex);
        return errorRef;
    }

    @Override
    protected ResponseEntity<Object> handleHttpMessageNotReadable(HttpMessageNotReadableException ex, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        String infoRef = logInfo(ex);
        headers.setContentType(MediaType.APPLICATION_JSON);
        return new ResponseEntity<>(new MessageResponse(ex.getMessage() + COLON + infoRef), headers, HttpStatus.BAD_REQUEST);
    }

    @Override
    protected ResponseEntity<Object> handleHttpRequestMethodNotSupported(HttpRequestMethodNotSupportedException ex, HttpHeaders headers, HttpStatusCode statusCode, WebRequest request) {
        String infoRef = logInfo(ex);
        headers.setContentType(MediaType.APPLICATION_JSON);
        return new ResponseEntity<>(new MessageResponse(ex.getMessage() + COLON + infoRef), headers, HttpStatus.BAD_REQUEST);
    }

    @Override
    protected ResponseEntity<Object> handleExceptionInternal(Exception ex, Object body, HttpHeaders headers, HttpStatusCode statusCode, WebRequest request) {
        if (HttpStatus.INTERNAL_SERVER_ERROR.equals(statusCode)) {
            request.setAttribute(WebUtils.ERROR_EXCEPTION_ATTRIBUTE, ex, WebRequest.SCOPE_REQUEST);
        }
        HttpHeaders customHeader = new HttpHeaders();
        customHeader.setContentType(MediaType.APPLICATION_JSON);
        String errorRef = logError(ex);
        HttpStatus httpStatus =  HttpStatus.valueOf(statusCode.value());
        return new ResponseEntity<>(new MessageResponse(httpStatus.getReasonPhrase() + COLON + errorRef), customHeader, statusCode);
    }

    private String logInfo(Exception ex) {
        String infoRef = ERROR_REFERENCE + UUID.randomUUID();
        //purposefully skipping this endpoint exception as its from prometheus which we don't use anymore
        if (!ex.getMessage().contains("No endpoint GET /metrics")) {
            logger.info(infoRef, ex);
        }
        return infoRef;
    }
}




