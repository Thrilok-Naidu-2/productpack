package com.marksandspencer.extractor.parser;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.marksandspencer.extractor.domain.kafka.RawProductPackEvent;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Objects;
import java.util.UUID;

@Component
public class KafkaMessageParser {

    ObjectMapper objectMapper;

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Autowired
    public KafkaMessageParser(final ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public RawProductPackEvent unmarshal(final ConsumerRecord<?, ?> consumerRecord) {
        RawProductPackEvent rawProductPackEvent = null;
        try {
            MDC.put("transactionId", UUID.randomUUID().toString());
            MDC.put("offset", Objects.toString(consumerRecord.offset()));
            rawProductPackEvent = objectMapper.readValue(consumerRecord.value().toString(), RawProductPackEvent.class);

        } catch (Exception e) {
            logger.error("Message unsuccessfully read from Kafka due to invalid Json.", e);
        }
        return rawProductPackEvent;
    }


}
