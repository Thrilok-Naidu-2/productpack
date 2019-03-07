package com.marksandspencer.extractor;

import com.marksandspencer.extractor.domain.kafka.I0016Message;
import com.marksandspencer.extractor.domain.persistence.ProductPack;
import com.marksandspencer.extractor.kafka.Listener;
import com.marksandspencer.extractor.parser.KafkaMessageParser;
import com.marksandspencer.extractor.repository.ProductPackRepository;
import com.marksandspencer.utils.files.FileUtils;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.test.EmbeddedKafkaBroker;
import org.springframework.kafka.test.utils.KafkaTestUtils;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.context.TestPropertySource;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.kafka.core.ProducerFactory;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertFalse;

import static com.marksandspencer.helper.product.ParserUtils.isArticleCategoryToProcess;

@ExtendWith(SpringExtension.class)
@SpringBootTest
@DirtiesContext
@EmbeddedKafka(topics = {"sample-topic"})
@ActiveProfiles("acceptanceTest")
@TestPropertySource(properties = {"kafka.bootstrap-server=${spring.embedded.kafka.brokers}"})
public class MessageProcessingAcceptanceTest {

    private static final String FILE_NAME_PRODUCT = "sample-product.xml";

    private static final String FILE_NAME_PRODUCT_UPDATED = "sample-product-updated.xml";

    private static final String FILE_NAME_PRODUCT_OUTDATED = "sample-product-outdated.xml";

    private static final String FILE_NAME_PRODUCT_08_STATUS = "sample-product-08-status.xml";

    private static final String FILE_NAME_PRODUCT_DELETE_UPC = "sample-product-delete-upc.xml";

    @Value("${kafka.topic}")
    private String topic;

    @Value("${kafka.timeout}")
    private int kafkaTimeout;

    @Autowired
    private ProductPackRepository productPackRepository;

    @Autowired
    private KafkaMessageParser kafkaMessageParser;

    @Autowired
    private Listener productExtractor;

    @Autowired
    private EmbeddedKafkaBroker embeddedKafka;

    private static KafkaTemplate<ProductPack, String> template;

    private final List<ProductMessage> messages = new ArrayList<>();

    private final List<ProductMessage> messagesPack = new ArrayList<>();

    private final List<ProductPack> productPacks = new ArrayList<>();

    private KafkaTemplate<ProductPack, String> buildKafkaTemplate() {
        Map<String, Object> senderProps = KafkaTestUtils.producerProps(embeddedKafka);
        ProducerFactory<ProductPack, String> pf = new DefaultKafkaProducerFactory<>(senderProps);
        return new KafkaTemplate<>(pf);
    }

    @BeforeAll
    public static void beforeAll() {
        System.setProperty("appender", "logstashConsoleAppender");
        System.setProperty("elasticSearchUrl", "");
    }

    @BeforeEach
    public void setUp() {
        this.template = buildKafkaTemplate();
        this.template.setDefaultTopic(topic);
    }

    @AfterEach
    public void tearDown() {
        final Set<String> ids = getUniqueProductIdsFromMessages();

        for (String id : ids) {
//            System.out.println("id to be deleted is :" + id);
            productPackRepository.deleteByProductId(id);
        }
    }

    @Test
    public void shouldAddProductPackFromKafkaMessage() throws InterruptedException {
        addMessageFromFile(FILE_NAME_PRODUCT);

        processMessagesIntoProductPacks();

        assertNumberOfRepositoryUpdatesForPack(1);
    }

    @Test
    public void shouldUpdateProductPackFromKafkaMessage() throws InterruptedException {
        addMessageFromFile(FILE_NAME_PRODUCT);
        addMessageFromFile(FILE_NAME_PRODUCT_UPDATED);

        processMessagesIntoProductPacks();

        assertNumberOfRepositoryUpdatesForPack(2);
    }

    @Test
    public void shouldDeleteProductPackWhenStatusIsDeleted() throws InterruptedException {
        addMessageFromFile(FILE_NAME_PRODUCT);
        addMessageFromFile(FILE_NAME_PRODUCT_08_STATUS);

        processMessagesIntoProductPacks();

        assertNumberOfRepositoryDeletionsForPack(1);
    }

    @Test
    public void shouldDeleteProductPackWhenUpcIsRemoved() throws InterruptedException {
        addMessageFromFile(FILE_NAME_PRODUCT);

        addMessageFromFile(FILE_NAME_PRODUCT_DELETE_UPC);

        processMessagesIntoProductPacks();

        assertNumberOfRepositoryDeletionsForPack(1);
    }

    @Test
    public void shouldNotUpdateProductPackWhenUpcIsRemoved() throws InterruptedException {
        addMessageFromFile(FILE_NAME_PRODUCT_DELETE_UPC);

        processMessagesIntoProductPacks();

        assertNumberOfRepositoryUpdatesForPack(0);
    }

    @Test
    public void shouldNotUpdateOutdatedProductPackFromKafkaMessage() throws InterruptedException {
        addMessageFromFile(FILE_NAME_PRODUCT);
        addMessageFromFile(FILE_NAME_PRODUCT_OUTDATED);

        processMessagesIntoProductPacks();

        assertNumberOfRepositoryUpdatesForPack(1);
    }

    private void assertNumberOfRepositoryUpdatesForPack(final int expectedUpdates) throws InterruptedException {
        final Set<Integer> differingAttributes = getDifferingAttributeInProductPacks();
        assertEquals(differingAttributes.size(), expectedUpdates);
    }

    private void assertNumberOfRepositoryDeletionsForPack(final int expectedDeletions) throws InterruptedException {
        final Set<Integer> differingAttributes = getDifferingAttributeInProductPacks();
        final int deletions = productPacks.size() - differingAttributes.size();
        assertEquals(deletions, expectedDeletions);
    }

    private void addMessageFromFile(final String fileName) {
        final ProductMessage message = buildProductMessageFromFile(fileName);
        messagesPack.add(message);
    }

    private ProductMessage buildProductMessageFromFile(final String fileName) {
        final String fileContents = FileUtils.readFile(fileName);
        final I0016Message i0016Message = getI0016FromMessage(fileContents);
        final List<String> productIds = getProductIdsFromArticles(i0016Message.getPayload().getArticleHeader().getArticle());
        return new ProductMessage(productIds, fileContents);
    }

    private I0016Message getI0016FromMessage(final String message) {
        return (I0016Message) kafkaMessageParser.unmarshal(message);
    }

    private List<String> getProductIdsFromArticles(final List<I0016Message.Article> articles) {
        return articles.stream()
                .filter(article -> isArticleCategoryToProcess(article.getArticleCategory()))
                .map(article -> article.getArticleNo())
                .collect(Collectors.toList());
    }

    private void processMessagesIntoProductPacks() throws InterruptedException {
        for (final ProductMessage message : messagesPack) {
            putMessageOnKafka(message.getMessage());
            productPacks.addAll(findProductPacksInRepositoryByMessage(message));
        }
    }


    private List<ProductPack> findProductPacksInRepositoryByMessage(final ProductMessage message) {
        return message.getProductIds().stream().map(productId -> findByProductPackByProductId(productId)).collect(Collectors.toList());
    }

    private void putMessageOnKafka(final String message) throws InterruptedException {
        template.send(topic, message);
        productExtractor.getLatch().await(kafkaTimeout, TimeUnit.MILLISECONDS);
        productExtractor.resetLatch();
    }

    private ProductPack findByProductPackByProductId(final String productId) {
        return productPackRepository.findFirstByProductId(productId);
    }

    private Set<Integer> getDifferingAttributeInProductPacks() {
        return productPacks.stream()
                .filter(productPack -> productPack != null)
                .map(productPack -> productPack.getQuantityUnits())
                .collect(Collectors.toSet());
    }

    private Set<String> getUniqueProductIdsFromMessages() {
        final Set<String> ids = new HashSet<>();
        for (ProductMessage message : messagesPack) {
            ids.addAll(message.getProductIds());
        }
        return ids;
    }

    private void assertTimeBetween(Instant time, Instant startTime, Instant endTime) {
        assertNotNull(time);
        assertFalse(time.isBefore(startTime));
        assertFalse(time.isAfter(endTime));
    }

    private class ProductMessage {

        private final List<String> productIds;

        private final String message;

        public ProductMessage(final List<String> productIds, final String message) {
            this.productIds = productIds;
            this.message = message;
        }

        public List<String> getProductIds() {
            return productIds;
        }

        public String getMessage() {
            return message;
        }

    }
}
