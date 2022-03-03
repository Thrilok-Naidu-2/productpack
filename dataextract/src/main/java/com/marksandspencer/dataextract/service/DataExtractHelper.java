package com.marksandspencer.dataextract.service;

import com.marksandspencer.dataextract.configuration.BlobAccountConfig;
import com.marksandspencer.dataextract.configuration.DatabaseConfig;
import com.marksandspencer.dataextract.configuration.EventHubConfig;
import com.marksandspencer.dataextract.domain.ProductPackRequest;
import com.marksandspencer.dataextract.domain.status.DataExtractStatus;
import com.marksandspencer.dataextract.helper.DataExtractUtils;
import com.marksandspencer.utils.serverless.domain.DataExtractVariables;
import com.marksandspencer.dataextract.configuration.KafkaConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.Optional;
import java.util.UUID;

import java.util.HashMap;
import java.util.Map;

public class DataExtractHelper {

	private DataExtractStatusHelper statusHelper;

	private BlobAccountConfig blobAccountConfig;

	private DatabaseConfig databaseConfig;

	private EventHubConfig eventHubConfig;

	private DataExtractUtils dataExtractUtils;
	
	private KafkaConfig kafkaConfig;

	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	public DataExtractHelper(final DataExtractStatusHelper statusHelper, final BlobAccountConfig blobAccountConfig, final DatabaseConfig databaseConfig, final EventHubConfig eventHubConfig,
                             final DataExtractUtils dataExtractUtils, KafkaConfig kafkaConfig) {
		this.statusHelper = statusHelper ;
		this.blobAccountConfig = blobAccountConfig;
		this.databaseConfig = databaseConfig;
		this.eventHubConfig = eventHubConfig;
		this.dataExtractUtils = dataExtractUtils;
		this.kafkaConfig = kafkaConfig;
	}

	/** Creates dxVariables and populates environment variable to be passed to aci.
	 * @param productPackRequest Input productPackRequest.
	 * @param statusId MongoId of product pack dataextractstatus.
	 * @return dxVariables
	 */
	public DataExtractVariables populateDataExtractVariables(final ProductPackRequest productPackRequest, final String statusId, final String transactionId) {
		final DataExtractVariables dxVariables = new DataExtractVariables();
		dxVariables.setEnvironmentVariables(populateDataExtractEnvironmentVariables(productPackRequest, statusId, transactionId));
		return dxVariables;
	}

	/** Populates a map of Azure Container Instance environment variable.
	 * @param productPackRequest Input productPackRequest.
	 * @param statusId MongoId of product assembly dataextractstatus.
	 * @return Map of Aci Enviroment variable.
	 */
	public Map<String, String> populateDataExtractEnvironmentVariables(final ProductPackRequest productPackRequest , final String statusId, final String transactionId) {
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
		kubeEnvironmentVariable.put("blobName", dataExtractStatus.getBlobName() );
		kubeEnvironmentVariable.put("containerName", blobAccountConfig.getContainerName());
		kubeEnvironmentVariable.put("storageAccessPolicyName", blobAccountConfig.getStorageAccessPolicyName());
		kubeEnvironmentVariable.put("accessExpiryInHours", blobAccountConfig.getAccessExpiryInHours());
		kubeEnvironmentVariable.put("zipBlobName", dataExtractStatus.getZippedBlobName() );
		kubeEnvironmentVariable.put("defaultEndPoint", blobAccountConfig.getDefaultEndPoint());
		kubeEnvironmentVariable.put("endPointSuffix", blobAccountConfig.getEndPointSuffix());
		kubeEnvironmentVariable.put("extractUrl", dataExtractStatus.getExtractUrl());

		kubeEnvironmentVariable.put("blobUrl", dataExtractUtils.getSharedAccessUrl(dataExtractStatus.getBlobName()));
		kubeEnvironmentVariable.put("zippedBlobUrl", dataExtractUtils.getSharedAccessUrl(dataExtractStatus.getZippedBlobName()));
		kubeEnvironmentVariable.put("eventHubSasKeyName", eventHubConfig.getSasKeyName());
		kubeEnvironmentVariable.put("eventHubSasKey", eventHubConfig.getSasKey());
		kubeEnvironmentVariable.put("eventHubName", eventHubConfig.getEventHubName());
		kubeEnvironmentVariable.put("eventHubNameSpaceName", eventHubConfig.getNameSpaceName());
		kubeEnvironmentVariable.put("eventHubCompletionConsumerGroup", eventHubConfig.getCompletionEventConsumerGroup());

		kubeEnvironmentVariable.put("statusId", statusId);
		kubeEnvironmentVariable.put("transactionId", populateTransactionId(dataExtractStatus));
		kubeEnvironmentVariable.put("query", productPackRequest.getDbQuery());
		kubeEnvironmentVariable.put("allowDiskUse", productPackRequest.getAllowDiskUse());
		
		kubeEnvironmentVariable.put("bootstrapServers", kafkaConfig.getBootstrapServer());
		kubeEnvironmentVariable.put("maxRequestSize", kafkaConfig.getMaxRequestSize());
		kubeEnvironmentVariable.put("acknowledgement", kafkaConfig.getAcknowledgement());
		kubeEnvironmentVariable.put("concurrency", kafkaConfig.getConcurrency());
		kubeEnvironmentVariable.put("topic", kafkaConfig.getEventsTopic());
		kubeEnvironmentVariable.put("securityProtocol", kafkaConfig.getSecurityProtocol());
		kubeEnvironmentVariable.put("saslMechanism", kafkaConfig.getSaslMechanism());
		kubeEnvironmentVariable.put("jaasConfig", kafkaConfig.getJaasConfig());

		return kubeEnvironmentVariable;
	}
	
	private String populateTransactionId(DataExtractStatus dataExtractStatus) {
		String transactionId = Optional.ofNullable(dataExtractStatus)
				.map(DataExtractStatus::getTransactionId)
				.orElse(UUID.randomUUID().toString());
		logger.info("dex_transactionId : {}", transactionId);
		return transactionId;
	}

}
