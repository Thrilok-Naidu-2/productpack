package com.marksandspencer.dataextract.service;

import com.marksandspencer.dataextract.configuration.ProductPackExtractProcessingConfig;
import com.marksandspencer.dataextract.domain.status.DataExtractStatus;
import com.marksandspencer.dataextract.domain.status.ExtractStatus;
import com.marksandspencer.dataextract.helper.DataExtractTimeUtils;
import com.marksandspencer.dataextract.repository.DataExtractStatusRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DuplicateKeyException;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import static com.marksandspencer.dataextract.domain.status.ExtractStatus.IN_PROGRESS;
import static com.marksandspencer.dataextract.domain.status.ExtractStatus.RESTARTED;
import static com.marksandspencer.dataextract.domain.status.ExtractStatus.STARTED;

public class DataExtractStatusHelper {

    private final DataExtractStatusRepository dataExtractStatusRepository;

    private final DataExtractTimeUtils dataExtractTimeUtils;

    private final String extractName;

    private final String dataextractExtension = ".json";

    private final String zippedDataextractExtension = ".json.gz";

    private final ProductPackExtractProcessingConfig processingConfig;

    Logger logger = LoggerFactory.getLogger(DataExtractStatusHelper.class);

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
            dataExtractStatus = new DataExtractStatus(extractName, null, null, urlCheck, null, null);
        }
        setExtractValues(dataExtractStatus, status, blobName, zippedBlobName, transactionId);

        try {
            dataExtractStatusRepository.save(dataExtractStatus);
        } catch (DuplicateKeyException ex) {
            dataExtractStatus = getDataExtractStatusByRequestUrl(urlCheck);
            setExtractValues(dataExtractStatus, status, blobName, zippedBlobName, transactionId);
            dataExtractStatusRepository.save(dataExtractStatus);
        }

        return dataExtractStatus;
    }

    private void setExtractValues(DataExtractStatus dataExtractStatus, ExtractStatus status, String blobName, String zippedBlobName, String transactionId) {
        dataExtractStatus.setExtractStatus(status);
        dataExtractStatus.setExtractTime(dataExtractTimeUtils.getCurrentTime());
        dataExtractStatus.setBlobName(blobName);
        dataExtractStatus.setZippedBlobName(zippedBlobName);
        dataExtractStatus.setTransactionId(transactionId);
    }

    public DataExtractStatus setExtractionStatus(final ExtractStatus status) {
        DataExtractStatus dataExtractStatus = getDataExtractStatus();
        if (dataExtractStatus == null) {
            dataExtractStatus = new DataExtractStatus(extractName, null, null, null, null, null);
        }
        dataExtractStatus.setExtractStatus(status);
        dataExtractStatus.setExtractTime(dataExtractTimeUtils.getCurrentTime());

        dataExtractStatusRepository.save(dataExtractStatus);

        return dataExtractStatus;
    }

    private String getBlobName(final String timestamp, final String extension) {
        return extractName + timestamp + extension;
    }

    private String getCurrentTimestampAsString() {
        final LocalDateTime localDateTime =  LocalDateTime.now();
        return localDateTime.format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmssSSS"));
    }

    public boolean isDataExtractionRunning(DataExtractStatus dataExtractStatus) {
        return dataExtractStatus != null && (STARTED == dataExtractStatus.getExtractStatus() || IN_PROGRESS == dataExtractStatus.getExtractStatus());
    }

    public boolean needNewExtract(DataExtractStatus dataExtractStatus) {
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
                return hasExpired(dataExtractStatus);
            }
            case FAILED: {
                return true;
            }
            default: {
                throw new IllegalArgumentException("Unexpected extract status: " + extractStatus);
            }
        }
    }

    private boolean hasExpired(final DataExtractStatus dataExtractStatus) {
        return dataExtractTimeUtils.hasExpired(dataExtractStatus.getExtractTime());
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

    public boolean isDataExtractionRunningOrRestarted(final DataExtractStatus dataExtractStatus) {
        return dataExtractStatus != null && (STARTED == dataExtractStatus.getExtractStatus() || IN_PROGRESS == dataExtractStatus.getExtractStatus() || RESTARTED == dataExtractStatus.getExtractStatus());
    }

}
