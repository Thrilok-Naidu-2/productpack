package com.marksandspencer.dataextract.helper;

import com.marksandspencer.dataextract.configuration.ProductPackExtractProcessingConfig;
import com.marksandspencer.dataextract.domain.status.DataExtractStatus;
import org.springframework.util.Assert;

import java.time.Instant;
import java.time.temporal.ChronoUnit;


public class DataExtractTimeUtils {

    private final ProductPackExtractProcessingConfig processingConfig;

    public DataExtractTimeUtils(final ProductPackExtractProcessingConfig processingConfig) {
        this.processingConfig = processingConfig;
    }

    public Instant getCurrentTime() {
        return Instant.now();
    }

    public Instant getExpectedTime(Instant startedAt) {
        if (startedAt == null) {
            return null;
        }

        return startedAt.plus(processingConfig.getEstimatedTimeToCreateInSec(), ChronoUnit.SECONDS);
    }

    public Instant getExpiryTime(DataExtractStatus dataExtractStatus, String nameExtract) {
        if (dataExtractStatus.getExtractTime() == null) {
            return null;
        }

        int expiryTime = processingConfig.getExtractIntervalMap().containsKey(nameExtract) ? processingConfig.getExtractIntervalMap().get(nameExtract) : processingConfig.getExtractInterval();

        return dataExtractStatus.getExtractTime().plus(expiryTime, ChronoUnit.HOURS);
    }

    public boolean hasExpired(DataExtractStatus dataExtractStatus, String nameExtract) {
        Assert.notNull(dataExtractStatus.getExtractTime());

        Instant currentTime = getCurrentTime();

        int expiryTime = processingConfig.getExtractIntervalMap().containsKey(nameExtract) ? processingConfig.getExtractIntervalMap().get(nameExtract) : processingConfig.getExtractInterval();

        return ChronoUnit.HOURS.between(dataExtractStatus.getExtractTime(), currentTime) >=  expiryTime;
    }
}
