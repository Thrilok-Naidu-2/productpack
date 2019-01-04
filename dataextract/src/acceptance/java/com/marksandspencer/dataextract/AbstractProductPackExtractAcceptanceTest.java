package com.marksandspencer.dataextract;

import com.marksandspencer.dataextract.configuration.DataExtractBlobContext;
import com.marksandspencer.dataextract.configuration.ProcessingConfig;
import com.marksandspencer.dataextract.configuration.ProductConfig;
import com.marksandspencer.dataextract.configuration.UserConfig;
import com.marksandspencer.dataextract.domain.ProductPack;
import com.marksandspencer.dataextract.domain.status.DataExtractStatus;
import com.marksandspencer.dataextract.domain.status.ExtractStatus;
import com.marksandspencer.dataextract.repository.DataExtractStatusRepository;
import com.marksandspencer.dataextract.repository.ProductPackRepository;
import com.marksandspencer.dataextract.testutils.ProductPackFactory;
import com.marksandspencer.utils.raml.RamlValidator;
import io.restassured.RestAssured;
import io.restassured.module.jsv.JsonSchemaValidator;
import io.restassured.parsing.Parser;
import io.restassured.response.ValidatableResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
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

import static com.marksandspencer.dataextract.domain.status.ExtractStatus.COMPLETED;
import static com.marksandspencer.dataextract.domain.status.ExtractStatus.FAILED;
import static com.marksandspencer.dataextract.domain.status.ExtractStatus.STARTED;
import static io.restassured.RestAssured.basic;
import static io.restassured.RestAssured.given;
import static java.time.temporal.ChronoUnit.HOURS;
import static java.util.Arrays.asList;
import static java.util.Arrays.stream;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.Matchers.startsWith;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.fail;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@ExtendWith(SpringExtension.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
@TestPropertySource(properties = {"security.basic.enabled = false"})
@ActiveProfiles("acceptancetest")
@DirtiesContext
public abstract class AbstractProductPackExtractAcceptanceTest {

    public static final String USAGE_MESSAGE = "The current test is designed to be run against an empty collection. Use in memory mongo OR a dedicated db instance with empty collection OR refactor the test.";

    private static final int HTTP_CODE_OK = 200;

    private static final int HTTP_CODE_CREATED = 201;

    protected static final int HTTP_CODE_ACCEPTED = 202;

    protected static final String RESOURCE_URL_HEAD = "https://devdataextractblob.blob.core.windows.net";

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

    protected static final String PRODUCT_PACK_ID_BASE = TEST_ID_BASE + "0000000000000000001";

    protected static final String PRODUCT_ID_BASE = TEST_ID_BASE + "002";

    private static final String RAML_FOLDER_PATH = "contract/raml-deref/";

    private static final String[] SCHEMA_EXTENSIONS = {"schema.json"};

    private static final String APPLICATION_NAME = "Application-Name";

    private static final String TEST_HEADER = "Test";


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

    protected abstract DataExtractBlobContext getBlobContext();

    protected abstract ProcessingConfig getProcessingConfig();

    protected abstract Collection<ProductPack> getExpectedProductPacks();

    @BeforeEach
    public void setup() {
        setAuthentication();
        assertEmptyCollection();
        buildTestFixture();
    }

    @AfterEach
    public void teardown() {
        clearUpTestFixure();
    }

    @Test
    public void shouldValidateRamlForApiConsole() {
        final List<String> validationResults = RamlValidator.validateRamlForApiConsole(RAML_FOLDER_PATH, "api.raml", SCHEMA_EXTENSIONS);
        validationResults.forEach(validationResult -> System.out.println(validationResult));
        assertTrue(validationResults.isEmpty());
    }

    @Test
    public void shouldStartExtractionWhenFristExtract() {
        givenFirstExtract();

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

    private void sendExtractRequestAndAssertStartedResponse() {
        ValidatableResponse body =
                given()
                        .header(APPLICATION_NAME, TEST_HEADER)
                        .when()
                        .get(getPath())
                        .then()
                        .statusCode(HTTP_CODE_ACCEPTED)
                        .body(JsonSchemaValidator.matchesJsonSchemaInClasspath(IN_PROGRESS_RESPONSE_SCHEMA_JSON))
                        .body(STATUS_FIELD, is(STARTED.name()))
                        .body(RESOURCE_URL_FIELD, startsWith(getResourceUrlHead()));

        assertStartAndExpectedTime(body);
    }

    @Test
    public void shouldNotifyAboutOngoingExtractionWhenExtractStarted() {
        givenExtractStarted();

        sendExtractRequestAndAssertInProgressResponse();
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
                        .body(STATUS_FIELD, is(ExtractStatus.IN_PROGRESS.name()))
                        .body(RESOURCE_URL_FIELD, startsWith(getResourceUrlHead()));

        assertStartAndExpectedTime(body);
    }

    @Test
    public void shouldProvideCompletedMessageWhenExtractionCompletedAndNotExpired() {
        givenFirstExtract();

        startExtraction();

        waitForCompletion();

        sendExtractRequestAndAssertCompletedResponse();
    }

    @Test
    public void shouldProvideValidBlobUrlInCompletedMessage() throws UnsupportedEncodingException {
        givenFirstExtract();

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
                        .body(STATUS_FIELD, is(COMPLETED.name()))
                        .body(RESOURCE_URL_FIELD, startsWith(getResourceUrlHead()));

        assertCreatedAndExpiryTime(completedMessage);

        return completedMessage;
    }

    protected void setAuthentication() {
        final UserConfig.User user = userConfig.getUser();
        RestAssured.authentication = basic(user.getName(), user.getPassword());
    }

    private void assertEmptyCollection() {
        long numOfProductPacksBeforeTest = productPackRepository.count();
        assertThat(USAGE_MESSAGE, numOfProductPacksBeforeTest, is(0L));
    }

    private void buildTestFixture() {
        createTestProductPacks();
        ensureStatusEmpty();
    }

    private void createTestProductPacks() {
        createTestProductPacks(NUM_OF_PRODUCT_PACKS, PRODUCT_ID_BASE, PRODUCT_PACK_ID_BASE, productPacks);
    }

    private void createTestProductPacks(int number, String productIdBase, String productPackIdBase, Collection<ProductPack> testProductPacks) {
        for (int index = 1; !(index > number); index++) {
            ProductPack testProductPack = createTestProductPack(productIdBase + index, productPackIdBase + index);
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
        deleteTestProductPacks();
        ensureStatusEmpty();
    }

    private void deleteTestProductPacks() {
        productPackRepository.deleteAll( productPacks);
    }

    private String getPath() {
        return productConfig.getEndpoint() + ":" + port + getRequestPath();
    }

    private String getSasUri(ValidatableResponse body) throws UnsupportedEncodingException {
        String sasUri = body.extract().path(RESOURCE_URL_FIELD);

        return URLDecoder.decode(sasUri, "UTF-8");
    }

    private void givenFirstExtract() {
        ensureStatusEmpty();
    }

    private void givenExtractExpired() {
        ensureStatusEmpty();

        DataExtractStatus dataExtractStatus  = new DataExtractStatus(getExtractName(), getTimeOutsideInterval(), COMPLETED);
        dataExtractStatusRepository.save(dataExtractStatus);
    }

    private void givenExtractStarted() {
        ensureStatusEmpty();

        DataExtractStatus dataExtractStatus  = new DataExtractStatus(getExtractName(), getCurrentTime(), STARTED);
        dataExtractStatusRepository.save(dataExtractStatus);
    }

    private void ensureStatusEmpty() {
        DataExtractStatus dataExtractStatus  = dataExtractStatusRepository.findByExtractName(getExtractName());
        if (dataExtractStatus != null) {
            dataExtractStatusRepository.deleteById(dataExtractStatus.getId());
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

            DataExtractStatus dataExtractStatus  = dataExtractStatusRepository.findByExtractName(getExtractName());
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

    private String getResourceUrlHead() {
        return RESOURCE_URL_HEAD + "/" + getBlobContext().getContainerName() + "/" + getBlobContext().getBlobName();
    }

    protected <T> Collection<T> allElementsOf(Collection<T>... collections) {
        List<T> mergedCollection = new ArrayList<>();

        stream(collections).forEach(mergedCollection::addAll);

        return mergedCollection;
    }

}