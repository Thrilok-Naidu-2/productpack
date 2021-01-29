package com.marksandspencer.extractor.handler;

import com.marksandspencer.extractor.domain.ProductPack;
import com.marksandspencer.extractor.domain.kafka.EventInput;
import com.marksandspencer.extractor.handler.event.EventOutputSender;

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
    private EventOutputSender eventOutputSender;

    @Autowired
    private InputEventParser inputEventParser;

    @Autowired
    private CommonUtils commonUtils;


    protected void processProductPack(final EventInput eventInput) {

        ProductPack productPack = inputEventParser.parseProductPack(eventInput.getFullDocument());

        eventOutputSender.process(eventInput, productPack);

    }

    public EventOutputSender getEventOutputSender() {
        return eventOutputSender;
    }

    public void setEventOutputSender(final EventOutputSender eventOutputSender) {
        this.eventOutputSender = eventOutputSender;
    }

    public InputEventParser getInputEventParser() {
        return inputEventParser;
    }

    public void setInputEventParser(InputEventParser inputEventParser) {
        this.inputEventParser = inputEventParser;
    }
}

