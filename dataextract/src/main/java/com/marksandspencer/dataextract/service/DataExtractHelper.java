package com.marksandspencer.dataextract.service;

import com.marksandspencer.dataextract.configuration.BlobAccountConfig;
import com.marksandspencer.dataextract.configuration.DatabaseConfig;
import com.marksandspencer.dataextract.configuration.KafkaConfig;
import com.marksandspencer.dataextract.domain.ProductPackRequest;
import com.marksandspencer.dataextract.domain.status.DataExtractStatus;
import com.marksandspencer.dataextract.helper.DataExtractUtils;
import com.marksandspencer.utils.serverless.domain.DynamicPodAppProperties;

import java.util.HashMap;
import java.util.Map;

import static com.marksandspencer.utils.logging.LoggingConstants.SELECTED_MDC_KEYS_FOR_THREADS;

public class DataExtractHelper {

    private DataExtractStatusHelper statusHelper;

    private BlobAccountConfig blobAccountConfig;

    private DatabaseConfig databaseConfig;

    private DataExtractUtils dataExtractUtils;

    private KafkaConfig kafkaConfig;

    public DataExtractHelper(final DataExtractStatusHelper statusHelper, final BlobAccountConfig blobAccountConfig, final DatabaseConfig databaseConfig,
                             final DataExtractUtils dataExtractUtils, KafkaConfig kafkaConfig) {
        this.statusHelper = statusHelper;
        this.blobAccountConfig = blobAccountConfig;
        this.databaseConfig = databaseConfig;
        this.dataExtractUtils = dataExtractUtils;
        this.kafkaConfig = kafkaConfig;
    }

    /** Creates dxVariables and populates environment variable to be passed to aci.
     *
     * @param productPackRequest Input productPackRequest.
     * @param statusId MongoId of product pack dataextractstatus.
     * @return dxVariables
     */
    public DynamicPodAppProperties populateDataExtractVariables(final ProductPackRequest productPackRequest, final String statusId, String transactionIdKey, String transactionId) {
        final DynamicPodAppProperties dynamicPodAppProperties = new DynamicPodAppProperties();
        dynamicPodAppProperties.setEnvironmentVariables(populateDataExtractEnvironmentVariables(productPackRequest, statusId, transactionIdKey, transactionId));
        return dynamicPodAppProperties;
    }

    /** Populates a map of Azure Container Instance environment variable.
     *
     * @param productPackRequest Input productPackRequest.
     * @param statusId MongoId of product assembly dataextractstatus.
     * @return Map of Aci Enviroment variable.
     */
    public Map<String, String> populateDataExtractEnvironmentVariables(final ProductPackRequest productPackRequest, final String statusId, final String transactionIdKey, final String transactionId) {
        final Map<String, String> kubeEnvironmentVariable = new HashMap<>();
        final DataExtractStatus dataExtractStatus = statusHelper.getDataExtractStatusByRequestUrl(productPackRequest.getUrl());
        kubeEnvironmentVariable.put("username", databaseConfig.getUsername());
        kubeEnvironmentVariable.put("password", databaseConfig.getPassword());
        kubeEnvironmentVariable.put("database", databaseConfig.getDatabase());
        kubeEnvironmentVariable.put("host", databaseConfig.getClusterUrl());
        kubeEnvironmentVariable.put("collection", databaseConfig.getCollectionName());

        kubeEnvironmentVariable.put("dataExtractStatusCollection", databaseConfig.getDataExtractStatusCollectionName());
        kubeEnvironmentVariable.put("maxConnectionIdleTimeInMs", String.valueOf(databaseConfig.getMaxConnectionIdleTimeInMs()));
        kubeEnvironmentVariable.put("replicaSet", databaseConfig.getReplicaSet());
        kubeEnvironmentVariable.put("accountName", blobAccountConfig.getAccountName());
        kubeEnvironmentVariable.put("accountKey", blobAccountConfig.getAccountKey());
        kubeEnvironmentVariable.put("blobName", dataExtractStatus.getBlobName());
        kubeEnvironmentVariable.put("containerName", blobAccountConfig.getContainerName());
        kubeEnvironmentVariable.put("storageAccessPolicyName", blobAccountConfig.getStorageAccessPolicyName());
        kubeEnvironmentVariable.put("accessExpiryInHours", blobAccountConfig.getAccessExpiryInHours());
        kubeEnvironmentVariable.put("zipBlobName", dataExtractStatus.getZippedBlobName());
        kubeEnvironmentVariable.put("defaultEndPoint", blobAccountConfig.getDefaultEndPoint());
        kubeEnvironmentVariable.put("endPointSuffix", blobAccountConfig.getEndPointSuffix());
        kubeEnvironmentVariable.put("extractUrl", dataExtractStatus.getExtractUrl());

        kubeEnvironmentVariable.put("blobUrl", dataExtractUtils.getSharedAccessUrl(dataExtractStatus.getBlobName()));
        kubeEnvironmentVariable.put("zippedBlobUrl", dataExtractUtils.getSharedAccessUrl(dataExtractStatus.getZippedBlobName()));;
        kubeEnvironmentVariable.put("loggingAppName", "product-dex-function");
        kubeEnvironmentVariable.put("statusId", statusId);
        kubeEnvironmentVariable.put(SELECTED_MDC_KEYS_FOR_THREADS, transactionIdKey);
        kubeEnvironmentVariable.put(transactionIdKey, transactionId);

        kubeEnvironmentVariable.put("query", productPackRequest.getDbQuery());
        kubeEnvironmentVariable.put("allowDiskUse", productPackRequest.getAllowDiskUse());

        kubeEnvironmentVariable.put("spring.kafka.bootstrap-servers", kafkaConfig.getBootstrapServers());
        kubeEnvironmentVariable.put("spring.kafka.producer.maxrequest-size", kafkaConfig.getMaxRequestSize());
        kubeEnvironmentVariable.put("spring.kafka.producer.acks", kafkaConfig.getAcknowledgement());
        kubeEnvironmentVariable.put("spring.kafka.listener.concurrency", kafkaConfig.getConcurrency());
        kubeEnvironmentVariable.put("kafkaeventhub.kafka.topic", kafkaConfig.getEventsTopic());
        kubeEnvironmentVariable.put("spring.kafka.properties.security.protocol", kafkaConfig.getSecurityProtocol());
        kubeEnvironmentVariable.put("spring.kafka.properties.sasl.mechanism", kafkaConfig.getSaslMechanism());
        kubeEnvironmentVariable.put("spring.kafka.properties.sasl.jaas.config", kafkaConfig.getJaasConfig());
        kubeEnvironmentVariable.put("spring.kafka.producer.key-serializer", kafkaConfig.getKeySerializer());
        kubeEnvironmentVariable.put("spring.kafka.producer.value-serializer", kafkaConfig.getValueSerializer());

        return kubeEnvironmentVariable;
    }

}