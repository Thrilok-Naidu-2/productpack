package com.marksandspencer.extractor.handler;

import com.marksandspencer.extractor.domain.event.ProductPack;
import com.marksandspencer.extractor.domain.kafka.RawProductPackEvent;

import com.marksandspencer.extractor.parser.InputEventParser;
import com.marksandspencer.utils.xstream.CommonUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class ProductPackHandler {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());


    @Autowired
    private EventCreationHandler eventCreationHandler;

    @Autowired
    private InputEventParser inputEventParser;

    @Autowired
    private CommonUtils commonUtils;


    protected void processProductPack(final RawProductPackEvent rawProductPackEvent) {

        ProductPack productPack = inputEventParser.parseProductPack(rawProductPackEvent.getProductPack());

        eventCreationHandler.process(rawProductPackEvent, productPack);

    }

    public EventCreationHandler getEventCreationHandler() {
        return eventCreationHandler;
    }

    public void setEventCreationHandler(final EventCreationHandler eventCreationHandler) {
        this.eventCreationHandler = eventCreationHandler;
    }

    public InputEventParser getInputEventParser() {
        return inputEventParser;
    }

    public void setInputEventParser(InputEventParser inputEventParser) {
        this.inputEventParser = inputEventParser;
    }
}

