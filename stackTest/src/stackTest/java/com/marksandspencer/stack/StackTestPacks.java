package com.marksandspencer.stack;


import com.fasterxml.jackson.databind.JsonNode;
import com.marksandspencer.stack.configuration.ApplicationConfig;
import com.marksandspencer.stack.configuration.DatabaseConfig;
import com.marksandspencer.stack.configuration.MongoConfig;
import com.marksandspencer.stack.configuration.SecurityConfig;
import com.marksandspencer.stack.domain.ProductPackPlaceholder;
import com.marksandspencer.stack.helper.HttpUtils;
import com.marksandspencer.stack.repository.ProductPackRepository;
import org.apache.http.HttpResponse;
import org.apache.http.auth.AuthenticationException;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.extension.ExtendWith;
import org.skyscreamer.jsonassert.JSONAssert;
import org.skyscreamer.jsonassert.JSONCompareMode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.w3c.dom.Document;
import org.xml.sax.SAXException;
import org.json.JSONException;

import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.TransformerException;
import java.io.IOException;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Optional;

import static com.marksandspencer.stack.helper.FileUtils.getJsonFromFile;
import static com.marksandspencer.stack.helper.FileUtils.getDocumentFromFile;
import static com.marksandspencer.stack.helper.FileUtils.serialize;
import static com.marksandspencer.stack.helper.JsonUtil.getJsonFromHttpResponse;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

@ExtendWith(SpringExtension.class)
@SpringBootTest(classes = {ApplicationConfig.class, SecurityConfig.class, MongoConfig.class, DatabaseConfig.class})
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class StackTestPacks {


    private static final String EXPECTED_RESULT_PACK_JSON_FILENAME = "expected_result_packs.json";

    private static final String MESSAGE_XML_FILENAME = "sample-product.xml";

    private static final String FIELD_ID = "productId";

    private static final String PATH_BASE = "/api/packs/v1/";

    private static final String PACK_PATH_ID = "details";

    private static final String PACKS = "packs";


    private static final int POLLING_INTERVAL_MS = 1000;

    @Value("${wait.time}")
    private int waitTime;

    @Autowired
    private ApplicationConfig applicationConfig;

    @Autowired
    private JmsTemplate jmsTemplate;

    @Autowired
    private ProductPackRepository productPackRepository;

    @Autowired
    private HttpUtils httpUtils;

    private String baseApiPath;

    private JsonNode expected;

    private String expectedProductId;

    private Document document;

    private HttpResponse response;

    @BeforeEach
    public void setup() {
        baseApiPath = applicationConfig.getPackendpoint() + PATH_BASE;
    }

    @AfterAll
    public void tearDown() {

        productPackRepository.deleteById(expectedProductId);
    }

    @Test
    public void shouldGetProductPackWhenMessageIsPushedToMQ() throws Exception {
        useXmlFromFile(MESSAGE_XML_FILENAME);
        expectPackFromFile(EXPECTED_RESULT_PACK_JSON_FILENAME);

        assertExpectedPackNotInDatabase();

        sendToMQ();
        pollRequests(PACK_PATH_ID + "?" + FIELD_ID +  "=" + expectedProductId);

        assertResponseAsExpected();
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

    private void sendToMQ() throws TransformerException {
        final String message = serialize(document);
        jmsTemplate.send(session -> session.createTextMessage(message));
    }

    private void pollRequests(final String path) throws InterruptedException, AuthenticationException, IOException {
        Instant start = getCurrentTime();
        Instant expired = start.plus(waitTime, ChronoUnit.SECONDS);

        System.out.println("Asleep");
        while (!isSuccessfulResponse() && expired.isAfter(getCurrentTime())) {
            sendRequest(path);
            Thread.sleep(POLLING_INTERVAL_MS);
        }
        System.out.println("Awake");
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
        assertTrue(isResponseStatusSuccess());
    }

    private void assertResponseFieldsAsExpected() throws IOException, JSONException {
        final JsonNode json = getJsonFromHttpResponse(response);
        //  No extra attributes, and non-strict array ordering
        JSONAssert.assertEquals(expected.toString(), json.toString(), JSONCompareMode.NON_EXTENSIBLE);
    }

    private boolean isResponseStatusSuccess() {
        return response.getStatusLine().getStatusCode() == HttpStatus.OK.value();
    }

    private void assertExpectedPackNotInDatabase() {
        Optional<ProductPackPlaceholder> pack = productPackRepository.findById(expectedProductId);
        if (pack.isPresent()) {
            System.out.println("WARNING: Product Pack ID '" + pack.get().getPackId() + "' left in db, probably from previous failed test. This should not have happened, please investigate the reason... Deleting now ...");
            productPackRepository.deleteById(expectedProductId);
        }
        pack = productPackRepository.findById(expectedProductId);
        assertFalse(pack.isPresent());
    }
}
