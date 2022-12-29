package com.marksandspencer.extractor;

import com.marksandspencer.extractor.domain.persistence.DataIntegrityResult;
import com.marksandspencer.extractor.kafka.Listener;
import com.marksandspencer.extractor.repository.DataIntegrityRepository;
import com.marksandspencer.utils.files.FileUtils;
import io.confluent.ksql.api.client.Client;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.extension.ExtendWith;
import io.confluent.ksql.api.client.KsqlObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.ProducerFactory;
import org.springframework.kafka.test.EmbeddedKafkaBroker;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.kafka.test.utils.KafkaTestUtils;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@ExtendWith(SpringExtension.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@ActiveProfiles("integrationTest")
@EmbeddedKafka(topics = {"${kafka.topic}"}, partitions = 1, brokerProperties = { "listeners=PLAINTEXT://localhost:9092", "port=9092" })
@TestPropertySource(properties = {"kafka.bootstrap-server=${spring.embedded.kafka.brokers}"})
public class DownstreamIntegrationTest {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Value("${kafka.topic}")
    private String topic;

    @Value("${kafka.timeout}")
    private int kafkaTimeout;

    @Autowired
    private Listener listener;

    @Autowired
    private DataIntegrityRepository dataIntegrityRepository;

    @Autowired
    Client client;

    private static KafkaTemplate<DataIntegrityResult, String> template;

    private List<DataIntegrityResult> dataIntegrityResults;

    private static final String PRODUCTPACK_EVENTS_MANIFEST = "sample-i0882-i16.xml";

    private static final String PRODUCTPACK_EVENTS_MISSING_MANIFEST = "sample-i0882-i16_missing.xml";

    @Autowired
    private EmbeddedKafkaBroker embeddedKafka;

    private KafkaTemplate<DataIntegrityResult, String> buildKafkaTemplate() {
        Map<String, Object> senderProps = KafkaTestUtils.producerProps(embeddedKafka);
        ProducerFactory<DataIntegrityResult, String> pf = new DefaultKafkaProducerFactory<>(senderProps);
        return new KafkaTemplate<>(pf);
    }

    @BeforeAll
    public void setUpData() throws Exception {

        List<KsqlObject> rows = Arrays.asList(
                new KsqlObject().put("ID", "1").put("IDOC", "0000004278072246").put("PRODUCTID", "000000021124272001").put("PACKID", "000000021124272001DIS"),
                new KsqlObject().put("ID", "2").put("IDOC", "0000004278072379").put("PRODUCTID", "000000021124274001").put("PACKID", "000000021124274001I01"),
                new KsqlObject().put("ID", "4").put("IDOC", "0000004278072246").put("PRODUCTID", "000000021124272005").put("PACKID", "000000021124272005I01"),
                new KsqlObject().put("ID", "5").put("IDOC", "0000004278072379").put("PRODUCTID", "000000021124274006").put("PACKID", "000000021124274006DIS"),
                new KsqlObject().put("ID", "6").put("IDOC", "0000004278072380").put("PRODUCTID", "000000020005656004").put("PACKID", "000000020005656004I01"));
        insert(rows);
        Thread.sleep(5000);
    }

    @BeforeEach
    public void setUp() {
        template = buildKafkaTemplate();
        template.setDefaultTopic(topic);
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
        assertEquals(3, dataIntegrityResults.get(0).getMissingProductPackEvents().size());
        Map<String,List<String>> resultArray = new HashMap<>();
        resultArray.put("0000004278072379", Collections.singletonList("000000021124274002"));
        resultArray.put("0000004278072290", Collections.singletonList("000000021124279001"));
        List<String> missingValues = new ArrayList<>();
        missingValues.add("000000021124288001");
        missingValues.add("000000021124288002");
        resultArray.put("0000004278072288", missingValues);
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

    private void insert(Collection<KsqlObject> rows) {

        CompletableFuture.allOf(
                rows.stream()
                        .map(row -> client.insertInto("PRODUCTPACK_FULL_DOC_EVENTS_STREAM", row)).toArray(CompletableFuture[]::new)
        ).join();
    }

    @AfterEach
    public void tearDownTestData() {
        dataIntegrityRepository.deleteAll();
    }
}
