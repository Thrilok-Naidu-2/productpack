package com.marksandspencer.stack;


import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.marksandspencer.stack.domain.event.ProductPackEvent;
import com.marksandspencer.stack.configuration.ApplicationConfig;
import com.marksandspencer.stack.domain.ProductPackPlaceholder;
import com.marksandspencer.stack.domain.enums.AssortmentListType;
import com.marksandspencer.stack.helper.HttpUtils;
import com.marksandspencer.stack.repository.ProductPackRepository;
import com.marksandspencer.test.utils.stacktest.KubePodStatusCheck;
import com.marksandspencer.test.utils.stacktest.EventsOutputCheck;
import io.kubernetes.client.util.KubeConfig;
import org.apache.http.HttpResponse;
import org.apache.http.auth.AuthenticationException;
import org.apache.kafka.clients.consumer.Consumer;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.TopicPartition;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.extension.ExtendWith;
import org.skyscreamer.jsonassert.JSONAssert;
import org.skyscreamer.jsonassert.JSONCompareMode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;

import org.springframework.http.HttpStatus;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.w3c.dom.Document;
import org.xml.sax.SAXException;
import org.json.JSONException;
import static com.marksandspencer.stack.helper.FileUtils.*;
import static com.marksandspencer.utils.json.util.JsonUtil.getJsonNodeFromObject;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;


import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.TransformerException;
import java.io.FileReader;
import java.io.IOException;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.concurrent.ExecutionException;



import static com.marksandspencer.stack.helper.JsonUtil.getJsonFromHttpResponse;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@ExtendWith(SpringExtension.class)
@DirtiesContext
@SpringBootTest(classes = {ApplicationConfig.class})
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class StackTestPacks {

    private static final String EXPECTED_IDOC_NO = "0000000011600593";

    private static final String EXPECTED_RESULT_PACK_JSON_FILENAME = "expected_result_packs.json";

    private static final String MESSAGE_XML_FILENAME = "sample-product.xml";

    private static final String FIELD_ID = "productId";

    private static final String PATH_BASE = "/api/packs/v1/";

    private static final String PACK_PATH_ID = "details";

    private static final String PACKS = "packs";

    private static final int POLLING_INTERVAL_MS = 1000;

    private static final String OUTPUT_EVENT_SCHEMA = "output-event-schema.json";

    private static final String OUTPUT_SCHEMA = "contract/raml/responses/get-product-packs-200.schema.json";

    @Value("${wait.time}")
    private int waitTime;

    @Value("#{'${stackTest.deploymentNames}'.split(',')}")
    private List<String> deploymentNames;

    @Value("${spring.kafka.sourceTopic}")
    private String sourceTopic;

    @Value("${spring.kafka.destinationTopic}")
    private String destinationTopic;

    @Autowired
    private ApplicationConfig applicationConfig;

    @Autowired
    private ProductPackRepository productPackRepository;

    @Autowired
    private HttpUtils httpUtils;

    @Autowired
    private Consumer<String, String> consumer;

    private String namespace = "esi-dev";

    private final KafkaTemplate<String, String> kafkaTemplate;

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private KubePodStatusCheck kubePodStatusCheck = new KubePodStatusCheck();

    private EventsOutputCheck eventsOutputCheck = new EventsOutputCheck();

    @Autowired
    public StackTestPacks(KafkaTemplate<String, String> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    private String baseApiPath;

    private JsonNode expected;

    private String expectedProductId;

    private Document document;

    private HttpResponse response;

    private static final String SCHEMA_ERROR = "Response Schema mismatch";

    @BeforeAll
    public  void setUpEnvVars() throws IOException, InterruptedException {
        //If you have java version lower than 11.0.8 comment the podStatusCheck() function to avoid SSL error at runtime in local
        kubePodStatusCheck.podStatusCheck(KubeConfig.loadKubeConfig(new FileReader(System.getenv("DEV_KUBE_CONFIG_PATH"))),deploymentNames,namespace);
    }

    @BeforeEach
    public void setup() {
        baseApiPath = applicationConfig.getPackendpoint() + PATH_BASE;
    }

    @AfterAll
    public void tearDown() {

        productPackRepository.deleteById(expectedProductId);
    }

    @Test
    public void shouldGetProductPackWhenMessageIsPushedToKafka() throws ParserConfigurationException, IOException, SAXException, ExecutionException, InterruptedException, TransformerException, JSONException, AuthenticationException {
        useXmlFromFile(MESSAGE_XML_FILENAME);
        expectPackFromFile(EXPECTED_RESULT_PACK_JSON_FILENAME);
        assertExpectedPackNotInDatabase();
        putMessageToKafka();
        pollKafkaTopicAndAssertEventData(eventsOutputCheck.checkForEventOutput(consumer,destinationTopic,5,15000,true));
        pollRequests(PACK_PATH_ID + "?" + FIELD_ID +  "=" + expectedProductId);

        assertResponseAsExpected();
    }

    private void pollKafkaTopicAndAssertEventData(final ConsumerRecords<String, String> receivedProductPackEvent) throws InterruptedException, IOException, JSONException {
        assertNotNull(receivedProductPackEvent.records(new TopicPartition(destinationTopic, 0)).get(0), "Product Event not sent");
        ProductPackEvent productPackEventData = new ObjectMapper().readValue(receivedProductPackEvent.records(new TopicPartition(destinationTopic, 0)).get(receivedProductPackEvent.count()-1).value(), ProductPackEvent.class);
        assertEventData(productPackEventData);
    }

    private void assertEventData(ProductPackEvent productPackEvent) throws JSONException {

        testOutputEventSchema(productPackEvent);
        assertNotNull(productPackEvent.getData());
        assertEquals(EXPECTED_IDOC_NO, productPackEvent.getIdoc());
        assertEquals(AssortmentListType.C_AND_H, productPackEvent.getData().getAssortmentListType());
    }

    private void testOutputEventSchema(ProductPackEvent productPackEvent) throws JSONException {

        final JsonNode eventOutputJson = getJsonNodeFromObject(productPackEvent);
        assertThat(SCHEMA_ERROR, eventOutputJson.toString(), matchesJsonSchemaInClasspath(OUTPUT_EVENT_SCHEMA));
    }

    private void putMessageToKafka() throws ExecutionException, InterruptedException, TransformerException {
        try {
            ProducerRecord<String, String> producerRecord = new ProducerRecord<>(sourceTopic,0,null, serialize(document));
            kafkaTemplate.send(producerRecord);
            kafkaTemplate.flush();
        } catch (Exception exception) {
            throw exception;
        }
    }

    private void expectFromFile(final String fileName) {
        expected = getJsonFromFile(fileName);
        expectedProductId = getProductId();
    }

    private void expectPackFromFile(final String fileName) {
        expectFromFile(fileName);
    }

    private void useXmlFromFile(final String fileName) throws ParserConfigurationException, SAXException, IOException {
        document = getDocumentFromFile(fileName);
    }

    private void pollRequests(final String path) throws InterruptedException, AuthenticationException, IOException {
        Instant start = getCurrentTime();
        Instant expired = start.plus(waitTime, ChronoUnit.SECONDS);

        logger.info("Asleep");
        while (!isSuccessfulResponse() && expired.isAfter(getCurrentTime())) {
            sendRequest(path);
            Thread.sleep(POLLING_INTERVAL_MS);
        }
        logger.info("Awake");
    }

    private Instant getCurrentTime() {
        return Instant.now();
    }

    private boolean isSuccessfulResponse() {
        return response != null && isResponseStatusSuccess();
    }

    private String getProductId() {
        return expected.get(PACKS).get(0).get(FIELD_ID).asText();
    }

    private void sendRequest(final String path) throws AuthenticationException, IOException {
        response = httpUtils.sendRequest(baseApiPath + path);
    }


    private void assertResponseAsExpected() throws IOException, JSONException {
        assertResponseStatusIsSuccess();
        assertResponseFieldsAsExpected();
    }

    private void assertResponseStatusIsSuccess() {
        Assertions.assertTrue(isResponseStatusSuccess());
    }

    private void assertResponseFieldsAsExpected() throws IOException, JSONException {
        final JsonNode json = getJsonFromHttpResponse(response);
        //  No extra attributes, and non-strict array ordering
        JSONAssert.assertEquals(expected.toString(), json.toString(), JSONCompareMode.NON_EXTENSIBLE);
        assertThat(SCHEMA_ERROR, json.toString(), matchesJsonSchemaInClasspath(OUTPUT_SCHEMA));
    }

    private boolean isResponseStatusSuccess() {
        return response.getStatusLine().getStatusCode() == HttpStatus.OK.value();
    }

    private void assertExpectedPackNotInDatabase() {
        Optional<ProductPackPlaceholder> pack = productPackRepository.findById(expectedProductId);
        if (pack.isPresent()) {
            logger.info("WARNING: Product Pack ID '{}' left in db, probably from previous failed test. This should not have happened, please investigate the reason... Deleting now ...", pack.get().getPackId());
            productPackRepository.deleteById(expectedProductId);
        }
        pack = productPackRepository.findById(expectedProductId);
        Assertions.assertFalse(pack.isPresent());
    }
}
