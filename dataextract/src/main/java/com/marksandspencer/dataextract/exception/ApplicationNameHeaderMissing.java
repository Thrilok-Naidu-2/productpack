package com.marksandspencer.dataextract.exception;


public class ApplicationNameHeaderMissing extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public ApplicationNameHeaderMissing(final String message) {

        super(message);
    }
}