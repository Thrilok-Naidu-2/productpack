package com.marksandspencer.dataextract.service.impl;

import com.marksandspencer.dataextract.domain.ProductPackRequest;
import com.marksandspencer.dataextract.domain.status.DataExtractStatus;
import com.marksandspencer.dataextract.logging.ProductPackLoggingConstants;
import com.marksandspencer.dataextract.service.DataExtractHelper;
import com.marksandspencer.dataextract.service.DataExtractService;
import com.marksandspencer.dataextract.service.DataExtractStatusHelper;
import com.marksandspencer.utils.logging.LoggingUtils;
import com.marksandspencer.utils.serverless.domain.DynamicPodAppProperties;
import com.marksandspencer.utils.serverless.domain.KubernetesParameters;
import com.marksandspencer.utils.serverless.service.KubernetesPodService;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.beans.factory.annotation.Value;

import java.time.Instant;
import java.util.Arrays;
import java.util.concurrent.Executor;
import java.util.concurrent.TimeUnit;

import static com.marksandspencer.dataextract.domain.status.ExtractStatus.COMPLETED;
import static com.marksandspencer.dataextract.domain.status.ExtractStatus.IN_PROGRESS;
import static com.marksandspencer.dataextract.domain.status.ExtractStatus.RESTARTED;
import static com.marksandspencer.dataextract.domain.status.ExtractStatus.STARTED;

public class DataExtractServiceImpl implements DataExtractService {

    @Value("${product.uuid.key:x-transaction-id}")
    private String appUuidKey;

    private final Log logger = LogFactory.getLog(getClass());

    private final DataExtractStatusHelper statusHelper;

    private final KubernetesPodService kubernetesPodService;

    private final DataExtractHelper dataExtractHelper;

    private final KubernetesParameters kubernetesParameters;

    private final Executor executor;

    @Value("${product.dataExtractStatusCheckInterval}")
    private int dataExtractStatusCheckInterval;

    public DataExtractServiceImpl(final DataExtractStatusHelper statusHelper,
                                  final KubernetesPodService kubernetesPodService,
                                  final DataExtractHelper dataExtractHelper,
                                  final KubernetesParameters kubernetesParameters,
                                  final Executor executor) {
        this.statusHelper = statusHelper;
        this.kubernetesPodService = kubernetesPodService;
        this.dataExtractHelper = dataExtractHelper;
        this.kubernetesParameters = kubernetesParameters;
        this.executor = executor;
    }

    public void setDataExtractStatusCheckInterval(int dataExtractStatusCheckInterval) {
        this.dataExtractStatusCheckInterval = dataExtractStatusCheckInterval;
    }

    @Override
    public DataExtractStatus extractData(final ProductPackRequest productPackRequest) {
        DataExtractStatus dataExtractStatus = statusHelper.getDataExtractStatusByRequestUrl(productPackRequest.getUrl());
        if (statusHelper.needNewExtract(dataExtractStatus)) {
            logger.debug("Need new extract");
            dataExtractStatus = startDataExtract(productPackRequest);
        } else {
            if (statusHelper.isDataExtractionRunning(dataExtractStatus)) {
                if (statusHelper.isDataExtractFailed(dataExtractStatus)) {
                    logger.error("Data extract has failed for " + productPackRequest.getUrl() + "; restarting.");
                    dataExtractStatus = restartDataExtract(productPackRequest, dataExtractStatus);
                    dataExtractStatus.setExtractStatus(RESTARTED);
                } else {
                    logger.debug("Setting extract status to " + IN_PROGRESS);
                    dataExtractStatus.setExtractStatus(IN_PROGRESS);
                }
            }
        }
        return dataExtractStatus;
    }

    private DataExtractStatus startDataExtract(final ProductPackRequest productPackRequest) {
        final String transactionId = LoggingUtils.retrieveTransactionId(appUuidKey);
        final DataExtractStatus dataExtractStatus = statusHelper.setExtractionStatusByUrl(STARTED, productPackRequest.getUrl(), transactionId);
        triggerDataExtract(productPackRequest, dataExtractStatus);
        return dataExtractStatus;
    }

    private DataExtractStatus restartDataExtract(final ProductPackRequest productPackRequest, final DataExtractStatus previousDataExtractStatus) {
        final String transactionId = LoggingUtils.retrieveTransactionId(appUuidKey);
        final DataExtractStatus dataExtractStatus = statusHelper.setExtractionStatusByUrl(STARTED, productPackRequest.getUrl(), previousDataExtractStatus, transactionId);
        triggerDataExtract(productPackRequest, dataExtractStatus);
        return dataExtractStatus;
    }

    private void triggerDataExtract(final ProductPackRequest productPackRequest, final DataExtractStatus dataExtractStatus) {
        logger.debug("Starting azure client");
        DynamicPodAppProperties dataExtractVariables = dataExtractHelper.populateDataExtractVariables(productPackRequest, dataExtractStatus.getId(), this.appUuidKey, dataExtractStatus.getTransactionId());
        KubernetesParameters customisedKubeParameters = getCustomisedKubeParameter(productPackRequest);
        kubernetesPodService.createKubernetesPod(dataExtractVariables, customisedKubeParameters, Arrays.asList(this.appUuidKey), this.appUuidKey);
        executor.execute(() -> {
                    do {
                        try {
                            logger.info("BeforeSleep DataExtractStatusURI " + dataExtractStatus.getExtractUrl() + ", time " + Instant.now());
                            TimeUnit.SECONDS.sleep(dataExtractStatusCheckInterval);
                            logger.info("AfterSleep DataExtractStatusURI " + dataExtractStatus.getExtractUrl() + ", time " + Instant.now());
                        } catch (InterruptedException exception) {
                            logger.error("Exception while waiting for " + exception.getMessage(), exception);
                            Thread.currentThread().interrupt();
                        }
                        DataExtractStatus newDataExtractStatus = statusHelper.getDataExtractStatusByRequestUrl(dataExtractStatus.getExtractUrl());
                        if (statusHelper.isDataExtractionRunningOrRestarted(newDataExtractStatus) && statusHelper.isDataExtractFailed(newDataExtractStatus)) {
                            logger.error(ProductPackLoggingConstants.DATAEXTRACT_NOT_RESPONDING + dataExtractStatus.getExtractUrl());
                        } else {
                            logger.info("DataExtract pods is Running");
                        }
                    }
                    while (statusHelper.getDataExtractStatusByRequestUrl(dataExtractStatus.getExtractUrl()).getExtractStatus() != COMPLETED);
                }
        );

    }

    private KubernetesParameters getCustomisedKubeParameter(final ProductPackRequest productPackRequest) {
        StringBuilder podNameBuilder = new StringBuilder();
        podNameBuilder.append(this.kubernetesParameters.getPodName());

        podNameBuilder.append(productPackRequest.getUrl().contains("delta") ? "-delta" : "-full");
        return new KubernetesParameters(this.kubernetesParameters.getConfigFileName(),
                podNameBuilder.toString(),
                this.kubernetesParameters.getNamespace(),
                this.kubernetesParameters.getService(),
                this.kubernetesParameters.getImage(),
                this.kubernetesParameters.getImagePullSecrets(),
                this.kubernetesParameters.getConfigFileLocation(),
                this.kubernetesParameters.getResourceRequest(),
                this.kubernetesParameters.getResourceLimit(),
                this.kubernetesParameters.getSecurityContext());
    }


}