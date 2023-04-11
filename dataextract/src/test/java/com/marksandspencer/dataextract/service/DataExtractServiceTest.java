package com.marksandspencer.dataextract.service;

import com.marksandspencer.dataextract.domain.ProductPackRequest;
import com.marksandspencer.dataextract.domain.status.DataExtractStatus;
import com.marksandspencer.dataextract.domain.status.ExtractStatus;
import com.marksandspencer.dataextract.service.impl.DataExtractServiceImpl;
import com.marksandspencer.utils.serverless.domain.DynamicPodAppProperties;
import com.marksandspencer.utils.serverless.domain.KubernetesParameters;
import com.marksandspencer.utils.serverless.service.KubernetesPodService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.concurrent.Executor;

import static com.marksandspencer.dataextract.domain.status.ExtractStatus.IN_PROGRESS;
import static com.marksandspencer.dataextract.domain.status.ExtractStatus.RESTARTED;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.never;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.WARN)
public class DataExtractServiceTest {

    @Mock
    private  DataExtractStatusHelper statusHelper;

    @Mock
    private  DataExtractHelper dataExtractHelper;

    @Mock
    private KubernetesPodService kubernetesPodService;

    @Mock
    private KubernetesParameters kubernetesParameters;

    @InjectMocks
    private DataExtractServiceImpl dataExtractService;

    @Mock
    private Executor executor;

    private static final String URL = "/api/packs/v1/dataextract";

    private static final String EXTRACT_NAME = "productPack";

    private static final String statusId = "1000";

    private static final Instant START_TIMESTAMP = Instant.now().minus(1, ChronoUnit.DAYS);

    ProductPackRequest productPackRequest;

    DataExtractStatus dataExtractStatus;

    @BeforeEach
    public void setUp() {
        productPackRequest = new ProductPackRequest();
        dataExtractStatus = new DataExtractStatus(EXTRACT_NAME , START_TIMESTAMP, null , null, START_TIMESTAMP, null);
    }

    @Test
    public void shouldStartNewExtractIfNeedNewExtract() {

        givenProductPackRequest();

        mockCommonBehaviour();

        mockNeedNewExtractTrue();

        whenExtractData();

        thenAssertNewExtractIsStartedAndAciContainerIsInvoked();
    }


    @Test
    public void shouldNotStartNewExtractIfDoesNotNeedNewExtract() {

        givenProductPackRequest();

        mockCommonBehaviour();

        mockNeedNewExtractFalse();

        mockFailedExtract(false);

        whenExtractData();

        thenAssertAciContainerIsNotInvoked();

    }

    @Test
    public void shouldSetStatusAsInProgressIfExtractIsRunning() {

        givenProductPackRequest();

        mockCommonBehaviour();

        mockNeedNewExtractFalse();

        mockFailedExtract(false);

        whenExtractData();

        thenAssertExtractIsInProgress();
    }

    @Test
    public void shouldSetStatusAsRestartedIfExtractHasFailed() {

        givenProductPackRequest();

        mockCommonBehaviour();

        mockNeedNewExtractFalse();

        mockFailedExtract(true);

        whenExtractData();

        thenAssertExtractIsRestarted();
    }

    private void givenProductPackRequest() {
        productPackRequest.setUrl(URL);
    }

    private void mockCommonBehaviour() {
        when(statusHelper.getDataExtractStatusByRequestUrl(URL)).thenReturn(dataExtractStatus);
        when(statusHelper.setExtractionStatusByUrl(any() , any(), any())).thenReturn(dataExtractStatus);
        when(statusHelper.setExtractionStatusByUrl(any() , any(), any(), any())).thenReturn(dataExtractStatus);
        when(dataExtractHelper.populateDataExtractVariables(productPackRequest , dataExtractStatus.getId(), "x-transaction-id", null)).thenReturn(new DynamicPodAppProperties());
    }

    private void mockNeedNewExtractTrue() {
        when(statusHelper.needNewExtract(dataExtractStatus)).thenReturn(true);
    }

    private void mockNeedNewExtractFalse() {
        when(statusHelper.needNewExtract(dataExtractStatus)).thenReturn(false);
        when(statusHelper.isDataExtractionRunning(dataExtractStatus)).thenReturn(true);
    }

    private void mockFailedExtract(final boolean hasFailed) {
        when(statusHelper.isDataExtractFailed(dataExtractStatus)).thenReturn(hasFailed);

    }

    private void whenExtractData() {
        dataExtractService.extractData(productPackRequest);
    }

    private void thenAssertNewExtractIsStartedAndAciContainerIsInvoked() {
        verify(statusHelper , times(1) ).setExtractionStatusByUrl(any() , any(), any());
        verify(kubernetesPodService , times(1)).createKubernetesPod( any() , any(), any(), any());
    }

    private void thenAssertAciContainerIsNotInvoked() {
        verify(statusHelper , never()).setExtractionStatusByUrl(ExtractStatus.STARTED , productPackRequest.getUrl(), null);
        verify(kubernetesPodService , never() ).createKubernetesPod( any() , any(), any(), any());
        Assertions.assertEquals(dataExtractStatus.getExtractStatus() , IN_PROGRESS);
    }

    private void thenAssertExtractIsInProgress() {
        verify(statusHelper , never()).setExtractionStatusByUrl(ExtractStatus.STARTED , productPackRequest.getUrl(), null);
        verify(kubernetesPodService , never() ).createKubernetesPod( any() , any(), any(), any());
        Assertions.assertEquals(dataExtractStatus.getExtractStatus() , IN_PROGRESS);
    }

    private void thenAssertExtractIsRestarted() {
        verify(statusHelper , times(1) ).setExtractionStatusByUrl(any() , any(), any() , any());
        verify(kubernetesPodService , times(1)).createKubernetesPod( any() , any(), any(), any());
        Assertions.assertEquals(dataExtractStatus.getExtractStatus() , RESTARTED);
    }

}