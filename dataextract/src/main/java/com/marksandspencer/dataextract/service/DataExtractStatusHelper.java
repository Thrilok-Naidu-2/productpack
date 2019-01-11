package com.marksandspencer.dataextract.service;

import com.marksandspencer.dataextract.configuration.ProductPackExtractProcessingConfig;
import com.marksandspencer.dataextract.domain.status.DataExtractStatus;
import com.marksandspencer.dataextract.domain.status.ExtractStatus;
import com.marksandspencer.dataextract.helper.DataExtractTimeUtils;
import com.marksandspencer.dataextract.repository.DataExtractStatusRepository;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import static com.marksandspencer.dataextract.domain.status.ExtractStatus.IN_PROGRESS;
import static com.marksandspencer.dataextract.domain.status.ExtractStatus.STARTED;

public class DataExtractStatusHelper {

    private final DataExtractStatusRepository dataExtractStatusRepository;

    private final DataExtractTimeUtils dataExtractTimeUtils;

    private final String extractName;

    private final String dataextractExtension = ".json";

    private final String zippedDataextractExtension = ".json.gz";

    private final String productPackExtractName = "extract";

    private final ProductPackExtractProcessingConfig processingConfig;

    public DataExtractStatusHelper(DataExtractStatusRepository dataExtractStatusRepository, DataExtractTimeUtils dataExtractTimeUtils, String extractName, ProductPackExtractProcessingConfig processingConfig) {
        this.dataExtractStatusRepository = dataExtractStatusRepository;
        this.dataExtractTimeUtils = dataExtractTimeUtils;
        this.extractName = extractName;
        this.processingConfig = processingConfig;
    }

    public DataExtractStatus getDataExtractStatus() {
        return dataExtractStatusRepository.findByExtractName(extractName);
    }

    public DataExtractStatus getDataExtractStatusByRequestUrl(final String extractUrl) {
        return dataExtractStatusRepository.findByExtractNameAndExtractUrl(extractName , extractUrl );
    }

    public DataExtractStatus setExtractionStatusByUrl(final ExtractStatus status, final String urlCheck, final DataExtractStatus previousDataExtractStatus, final String transactionId) {
        return setExtractionStatusByUrl(status, urlCheck, previousDataExtractStatus.getBlobName(), previousDataExtractStatus.getZippedBlobName(), transactionId);
    }

    public DataExtractStatus setExtractionStatusByUrl(final ExtractStatus status, final String urlCheck, final String transactionId) {
        final String blobName = getBlobName(getCurrentTimestampAsString(), dataextractExtension);
        final String zippedBlobName = getBlobName(getCurrentTimestampAsString(), zippedDataextractExtension);
        return setExtractionStatusByUrl(status, urlCheck, blobName, zippedBlobName, transactionId);
    }

    public DataExtractStatus setExtractionStatusByUrl(final ExtractStatus status, final String urlCheck, final String blobName, final String zippedBlobName, final String transactionId) {
        DataExtractStatus dataExtractStatus = getDataExtractStatusByRequestUrl(urlCheck);
        if (dataExtractStatus == null) {
            dataExtractStatus = new DataExtractStatus(extractName, null, null, urlCheck, null, transactionId);
        }
        dataExtractStatus.setExtractStatus(status);
        dataExtractStatus.setExtractTime(dataExtractTimeUtils.getCurrentTime());
        dataExtractStatus.setBlobName(blobName);
        dataExtractStatus.setZippedBlobName(zippedBlobName);
        dataExtractStatus.setTransactionId(transactionId);
        dataExtractStatusRepository.save(dataExtractStatus);

        return dataExtractStatus;
    }

    public DataExtractStatus setExtractionStatus(final ExtractStatus status, final String transactionId) {
        DataExtractStatus dataExtractStatus = getDataExtractStatus();
        if (dataExtractStatus == null) {
            dataExtractStatus = new DataExtractStatus(extractName, null, null, null, null, transactionId);
        }
        dataExtractStatus.setExtractStatus(status);
        dataExtractStatus.setExtractTime(dataExtractTimeUtils.getCurrentTime());

        dataExtractStatusRepository.save(dataExtractStatus);

        return dataExtractStatus;
    }

    private String getBlobName(final String timestamp, final String extension) {
        return productPackExtractName + timestamp + extension;
    }

    private String getCurrentTimestampAsString() {
        final LocalDateTime localDateTime =  LocalDateTime.now();
        return localDateTime.format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss"));
    }

    public boolean isDataExtractionRunning(DataExtractStatus dataExtractStatus) {
        return dataExtractStatus != null && (STARTED == dataExtractStatus.getExtractStatus() || IN_PROGRESS == dataExtractStatus.getExtractStatus());
    }

    public boolean needNewExtract(DataExtractStatus dataExtractStatus, final String nameExtract) {
        if (dataExtractStatus == null) {
            return true;
        }

        ExtractStatus extractStatus = dataExtractStatus.getExtractStatus();

        switch (extractStatus) {
            case STARTED:
            case IN_PROGRESS: {
                return false;
            }
            case COMPLETED: {
                return hasExpired(dataExtractStatus, nameExtract);
            }
            case FAILED: {
                return true;
            }
            default: {
                throw new IllegalArgumentException("Unexpected extract status: " + extractStatus);
            }
        }
    }

    private boolean hasExpired(final DataExtractStatus dataExtractStatus, final String nameExtract) {
        return dataExtractTimeUtils.hasExpired(dataExtractStatus, nameExtract);
    }

    public String getExtractName() {
        return extractName;
    }

    public boolean isDataExtractFailed(final DataExtractStatus dataExtractStatus) {
        return isOldDataExtractHeartbeat(dataExtractStatus) && isOldDataExtractTime(dataExtractStatus);
    }

    private boolean isOldDataExtractHeartbeat(final DataExtractStatus dataExtractStatus) {
        return !isDataExtractWithHeartbeat(dataExtractStatus) || isOldTime(dataExtractStatus.getHeartbeat());
    }

    private boolean isDataExtractWithHeartbeat(final DataExtractStatus dataExtractStatus) {
        return dataExtractStatus.getHeartbeat() != null;
    }

    private boolean isOldDataExtractTime(final DataExtractStatus dataExtractStatus) {
        return !isDataExtractWithExtractTime(dataExtractStatus) || isOldTime(dataExtractStatus.getExtractTime());
    }

    private boolean isOldTime(final Instant time) {
        final Instant currentTime = dataExtractTimeUtils.getCurrentTime();
        final long ageInSeconds = Duration.between(time, currentTime).getSeconds();
        return ageInSeconds > processingConfig.getMaxHeartbeatAgeInSec();
    }

    private boolean isDataExtractWithExtractTime(final DataExtractStatus dataExtractStatus) {
        return dataExtractStatus.getExtractTime() != null;
    }

}
