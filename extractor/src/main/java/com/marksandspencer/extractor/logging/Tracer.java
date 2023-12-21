package com.marksandspencer.extractor.logging;

import org.slf4j.Logger;

public class Tracer {

    private static final String STARTING_PREFIX = "Starting:";

    private static final String FINISHED_PREFIX = "Finished:";

    private static final String FAILED_PREFIX = "Failed:";

    private final Logger logger;

    public Tracer(Logger logger) {
        this.logger = logger;
    }

    public void start(String message) {
        String msg = startMessage(message);
        logger.info(msg);
    }

    public void debugStart(String message) {
        String msg = startMessage(message);
        logger.debug(msg);
    }

    public void end(String message) {
        String msg = endMessage(message);
        logger.info(msg);
    }

    public void debugEnd(String message) {
        String msg = endMessage(message);
        logger.debug(msg);
    }

    public void failed(String message, Exception exception) {
        String failureMessage =  failedMessage(message);
        logger.error(failureMessage, exception);
    }

    private String startMessage(String message) {
        return STARTING_PREFIX + " " + message;
    }

    private String endMessage(String message) {
        return FINISHED_PREFIX + " " + message;
    }

    private String failedMessage(String message) {
        return FAILED_PREFIX + " " + message;
    }

}
