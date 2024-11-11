package com.marksandspencer.extractor;

import com.marksandspencer.extractor.domain.persistence.DataIntegrityResult;
import com.marksandspencer.extractor.extensions.services.containers.KsqlContainerExtension;
import com.marksandspencer.extractor.extensions.services.containers.MongoContainerExtension;
import com.marksandspencer.extractor.kafka.Listener;
import com.marksandspencer.extractor.repository.DataIntegrityRepository;
//import com.marksandspencer.test.utils.extensions.services.containers.KsqlContainerExtension;
//import com.marksandspencer.test.utils.extensions.services.containers.MongoContainerExtension;
import com.marksandspencer.test.utils.extensions.utils.TestKsqlDbConfig;
import com.marksandspencer.utils.files.FileUtils;
import io.confluent.ksql.api.client.Client;
import io.confluent.ksql.api.client.ClientOptions;
import io.confluent.ksql.api.client.KsqlObject;
import org.awaitility.Awaitility;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.ProducerFactory;
import org.springframework.kafka.test.EmbeddedKafkaBroker;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.kafka.test.utils.KafkaTestUtils;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@ExtendWith(SpringExtension.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@ActiveProfiles("integrationTest")
@EmbeddedKafka(topics = {"${kafka.topic}"}, partitions = 1, brokerProperties = { "listeners=PLAINTEXT://localhost:9092", "port=9092" })
@TestPropertySource(properties = {
        "spring.kafka.bootstrap-servers=${spring.embedded.kafka.brokers}"
//        "spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.mongo.embedded.EmbeddedMongoAutoConfiguration"
//        "spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.mongo.MongoAutoConfiguration",
//        "spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.mongo.MongoDataAutoConfiguration"
})
@Import({TestKsqlDbConfig.class})
public class DownstreamAcceptanceTest {

    private static final String CREATE_PRODUCTPACK_STREAM = "CREATE STREAM PRODUCTPACK_FULL_DOC_EVENTS_STREAM (ROWKEY STRING KEY, ID STRING , PRODUCTPACKID STRING) WITH (KAFKA_TOPIC='gts-es-ds-a2030-product_pack-full_doc_events', VALUE_FORMAT='JSON', PARTITIONS=2);";

    @Value("${kafka.topic}")
    private String topic;

    @Value("${kafka.timeout:600000}")
    private int kafkaTimeout;

    @Autowired
    private Listener listener;

    @Autowired
    private DataIntegrityRepository dataIntegrityRepository;

    private KafkaTemplate<DataIntegrityResult, String> template;

    private List<DataIntegrityResult> dataIntegrityResults;

    private static final String ID = "ID";

    private static final String IDOC = "IDOC";

    private static final String PRODUCTID = "PRODUCTID";

    private static final String PACKID = "PACKID";

    private static final String ROWKEY = "ROWKEY";

    private static final String PRODUCTPACK_EVENTS_MANIFEST = "sample-i0882-i16.xml";

    private static final String PRODUCTPACK_EVENTS_MISSING_MANIFEST = "sample-i0882-i16_missing.xml";

    private ClientOptions clientOptions;

    @Autowired
    private Client client;

    @Autowired
    private EmbeddedKafkaBroker embeddedKafka;

    @RegisterExtension
    public static final MongoContainerExtension MONGO_CONTAINER_RULE = new MongoContainerExtension();

//    static {
//        System.setProperty("spring.data.mongodb.uri", MONGO_CONTAINER_RULE.getConnectionUrl());
//    }

    @RegisterExtension
    public static final KsqlContainerExtension ksqlContainerExtension = new KsqlContainerExtension();

    private KafkaTemplate<DataIntegrityResult, String> buildKafkaTemplate() {
        Map<String, Object> senderProps = KafkaTestUtils.producerProps(embeddedKafka);
        ProducerFactory<DataIntegrityResult, String> pf = new DefaultKafkaProducerFactory<>(senderProps);
        return new KafkaTemplate<>(pf);
    }

//    @DynamicPropertySource
//    static void setMongoDbProperties(DynamicPropertyRegistry registry) {
//        registry.add("spring.data.mongo.uri", MONGO_CONTAINER_RULE::getConnectionUrl);
//    }

    @BeforeAll
    public void doFirst() throws ExecutionException, InterruptedException {
        Awaitility.await().until(() -> MONGO_CONTAINER_RULE.getConnectionUrl() != null);
        System.out.println(MONGO_CONTAINER_RULE.getConnectionUrl());
        System.setProperty("spring.data.mongodb.uri", MONGO_CONTAINER_RULE.getConnectionUrl());
//        System.setProperty("spring.data.mongodb.uri", "mongodb://npipe:////./pipe/docker_engine:27017/regDB?journal=true");
//        System.setProperty("spring.data.mongodb.uri", ksqlContainerExtension.getConnectionUrl());
        setUpKsqlStream();
        setUpStreamData();
    }

    public void setUpStreamData() throws InterruptedException {

        List<KsqlObject> rows = Arrays.asList(
//                new KsqlObject().put(ROWKEY, "1").put(ID, "1").put(IDOC, "0000004278072246").put(PRODUCTID, "000000021124272001").put(PACKID, "000000021124272001DIS"),
//                new KsqlObject().put(ROWKEY, "2").put(ID, "2").put(IDOC, "0000004278072379").put(PRODUCTID, "000000021124274001").put(PACKID, "000000021124274001I01"),
//                new KsqlObject().put(ROWKEY, "3").put(ID, "3").put(IDOC, "0000004278072246").put(PRODUCTID, "000000021124272005").put(PACKID, "000000021124272005I01"),
//                new KsqlObject().put(ROWKEY, "4").put(ID, "4").put(IDOC, "0000004291030533").put(PRODUCTID, "000000000060600653").put(PACKID, "000000000060600653DIS"),
//                new KsqlObject().put(ROWKEY, "5").put(ID, "5").put(IDOC, "0000004278072380").put(PRODUCTID, "000000020005656004").put(PACKID, "000000020005656004I01"))
                new KsqlObject().put(ROWKEY, "1").put(ID, "1").put(IDOC, "0000004278072246").put(PACKID, "000000021124272001DIS"),
                new KsqlObject().put(ROWKEY, "2").put(ID, "2").put(IDOC, "0000004278072379").put(PACKID, "000000021124274001I01"),
                new KsqlObject().put(ROWKEY, "3").put(ID, "3").put(IDOC, "0000004278072246").put(PACKID, "000000021124272005I01"),
                new KsqlObject().put(ROWKEY, "4").put(ID, "4").put(IDOC, "0000004291030533").put(PACKID, "000000000060600653DIS"),
                new KsqlObject().put(ROWKEY, "5").put(ID, "5").put(IDOC, "0000004278072380").put(PACKID, "000000020005656004I01"));
        insert(rows);
        Thread.sleep(5000);
    }



    private void setUpKsqlStream() {
        clientOptions = ksqlContainerExtension.getClientOptions();
        client = Client.create(clientOptions);
        final Map<String, Object> properties = Collections.singletonMap("auto.offset.reset", "earliest");
        client.executeStatement(CREATE_PRODUCTPACK_STREAM, properties).join();
    }

    @BeforeEach
    public void setUp() {
        template = buildKafkaTemplate();
        template.setDefaultTopic(topic);
        dataIntegrityRepository.deleteAll();
    }


    @Test
    public void shouldTestNoMissingProductPackEvents() throws Exception {
        Thread.sleep(5000);
        addManifestMessageToKafkaFromFile(PRODUCTPACK_EVENTS_MANIFEST);
        dataIntegrityResults = dataIntegrityRepository.findAll();
        assertEquals(0, dataIntegrityResults.get(0).getMissingProductPackEvents().size());
    }

    @Test
    public void shouldTestMissingProductPackEvents() throws Exception {
        Thread.sleep(5000);
        addManifestMessageToKafkaFromFile(PRODUCTPACK_EVENTS_MISSING_MANIFEST);
        dataIntegrityResults = dataIntegrityRepository.findAll();
        assertEquals(1, dataIntegrityResults.get(0).getMissingProductPackEvents().size());
        List<String> resultArray = new ArrayList<>();
        resultArray.add("000000021124274002");
        assertEquals(resultArray, (dataIntegrityResults.get(0).getMissingProductPackEvents()));
    }

    private void addManifestMessageToKafkaFromFile(final String fileName) throws Exception {
        String fileContents = FileUtils.readFile(fileName);
        Instant currenttime = Instant.now();
        Instant startTime = currenttime.minus(2, ChronoUnit.MINUTES);
        Instant endTime = currenttime.plus(2, ChronoUnit.MINUTES);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss").withZone(ZoneId.ofOffset("UTC", ZoneOffset.UTC));
        fileContents = fileContents.replaceFirst("<STATIM>29.08.2022 00:00:12</STATIM>", "<STATIM>" + formatter.format(startTime) + "</STATIM>");
        fileContents = fileContents.replaceFirst("<ENDTIM>29.08.2022 01:00:14</ENDTIM>", "<ENDTIM>" + formatter.format(endTime) + "</ENDTIM>");
        Thread.sleep(2000);
        template.send(topic, fileContents);
        listener.getLatch().await(10000, TimeUnit.MILLISECONDS);
        listener.resetLatch();
    }

    private CompletableFuture<Void> insert(Collection<KsqlObject> rows) {

        return CompletableFuture.allOf(
                rows.stream()
                        .map(row -> client.insertInto("PRODUCTPACK_FULL_DOC_EVENTS_STREAM", row))
                        .toArray(CompletableFuture[]::new)
        );
    }

}
