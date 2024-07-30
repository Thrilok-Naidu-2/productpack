package com.marksandspencer.extractor.handler;

import com.marksandspencer.extractor.domain.kafka.ProductPack;
import com.marksandspencer.extractor.domain.kafka.RawProductPackEvent;
import com.marksandspencer.extractor.parser.KafkaMessageParser;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class KafkaMessageHandler {

    @Autowired
    private KafkaMessageParser kafkaMessageParser;

    @Autowired
    private ProductPackHandler productPackHandler;

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    public void process(final ConsumerRecord<?, ?> consumerRecord) {
        try {
            RawProductPackEvent rawProductPackEvent = kafkaMessageParser.unmarshal(consumerRecord);
            process(rawProductPackEvent);
        } catch (Exception e) {
            logger.error("Processing message failed.", e);
        } finally {
            MDC.clear();
        }
    }

    private void process(final RawProductPackEvent rawProductPackEvent) {
        if (rawProductPackEvent != null && rawProductPackEvent.getProductPack() != null) {
            logWithMessageId(rawProductPackEvent.getProductPack());
            logWithIDocNum(rawProductPackEvent.getProductPack());
            logger.info("Processing message.");
            productPackHandler.processProductPack(rawProductPackEvent);
        }
    }

    private void logWithMessageId(final ProductPack productPack) {
        if (productPack.getMessageId() != null) {
            String messageId = productPack.getMessageId();
            MDC.put("messageId", messageId);
        } else {
            logger.warn("No Message ID found for message");
        }
    }

    private void logWithIDocNum(final ProductPack productPack) {
        if (productPack.getSourceTransactionId() != null) {
            String idocNum = productPack.getSourceTransactionId();
            MDC.put("sourceTransactionId", idocNum);
        } else {
            logger.warn("No IDocNum found for message");
        }
    }
}
