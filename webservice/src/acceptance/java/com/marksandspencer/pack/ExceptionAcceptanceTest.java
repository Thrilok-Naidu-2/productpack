package com.marksandspencer.pack;


import com.marksandspencer.pack.controller.ProductPackController;
import com.marksandspencer.pack.exception.NoPackFoundException;
import io.restassured.RestAssured;
import io.restassured.config.RestAssuredConfig;
import io.restassured.config.SSLConfig;
import io.restassured.http.ContentType;
import org.apache.http.HttpStatus;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@ExtendWith(SpringExtension.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
@DirtiesContext
@TestPropertySource(properties = {"spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.mongo.embedded.EmbeddedMongoAutoConfiguration"})
public class ExceptionAcceptanceTest {

    private String baseUrl = "http://localhost:";

    @LocalServerPort
    private int port;

    private String productPackServiceUri = "/api/packs/";

    private static final String errorMessage = "test error message that should be output in response body";

    private final RestAssuredConfig relaxedValidationConfig = RestAssured.config().sslConfig(new SSLConfig().relaxedHTTPSValidation());

    @MockBean(name = "productPackController")
    private ProductPackController mockProductPackController;

    @Test
    @DisplayName("Testing GET/will return  NoPackFoundException")
    public void testForNoPackFoundException() {
        when(mockProductPackController.getPacksByProductId(any())).thenThrow(new NoPackFoundException(errorMessage));
        final String path = baseUrl + port + productPackServiceUri + "v1/details?productId=000000000020001225";
        //http://localhost:8080/api/packs/v1/details?productId=000000000020001225
        RestAssured.given()
                .config(relaxedValidationConfig)
                .contentType(ContentType.JSON)
                .get(path)
                .then()
                .contentType(ContentType.JSON)
                .statusCode(HttpStatus.SC_NOT_FOUND)
                .body("message", containsString(errorMessage));

    }
}
