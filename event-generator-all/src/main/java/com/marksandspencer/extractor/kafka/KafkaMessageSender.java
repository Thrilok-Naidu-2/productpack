package com.marksandspencer.extractor.kafka;

import com.marksandspencer.extractor.domain.event.ProductPackEvent;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.clients.producer.RecordMetadata;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;

import java.util.concurrent.Future;

@Component
public class KafkaMessageSender {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Value("${kafka.dest-event-topic}")
    private String topic;

    private final KafkaTemplate<String, ProductPackEvent> kafkaTemplate;

    @Autowired
    public KafkaMessageSender(final KafkaTemplate<String, ProductPackEvent> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public ProductPackEvent sendMessage(final ProductPackEvent productPackEvent) throws Exception {
        try {
            logger.info("Sending Event Message to Kafka: message='{}' to topic='{}'", productPackEvent, topic);
            ProducerRecord<String, ProductPackEvent> producerRecord = new ProducerRecord<>(topic, productPackEvent);
            producerRecord.headers().add("assortmentListType", productPackEvent.getData().getAssortmentListType().value().getBytes());
            Future<SendResult<String, ProductPackEvent>> producedRecord = kafkaTemplate.send(producerRecord);
            RecordMetadata metadata = producedRecord.get().getRecordMetadata();
            if (logger.isInfoEnabled()) {
                logger.info("Recording partition: {}, offset: {} , topic: {}", metadata.partition(), metadata.offset(), metadata.topic());
                logger.info("event generated successfully for productPack Id: {}, IDoc no: {}, offset: {}, topic: {}", productPackEvent.getData().getPackID(), productPackEvent.getIdoc(), metadata.offset(), metadata.topic());
            }
            kafkaTemplate.flush();
        } catch (Exception exception) {
            logger.error("Kafka event generation failed for productPack Id: " + productPackEvent.getData().getPackID() + ", IDoc no: " + productPackEvent.getIdoc() + " with exception: " + exception.getMessage());
        }
        return productPackEvent;
    }
}
