package com.marksandspencer.extractor.handler;

import com.marksandspencer.extractor.domain.kafka.I0016Message;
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
    private ProductPackUpdateHandler productPackUpdateHandler;

    @Autowired
    private ProductPackDeletionHandler productDeletionHandler;

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    public void process(final ConsumerRecord<?, ?> consumerRecord) {
        try {
            I0016Message i0016Message = kafkaMessageParser.unmarshal(consumerRecord);
            process(i0016Message);
        } catch (Exception e) {
            logger.warn("Message Processing Failed", e);
        } finally {
            MDC.clear();
        }
    }

    private void process(final I0016Message message) {
        logWithMessageId(message);
        logger.debug("Processing message.");
        productDeletionHandler.processMessage(message);
        productPackUpdateHandler.processMessage(message);
    }

    private void logWithMessageId(final I0016Message i0016Message) {
        if (i0016Message != null && i0016Message.getHeader() != null) {
            String messageId = i0016Message.getHeader().getMessageId();
            MDC.put("sapMessageId", messageId);
        } else {
            logger.warn("No Message ID found for message");
        }
    }

}
