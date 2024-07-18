package com.marksandspencer.dataextract.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.marksandspencer.dataextract.domain.ProductPackRequest;
import com.marksandspencer.dataextract.domain.response.DataExtractResponse;
import com.marksandspencer.dataextract.domain.response.ErrorResponse;
import com.marksandspencer.dataextract.domain.response.OngoingResponse;
import com.marksandspencer.dataextract.domain.status.DataExtractStatus;
import com.marksandspencer.dataextract.service.DataExtractService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.Instant;

import static com.marksandspencer.dataextract.domain.status.ExtractStatus.STARTED;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.startsWith;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
public abstract class AbstractExtractControllerTest {

    protected static final Instant CURRENT_TIME = Instant.parse("2017-06-19T10:20:30.456Z");

    protected static final Instant EXPECTED_AT = Instant.parse("2017-06-19T11:20:30.456Z");

    protected static final String SAS_TEST_URL = "https://sastesturl";

    protected static final String SAS_TEST_ZIP_URL = "https://sastestzipurl";

    protected static final HttpStatus ANY_STATUS_CODE = HttpStatus.ACCEPTED;

    protected static final int HTTP_CODE_INTERNAL_SERVER_ERROR = 500;

    protected static final String TEST_EXCEPTION_MESSAGE = "TestException";

    private static final String TRANSACTION_ID = "1a32f58930o";

    protected static final OngoingResponse DUMMY_RESPONSE = new OngoingResponse(STARTED, SAS_TEST_URL, SAS_TEST_ZIP_URL, CURRENT_TIME, EXPECTED_AT, TRANSACTION_ID);

    protected static final ErrorResponse ERROR_RESPONSE = new ErrorResponse(TEST_EXCEPTION_MESSAGE);

    protected MockMvc mockMvc;

    @Mock
    protected DataExtractService dataExtractService;

    @Mock
    protected ResponseBuilder responseBuilder;

    @Mock
    protected DataExtractStatus dataExtractStatus;

    @Mock
    protected ProductPackRequest productPackRequest;

    protected abstract AbstractExtractController getController();

    protected abstract String getPath();

    @BeforeEach
    public void setup() {
        mockMvc = MockMvcBuilders.standaloneSetup(getController()).build();
        productPackRequest = new ProductPackRequest();
    }

    @Test
    public void shouldReturnResponseBasedOnStatus() throws Exception {
        when(dataExtractService.extractData(productPackRequest)).thenReturn(dataExtractStatus);
        when(responseBuilder.createResponse(dataExtractStatus)).thenReturn(DUMMY_RESPONSE);
        when(responseBuilder.selectStatusCode(dataExtractStatus)).thenReturn(ANY_STATUS_CODE);

        mockMvc
                .perform(get(getPath()).accept(MediaType.APPLICATION_JSON))
                .andExpect(status().is(ANY_STATUS_CODE.value()))
                .andExpect(content().json(asJson(DUMMY_RESPONSE)));
    }

    @Test
    public void shouldReturnErrorMessageForException() throws Exception {
        Throwable throwable = new NullPointerException(TEST_EXCEPTION_MESSAGE);
        when(dataExtractService.extractData(productPackRequest)).thenThrow(throwable);
        when(responseBuilder.createErrorResponse(anyString())).thenReturn(ERROR_RESPONSE);

        mockMvc
                .perform(get(getPath()).accept(MediaType.APPLICATION_JSON))
                .andExpect(status().is(HTTP_CODE_INTERNAL_SERVER_ERROR))
                .andExpect(content().json(asJson(ERROR_RESPONSE)));

        ArgumentCaptor<String> argument = ArgumentCaptor.forClass(String.class);
        verify(responseBuilder).createErrorResponse(argument.capture());
        String message = argument.getValue();
        assertThat(message, startsWith(AbstractExtractController.ERROR_MESSAGE_HEAD));
        //TODO: validate UUID
    }

    public String asJson(DataExtractResponse response) throws JsonProcessingException {
        return new ObjectMapper().writeValueAsString(response);
    }

}