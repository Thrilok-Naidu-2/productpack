package com.marksandspencer.extractor;

import com.marksandspencer.extractor.domain.persistence.DataIntegrityResult;
import com.marksandspencer.extractor.domain.persistence.Product;
import com.marksandspencer.extractor.domain.persistence.ProductPack;
import com.marksandspencer.extractor.kafka.Listener;
import com.marksandspencer.extractor.repository.DataIntegrityRepository;
import com.marksandspencer.extractor.repository.ProductPackRepository;
import com.marksandspencer.extractor.repository.ProductRepository;
import com.marksandspencer.test.utils.extensions.services.containers.KsqlContainerExtension;
import com.marksandspencer.test.utils.extensions.services.containers.MongoContainerExtension;
import com.marksandspencer.test.utils.extensions.utils.TestKsqlDbConfig;
import com.marksandspencer.utils.files.FileUtils;
import io.confluent.ksql.api.client.Client;
import io.confluent.ksql.api.client.ClientOptions;
import io.confluent.ksql.api.client.KsqlObject;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;

@ExtendWith(SpringExtension.class)
@SpringBootTest
@ActiveProfiles("acceptanceTest")
@EmbeddedKafka(topics = {"${kafka.topic}"}, partitions = 1, brokerProperties = {"listeners=PLAINTEXT://localhost:9092", "port=9092"})
@TestPropertySource(properties = {"spring.kafka.bootstrap-servers=${spring.embedded.kafka.brokers}"})
@Import({TestKsqlDbConfig.class})
public class DownstreamAcceptanceTest {


    private static final String CREATE_PRODUCT_PACK_STREAM = "CREATE STREAM PRODUCTPACK_FULL_DOC_EVENTS_STREAM (ROWKEY STRING KEY, ID STRING , PRODUCTID STRING, PACKID STRING, IDOC STRING) WITH (KAFKA_TOPIC='gts-es-ds-a2030-product_pack-full_doc_events', VALUE_FORMAT='JSON', PARTITIONS=2);";

    @Value("${kafka.topic}")
    private String topic;

    @Value("${kafka.timeout:600000}")
    private int kafkaTimeout;

    @Autowired
    private Listener listener;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private ProductPackRepository productPackRepository;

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

    private static final String PRODUCTPACK_EVENTS_MISSING_MANIFEST1 = "sample-i0882-i16-packDetailsMissing.xml";

    private static final String PRODUCTPACK_EVENTS_MISSING_MANIFEST = "sample-i0882-i16_missing.xml";

    private static final Logger logger = LoggerFactory.getLogger(DownstreamAcceptanceTest.class);

    private static Client client;

    @Autowired
    private EmbeddedKafkaBroker embeddedKafka;

    @RegisterExtension
    public static final MongoContainerExtension MONGO_CONTAINER_RULE = new MongoContainerExtension();


    @RegisterExtension
    public static final KsqlContainerExtension ksqlContainerExtension = new KsqlContainerExtension();

    private KafkaTemplate<DataIntegrityResult, String> buildKafkaTemplate() {
        Map<String, Object> senderProps = KafkaTestUtils.producerProps(embeddedKafka);
        ProducerFactory<DataIntegrityResult, String> pf = new DefaultKafkaProducerFactory<>(senderProps);
        return new KafkaTemplate<>(pf);
    }

    @BeforeAll
    public static void doFirst() throws ExecutionException, InterruptedException {
        System.setProperty("spring.data.mongodb.uri", MONGO_CONTAINER_RULE.getConnectionUrl());
        setUpKsqlStream();
    }

    void setUpDb() {
        // Stream Data
        saveProductPack("000000021124272001DIS", "000000021124272001", "0000004278072246");
        saveProductPack("000000021124274001I01", "000000021124274001", "0000004278072379");
        saveProductPack("000000021124272005I01", "000000021124272005", "0000004278072246");
        saveProductPack("000000000060600653DIS", "000000000060600653", "0000004291030533");
        saveProductPack("000000020005656004I01", "000000020005656004", "0000004278072380");

        // Stream Data 1
        saveProductPack("000000021045472021DIS", "000000021045472021", "0000005102755953");
        saveProductPack("000000020100731002DIS", "000000020100731002", "0000005244871032");
        saveProductPack(null, "000000000060009897", "0000004297474498");
        saveProductPack("000000000060600653DIS", "000000000060600653", "0000004291030544");

        // Stream Data
        saveProduct("000000021124272001", List.of("000000021124272001DIS"));
        saveProduct("000000021124274001", List.of("000000021124274001I01"));
        saveProduct("000000021124272005", List.of("000000021124272005I01"));
        saveProduct("000000000060600653", List.of("000000000060600653DIS"));
        saveProduct("000000020005656004", List.of("000000020005656004I01"));

        // Stream Data 1
        saveProduct("000000021045472021", List.of("000000021045472021DIS"));
        saveProduct("000000020100731002", List.of("000000020100731002DIS"));
        saveProduct("000000000060009897", new ArrayList<>());
        saveProduct("000000000060600653", List.of("000000000060600653DIS"));
    }

    void saveProductPack(String packId, String productId, String iDoc) {
        ProductPack productPack = new ProductPack();
        productPack.setPackId(packId);
        productPack.setProductId(productId);
        productPack.setSourceTransactionId(iDoc);

        productPackRepository.save(productPack);
    }

    void saveProduct(String productId, List<String> packIdList) {
        Product product = new Product();
        product.setProductId(productId);
        List<Product.Pack> packs = new ArrayList<>();
        for (String packId : packIdList) {
            Product.Pack pack = new Product.Pack();
            pack.setPackID(packId);
            packs.add(pack);
        }
        product.setPack(packs);

        productRepository.save(product);
    }

    private static void setUpStreamData() throws InterruptedException {

        List<KsqlObject> rows = Arrays.asList(
                new KsqlObject().put(ROWKEY, "1").put(ID, "1").put(IDOC, "0000004278072246").put(PRODUCTID, "000000021124272001").put(PACKID, "000000021124272001DIS"),
                new KsqlObject().put(ROWKEY, "2").put(ID, "2").put(IDOC, "0000004278072379").put(PRODUCTID, "000000021124274001").put(PACKID, "000000021124274001I01"),
                new KsqlObject().put(ROWKEY, "3").put(ID, "3").put(IDOC, "0000004278072246").put(PRODUCTID, "000000021124272005").put(PACKID, "000000021124272005I01"),
                new KsqlObject().put(ROWKEY, "4").put(ID, "4").put(IDOC, "0000004291030533").put(PRODUCTID, "000000000060600653").put(PACKID, "000000000060600653DIS"),
                new KsqlObject().put(ROWKEY, "5").put(ID, "5").put(IDOC, "0000004278072380").put(PRODUCTID, "000000020005656004").put(PACKID, "000000020005656004I01"));
        insert(rows);
    }

    public static void setUpStreamData1() throws InterruptedException {
        List<KsqlObject> rows = Arrays.asList(
                new KsqlObject().put(ROWKEY, "1").put(ID, "1").put(IDOC, "0000005102755953").put(PRODUCTID, "000000021045472021").put(PACKID, "000000021045472021DIS"),
                new KsqlObject().put(ROWKEY, "2").put(ID, "2").put(IDOC, "0000005244871032").put(PRODUCTID, "000000020100731002").put(PACKID, "000000020100731002DIS"),
                new KsqlObject().put(ROWKEY, "3").put(ID, "3").put(IDOC, "0000004297474498").put(PRODUCTID, "000000000060009897"),
                new KsqlObject().put(ROWKEY, "4").put(ID, "4").put(IDOC, "0000004291030544").put(PRODUCTID, "000000000060600653").put(PACKID, "000000000060600653DIS"));
        insert(rows);
        Thread.sleep(4000);
    }

    private static void setUpKsqlStream() {
        ClientOptions clientOptions = ksqlContainerExtension.getClientOptions();
        client = Client.create(clientOptions);
        final Map<String, Object> properties = Collections.singletonMap("auto.offset.reset", "earliest");
        client.executeStatement(CREATE_PRODUCT_PACK_STREAM, properties).join();
    }

    @BeforeEach
    public void setUp() {
        template = buildKafkaTemplate();
        template.setDefaultTopic(topic);
        dataIntegrityRepository.deleteAll();
    }


    @Test
    public void shouldTestNoMissingProductPackEvents() throws Exception {
        setUpDb();
        setUpStreamData();
        Thread.sleep(5000);
        addManifestMessageToKafkaFromFile(PRODUCTPACK_EVENTS_MANIFEST);
        dataIntegrityResults = dataIntegrityRepository.findAll();
        assertEquals(0, dataIntegrityResults.get(0).getMissingProductPackEvents().size());
    }

    @Test
    public void shouldTestMissingProductPackEvents() throws Exception {
        setUpStreamData();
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

    @Test
    public void shouldTestTrueMissingPackEvents() throws Exception {
        setUpStreamData1();
        Thread.sleep(4000);
        addManifestMessageToKafkaFromFile(PRODUCTPACK_EVENTS_MISSING_MANIFEST1);
        dataIntegrityResults = dataIntegrityRepository.findAll();
        assertEquals(2, dataIntegrityResults.get(0).getMissingProductPackEvents().size());
    }

    private static void insert(Collection<KsqlObject> rows) {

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
