package com.marksandspencer.pack;

import com.marksandspencer.pack.configuration.ProductPackConfig;
import com.marksandspencer.pack.configuration.UserConfig;
import com.marksandspencer.utils.backwardcompatibility.model.ResponseBodyDifference;
import com.marksandspencer.utils.backwardcompatibility.model.ResponseDifference;
import io.restassured.RestAssured;
import io.restassured.config.RestAssuredConfig;
import io.restassured.config.SSLConfig;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.web.server.LocalServerPort;
import org.springframework.test.context.ActiveProfiles;

import java.io.IOException;

import static com.marksandspencer.utils.backwardcompatibility.compare.ResponseDiffUtil.compareResponses;
import static com.marksandspencer.utils.string.StringUtil.isNullOrEmpty;
import static io.restassured.RestAssured.basic;
import static io.restassured.RestAssured.given;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;
import static org.springframework.util.CollectionUtils.isEmpty;

@SpringBootTest(webEnvironment = RANDOM_PORT)
@ActiveProfiles("backwardcompatibility")
public class RegressionTest {

    private static final String GET_PRODUCT_PACK_BY_PRODUCT_ID = "/api/packs/v1/details?productId=000000020026058001";

    private static final String GET_PRODUCT_PACK_BY_PACK_ID = "/api/packs/v1/id/000000000060194345DIS";

    private static final String GET_ALL_PRODUCT_PACK = "/api/packs/v1/listing";

    private static final String GET_ALL_PRODUCT_PACKS_BY_PRODUCT_IDS = "/api/packs/v1/ids";

    private static final String BODY_POST_PRODUCT_IDS_JSON = "{\"productIds\":[\"000000000060194345\"]}";

    private final RestAssuredConfig relaxedValidationConfig = RestAssured.config().sslConfig(new SSLConfig().relaxedHTTPSValidation());

    @Autowired
    private ProductPackConfig productPackConfig;

    @Autowired
    private UserConfig userConfig;

    @Value("${primary.endpoint}")
    private String primaryHost;

    @LocalServerPort
    private int port;

    private String path;


    @BeforeEach
    public void doFirst() {
        final UserConfig.User user = userConfig.getUser();
        RestAssured.authentication = basic(user.getName(), user.getPassword());
        path = productPackConfig.getEndpoint() + ":" + port;
    }

    @Test
    void shouldGetProductPackByProductIdBeBackwardsCompatible() throws IOException {
        Response candidateResponse = given().config(relaxedValidationConfig).get(path + GET_PRODUCT_PACK_BY_PRODUCT_ID);
        Response primaryResponse = given().config(relaxedValidationConfig).get(primaryHost + GET_PRODUCT_PACK_BY_PRODUCT_ID);

        ResponseDifference responseDifference = compareResponses(primaryResponse, candidateResponse);
        assertBackwardsCompatibility(responseDifference);
    }

    @Test
    void shouldGetProductPackByPackIdBeBackwardsCompatible() throws IOException {
        Response candidateResponse = given().config(relaxedValidationConfig).get(path + GET_PRODUCT_PACK_BY_PACK_ID);
        Response primaryResponse = given().config(relaxedValidationConfig).get(primaryHost + GET_PRODUCT_PACK_BY_PACK_ID);

        ResponseDifference responseDifference = compareResponses(primaryResponse, candidateResponse);
        assertBackwardsCompatibility(responseDifference);
    }

    @Test
    void shouldGetAllProductPackBeBackwardsCompatible() throws IOException {
        Response candidateResponse = given().config(relaxedValidationConfig).get(path + GET_ALL_PRODUCT_PACK);
        Response primaryResponse = given().config(relaxedValidationConfig).get(primaryHost + GET_ALL_PRODUCT_PACK);

        ResponseDifference responseDifference = compareResponses(primaryResponse, candidateResponse);
        assertBackwardsCompatibility(responseDifference);
    }

    @Test
    void shouldGetAllProductPacksByProductIdsBeBackwardsCompatible() throws IOException {
        Response candidateResponse = given().config(relaxedValidationConfig).contentType(ContentType.JSON).body(BODY_POST_PRODUCT_IDS_JSON).post(path + GET_ALL_PRODUCT_PACKS_BY_PRODUCT_IDS);
        Response primaryResponse = given().config(relaxedValidationConfig).contentType(ContentType.JSON).body(BODY_POST_PRODUCT_IDS_JSON).post(primaryHost + GET_ALL_PRODUCT_PACKS_BY_PRODUCT_IDS);

        ResponseDifference responseDifference = compareResponses(primaryResponse, candidateResponse);
        assertBackwardsCompatibility(responseDifference);
    }

    private void assertBackwardsCompatibility(final ResponseDifference responseDifference) {
        ResponseBodyDifference responseBodyDifference = responseDifference.getResponseBodyDiff();
        if (!isEmpty(responseBodyDifference.getEntriesOnlyOnCandidate())) {
            System.out.println("Warning, Entries Only On Candidate: " + responseBodyDifference.getEntriesOnlyOnCandidate());
        }
        assertAll(
                () -> assertThat("HTTP status:" + responseDifference.getStatusDiff(), isNullOrEmpty(responseDifference.getStatusDiff())),
                () -> assertThat("Entries only on primary:" + responseBodyDifference.getEntriesOnlyOnPrimary(), isEmpty(responseBodyDifference.getEntriesOnlyOnPrimary())),
                () -> assertThat("Entries differing:" + responseBodyDifference.getEntriesDiffering(), isEmpty(responseBodyDifference.getEntriesDiffering()))
        );
    }
}

