package com.marksandspencer.extractor;

import com.marksandspencer.extractor.domain.persistence.FilteredProductPack;
import com.marksandspencer.extractor.repository.FilteredProductPackRepository;
import com.marksandspencer.helper.product.ParserUtils;
import com.marksandspencer.test.utils.extensions.services.containers.KafkaContainerExtension;
import com.marksandspencer.test.utils.extensions.services.containers.MongoContainerExtension;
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
import org.junit.jupiter.api.extension.RegisterExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import static com.marksandspencer.helper.product.ParserUtils.isArticleCategoryToProcess;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@ExtendWith(SpringExtension.class)
@SpringBootTest
@DirtiesContext
@TestPropertySource(properties = {"spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.mongo.embedded.EmbeddedMongoAutoConfiguration"})
public class MessageProcessingAcceptanceTest {

    private static final String FILE_NAME_PRODUCT = "sample-product.xml";

    private static final String FILE_NAME_PRODUCT_UPDATED = "sample-product-updated.xml";

    private static final String FILE_NAME_PRODUCT_OUTDATED = "sample-product-outdated.xml";

    private static final String FILE_NAME_PRODUCT_08_STATUS = "sample-product-08-status.xml";

    private static final String FILE_NAME_PRODUCT_DELETE_UPC = "sample-product-delete-upc.xml";

    private static final String FILE_NAME_PRODUCT_BARCODE_TYPE_ZF = "sample-product-barcodeType-zf.xml";

    private static final String FILE_NAME_SAMPLE_FILTERED_ARTICLE = "sample-product-filtered-collection.xml";

    @RegisterExtension
    public static final MongoContainerExtension MONGO_CONTAINER_RULE = new MongoContainerExtension();

    @RegisterExtension
    public static final KafkaContainerExtension KAFKA_CONTAINER_EXTENSION = new KafkaContainerExtension();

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
    FilteredProductPackRepository filteredProductPackRepository;

    private final FilteredProductPack.FilteredIdWithReason filteredIdWithReason = new FilteredProductPack.FilteredIdWithReason();

    private final List<ProductMessage> messages = new ArrayList<>();

    private final List<ProductMessage> messagesPack = new ArrayList<>();

    private final List<ProductPack> productPacks = new ArrayList<>();

    private static final String STATUS_CODE = "Article status code is 08.";

    private static final String BARCODE_NOT_FOUND = "Article has no barcode.";

    private static final String NOT_VALID_ARTICLE = "Article number is not valid.";

    private static final String CATEGORY_MISMATCH = "Article category mismatch.";

    @BeforeAll
    public static void beforeAll() {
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
        final Set<String> ids = getUniqueProductIdsFromMessages();

        for (String id : ids) {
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
    public void shouldCreateProductPackForBarcodeTypeZf() throws InterruptedException {
        addMessageFromFile(FILE_NAME_PRODUCT_BARCODE_TYPE_ZF);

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

    @Test
    public void shouldAddInFilteredCollectionWhenStatusIsDeleted() throws InterruptedException {

        I0016Message.Article article = buildArticleFromFile(1);

        assertFalse(ParserUtils.articleShouldBeSaved(article, filteredIdWithReason));

        assertEquals(STATUS_CODE, filteredIdWithReason.getReason());
    }

    @Test
    public void shouldAddInFilteredCollectionWhenNoUpcBarcode() throws InterruptedException {

        I0016Message.Article article = buildArticleFromFile(2);

        assertFalse(ParserUtils.articleShouldBeSaved(article, filteredIdWithReason));

        assertEquals(BARCODE_NOT_FOUND, filteredIdWithReason.getReason());
    }

    @Test
    public void shouldAddInFilteredCollectionWhenArticleNoNotValid() throws InterruptedException {

        I0016Message.Article article = buildArticleFromFile(3);

        assertFalse(ParserUtils.articleShouldBeSaved(article, filteredIdWithReason));

        assertEquals(NOT_VALID_ARTICLE, filteredIdWithReason.getReason());
    }

    @Test
    public void shouldAddInFilteredCollectionWhenArticleCategoryIsNotValid() throws InterruptedException {

        I0016Message.Article article = buildArticleFromFile(4);

        assertFalse(ParserUtils.isArticleCategoryToProcess(article.getArticleCategory()));

        assertEquals(CATEGORY_MISMATCH, filteredIdWithReason.getReason());
    }

    private void assertNumberOfRepositoryUpdatesForPack(final int expectedUpdates) throws InterruptedException {
        final Set<Integer> differingAttributes = getDifferingAttributeInProductPacks();
        assertEquals(expectedUpdates, differingAttributes.size());
    }

    private void assertNumberOfRepositoryDeletionsForPack(final int expectedDeletions) throws InterruptedException {
        final Set<Integer> differingAttributes = getDifferingAttributeInProductPacks();
        final int deletions = productPacks.size() - differingAttributes.size();
        assertEquals(expectedDeletions, deletions);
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
            KAFKA_CONTAINER_EXTENSION.runProducer(topic, message.getMessage());
            productExtractor.getLatch().await(kafkaTimeout, TimeUnit.MILLISECONDS);
            productExtractor.resetLatch();
            productPacks.addAll(findProductPacksInRepositoryByMessage(message));

        }
    }


    private List<ProductPack> findProductPacksInRepositoryByMessage(final ProductMessage message) {

        List<ProductPack> productPackList = message.getProductIds().stream().map(productId -> findByProductPackByProductId(productId)).collect(Collectors.toList());
        return productPackList;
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

    private I0016Message.Article buildArticleFromFile(final int position) {
        final String fileContents = FileUtils.readFile(FILE_NAME_SAMPLE_FILTERED_ARTICLE);
        final I0016Message i0016Message = getI0016FromMessage(fileContents);
        return i0016Message.getPayload().getArticleHeader().getArticle().get(position);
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
