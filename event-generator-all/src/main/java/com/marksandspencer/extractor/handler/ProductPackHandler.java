package com.marksandspencer.extractor.handler;

import com.marksandspencer.extractor.domain.event.ProductPack;
import com.marksandspencer.extractor.domain.kafka.RawProductPackEvent;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class ProductPackHandler {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());


    @Autowired
    private EventCreationHandler eventCreationHandler;


    protected void processProductPack(final RawProductPackEvent rawProductPackEvent) {

        ProductPack productPack = mapProductPack(rawProductPackEvent.getProductPack());

        eventCreationHandler.process(rawProductPackEvent, productPack);

    }

    public EventCreationHandler getEventCreationHandler() {
        return eventCreationHandler;
    }

    public void setEventCreationHandler(final EventCreationHandler eventCreationHandler) {
        this.eventCreationHandler = eventCreationHandler;
    }


    public com.marksandspencer.extractor.domain.event.ProductPack mapProductPack(com.marksandspencer.extractor.domain.kafka.ProductPack fullDocument) {

        com.marksandspencer.extractor.domain.event.ProductPack productPack = new com.marksandspencer.extractor.domain.event.ProductPack();

        if (fullDocument != null) {

            productPack.setPackID(fullDocument.getPackId());

            productPack.setPackVersion(fullDocument.getPackVersion());
            productPack.setQuantityUnits(fullDocument.getQuantityUnits());
            productPack.setTradeItemFormat(fullDocument.getTradeItemFormat());
            productPack.setProductId(fullDocument.getProductId());
            productPack.setAssortmentListType(fullDocument.getAssortmentListType());
        }
        return productPack;
    }

}

