package com.marksandspencer.dataextract.service;

import com.marksandspencer.dataextract.domain.status.DataExtractStatus;
import com.marksandspencer.dataextract.service.impl.DataExtractServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;

import static com.marksandspencer.dataextract.domain.status.ExtractStatus.COMPLETED;
import static com.marksandspencer.dataextract.domain.status.ExtractStatus.IN_PROGRESS;
import static com.marksandspencer.dataextract.domain.status.ExtractStatus.STARTED;
import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class DataExtractServiceTest {

    @Mock
    private DataExtractStatus dataExtractStatus;

    @Mock
    private DataExtractStatus newDataExtractStatus;

    @Mock
    private DataExtractStatusHelper statusHelper;

    @Mock
    private AsyncExtractor asyncExtractor;

    @InjectMocks
    private DataExtractServiceImpl dataExtractService;

    @Test
    public void shouldStartNewExtractIfNeedNewExtract() {
        when(statusHelper.getDataExtractStatus()).thenReturn(dataExtractStatus);
        when(statusHelper.needNewExtract(dataExtractStatus)).thenReturn(true);
        when(statusHelper.setExtractionStatus(STARTED)).thenReturn(newDataExtractStatus);

        final DataExtractStatus returnedStatus = dataExtractService.extractData();

        final InOrder inOrder = inOrder(statusHelper, asyncExtractor);
        inOrder.verify(statusHelper).setExtractionStatus(STARTED);
        inOrder.verify(asyncExtractor).startDataExtractAsync();

        assertEquals(newDataExtractStatus, returnedStatus);
    }

    @Test
    public void shouldNotStartNewExtractIfDoesNotNeedNewExtract() {
        final DataExtractStatus status = new DataExtractStatus("extractName", Instant.now(), COMPLETED);
        final DataExtractStatus expectedStatus = cloneStatus(status);

        when(statusHelper.getDataExtractStatus()).thenReturn(status);
        when(statusHelper.needNewExtract(status)).thenReturn(false);
        when(statusHelper.isDataExtractionRunning(status)).thenReturn(false);

        final DataExtractStatus returnedStatus = dataExtractService.extractData();

        assertEquals(expectedStatus, returnedStatus);

        verify(statusHelper, never()).setExtractionStatus(STARTED);
        verify(asyncExtractor, never()).startDataExtractAsync();
    }

    @Test
    public void shouldSetStatusToInProgressIfExtractAlreadyRunning() {
        final DataExtractStatus status = new DataExtractStatus("extractName", Instant.now(), STARTED);
        final DataExtractStatus expectedStatus = cloneStatus(status);
        expectedStatus.setExtractStatus(IN_PROGRESS);

        when(statusHelper.getDataExtractStatus()).thenReturn(status);
        when(statusHelper.needNewExtract(status)).thenReturn(false);
        when(statusHelper.isDataExtractionRunning(status)).thenReturn(true);

        final DataExtractStatus returnedStatus = dataExtractService.extractData();

        assertEquals(expectedStatus, returnedStatus);

        verify(statusHelper, never()).setExtractionStatus(STARTED);
        verify(asyncExtractor, never()).startDataExtractAsync();

    }

    private DataExtractStatus cloneStatus(final DataExtractStatus status) {
        return new DataExtractStatus(status.getExtractName(), status.getExtractTime(), status.getExtractStatus());
    }

}