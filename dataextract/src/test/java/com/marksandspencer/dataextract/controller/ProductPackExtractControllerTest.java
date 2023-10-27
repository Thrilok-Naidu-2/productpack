package com.marksandspencer.dataextract.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.marksandspencer.dataextract.domain.ProductPackRequest;
import com.marksandspencer.dataextract.domain.response.DataExtractResponse;
import com.marksandspencer.dataextract.domain.status.DataExtractStatus;
import com.marksandspencer.dataextract.helper.ProductPackRequestBuilder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.startsWith;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;

@ExtendWith(MockitoExtension.class)
public class ProductPackExtractControllerTest extends AbstractExtractControllerTest {

    private static final String REST_URL = "/api/packs/v1/dataextract";

    public static final String ERROR_MESSAGE_HEAD = "Internal Server Error. Reference: ";

    protected static final int HTTP_CODE_INVALID_ARGUMENTS = 400;

    protected static final int HTTP_CODE_INTERNAL_SERVER_ERROR = 500;

    @InjectMocks
    private ProductPackExtractController productPackExtractController;

    private ProductPackRequest productPackRequest;

    @Mock
    private ProductPackRequestBuilder productPackRequestBuilder;


    @Override
    protected AbstractExtractController getController() {
        return productPackExtractController;
    }

    @Override
    protected String getPath() {
        return REST_URL;
    }

    @BeforeEach
    public void setup() {
        mockMvc = MockMvcBuilders.standaloneSetup(productPackExtractController).build();
        dataExtractStatus = new DataExtractStatus( null , null , null , null, null, null);
        productPackRequest = new ProductPackRequest();
    }

    @Test
    public void shouldReturnResponseBasedOnStatus() throws Exception {
        givenProductPackRequestAndSuccessInput();

        assertExpectedSuccessResponse();
    }

    @Test
    public void shouldReturnErrorMessageForException() throws Exception {
        givenErrorScenario();

        assertErrorResponse();
    }

    private void givenProductPackRequestAndSuccessInput() {
        buildProductPackRequest();
        when(dataExtractService.extractData(any(ProductPackRequest.class))).thenReturn(dataExtractStatus);
        when(responseBuilder.createResponse(dataExtractStatus)).thenReturn(DUMMY_RESPONSE);
        when(responseBuilder.selectStatusCode(dataExtractStatus)).thenReturn(ANY_STATUS_CODE);
    }


    private void assertExpectedSuccessResponse() throws Exception {
        mockMvc
                .perform(get(REST_URL).accept(MediaType.APPLICATION_JSON))
                .andExpect(status().is(ANY_STATUS_CODE.value()))
                .andExpect(content().json(asJson(DUMMY_RESPONSE)));
    }


    private void givenErrorScenario() {
        buildProductPackRequest();
        Throwable throwable = new NullPointerException(TEST_EXCEPTION_MESSAGE);
        when(dataExtractService.extractData(any(ProductPackRequest.class))).thenThrow(throwable);
        when(responseBuilder.createErrorResponse(anyString())).thenReturn(ERROR_RESPONSE);
    }

    private void assertErrorResponse() throws Exception {
        mockMvc
                .perform(get(REST_URL).accept(MediaType.APPLICATION_JSON))
                .andExpect(status().is(HTTP_CODE_INTERNAL_SERVER_ERROR))
                .andExpect(content().json(asJson(ERROR_RESPONSE)));

        ArgumentCaptor<String> argument = ArgumentCaptor.forClass(String.class);
        verify(responseBuilder).createErrorResponse(argument.capture());
        String message = argument.getValue();
        assertThat(message, startsWith(ERROR_MESSAGE_HEAD));
    }


    private void assertInvalidArguments(final String url) throws Exception {
        mockMvc
                .perform(get(url).accept(MediaType.APPLICATION_JSON))
                .andExpect(status().is(HTTP_CODE_INVALID_ARGUMENTS));
    }

    public String asJson(DataExtractResponse response) throws JsonProcessingException {
        return new ObjectMapper().writeValueAsString(response);
    }


    private void buildProductPackRequest() {

        when(productPackRequestBuilder.url(anyString())).thenReturn(productPackRequestBuilder);
        when(productPackRequestBuilder.build()).thenReturn(productPackRequest);
    }

}
