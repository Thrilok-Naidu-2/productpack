package com.marksandspencer.extractor.parser;

import com.marksandspencer.extractor.domain.kafka.ProductPack;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;


@Component
public class InputEventParser {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());


    public com.marksandspencer.extractor.domain.event.ProductPack parseProductPack(ProductPack fullDocument) {

        com.marksandspencer.extractor.domain.event.ProductPack productPack = new com.marksandspencer.extractor.domain.event.ProductPack();

        if (fullDocument != null) {

            productPack.setPackID(fullDocument.getPackId());

            productPack.setPackVersion(fullDocument.getPackVersion());
            productPack.setQuantityUnits(fullDocument.getQuantityUnits());
            productPack.setTradeItemFormat(fullDocument.getTradeItemFormat());
            productPack.setProductId(fullDocument.getProductId());
        }
        return productPack;
    }

}

