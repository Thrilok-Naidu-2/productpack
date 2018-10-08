package com.marksandspencer.pack.controller;

import io.restassured.module.mockmvc.RestAssuredMockMvc;
import org.junit.Before;
import org.junit.Test;
import org.springframework.data.web.PageableHandlerMethodArgumentResolver;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvcBuilder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static io.restassured.module.mockmvc.RestAssuredMockMvc.given;
import static org.apache.http.HttpStatus.SC_OK;
import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;


public class ProductPackUIControllerTest {

    private static final String META_SERVICE_GETTABDATA_PATH = "/api/meta/gettabdata";

    @Before
    public void setUp() {
        final MockMvcBuilder mockMvcBuilder = MockMvcBuilders.standaloneSetup(new ProductPackUIController())
                .setCustomArgumentResolvers(new PageableHandlerMethodArgumentResolver()).setControllerAdvice(new RestResponseEntityExceptionHandler());
        RestAssuredMockMvc.standaloneSetup(mockMvcBuilder);

    }

    @Test
    public void testGetTabData() throws Exception {

        given()
                .accept(APPLICATION_JSON_VALUE)
                .when()
                .get(META_SERVICE_GETTABDATA_PATH)
                .then()
                .statusCode(SC_OK)
                .assertThat(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON));
    }

}