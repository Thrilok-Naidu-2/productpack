package com.marksandspencer.extractor.parser;

import com.marksandspencer.extractor.domain.kafka.ProductPack;
import com.marksandspencer.utils.xstream.CommonUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
public class InputEventParser {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private final CommonUtils commonUtils;

    @Autowired
    public InputEventParser(CommonUtils commonUtils) {
        this.commonUtils = commonUtils;
    }


    public com.marksandspencer.extractor.domain.event.ProductPack parseProductPack(ProductPack fullDocument) {

        com.marksandspencer.extractor.domain.event.ProductPack productPack = new com.marksandspencer.extractor.domain.event.ProductPack();

        if (fullDocument != null) {

            productPack.setLastUpdatedSource(Instant.ofEpochMilli(Long.parseLong(fullDocument.getLastUpdatedSource())));
            productPack.setPackID(fullDocument.getPackId());

            productPack.setPackVersion(fullDocument.getPackVersion());
            productPack.setQuantityUnits(fullDocument.getQuantityUnits());
            productPack.setTradeItemFormat(fullDocument.getTradeItemFormat());
            productPack.setProductId(fullDocument.getProductId());
        }
        return productPack;
    }

}

