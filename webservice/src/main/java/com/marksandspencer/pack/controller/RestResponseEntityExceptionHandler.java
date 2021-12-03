package com.marksandspencer.pack.controller;

import com.marksandspencer.pack.domain.response.MessageResponse;
import com.marksandspencer.pack.exception.NoPackFoundException;
import com.marksandspencer.pack.exception.ValidationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.util.UUID;

@ControllerAdvice
public class RestResponseEntityExceptionHandler extends ResponseEntityExceptionHandler {

	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	private static final String COLON = "  :  ";

	@ExceptionHandler(Exception.class)
	public ResponseEntity<MessageResponse> handleException(final Exception ex) {
		String errorRef = logError(ex);
		return new ResponseEntity<>(new MessageResponse(HttpStatus.INTERNAL_SERVER_ERROR.getReasonPhrase() + COLON + errorRef), HttpStatus.INTERNAL_SERVER_ERROR);
	}

	@ExceptionHandler(NoPackFoundException.class)
	public ResponseEntity<MessageResponse> noPackFoundExceptionHandler(final NoPackFoundException ex) {
		String errorRef = logInfo(ex);
		return new ResponseEntity<>(new MessageResponse(ex.getMessage() + COLON + errorRef), HttpStatus.NOT_FOUND);
	}

	@ExceptionHandler(value = { ValidationException.class })
	protected ResponseEntity<MessageResponse> handleSchemaValidationExceptions(ValidationException ex) {
		String errorRef = logInfo(ex);
		return new ResponseEntity<>(new MessageResponse(ex.getMessage()  + COLON + errorRef), HttpStatus.BAD_REQUEST);
	}

	private String logError(Exception ex) {
		String errorRef = "Error Reference: " + UUID.randomUUID();
		logger.error(errorRef, ex);
		return errorRef;
	}

	@Override
	protected ResponseEntity<Object> handleHttpMessageNotReadable(HttpMessageNotReadableException ex, HttpHeaders headers, HttpStatus status, WebRequest request) {
		String infoRef = logInfo(ex);
		return new ResponseEntity<>(new MessageResponse(ex.getMessage() + COLON + infoRef), HttpStatus.BAD_REQUEST);
	}

	private String logInfo(Exception ex) {
		String infoRef = "Error Reference: " + UUID.randomUUID();
		logger.info(infoRef, ex);
		return infoRef;
	}
}




