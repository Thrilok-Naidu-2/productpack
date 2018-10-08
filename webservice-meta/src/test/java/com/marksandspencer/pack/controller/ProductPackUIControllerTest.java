package com.marksandspencer.pack.controller;

import io.restassured.module.mockmvc.RestAssuredMockMvc;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.web.PageableHandlerMethodArgumentResolver;
import org.springframework.http.MediaType;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;
import org.springframework.test.context.web.WebAppConfiguration;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MockMvcBuilder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static io.restassured.module.mockmvc.RestAssuredMockMvc.given;
import static org.apache.http.HttpStatus.SC_OK;
import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;

@RunWith(SpringJUnit4ClassRunner.class)
@WebAppConfiguration
@ContextConfiguration
public class ProductPackUIControllerTest {

    @Autowired
    private WebApplicationContext webApplicationContext;

    private MockMvc mockMvc;

    private static final String META_SERVICE_GETTABDATA_PATH = "/api/meta/gettabdata";

    @Configuration
    @EnableAutoConfiguration
    public static class Config {

        @Bean
        public ProductPackUIControllerTest productPackUIControllerTest() {
            return new ProductPackUIControllerTest();
        }
    }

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