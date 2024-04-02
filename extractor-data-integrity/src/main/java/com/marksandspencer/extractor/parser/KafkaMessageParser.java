package com.marksandspencer.extractor.parser;

import com.marksandspencer.extractor.domain.kafka.I0882Message;
import com.marksandspencer.extractor.exception.KafkaException;
import com.thoughtworks.xstream.XStream;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import java.util.Objects;
import java.util.UUID;

@Component
public class KafkaMessageParser {

    @Autowired
    @Qualifier("i0882XStream")
    private XStream xStream;

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    public I0882Message unmarshal(final ConsumerRecord<?, ?> consumerRecord) {
        I0882Message i0882Message = new I0882Message();
        try {
            MDC.put("transactionId", UUID.randomUUID().toString());
            MDC.put("offset", Objects.toString(consumerRecord.offset()));
            logger.info("Reading message from Kafka");
            i0882Message = unmarshal((String) consumerRecord.value());
            logger.info("Message successfully read from Kafka");
            return i0882Message;
        } catch (KafkaException e) {
            logger.error("Kafka Exception Error", e);
        } catch (Exception e) {
            logger.error("Message unsuccessfully read from Kafka due to invalid XML.", e);
        }
        return i0882Message;
    }

    public I0882Message unmarshal(final String xml) {
        return (I0882Message) xStream.fromXML(xml);
    }

}
