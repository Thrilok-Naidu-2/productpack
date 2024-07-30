package com.marksandspencer.extractor.parser;

import com.marksandspencer.extractor.domain.kafka.I0016Message;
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
    @Qualifier("i0016XStream")
    private XStream xstream;

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    public I0016Message unmarshal(final ConsumerRecord<?, ?> consumerRecord) {
        I0016Message i0016Message = new I0016Message();
        try {
            MDC.put("transactionId", UUID.randomUUID().toString());
            MDC.put("offset", Objects.toString(consumerRecord.offset()));
            MDC.put("partition", Objects.toString(consumerRecord.partition()));
            i0016Message = unmarshal((String) consumerRecord.value());
            return i0016Message;
        } catch (KafkaException e) {
            logger.error("Kafka Exception Error", e);
        } catch (Exception e) {
            logger.warn("Invalid XML. Unable to read message from Kafka", e);
        }
        return i0016Message;
    }

    public I0016Message unmarshal(final String xml) {
        return (I0016Message) xstream.fromXML(xml);
    }

}
