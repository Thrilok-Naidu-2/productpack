package com.marksandspencer.pack;

import com.fasterxml.jackson.databind.JsonNode;
import com.marksandspencer.pack.domain.ProductPack;
import com.marksandspencer.pack.domain.enums.AssortmentListType;
import com.marksandspencer.pack.repository.ProductPackRepository;
import com.marksandspencer.test.utils.extensions.services.containers.MongoContainerExtension;
import com.marksandspencer.utils.files.FileUtils;
import io.restassured.RestAssured;
import io.restassured.config.RestAssuredConfig;
import io.restassured.config.SSLConfig;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.response.ValidatableResponse;
import org.apache.commons.lang3.StringUtils;
import org.apache.http.HttpStatus;
import org.hamcrest.core.StringContains;
import org.json.JSONException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.skyscreamer.jsonassert.JSONAssert;
import org.skyscreamer.jsonassert.JSONCompareMode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringExtension;


import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static io.restassured.RestAssured.given;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static javax.servlet.http.HttpServletResponse.SC_NOT_FOUND;
import static org.apache.http.HttpStatus.SC_OK;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@ExtendWith(SpringExtension.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
@DirtiesContext
@ActiveProfiles("acceptanceTest")
@TestPropertySource(properties = {"spring.security.basic.enabled = false", "spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.mongo.embedded.EmbeddedMongoAutoConfiguration"})
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class ProductPackAcceptanceTest {


    private static final String PRODUCT_ID = "1234";

    private static final String PRODUCT_ID_2 = "15423";

    private String baseUrl = "http://localhost:";

    private static final String PATH = "/api/packs/";

    private static final String PRODUCT_PACKS_DETAILS_PATH = "v1/details";

    private static final String PRODUCT_PACK_PATH = "v1/id/{packId}";

    private static final String PRODUCT_PACK_FILTERING_TRADE_ITEM_FORMAT_PATH = "v1/ids";

    private static final String PRODUCT_PACK_LISTING_PATH = "v1/listing";

    private static final String PARAMETER_PRODUCT_ID = "productId";

    private static final String BODY_POST_MALFORMED_PRODUCTID_JSON = "{\"productIds\": }\"X\"}";

    private static final String errorMessageForMalformedJson = "JSON parse error: Unexpected character ('}' (code 125))";

    private final String message = "message";

    private final RestAssuredConfig relaxedValidationConfig = RestAssured.config().sslConfig(new SSLConfig().relaxedHTTPSValidation());

    private static final String CONTRACT_RAML_PATH = "contract/raml";

    private static final String CONTRACT_RAML_RESPONSES_PATH = CONTRACT_RAML_PATH + "/responses";

    private static final String PRODUCT_PACKS_200_SCHEMA_JSON = CONTRACT_RAML_RESPONSES_PATH + "/get-product-packs-200.schema.json";

    private final RestAssuredConfig validationConfig = RestAssured.config().sslConfig(new SSLConfig().relaxedHTTPSValidation());

    private List<ProductPack> newlyCreatedProductPacks;

    private Map<String, Object> parameters = new HashMap<>();

    private static final String PACK_ID_PATH = "packs[0].packID";

    private static final String PACK_VERSION_PATH = "packs[0].packVersion[0].version";

    private static final String TRADE_ITEM_FORMAT_PATH = "packs[0].tradeItemFormat";

    private static final String PRODUCT_ID_PATH = "packs[0].productId";

    private static final String QUANTITY_UNITS_PATH = "packs[0].quantityUnits";

    private static final String BARCODES_PATH = "packs[0].barcodes.upc";

    private static final String LIST_SIZE = "packs.size()";

    private static final String APPLICATION_NAME = "Application-Name";

    private static final String TEST_HEADER = "Test";

    private static final String PARAMETER_PAGE_NO = "page";

    private static final String PARAMETER_PAGE_SIZE = "size";

    private static final String PRODUCT_PACK_FILTERED_BY_TRADE_ITEM_FORMAT = "contract/raml/responses/get-product-pack-filtered-by-tradeItemFormat-200.example.json";

    private static final String PRODUCT_PACK_PRODUCT_ID_EXAMPLE = "contract/raml/requests/requests-product-pack-acceptance.example.json";

    private static final String EXPECTED_PRODUCT_PACK_FOR_REQUEST_WITHOUT_TRADE_ITEM_FORMAT = "contract/raml/responses/get-product-Packs-For-Product-Ids-without-tradeItemFormat-200.example.json";

    private static final int PAGE_NO = 0;

    private static final int PAGE_SIZE = 2;

    private static final String UPDATED_FROM_ISO_DATE = "2018-01-01";

    private static final String UPDATED_TO_ISO_DATE = "2018-01-02";

    private static final AssortmentListType ASSORTMENT_LIST_TYPE_1 = AssortmentListType.FOODS;

    @Value("${app.uuid.key}")
    private String appUuidKey;

    @RegisterExtension
    public static final MongoContainerExtension MONGO_CONTAINER_RULE = new MongoContainerExtension();

    @BeforeAll
    public static void setUpEnvVars() {
        System.setProperty("spring.data.mongodb.uri", MONGO_CONTAINER_RULE.getConnectionUrl());
    }

    @Autowired
    private ProductPackRepository productPackRepository;

    @LocalServerPort
    private int port;

    /**
     * Pre-test method to prepare the database for the tests.
     */
    @BeforeEach
    public void setup() {
        productPackRepository.deleteAll();
        buildTestSetUp();
    }


    @AfterEach
    public void tearDown() {
        if (newlyCreatedProductPacks != null && newlyCreatedProductPacks.size() > 0) {
            productPackRepository.deleteAll(newlyCreatedProductPacks);
        }
    }
//    Commenting this test as part of SB upgrade to 2.7.9 as we removed raml dependencies and task from our build.gradle files

//    @Test
//    public void shouldValidateRamlForApiConsole() {
//        final List<String> validationResults = RamlValidator.validateRamlForApiConsole(RAML_FOLDER_PATH, "api.raml", SCHEMA_EXTENSIONS);
//        validationResults.forEach(validationResult -> System.out.println(validationResult));
//        assertTrue(validationResults.isEmpty());
//    }

    @Test
    public void shouldGetPacksByProductId() {

        withParameter(PARAMETER_PRODUCT_ID, PRODUCT_ID);

        final ValidatableResponse response = getPacksAndAssertSuccess(parameters);
        assertResponseContainsProductPack(response);

    }

    @Test
    public void shouldGetEmptyArrayNoPackPresentForProductId() {

        withParameter(PARAMETER_PRODUCT_ID, PRODUCT_ID_2);

        final ValidatableResponse response = shouldNotGetPacksAndAssertSuccess(parameters);
    }

    @Test
    public void shouldReturnExpectedPackForValidPackId() throws JSONException {

        final JsonNode expectedPackResponse = FileUtils.getJsonFromFile("contract/raml/responses/get-product-pack-200.example.json");

        Response actualPackResponse = given()
                .header(APPLICATION_NAME, TEST_HEADER)
                .contentType(ContentType.JSON)
                .when()
                .get(getProductPackPath(), ProductPackFactory.PACK_ID)
                .then()
                .contentType(ContentType.JSON).extract().response();

        JSONAssert.assertEquals(actualPackResponse.getBody().asString(), expectedPackResponse.toString(), JSONCompareMode.LENIENT);
    }

    @Test
    public void shouldReturnExpectedPackForValidProductIdAndTradeItemFormat() {
        final JsonNode expectedPackResponse = FileUtils.getJsonFromFile(PRODUCT_PACK_FILTERED_BY_TRADE_ITEM_FORMAT);

        Response actualPackResponse = given()
                .config(validationConfig)
                .contentType(ContentType.JSON)
                .header(APPLICATION_NAME, TEST_HEADER)
                .queryParams("tradeItemFormat", "OuterPack")
                .body(FileUtils.getJsonFromFile(PRODUCT_PACK_PRODUCT_ID_EXAMPLE))
                .when()
                .post(getPostProductPackPath())
                .then().contentType(ContentType.JSON).extract().response();
        JSONAssert.assertEquals(actualPackResponse.getBody().asString(), expectedPackResponse.toString(), JSONCompareMode.LENIENT);

    }

    @Test
    public void shouldReturnBadRequestForInValidTradeItemFormat() {

        given()
                .config(validationConfig)
                .contentType(ContentType.JSON)
                .header(APPLICATION_NAME, TEST_HEADER)
                .queryParams("tradeItemFormat", "invalid_tradeItem_Format")
                .body(FileUtils.getJsonFromFile(PRODUCT_PACK_PRODUCT_ID_EXAMPLE))
                .when()
                .post(getPostProductPackPath())
                .then().contentType(ContentType.JSON).statusCode(SC_NOT_FOUND).extract().response();
    }

    @Test
    public void shouldReturnProductPackForProductIdsIfNoTradeItemFormatIsGiven() {
        final JsonNode expectedPackResponse = FileUtils.getJsonFromFile(EXPECTED_PRODUCT_PACK_FOR_REQUEST_WITHOUT_TRADE_ITEM_FORMAT);

        Response actualPackResponse = given()
                .config(validationConfig)
                .contentType(ContentType.JSON)
                .header(APPLICATION_NAME, TEST_HEADER)
                .body(FileUtils.getJsonFromFile(PRODUCT_PACK_PRODUCT_ID_EXAMPLE))
                .when()
                .post(getPostProductPackPath())
                .then().contentType(ContentType.JSON).statusCode(SC_OK).extract().response();

        JSONAssert.assertEquals(actualPackResponse.getBody().asString(), expectedPackResponse.toString(), JSONCompareMode.LENIENT);
    }

    @Test
    public void shouldReturnPackSchemaForValidPackId() {

        given()
                .header(APPLICATION_NAME, TEST_HEADER)
                .contentType(ContentType.JSON)
                .when()
                .get(getProductPackPath(), ProductPackFactory.PACK_ID)
                .then()
                .contentType(ContentType.JSON)
                .statusCode(SC_OK)
                .body(matchesJsonSchemaInClasspath("contract/raml/responses/get-product-pack-200.schema.json"));
    }

    @Test
    public void shouldReturnErrorForInvalidPackId() {

        given()
                .header(APPLICATION_NAME, TEST_HEADER)
                .contentType(ContentType.JSON)
                .when()
                .get(getProductPackPath(), "invalid_pack_id")
                .then()
                .contentType(ContentType.JSON)
                .statusCode(SC_NOT_FOUND);
    }

    @Test
    public void shouldReturnListingWithNoParameter() {

        given()
                .config(validationConfig)
                .contentType(ContentType.JSON)
                .header(APPLICATION_NAME, TEST_HEADER)
                .queryParam(PARAMETER_PAGE_NO, PAGE_NO)
                .queryParam(PARAMETER_PAGE_SIZE, PAGE_SIZE)
                .when()
                .get(getProductPackListingPath())
                .then()
                .contentType(ContentType.JSON)
                .statusCode(SC_OK)
                .body(matchesJsonSchemaInClasspath("contract/raml/responses/get-product-packs-listings-paging-200.schema.json"));

    }

    @Test
    public void shouldReturnListingWithAllParameter() {

        given()
                .config(validationConfig)
                .contentType(ContentType.JSON)
                .header(APPLICATION_NAME, TEST_HEADER)
                .queryParam(PARAMETER_PAGE_NO, PAGE_NO)
                .queryParam(PARAMETER_PAGE_SIZE, PAGE_SIZE)
                .queryParams("updatedFromDate", UPDATED_FROM_ISO_DATE)
                .queryParams("updatedToDate", UPDATED_TO_ISO_DATE)
                .queryParams("assortmentListType", ASSORTMENT_LIST_TYPE_1)
                .when()
                .get(getProductPackListingPath())
                .then()
                .contentType(ContentType.JSON)
                .statusCode(SC_OK)
                .body(matchesJsonSchemaInClasspath("contract/raml/responses/get-product-packs-listings-paging-200.schema.json"));


    }

    @Test
    public void shouldReturnTransactionIdAddedToHeaderInResponseHeader() {

        String uuid = getUuid();
        Response actualPackResponse = given()
                .header(APPLICATION_NAME, TEST_HEADER).header(appUuidKey, uuid)
                .contentType(ContentType.JSON)
                .when()
                .get(getProductPackPath(), ProductPackFactory.PACK_ID)
                .then()
                .contentType(ContentType.JSON)
                .extract().response();

        assertTrue(StringUtils.equals(actualPackResponse.getHeader(appUuidKey), uuid));
    }

    @Test
    public void shouldReturnTransactionIdInResponseHeader() {

        Response actualPackResponse = given()
                .header(APPLICATION_NAME, TEST_HEADER)
                .contentType(ContentType.JSON)
                .when()
                .get(getProductPackPath(), ProductPackFactory.PACK_ID)
                .then().contentType(ContentType.JSON).extract().response();

        assertTrue(StringUtils.isNotBlank(actualPackResponse.getHeader(appUuidKey)));
    }


    private void withParameter(final String parameterName, final Object value) {

        parameters.put(parameterName, value);
    }

    private ValidatableResponse getPacksAndAssertSuccess(final Map<String, ?> parametersMap) {
        return
                given()
                        .config(validationConfig)
                        .contentType(ContentType.JSON)
                        .header(APPLICATION_NAME, TEST_HEADER)
                        .queryParams(parametersMap)
                        .when()
                        .get(getDetailsPath())
                        .then()
                        .contentType(ContentType.JSON)
                        .statusCode(SC_OK)
                        .body(matchesJsonSchemaInClasspath(PRODUCT_PACKS_200_SCHEMA_JSON));

    }

    private void assertResponseContainsProductPack(final ValidatableResponse response) {

        response.body(PACK_ID_PATH, is(newlyCreatedProductPacks.get(0).getPackID()));
        response.body(PRODUCT_ID_PATH, is(newlyCreatedProductPacks.get(0).getProductId()));
        response.body(PACK_VERSION_PATH, is(newlyCreatedProductPacks.get(0).getPackVersion().get(0).getVersion()));
        response.body(TRADE_ITEM_FORMAT_PATH, is(newlyCreatedProductPacks.get(0).getTradeItemFormat().value()));
        response.body(QUANTITY_UNITS_PATH, is(newlyCreatedProductPacks.get(0).getQuantityUnits()));
        response.body(BARCODES_PATH, is(newlyCreatedProductPacks.get(0).getBarcodes().getUpc()));

    }

    private ValidatableResponse shouldNotGetPacksAndAssertSuccess(final Map<String, ?> parametersMap) {
        return
                given()
                        .config(validationConfig)
                        .contentType(ContentType.JSON)
                        .header(APPLICATION_NAME, TEST_HEADER)
                        .queryParams(parametersMap)
                        .when()
                        .get(getDetailsPath())
                        .then()
                        .contentType(ContentType.JSON)
                        .statusCode(SC_OK)
                        .body(matchesJsonSchemaInClasspath((PRODUCT_PACKS_200_SCHEMA_JSON)))
                        .body(LIST_SIZE, is(0));
    }

    private void buildTestSetUp() {

        final int initialData = (int) productPackRepository.count();
        assertThat(initialData, is(0));

        createAndAddProductPack();

        final int newCount = (int) productPackRepository.count();
        assertThat(newCount, is(initialData + 1));
    }


    private void createAndAddProductPack() {

        final ProductPack productPack = createProductPack();
        newlyCreatedProductPacks = new ArrayList<>();
        newlyCreatedProductPacks.add(productPack);
        productPackRepository.save(productPack);

    }

    private ProductPack createProductPack() {
        return ProductPackFactory.getProductPack();
    }

    private String getDetailsPath() {
        return baseUrl + port + PATH + PRODUCT_PACKS_DETAILS_PATH;
    }

    private String getProductPackPath() {
        return baseUrl + port + PATH + PRODUCT_PACK_PATH;
    }

    private String getPostProductPackPath() {
        return baseUrl + port + PATH + PRODUCT_PACK_FILTERING_TRADE_ITEM_FORMAT_PATH;
    }

    private String getProductPackListingPath() {
        return baseUrl + port + PATH + PRODUCT_PACK_LISTING_PATH;
    }

    private static String getUuid() {
        return UUID.randomUUID().toString().toUpperCase().replace("-", "");
    }

    @Test
    public void shouldThrowExceptionForMalformedJson() {
        final String path = baseUrl + port + PATH + PRODUCT_PACK_FILTERING_TRADE_ITEM_FORMAT_PATH;
        given().config(relaxedValidationConfig).contentType(ContentType.JSON)
                .body(BODY_POST_MALFORMED_PRODUCTID_JSON)
                .post(path).then().contentType(ContentType.JSON).statusCode(HttpStatus.SC_BAD_REQUEST)
                .body(message, StringContains.containsString(errorMessageForMalformedJson))
                .and().body(message, StringContains.containsString("Error Reference:"));
    }
}