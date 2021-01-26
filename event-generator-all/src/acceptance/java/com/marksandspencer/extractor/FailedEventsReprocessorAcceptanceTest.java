package com.marksandspencer.extractor;

import com.marksandspencer.extensions.KafkaContainerExtension;
import com.marksandspencer.extensions.MongoContainerExtension;
import com.marksandspencer.extractor.domain.kafka.EventOutput;
import com.marksandspencer.extractor.factory.events.ProductPackOutputEventFactory;
import com.marksandspencer.extractor.kafka.KafkaMessageSender;
import com.marksandspencer.extractor.kafka.Listener;
import com.marksandspencer.extractor.parser.InputEventParser;
import com.marksandspencer.extractor.parser.KafkaMessageParser;
import com.marksandspencer.extractor.repository.FailedProductPackEventRepository;
import com.marksandspencer.extractor.scheduler.FailedEventReprocessor;
import org.apache.kafka.clients.consumer.Consumer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.common.TopicPartition;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;


import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringExtension;


import java.io.IOException;
import java.time.Duration;
import java.util.Collections;
import java.util.concurrent.TimeUnit;


@ExtendWith(SpringExtension.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
@DirtiesContext
@TestPropertySource(properties = {"spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.mongo.embedded.EmbeddedMongoAutoConfiguration"})
public class FailedEventsReprocessorAcceptanceTest {

	@Value("${kafka.statusEvent.topic}")
	private String productPackEventTopic;

	@Value("${scheduler.delay.failedStatusEventReprocessor}")
	private String failedEventReprocessorDelay;

	@Autowired
	FailedEventReprocessor failedEventReprocessor;

	@Autowired
	private KafkaMessageParser kafkaMessageParser;

	@Autowired
	private Listener productPackListener;

	@Autowired
	private InputEventParser inputEventParser;

	@Autowired
	private KafkaMessageSender KafkaMessageSender;


	@Value("${kafka.topic}")
	private String topic;

	@Value("${kafka.timeout}")
	private int kafkaTimeout;

	@Autowired
	private FailedProductPackEventRepository failedProductPackEventRepository;

	@RegisterExtension
	public static final MongoContainerExtension MONGO_CONTAINER_RULE = new MongoContainerExtension();

	@RegisterExtension
	public static final KafkaContainerExtension KAFKA_CONTAINER_EXTENSION = new KafkaContainerExtension();



	@BeforeAll
	public static void doFirst() {
		System.setProperty("appender", "logstashConsoleAppender");
		System.setProperty("elasticSearchUrl", "");
		System.setProperty("spring.data.mongodb.uri", MONGO_CONTAINER_RULE.getConnectionUrl());
		System.setProperty("kafka.bootstrap-server", KAFKA_CONTAINER_EXTENSION.getBootstrapServer());
	}

	@BeforeEach
	public void setUp() {
		KAFKA_CONTAINER_EXTENSION.createProducer();
		buildTestFixure();
	}

	public void buildTestFixure() {
		EventOutput eventOutput = ProductPackOutputEventFactory.buildOutputEvent();
		failedProductPackEventRepository.save(eventOutput);
	}

	@Test
	public void shouldReprocessFailedEvents() throws Exception {

		Consumer<String, String> consumer = KAFKA_CONTAINER_EXTENSION.createConsumer();
		consumer.subscribe(Collections.singletonList(productPackEventTopic));
		failedEventReprocessor.reprocessFailedProductStatusEvents();
		productPackListener.getLatch().await(kafkaTimeout, TimeUnit.MILLISECONDS);
		Thread.sleep(1000);

		final int giveUp = 1;
		int noRecordsCount = 0;
		while (true) {
			final ConsumerRecords<String, String> receivedProductPackEvent = consumer.poll(Duration.ofMillis(1000));

			if (receivedProductPackEvent.count() == 0) {
				noRecordsCount++;
				if (noRecordsCount > giveUp) {
					break;
				} else {
					continue;
				}
			}

			assertEquals(receivedProductPackEvent.isEmpty() , false);
			pollKafkaTopicAndAssertEventData(receivedProductPackEvent);

			consumer.commitAsync();

		}
		consumer.close();
	}


	 private void pollKafkaTopicAndAssertEventData(final ConsumerRecords<String, String> receivedProductPackEvent) throws InterruptedException, IOException {

		assertNotNull(receivedProductPackEvent.records(new TopicPartition(productPackEventTopic, 0)).get(0), "Product Status Event not sent");
		assertEquals( Collections.emptyList(), failedProductPackEventRepository.findAll(), "Reprocessed event not deleted from db");
	}
}
