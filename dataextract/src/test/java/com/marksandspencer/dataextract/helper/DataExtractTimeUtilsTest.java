package com.marksandspencer.dataextract.helper;

import com.marksandspencer.dataextract.configuration.ProductPackExtractProcessingConfig;
import com.marksandspencer.dataextract.domain.status.DataExtractStatus;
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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class DataExtractTimeUtilsTest {

    private static final int EXTRACT_INTERVAL = 5;

    public static final int TIME_TO_CREATE_SEC = 75;

    DataExtractStatus dataExtractStatus = new DataExtractStatus(null, null, null, null, null, null);

    @Mock
    ProductPackExtractProcessingConfig processingConfig;

    @InjectMocks
    private DataExtractTimeUtils dataExtractTimeUtils;

    @BeforeEach
    public void setup() {
        when(processingConfig.getExtractInterval()).thenReturn(EXTRACT_INTERVAL);
        when(processingConfig.getEstimatedTimeToCreateInSec()).thenReturn(TIME_TO_CREATE_SEC);
    }

    @Test
    public void getExpectedTime() {
        Instant startedAt = Instant.now();
        Instant expectedTime = dataExtractTimeUtils.getExpectedTime(startedAt);

        assertEquals(TIME_TO_CREATE_SEC, ChronoUnit.SECONDS.between(startedAt, expectedTime));
    }

    @Test
    public void getExpiryTime() {
        Instant createdAt = Instant.now();
        dataExtractStatus.setExtractTime(createdAt);
        Instant expiryTime = dataExtractTimeUtils.getExpiryTime(dataExtractStatus);

        assertEquals(EXTRACT_INTERVAL, ChronoUnit.HOURS.between(createdAt, expiryTime));
    }

    @Test
    public void hasExpiredIfElapsedTimeMoreThenExtractInterval() {
        Instant currentTime = Instant.now();

        Instant extractTime = currentTime.minus(EXTRACT_INTERVAL, ChronoUnit.HOURS).minus(1, ChronoUnit.SECONDS);
        dataExtractStatus.setExtractTime(extractTime);
        boolean hasExpired = dataExtractTimeUtils.hasExpired(dataExtractStatus);

        assertTrue(hasExpired);
;
    }

    @Test
    public void hasExpiredIfElapsedTimeEqualToExtractInterval() {
        Instant currentTime = Instant.now();

        Instant extractTime = currentTime.minus(EXTRACT_INTERVAL, ChronoUnit.HOURS);
        dataExtractStatus.setExtractTime(extractTime);
        boolean hasExpired = dataExtractTimeUtils.hasExpired(dataExtractStatus);

        assertTrue(hasExpired);
    }

    @Test
    public void hasNotExpiredIfElapsedTimeLessThenExtractInterval() {
        Instant currentTime = Instant.now();

        Instant extractTime = currentTime.minus(EXTRACT_INTERVAL, ChronoUnit.HOURS).plus(1, ChronoUnit.SECONDS);
        dataExtractStatus.setExtractTime(extractTime);
        boolean hasExpired = dataExtractTimeUtils.hasExpired(dataExtractStatus);

        assertFalse(hasExpired);
    }

}
