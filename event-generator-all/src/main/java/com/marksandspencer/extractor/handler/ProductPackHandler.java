package com.marksandspencer.extractor.handler;

import com.marksandspencer.extractor.domain.enums.AssortmentListType;
import com.marksandspencer.extractor.domain.event.ProductPack;
import com.marksandspencer.extractor.domain.kafka.ProductPackConstants;
import com.marksandspencer.extractor.domain.kafka.RawProductPackEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import static org.apache.commons.lang3.StringUtils.isBlank;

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
            productPack.setAssortmentListType(parseAssortmentListType(fullDocument.getAssortmentListType()));
            productPack.setBarcodes(fullDocument.getBarcodes() != null ? fullDocument.getBarcodes() : null);
        }
        return productPack;
    }

    public static AssortmentListType parseAssortmentListType(final String assortmentListType) {
        if (isBlank(assortmentListType) || ProductPackConstants.assortmentListTypeMap.get(assortmentListType) == null) {
            return AssortmentListType.NOT_DEFINED;
        }

        return ProductPackConstants.assortmentListTypeMap.get(assortmentListType);
    }

}

