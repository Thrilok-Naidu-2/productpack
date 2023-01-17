package com.marksandspencer.extractor;

import com.marksandspencer.extractor.repository.FilteredProductPackEventRepository;
import com.marksandspencer.extractor.repository.ProductPackRepository;
import com.marksandspencer.test.utils.extensions.services.containers.KafkaContainerExtension;
import com.marksandspencer.test.utils.extensions.services.containers.MongoContainerExtension;
import com.marksandspencer.extractor.domain.persistence.DataIntegrityResult;
import com.marksandspencer.extractor.factory.DataIntegrityResultFactory;
import com.marksandspencer.extractor.kafka.Listener;
import com.marksandspencer.extractor.parser.KafkaMessageParser;
import com.marksandspencer.extractor.repository.DataIntegrityRepository;
import com.marksandspencer.utils.files.FileUtils;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;

@ExtendWith(SpringExtension.class)
@SpringBootTest
@ActiveProfiles("acceptanceTest")
@DirtiesContext
@TestPropertySource(properties = {"spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.mongo.embedded.EmbeddedMongoAutoConfiguration"})
public class MessageProcessingAcceptanceTest {

    private static final String FILE_NAME_PRODUCT_PACK = "sample-I0016.xml";

    private static final String FILE_NAME_LOCATION = "sample-I0006.xml";

    public static final String FILE_NAME_PRODUCT_PACK_MD_INTERFACE_MISSING = "sample-I0016-mdinterface-missing.xml";

    public static final String FILE_NAME_PRODUCT_PACK_DATE_RANGE_EXCEEDS_MAXIMUM = "sample-I0016-daterange-exceeds-maximum.xml";

    @Value("${kafka.topic}")
    private String topic;

    @Value("${kafka.timeout}")
    private int kafkaTimeout;

    @RegisterExtension
    public static final MongoContainerExtension MONGO_CONTAINER_RULE = new MongoContainerExtension();

    @RegisterExtension
    public static final KafkaContainerExtension KAFKA_CONTAINER_EXTENSION = new KafkaContainerExtension();

    @Autowired
    private KafkaMessageParser kafkaMessageParser;

    @Autowired
    private Listener productPackExtractor;

    @Autowired
    private DataIntegrityRepository dataIntegrityRepository;

    @Autowired
    private ProductPackRepository productPackRepository;

    @Autowired
    private FilteredProductPackEventRepository filteredProductPackEventRepository;

    private List<DataIntegrityResult> dataIntegrityResults = new ArrayList<>();


    @BeforeAll
    public static void setUpBeforeClass() {
        System.setProperty("appender", "logstashConsoleAppender");
        System.setProperty("elasticSearchUrl", "");
        System.setProperty("spring.data.mongodb.uri", MONGO_CONTAINER_RULE.getConnectionUrl());
        System.setProperty("kafka.bootstrap-server", KAFKA_CONTAINER_EXTENSION.getBootstrapServer());
    }

    @BeforeEach
    public void setUp() {
        KAFKA_CONTAINER_EXTENSION.createProducer();
    }

    @AfterEach
    public void tearDown() {
        final Set<String> ids = getUniqueSourceTransactionIdsFromMessages();

        for (String id : ids) {
            dataIntegrityRepository.deleteById(id);
        }
    }

    @Test
    public void shouldAddOneDataIntegrityResultsForProductPackFromKafkaMessage() throws InterruptedException {

        productPackRepository.saveAll(DataIntegrityResultFactory.createProductPackData());

        addMessageToKafkaFromFile(FILE_NAME_PRODUCT_PACK);

        getDataIntegrityResultsList();

        assertNumberOfRepositoryEntries(1);

        Assertions.assertEquals(51, dataIntegrityResults.get(0).getMissingProductPackEventsCount());

    }

    @Test
    public void shouldAddOneDataIntegrityResultsForFilteredProductPackFromKafkaMessage() throws InterruptedException {

        filteredProductPackEventRepository.save(DataIntegrityResultFactory.createProductPactFilteredData());

        addMessageToKafkaFromFile(FILE_NAME_PRODUCT_PACK);

        getDataIntegrityResultsList();

        assertNumberOfRepositoryEntries(1);

        Assertions.assertEquals(54, dataIntegrityResults.get(0).getMissingProductPackEventsCount());

    }

    @Test
    public void shouldAddOneDataIntegrityResultsForProductPackAndFilteredProductPackFromKafkaMessage() throws InterruptedException {

        productPackRepository.saveAll(DataIntegrityResultFactory.createProductPackData());

        filteredProductPackEventRepository.save(DataIntegrityResultFactory.createProductPactFilteredData());

        addMessageToKafkaFromFile(FILE_NAME_PRODUCT_PACK);

        getDataIntegrityResultsList();

        assertNumberOfRepositoryEntries(2);

        Assertions.assertEquals(50, dataIntegrityResults.get(0).getMissingProductPackEventsCount());

    }

    @Test
    public void shouldAddOneDataIntegrityResultsWithOutAnyFromKafkaMessage() throws InterruptedException {

        addMessageToKafkaFromFile(FILE_NAME_PRODUCT_PACK);

        getDataIntegrityResultsList();

        assertNumberOfRepositoryEntries(0);

        Assertions.assertEquals(55, dataIntegrityResults.get(0).getMissingProductPackEventsCount());

    }


    @Test
    public void shouldNotAddDataIntegrityResultsForLocationFromKafkaMessage() throws InterruptedException {
        addMessageToKafkaFromFile(FILE_NAME_LOCATION);

        getDataIntegrityResultsList();

        assertNumberOfRepositoryEntries(0);

        assertLocationData();
    }


    @Test
    public void shouldNotAddDataIntegrityResultsForMessageWithoutMdInterfaceFromKafkaMessage() throws InterruptedException {
        addMessageToKafkaFromFile(FILE_NAME_PRODUCT_PACK_MD_INTERFACE_MISSING);

        getDataIntegrityResultsList();

        assertNumberOfRepositoryEntries(0);
    }


    @Test
    public void shouldNotAddDataIntegrityResultsForMessageWithDateRangeExceedsMaximumFromKafkaMessage() throws InterruptedException {
        addMessageToKafkaFromFile(FILE_NAME_PRODUCT_PACK_DATE_RANGE_EXCEEDS_MAXIMUM);

        getDataIntegrityResultsList();

        assertNumberOfRepositoryEntries(0);
    }

    private void getDataIntegrityResultsList() {
        dataIntegrityResults = dataIntegrityRepository.findAll();
    }

    private void assertLocationData() {
        assertEquals(0, dataIntegrityResults.size());
    }


    private void assertNumberOfRepositoryEntries(final int expectedEntries) throws InterruptedException {
        assertThat(dataIntegrityResults.size()).isEqualTo(expectedEntries);
    }

    private void addMessageToKafkaFromFile(final String fileName) throws InterruptedException {
        final String fileContents = FileUtils.readFile(fileName);
        KAFKA_CONTAINER_EXTENSION.runProducer(topic, fileContents);
        productPackExtractor.getLatch().await(kafkaTimeout, TimeUnit.MILLISECONDS);
        productPackExtractor.resetLatch();
    }


    private Set<String> getUniqueSourceTransactionIdsFromMessages() {
        final List<DataIntegrityResult> results = dataIntegrityRepository.findAll();
        return results.stream().map(result -> result.getSourceTransactionId()).collect(Collectors.toSet());
    }

}
