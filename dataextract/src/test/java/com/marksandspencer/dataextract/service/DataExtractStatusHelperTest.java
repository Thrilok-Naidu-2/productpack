package com.marksandspencer.dataextract.service;

import com.marksandspencer.dataextract.configuration.ProductPackExtractProcessingConfig;
import com.marksandspencer.dataextract.domain.status.DataExtractStatus;
import com.marksandspencer.dataextract.helper.DataExtractTimeUtils;
import com.marksandspencer.dataextract.repository.DataExtractStatusRepository;
import com.marksandspencer.dataextract.repository.ProductPackRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.time.Instant;

import static com.marksandspencer.dataextract.domain.status.ExtractStatus.COMPLETED;
import static com.marksandspencer.dataextract.domain.status.ExtractStatus.FAILED;
import static com.marksandspencer.dataextract.domain.status.ExtractStatus.IN_PROGRESS;
import static com.marksandspencer.dataextract.domain.status.ExtractStatus.STARTED;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class DataExtractStatusHelperTest {

    private static final Instant EXTRACT_TIME = Instant.now();

    private static final String EXTRACT_NAME = "extractName1";

    private static final String EXTRACT_URL = "/api/packs/v1/dataextract";

    @Mock
    private DataExtractStatusRepository dataExtractStatusRepository;

    @Mock
    private DataExtractTimeUtils dataExtractTimeUtils;

    @Mock
    private DataExtractStatus dataExtractStatus;

    private DataExtractStatusHelper dataExtractStatusHelper;

    @Mock
    private ProductPackExtractProcessingConfig processingConfig;


    @BeforeEach
    public void setup() {
        dataExtractStatusHelper = new DataExtractStatusHelper(dataExtractStatusRepository, dataExtractTimeUtils, EXTRACT_NAME, processingConfig);
    }

    @Test
    public void shouldSetStatusAndTimeForExistingStatusWhenSettingStatus() {
        when(dataExtractStatusRepository.findByExtractName(EXTRACT_NAME)).thenReturn(dataExtractStatus);
        when(dataExtractTimeUtils.getCurrentTime()).thenReturn(EXTRACT_TIME);

        dataExtractStatusHelper.setExtractionStatus(COMPLETED);

        verify(dataExtractStatus).setExtractStatus(COMPLETED);
        verify(dataExtractStatus).setExtractTime(EXTRACT_TIME);
        verify(dataExtractStatus, never()).setId(anyString());
        verify(dataExtractStatus, never()).setExtractName(anyString());
        verify(dataExtractStatusRepository).save(dataExtractStatus);
    }

    @Test
    public void shouldCreateNewStatusIfDoesNotExistWhenSettingStatus() {
        when(dataExtractStatusRepository.findByExtractName(EXTRACT_NAME)).thenReturn(null);
        when(dataExtractTimeUtils.getCurrentTime()).thenReturn(EXTRACT_TIME);

        DataExtractStatus dataExtractStatus = dataExtractStatusHelper.setExtractionStatus(IN_PROGRESS);

        assertEquals(IN_PROGRESS, dataExtractStatus.getExtractStatus());
        assertEquals(EXTRACT_NAME, dataExtractStatus.getExtractName());
        assertEquals(EXTRACT_TIME, dataExtractStatus.getExtractTime());
        verify(dataExtractStatusRepository).save(eq(new DataExtractStatus(EXTRACT_NAME, EXTRACT_TIME, IN_PROGRESS, null, EXTRACT_TIME, null)));
    }

    @Test
    public void shouldFlagAsRunningWhenExtractStarted() {
        final DataExtractStatus dataExtractStatus = new DataExtractStatus(EXTRACT_NAME, EXTRACT_TIME, STARTED, EXTRACT_URL, EXTRACT_TIME, null);

        final boolean isRunning = dataExtractStatusHelper.isDataExtractionRunning(dataExtractStatus);

        assertTrue(isRunning);
    }

    @Test
    public void shouldFlagAsRunningWhenExtractInProgress() {
        final DataExtractStatus dataExtractStatus = new DataExtractStatus(EXTRACT_NAME, EXTRACT_TIME, IN_PROGRESS, EXTRACT_URL, EXTRACT_TIME, null);

        final boolean isRunning = dataExtractStatusHelper.isDataExtractionRunning(dataExtractStatus);

        assertTrue(isRunning);
    }

    @Test
    public void shouldNotFlagAsRunningWhenExtractCompleted() {
        final DataExtractStatus dataExtractStatus = new DataExtractStatus(EXTRACT_NAME, EXTRACT_TIME, COMPLETED, EXTRACT_URL, EXTRACT_TIME, null);

        final boolean isRunning = dataExtractStatusHelper.isDataExtractionRunning(dataExtractStatus);

        assertFalse(isRunning);
    }

    @Test
    public void shouldNotFlagAsRunningWhenExtractFailed() {
        final DataExtractStatus dataExtractStatus = new DataExtractStatus(EXTRACT_NAME, EXTRACT_TIME, FAILED, EXTRACT_URL, EXTRACT_TIME, null);

        final boolean isRunning = dataExtractStatusHelper.isDataExtractionRunning(dataExtractStatus);

        assertFalse(isRunning);
    }

    @Test
    public void shouldNotFlagAsRunningBeforeFirstExtract() {

        final boolean isRunning = dataExtractStatusHelper.isDataExtractionRunning(null);

        assertFalse(isRunning);
    }

    @Test
    public void shouldNeedNewExtractAtFirstTime() {

        final boolean needNewExtract = dataExtractStatusHelper.needNewExtract(null, null);

        assertTrue(needNewExtract);
    }

    @Test
    public void shouldNeedNewExtractWhenLastGeneratedExtractFailed() {
        final DataExtractStatus dataExtractStatus = new DataExtractStatus(EXTRACT_NAME, EXTRACT_TIME, FAILED, EXTRACT_URL, EXTRACT_TIME, null);

        final boolean needNewExtract = dataExtractStatusHelper.needNewExtract(dataExtractStatus, null);

        assertTrue(needNewExtract);
    }

    @Test
    public void shouldNeedNewExtractWhenLastGeneratedExtractHasExpired() {
        when(dataExtractTimeUtils.getCurrentTime()).thenReturn(Instant.now());
        final DataExtractStatus dataExtractStatus = new DataExtractStatus(EXTRACT_NAME, EXTRACT_TIME, COMPLETED, EXTRACT_URL, EXTRACT_TIME, null);
        when(dataExtractTimeUtils.hasExpired(dataExtractStatus)).thenReturn(true);

        final boolean needNewExtract = dataExtractStatusHelper.needNewExtract(dataExtractStatus, null);

        assertTrue(needNewExtract);
    }

    @Test
    public void shouldNotNeedNewExtractWhenLastGeneratedExtractHasNotExpired() {
        when(dataExtractTimeUtils.getCurrentTime()).thenReturn(Instant.now());
        final DataExtractStatus dataExtractStatus = new DataExtractStatus(EXTRACT_NAME, EXTRACT_TIME, COMPLETED, EXTRACT_URL, EXTRACT_TIME, null);
        when(dataExtractTimeUtils.hasExpired(dataExtractStatus)).thenReturn(false);

        final boolean needNewExtract = dataExtractStatusHelper.needNewExtract(dataExtractStatus, null);

        assertFalse(needNewExtract);
    }

    @Test
    public void shouldNotNeedNewExtractIfJustStarted() {
            final DataExtractStatus dataExtractStatus = new DataExtractStatus(EXTRACT_NAME, EXTRACT_TIME, STARTED, EXTRACT_URL, EXTRACT_TIME, null);

            final boolean needNewExtract = dataExtractStatusHelper.needNewExtract(dataExtractStatus, null);

            assertFalse(needNewExtract);
    }

    @Test
    public void shouldNotNeedNewExtractIfInProgress() {
            final DataExtractStatus dataExtractStatus = new DataExtractStatus(EXTRACT_NAME, EXTRACT_TIME, IN_PROGRESS, EXTRACT_URL, EXTRACT_TIME, null);

            final boolean needNewExtract = dataExtractStatusHelper.needNewExtract(dataExtractStatus, null);

            assertFalse(needNewExtract);
    }

}
