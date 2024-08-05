package com.marksandspencer.pack.exception;

public class NoPackFoundException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public NoPackFoundException(final String message) {
        super(message);
    }
}
