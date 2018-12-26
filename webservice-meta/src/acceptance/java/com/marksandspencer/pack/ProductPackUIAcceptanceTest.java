package com.marksandspencer.pack;

import io.restassured.RestAssured;
import io.restassured.config.RestAssuredConfig;
import io.restassured.config.SSLConfig;
import org.apache.http.HttpStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.web.server.LocalServerPort;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import static io.restassured.RestAssured.basic;
import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.containsString;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@ExtendWith(SpringExtension.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
@TestPropertySource(properties = {"security.basic.enabled = false"})
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@ActiveProfiles("test")
public class ProductPackUIAcceptanceTest {

    @Value("${test.user.name}")
    private String username;

    @Value("${test.user.password}")
    private String password;

    private String baseUrl = "http://localhost:";

    @LocalServerPort
    private int port;

    private static final String META_SERVICE_GETTABDATA_PATH = "/api/meta/gettabdata";

    private final RestAssuredConfig relaxedValidationConfig = RestAssured.config().sslConfig(new SSLConfig().relaxedHTTPSValidation());

    @BeforeEach
    public void setUp() {
        RestAssured.authentication = basic(username, password);
    }

    @Test
    public void shouldGetTabData() {
        final String path = baseUrl + port + META_SERVICE_GETTABDATA_PATH;
        given()
                .config(relaxedValidationConfig)
                .accept(MediaType.APPLICATION_JSON_VALUE)
                .get(path)
                .then()
                .statusCode(HttpStatus.SC_OK)
                .body(containsString("tabData"));
    }
}