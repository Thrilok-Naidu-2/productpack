package com.marksandspencer.extractor.kafka;

import com.marksandspencer.extractor.domain.event.ProductPackEvent;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.clients.producer.RecordMetadata;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.concurrent.Future;

@Component
public class KafkaMessageSender {

	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	@Value("${kafka.dest-event-topic}")
	private String topic;

	private final KafkaProducer kafkaProducer;

	@Autowired
	public KafkaMessageSender(final KafkaProducer kafkaProducer) {
		this.kafkaProducer = kafkaProducer;
	}

	public ProductPackEvent sendMessage(final ProductPackEvent productPackEvent) throws Exception {
		try {
			logger.info("Sending Event Message to Kafka: message='{}' to topic='{}'", productPackEvent, topic);
			Future<RecordMetadata> record = kafkaProducer.send(new ProducerRecord(topic, productPackEvent));
			RecordMetadata messageMetaData = record.get();
			logger.info("Recording partition:" + messageMetaData.partition() + ", offset: " + messageMetaData.offset() + " , topic:" + messageMetaData.topic());
			logger.info("event generated successfully for productPack Id: " + productPackEvent.getData().getPackID() + ", IDoc no: " + productPackEvent.getIdoc() + ", offset: " + messageMetaData.offset() + " , topic:" + messageMetaData.topic());
			kafkaProducer.flush();
		} catch (Exception exception) {
			logger.error("Kafka event generation failed for productPack Id: " + productPackEvent.getData().getPackID() + ", IDoc no: " + productPackEvent.getIdoc() + " with exception: " + exception.getMessage());
			throw exception;
		}
		return productPackEvent;
	}
}
