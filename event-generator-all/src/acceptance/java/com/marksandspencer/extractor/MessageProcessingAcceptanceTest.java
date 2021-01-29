package com.marksandspencer.extractor;

import com.fasterxml.jackson.databind.JsonNode;
import com.marksandspencer.extensions.KafkaContainerExtension;
import com.marksandspencer.extensions.MongoContainerExtension;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.marksandspencer.extractor.domain.kafka.EventInput;
import com.marksandspencer.extractor.domain.kafka.EventOutput;
import com.marksandspencer.extractor.factory.events.ProductPackOutputEventFactory;
import com.marksandspencer.extractor.kafka.Listener;
import com.marksandspencer.extractor.parser.InputEventParser;
import com.marksandspencer.extractor.parser.KafkaMessageParser;
import com.marksandspencer.utils.files.FileUtils;
import org.apache.kafka.clients.consumer.Consumer;

import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.common.TopicPartition;
import org.json.JSONException;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.extension.RegisterExtension;

import org.skyscreamer.jsonassert.JSONAssert;
import org.skyscreamer.jsonassert.JSONCompareMode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;

import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringExtension;


import java.io.IOException;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.TimeUnit;

import static com.marksandspencer.utils.json.util.JsonUtil.getJsonNodeFromObject;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.junit.Assert.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;


@SpringBootTest(webEnvironment = RANDOM_PORT)
@DirtiesContext
@ExtendWith(SpringExtension.class)
@TestPropertySource(properties = {"spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.mongo.embedded.EmbeddedMongoAutoConfiguration"})
public class MessageProcessingAcceptanceTest  {

    private static final String SAMPLE_INPUT_EVENT = "input-event-sample.json";

    private static final String ID = "8260080C7E0000003A2B022C0100296E5A10046B764F4FF50D483E9366C1640CB5F9D2463C5F6964003C303030303030303030303231313234353338000004";

    private static final String EXPECTED_PACK_ID = "000000020026058002DIS";

    private static final String EXPECTED_IDOC_NO = "0000001973169098";

    private static final String SCHEMA_ERROR = "OutputEvent format mismatch";

    private static final String OUTPUT_EVENT_SCHEMA = "output-event-schema.json";

    private static final String OUTPUT_EVENT_SAMPLE = "output-event-sample.json";



    @RegisterExtension
    public static final MongoContainerExtension MONGO_CONTAINER_RULE = new MongoContainerExtension();

    @RegisterExtension
    public static final KafkaContainerExtension KAFKA_CONTAINER_EXTENSION = new KafkaContainerExtension();

    @Value("${kafka.topic}")
    private String topic;

    @Value("${kafka.timeout}")
    private int kafkaTimeout;

    @Value("${kafka.statusEvent.topic}")
    private String productPackOutputEventTopic;

    @Autowired
    private KafkaMessageParser kafkaMessageParser;

    @Autowired
    private Listener productPackListener;

    @Autowired
    private InputEventParser inputEventParser;


    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private final List<EventInput> messages = new ArrayList<>();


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
    }

    @Test
    public void shouldSendProductPackEvent() throws Exception {

        Consumer<String, String> consumer = KAFKA_CONTAINER_EXTENSION.createConsumer();
        consumer.subscribe(Collections.singletonList(productPackOutputEventTopic));

        final String packInputEvent = FileUtils.readFile(SAMPLE_INPUT_EVENT);
        System.out.println("packInputEvent----------------------------" + packInputEvent);
        putMessageOnKafka(topic, packInputEvent);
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

    private void putMessageOnKafka(final String topic, final String message) throws Exception {
        Thread.sleep(5000);
        KAFKA_CONTAINER_EXTENSION.runProducer(topic, message);
    }


    private void pollKafkaTopicAndAssertEventData(final ConsumerRecords<String, String> receivedProductPackEvent) throws InterruptedException, IOException {
        //Assert event is sent when the new message is received
        System.out.println("Inside pollKafkaTopicAndAssertEventData---------------------------");
        assertNotNull(receivedProductPackEvent.records(new TopicPartition(productPackOutputEventTopic, 0)).get(0), "Productpack Status Event not sent");
        EventOutput eventOutput = new ObjectMapper().readValue(receivedProductPackEvent.records(new TopicPartition(productPackOutputEventTopic, 0)).get(0).value(), EventOutput.class);
        assertStatusEventData(eventOutput);

    }

    private void assertStatusEventData(EventOutput eventOutput) {

        System.out.println("Inside assertStatusEventData---------------------------");
        testOutputEventSchema(eventOutput);
        assertEquals(ID, eventOutput.getId());
        assertNotNull(eventOutput.getData());
        assertEquals(EXPECTED_PACK_ID, eventOutput.getData().getPackID());
        assertEquals(EXPECTED_IDOC_NO, eventOutput.getIdoc());
    }

    private void testOutputEventSchema(EventOutput eventOutput) {

        System.out.println("Inside testOutputEventSchema---------------------------");
        System.out.println("eventOutput---------------------------" + eventOutput);

        final JsonNode eventOutputJson = getJsonNodeFromObject(eventOutput);
        System.out.println("eventOutput  Json---------------------------" + eventOutputJson);
        EventOutput expectedEventOutput = ProductPackOutputEventFactory.buildOutputEvent();
        expectedEventOutput.setTime(eventOutput.getTime());
        final JsonNode expectedEventOutputJson = getJsonNodeFromObject(expectedEventOutput);
        //final JsonNode expectedEventOutputJson = FileUtils.getJsonFromFile(OUTPUT_EVENT_SAMPLE);
        //final JsonNode expectedEventOutputJson = FileUtils.get
        //final String packInputEvent = FileUtils.readFile(SAMPLE_INPUT_EVENT);
        System.out.println("expectedEventOutput  Json---------------------------" + expectedEventOutputJson);


        try {
            assertThat(SCHEMA_ERROR, eventOutputJson.toString(), matchesJsonSchemaInClasspath(OUTPUT_EVENT_SCHEMA));
            System.out.println("inside try---------------------------");
            JSONAssert.assertEquals(expectedEventOutputJson.toString(), eventOutputJson.toString(), JSONCompareMode.NON_EXTENSIBLE);
        } catch (JSONException e) {
            e.printStackTrace();
        }

    }
}
