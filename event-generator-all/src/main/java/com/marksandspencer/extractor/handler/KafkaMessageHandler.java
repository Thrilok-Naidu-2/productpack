package com.marksandspencer.extractor.handler;

import com.marksandspencer.extractor.domain.FullDocument;
import com.marksandspencer.extractor.domain.kafka.EventInput;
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

    public void process(final ConsumerRecord<?, ?> record) {
        try {
            EventInput eventInput = kafkaMessageParser.unmarshal(record);
            process(eventInput);
        } catch (Exception e) {
            logger.error("Processing message failed.", e);
        } finally {
            MDC.clear();
        }
    }

    private void process(final EventInput eventInput) {
        if (eventInput != null && eventInput.getFullDocument() != null) {
            logWithMessageId(eventInput.getFullDocument());
            logWithIDocNum(eventInput.getFullDocument());
            logger.info("Processing message.");
            productPackHandler.processProductPack(eventInput);
        }
    }

    private void logWithMessageId(final FullDocument fullDocument) {
        if (fullDocument.getMessageId() != null) {
            String messageId = fullDocument.getMessageId();
            MDC.put("messageId", messageId);
        } else {
            logger.warn("No Message ID found for message");
        }
    }

    private void logWithIDocNum(final FullDocument fullDocument) {
        if (fullDocument.getSourceTransactionId() != null) {
            String iDocNum = fullDocument.getSourceTransactionId();
            MDC.put("sourceTransactionId", iDocNum);
        } else {
            logger.warn("No IDocNum found for message");
        }
    }
}
