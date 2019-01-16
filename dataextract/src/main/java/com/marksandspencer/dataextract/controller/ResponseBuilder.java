package com.marksandspencer.dataextract.controller;

import com.marksandspencer.blob.service.BlobManager;
import com.marksandspencer.blob.service.CloudBlobService;
import com.marksandspencer.dataextract.configuration.ProductPackExtractProcessingConfig;
import com.marksandspencer.dataextract.domain.response.CompletedResponse;
import com.marksandspencer.dataextract.domain.response.DataExtractResponse;
import com.marksandspencer.dataextract.domain.response.ErrorResponse;
import com.marksandspencer.dataextract.domain.response.OngoingResponse;
import com.marksandspencer.dataextract.domain.status.DataExtractStatus;
import com.marksandspencer.dataextract.domain.status.ExtractStatus;
import com.marksandspencer.dataextract.helper.DataExtractTimeUtils;
import com.marksandspencer.dataextract.helper.ProductPackDataExtractUtils;
import org.apache.commons.lang3.NotImplementedException;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;

import java.time.Instant;

public class ResponseBuilder {

    @Value("${storage.blob.resourceContext.productPackExtract.storageAccessPolicyName}")
    public String storageAccessPolicyName;

    @Value("${storage.blob.resourceContext.productPackExtract.containerName}")
    public  String containerName;

    @Autowired
    public ProductPackExtractProcessingConfig processingConfig;

    @Autowired
    public CloudBlobService cloudBlobService;

    @Autowired
    public ProductPackDataExtractUtils productPackDataExtractUtils;

    private final DataExtractTimeUtils dataExtractTimeUtils;

    private final BlobManager blobManagerJson;

    private final BlobManager blobManagerZipped;

    private static final String ONGOING_STATUS = "ONGOING";

    private static final String COMPLETED_STATUS = "COMPLETED";

    private static final String FAILED_STATUS = "FAILED";

    public static final String EXTRACT_STATUS_RECORD_NAME = "productpack";

    public ResponseBuilder(final DataExtractTimeUtils dataExtractTimeUtils,
                           final ProductPackDataExtractUtils productPackDataExtractUtils,
                           final BlobManager blobManagerJson,
                           final BlobManager blobManagerZipped) {
        this.dataExtractTimeUtils = dataExtractTimeUtils;
        this.productPackDataExtractUtils = productPackDataExtractUtils;
        this.blobManagerJson = blobManagerJson;
        this.blobManagerZipped = blobManagerZipped;
    }

    public DataExtractResponse createResponse(final DataExtractStatus dataExtractStatus, final String extractName) {

        final ExtractStatus extractStatus = dataExtractStatus.getExtractStatus();

        switch (extractStatus) {
            case STARTED:
            case RESTARTED: {
                return createStartedResponse(dataExtractStatus);
            }
            case IN_PROGRESS: {
                return createInProgressResponse(dataExtractStatus);
            }

            case COMPLETED: {
                return createCompletedResponse(dataExtractStatus, extractName);
            }

            case FAILED: {
                throw new NotImplementedException("There is no use case where we return response with FAILED status.");
            }

            default: {
                throw new IllegalArgumentException("Unexpected extract status: " + extractStatus);
            }
        }

    }

    public HttpStatus selectStatusCode(final DataExtractStatus dataExtractStatus) {

        final ExtractStatus extractStatus = dataExtractStatus.getExtractStatus();

        switch (extractStatus) {
            case STARTED:
            case RESTARTED: {
                return HttpStatus.ACCEPTED;
            }
            case IN_PROGRESS: {
                return HttpStatus.ACCEPTED;
            }

            case COMPLETED: {
                return HttpStatus.CREATED;
            }

            case FAILED: {
                throw new NotImplementedException("There is no use case where we return response with FAILED status.");
            }

            default: {
                throw new IllegalArgumentException("Unexpected extract status: " + extractStatus);
            }
        }

    }

    private OngoingResponse createStartedResponse(final DataExtractStatus dataExtractStatus) {

        return createOngoingResponse(dataExtractStatus, dataExtractStatus.getExtractStatus());
    }

    private OngoingResponse createInProgressResponse(final DataExtractStatus dataExtractStatus) {

        return createOngoingResponse(dataExtractStatus, ExtractStatus.IN_PROGRESS);
    }

    private OngoingResponse createOngoingResponse(final DataExtractStatus dataExtractStatus, final ExtractStatus extractStatus) {
        OngoingResponse response = null;
        final Instant startedAt = dataExtractStatus.getExtractTime();
        final Instant expectedAt = dataExtractTimeUtils.getExpectedTime(startedAt);
        final Instant heartbeat = dataExtractStatus.getHeartbeat();
        final String transactionId = dataExtractStatus.getTransactionId();
        if (StringUtils.equals(dataExtractStatus.getExtractName() , EXTRACT_STATUS_RECORD_NAME)) {
            response = (OngoingResponse) getProductPackExtractResponse( dataExtractStatus , extractStatus , ONGOING_STATUS , startedAt , heartbeat , expectedAt, null);
        } else {
            response = new OngoingResponse(extractStatus, getSasUrl(), getZippedSasUrl(), startedAt, expectedAt, transactionId);
        }

        return response;
    }

    private CompletedResponse createCompletedResponse(final DataExtractStatus dataExtractStatus, final String extractName) {
        CompletedResponse response = null;
        final Instant createdAt = dataExtractStatus.getExtractTime();
        final Instant expiresAt = dataExtractTimeUtils.getExpiryTime(dataExtractStatus, extractName);
        final Instant heartbeat = dataExtractStatus.getHeartbeat();
        final String transactionId = dataExtractStatus.getTransactionId();
        if (StringUtils.equals(dataExtractStatus.getExtractName() , EXTRACT_STATUS_RECORD_NAME)) {
            response = (CompletedResponse) getProductPackExtractResponse( dataExtractStatus , null , COMPLETED_STATUS , createdAt , heartbeat , null, expiresAt);
        } else {
            response = new CompletedResponse(ExtractStatus.COMPLETED, getSasUrl(), getZippedSasUrl(), createdAt, expiresAt, transactionId);
        }
        return response;
    }

    private DataExtractResponse getProductPackExtractResponse(final DataExtractStatus dataExtractStatus , final ExtractStatus extractStatus , final String responseType , final Instant startedAt , final Instant heartbeat, final Instant expectedAt , final Instant expiresAt) {
        final String uncompressedSharedAccessUrl = productPackDataExtractUtils.getSharedAccessUrl(dataExtractStatus.getBlobName());
        final String zippedSharedAccessUrl = productPackDataExtractUtils.getSharedAccessUrl(dataExtractStatus.getZippedBlobName());
        final String transactionId = dataExtractStatus.getTransactionId();
        DataExtractResponse response = null;
        if (StringUtils.equals(responseType , ONGOING_STATUS)) {
            response = new OngoingResponse(extractStatus, uncompressedSharedAccessUrl, zippedSharedAccessUrl, startedAt, expectedAt, transactionId);
        } else if (StringUtils.equals(responseType , COMPLETED_STATUS)) {
            response = new CompletedResponse(ExtractStatus.COMPLETED, uncompressedSharedAccessUrl, zippedSharedAccessUrl, startedAt, expiresAt, transactionId);
        }
        return response;
    }

    public ErrorResponse createErrorResponse(final Throwable throwable) {
        return createErrorResponse(throwable.getMessage());
    }

    public ErrorResponse createErrorResponse(String message) {
        return new ErrorResponse(message);
    }

    private String getSasUrl() {
        return blobManagerJson.getSharedAccessSignatureUriWithPolicy();
    }

    private String getZippedSasUrl() {
        return blobManagerZipped.getSharedAccessSignatureUriWithPolicy();
    }

}
