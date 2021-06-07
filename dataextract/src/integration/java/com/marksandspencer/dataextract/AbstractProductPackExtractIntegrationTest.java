package com.marksandspencer.dataextract;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.Appender;
import com.marksandspencer.dataextract.configuration.ProductConfig;
import com.marksandspencer.dataextract.configuration.ProductPackExtractProcessingConfig;
import com.marksandspencer.dataextract.configuration.UserConfig;
import com.marksandspencer.dataextract.domain.ProductPack;
import com.marksandspencer.dataextract.domain.status.DataExtractStatus;
import com.marksandspencer.dataextract.domain.status.ExtractStatus;
import com.marksandspencer.dataextract.repository.DataExtractStatusRepository;
import com.marksandspencer.dataextract.repository.ProductPackRepository;
import com.marksandspencer.dataextract.testutils.ProductPackFactory;
import com.marksandspencer.test.utils.raml.RamlValidator;
import io.restassured.RestAssured;
import io.restassured.module.jsv.JsonSchemaValidator;
import io.restassured.parsing.Parser;
import io.restassured.response.ValidatableResponse;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.web.server.LocalServerPort;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.TimeUnit;


import static com.marksandspencer.dataextract.domain.status.ExtractStatus.COMPLETED;
import static com.marksandspencer.dataextract.domain.status.ExtractStatus.FAILED;
import static com.marksandspencer.dataextract.domain.status.ExtractStatus.STARTED;
import static io.restassured.RestAssured.basic;
import static io.restassured.RestAssured.given;
import static java.time.temporal.ChronoUnit.HOURS;
import static java.util.Arrays.asList;
import static java.util.Arrays.stream;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.fail;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.verify;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@ExtendWith(SpringExtension.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
@TestPropertySource(properties = {"security.basic.enabled = false"})
@ActiveProfiles("integration")
@DirtiesContext
public abstract class AbstractProductPackExtractIntegrationTest {

    public static final String USAGE_MESSAGE = "The current test is designed to be run against an empty collection. Use in memory mongo OR a dedicated db instance with empty collection OR refactor the test.";

    private static final int HTTP_CODE_OK = 200;

    private static final int HTTP_CODE_CREATED = 201;

    protected static final int HTTP_CODE_ACCEPTED = 202;

    protected static final String STATUS_FIELD = "status";

    protected static final String RESOURCE_URL_FIELD = "resourceUrl";

    protected static final String STARTED_TIME_FIELD = "started";

    protected static final String EXPECTED_TIME_FIELD = "expected";

    protected static final String CREATED_TIME_FIELD = "created";

    protected static final String EXPIRY_TIME_FIELD = "expires";

    protected static final String EXTRACT_CONTENT_SCHEMA_JSON = "contract/raml/responses/product-packs-extract.schema.json";

    protected static final String IN_PROGRESS_RESPONSE_SCHEMA_JSON = "contract/raml/responses/get-dataextract-inprogress-response.schema.json";

    protected static final String COMPLETED_RESPONSE_SCHEMA_JSON = "contract/raml/responses/get-dataextract-completed-response.schema.json";

    protected static final int NUM_OF_PRODUCT_PACKS = 7;

    protected static final String TEST_ID_BASE = "0000";

    protected static final String PRODUCT_PACK_ID_BASE = TEST_ID_BASE + "0000000000001";

    protected static final String PRODUCT_ID_BASE = TEST_ID_BASE + "002";

    protected static final String TEST_UOM_NAME = "DIS";

    private static final String RAML_FOLDER_PATH = "contract/raml-deref/";

    private static final String[] SCHEMA_EXTENSIONS = {"schema.json"};

    private static final String APPLICATION_NAME = "Application-Name";

    private static final String TEST_HEADER = "Test";

    private static final String blobName = "productpack.json";

    private static final String zippedBlobName = "productpack.json.gz";

    @LocalServerPort
    protected int port;

    @Autowired
    protected ProductConfig productConfig;

    @Autowired
    protected DataExtractStatusRepository dataExtractStatusRepository;

    @Autowired
    protected ProductPackRepository productPackRepository;

    @Autowired
    protected UserConfig userConfig;

    protected List<ProductPack> productPacks = new ArrayList<>(NUM_OF_PRODUCT_PACKS);

    protected abstract String getExtractName();

    protected abstract String getRequestPath();

    protected abstract ProductPackExtractProcessingConfig getProcessingConfig();

    protected abstract Collection<ProductPack> getExpectedProductPacks();

    @Mock
    Appender<ILoggingEvent> appender;

    @Captor
    ArgumentCaptor<ILoggingEvent> captor;


    @BeforeEach
    public void setup() {
        setAuthentication();
        clearUpTestFixure();
        assertEmptyCollection();
        buildTestFixture();
        ch.qos.logback.classic.Logger logger = (ch.qos.logback.classic.Logger) LoggerFactory.getLogger(Logger.ROOT_LOGGER_NAME);
        logger.addAppender(appender);
    }

    @AfterEach
    public void teardown() {
        ensureStatusEmpty();
        clearUpTestFixure();
    }

    @Test
    public void shouldValidateRamlForApiConsole() {
        final List<String> validationResults = RamlValidator.validateRamlForApiConsole(RAML_FOLDER_PATH, "api.raml", SCHEMA_EXTENSIONS);
        validationResults.forEach(validationResult -> System.out.println(validationResult));
        assertTrue(validationResults.isEmpty());
    }

    @Test
    public void shouldStartExtractionWhenFirstExtract() {
        ensureStatusEmpty();

        sendExtractRequestAndAssertStartedResponse();

        //Not to effect the subsequent tests
        waitForCompletion();
    }

    @Test
    public void shouldStartExtractionWhenExtractExpired() {
        givenExtractExpired();

        sendExtractRequestAndAssertStartedResponse();

        //Not to effect the subsequent tests
        waitForCompletion();
    }


    private void sendExtractRequestAndAssertInProgressResponse() {
        ValidatableResponse body =
                given()
                        .header(APPLICATION_NAME, TEST_HEADER)
                        .when()
                        .get(getPath())
                        .then()
                        .statusCode(HTTP_CODE_ACCEPTED)
                        .body(JsonSchemaValidator.matchesJsonSchemaInClasspath(IN_PROGRESS_RESPONSE_SCHEMA_JSON))
                        .body(STATUS_FIELD, is(ExtractStatus.IN_PROGRESS.name()));

        assertStartAndExpectedTime(body);
    }


    @Test
    public void shouldNotifyAboutOngoingExtractionWhenExtractStarted() {
        givenExtractStarted();

        sendExtractRequestAndAssertInProgressResponse();
    }

    @Test
    public void shouldProvideCompletedMessageWhenExtractionCompletedAndNotExpired() {
        ensureStatusEmpty();

        startExtraction();

        waitForCompletion();

        sendExtractRequestAndAssertCompletedResponse();
    }

    private void sendExtractRequestAndAssertStartedResponse() {
        ValidatableResponse body =
                given()
                        .header(APPLICATION_NAME, TEST_HEADER)
                        .when()
                        .get(getPath())
                        .then()
                        .statusCode(HTTP_CODE_ACCEPTED)
                        .body(JsonSchemaValidator.matchesJsonSchemaInClasspath(IN_PROGRESS_RESPONSE_SCHEMA_JSON))
                        .body(STATUS_FIELD, is(ExtractStatus.STARTED.name()));

        assertStartAndExpectedTime(body);
    }

    @Test
    public void shouldProvideValidBlobUrlInCompletedMessage() throws UnsupportedEncodingException {

        ensureStatusEmpty();

        startExtraction();

        waitForCompletion();

        ValidatableResponse completedMessage = sendExtractRequestAndAssertCompletedResponse();

        String sasUri = getSasUri(completedMessage);

        ValidatableResponse blobContent =
                given()
                        .header(APPLICATION_NAME, TEST_HEADER)
                        .when()
                        .get(sasUri)
                        .then()
                        .statusCode(HTTP_CODE_OK)
                        .body(JsonSchemaValidator.matchesJsonSchemaInClasspath(EXTRACT_CONTENT_SCHEMA_JSON));

        ProductPack[] productPacks =
                blobContent
                        .defaultParser(Parser.JSON) //need to specify the JSON parser explicitly because the response comes back as application/octet-stream
                        .extract().as(ProductPack[].class);

        Collection<ProductPack> expectedProductPacks = getExpectedProductPacks();

        assertThat(productPacks.length, is(expectedProductPacks.size()));
        final String missMatchBetweenResultAndExpected = "Expected productPacks missing from results";
        assertTrue(asList(productPacks).containsAll(expectedProductPacks), missMatchBetweenResultAndExpected);
        try {
            TimeUnit.SECONDS.sleep(200);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        verify(appender, atLeastOnce()).doAppend(captor.capture());
        final String expectedWarning = "DataExtract pods is Running";
        boolean b = false;
        for (ILoggingEvent event : captor.getAllValues()) {
            if (Level.INFO.equals(event.getLevel())) {
                String formattedMessage = event.getFormattedMessage();
                if (expectedWarning.equals(formattedMessage)) {
                    b = true;
                    break;
                }
            }
        }
        Assertions.assertTrue(
                b
        );
    }

    private ValidatableResponse sendExtractRequestAndAssertCompletedResponse() {
        ValidatableResponse completedMessage =
                given()
                        .header(APPLICATION_NAME, TEST_HEADER)
                        .when()
                        .get(getPath())
                        .then()
                        .statusCode(HTTP_CODE_CREATED)
                        .body(JsonSchemaValidator.matchesJsonSchemaInClasspath(COMPLETED_RESPONSE_SCHEMA_JSON))
                        .body(STATUS_FIELD, is(COMPLETED.name()));

        assertCreatedAndExpiryTime(completedMessage);

        return completedMessage;
    }

    protected void setAuthentication() {
        final UserConfig.User user = userConfig.getUser();
        RestAssured.authentication = basic(user.getName(), user.getPassword());
    }


    private String getPath() {
        return productConfig.getEndpoint() + ":" + port + getRequestPath();
    }

    private String getSasUri(ValidatableResponse body) throws UnsupportedEncodingException {
        String sasUri = body.extract().path(RESOURCE_URL_FIELD);

        return URLDecoder.decode(sasUri, "UTF-8");
    }

    private void givenExtractExpired() {
        ensureStatusEmpty();
        DataExtractStatus dataExtractStatus  = new DataExtractStatus(getExtractName(), getTimeOutsideInterval(), COMPLETED, getRequestPath(), null, null);
        dataExtractStatusRepository.save(dataExtractStatus);
    }

    private void givenExtractStarted() {
        ensureStatusEmpty();
        DataExtractStatus dataExtractStatus  = new DataExtractStatus(getExtractName(), getCurrentTime(), STARTED, getRequestPath(), null, null);
        dataExtractStatus.setBlobName(blobName);
        dataExtractStatus.setZippedBlobName(zippedBlobName);
        dataExtractStatusRepository.save(dataExtractStatus);
    }

    private void ensureStatusEmpty() {
        DataExtractStatus dataExtractStatus =  dataExtractStatusRepository.findByExtractNameAndExtractUrl(getExtractName(), getRequestPath());
        if (null != dataExtractStatus) {
            dataExtractStatusRepository.delete(dataExtractStatus);
        }
    }

    private Instant getTimeOutsideInterval() {
        return Instant.now().minus(getProcessingConfig().getExtractInterval() + 3, HOURS);
    }

    private Instant getCurrentTime() {
        return Instant.now();
    }

    private void startExtraction() {
        sendExtractRequestAndAssertStartedResponse();
    }

    private void waitForCompletion() {
        Instant start = getCurrentTime();
        int waitingTimeInsSec =  getProcessingConfig().getEstimatedTimeToCreateInSec() * 3;
        Instant expired = start.plus(waitingTimeInsSec, ChronoUnit.SECONDS);

        while (expired.isAfter(getCurrentTime())) {
            try {
                Thread.sleep( 1000);
            } catch (InterruptedException e) {
                final String failMessage = "Waiting for extraction completion has been interrupted unexpectedly.";
                e.printStackTrace();
                fail(failMessage);
            }

            DataExtractStatus dataExtractStatus  = dataExtractStatusRepository.findByExtractNameAndExtractUrl(getExtractName(), getRequestPath());
            if (dataExtractStatus.getExtractStatus().equals(COMPLETED)) {
                return;
            } else if (dataExtractStatus.getExtractStatus().equals(FAILED)) {
                fail("Extract failed");
            }
        }

        fail("Extraction has not completed within the expected time frame.");
    }

    private void assertStartAndExpectedTime(ValidatableResponse body) {
        String started = body.extract().path(STARTED_TIME_FIELD);
        String expected = body.extract().path(EXPECTED_TIME_FIELD);

        Instant startedAt = Instant.parse(started);
        Instant expectedAt = Instant.parse(expected);

        assertEquals(getProcessingConfig().getEstimatedTimeToCreateInSec(), ChronoUnit.SECONDS.between(startedAt, expectedAt));
    }

    private void assertCreatedAndExpiryTime(ValidatableResponse body) {
        String created = body.extract().path(CREATED_TIME_FIELD);
        String expires = body.extract().path(EXPIRY_TIME_FIELD);

        Instant createdAt = Instant.parse(created);
        Instant expiresAt = Instant.parse(expires);

        assertEquals(getProcessingConfig().getExtractInterval(), ChronoUnit.HOURS.between(createdAt, expiresAt));
    }

    protected <T> Collection<T> allElementsOf(Collection<T>... collections) {
        List<T> mergedCollection = new ArrayList<>();

        stream(collections).forEach(mergedCollection::addAll);

        return mergedCollection;
    }

    private void assertEmptyCollection() {
        long numOfProductPacksBeforeTest = productPackRepository.count();
        assertThat(USAGE_MESSAGE, numOfProductPacksBeforeTest, is(0L));
    }

    private void buildTestFixture() {
        createTestProductPacks();
    }

    private void createTestProductPacks() {
        createTestProductPacks(NUM_OF_PRODUCT_PACKS, PRODUCT_ID_BASE, PRODUCT_PACK_ID_BASE, productPacks);
    }

    private void createTestProductPacks(int number, String productIdBase, String productPackIdBase, Collection<ProductPack> testProductPacks) {
        for (int index = 1; !(index > number); index++) {
            ProductPack testProductPack = createTestProductPack(productIdBase + index, productPackIdBase + index + TEST_UOM_NAME);
            testProductPacks.add(testProductPack);
        }
    }

    private ProductPack createTestProductPack(String productId, String productPackId) {
        ProductPack testProductPack = ProductPackFactory.getDefaultProductPack();
        testProductPack.setProductId(productId);
        testProductPack.setPackID(productPackId);
        productPackRepository.save(testProductPack);
        return testProductPack;
    }

    private void clearUpTestFixure() {
        productPackRepository.deleteAll();
    }

}

