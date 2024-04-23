package com.marksandspencer.extractor.kafka;

import com.marksandspencer.extractor.handler.KafkaMessageHandler;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Service;

import java.util.concurrent.CountDownLatch;

@Service
public class Listener {

    @Autowired
    private KafkaMessageHandler kafkaMessageHandler;

    public CountDownLatch getLatch() {
        return latch;
    }

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private CountDownLatch latch = new CountDownLatch(1);

    @KafkaListener(id = "${kafka.group}", topics = "${kafka.source-event-topic}")
    public void listen(final ConsumerRecord<?, ?> consumerRecord, Acknowledgment acknowledgment) {
        try {
            kafkaMessageHandler.process(consumerRecord);
            latch.countDown();
        } catch (Exception e) {
            logger.error("Listener could not process message.", e);
        } finally {
            MDC.clear();
            acknowledgment.acknowledge();
        }
    }

    public void resetLatch() {
        latch = new CountDownLatch(1);
    }

}
