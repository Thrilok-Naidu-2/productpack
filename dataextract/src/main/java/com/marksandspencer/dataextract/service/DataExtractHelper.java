package com.marksandspencer.dataextract.service;

import com.marksandspencer.dataextract.configuration.BlobAccountConfig;
import com.marksandspencer.dataextract.configuration.DatabaseConfig;
import com.marksandspencer.dataextract.configuration.EventHubConfig;
import com.marksandspencer.dataextract.domain.ProductPackRequest;
import com.marksandspencer.dataextract.domain.status.DataExtractStatus;
import com.marksandspencer.dataextract.helper.ProductPackDataExtractUtils;
import com.marksandspencer.utils.serverless.domain.DataExtractVariables;

import java.util.HashMap;
import java.util.Map;

public class DataExtractHelper {

	private DataExtractStatusHelper statusHelper;

	private BlobAccountConfig blobAccountConfig;

	private DatabaseConfig databaseConfig;

	private EventHubConfig eventHubConfig;

	private ProductPackDataExtractUtils productPackDataExtractUtils;

	public DataExtractHelper(final DataExtractStatusHelper statusHelper, final BlobAccountConfig blobAccountConfig, final DatabaseConfig databaseConfig, final EventHubConfig eventHubConfig,
                             final ProductPackDataExtractUtils productPackDataExtractUtils) {
		this.statusHelper = statusHelper ;
		this.blobAccountConfig = blobAccountConfig;
		this.databaseConfig = databaseConfig;
		this.eventHubConfig = eventHubConfig;
		this.productPackDataExtractUtils = productPackDataExtractUtils;
	}

	/** Creates AciVariables and populates environment variable to be passed to aci.
	 * @param productPackRequest Input productPackRequest.
	 * @param statusId MongoId of product assembly dataextractstatus.
	 * @return AciVariables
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
		final Map<String, String> aciEnvironmentVariable = new HashMap<>();
		final DataExtractStatus dataExtractStatus = statusHelper.getDataExtractStatusByRequestUrl(productPackRequest.getUrl());
		aciEnvironmentVariable.put("username", databaseConfig.getUsername());
		aciEnvironmentVariable.put("password", databaseConfig.getPassword());
		aciEnvironmentVariable.put("database", databaseConfig.getDatabase());
		aciEnvironmentVariable.put("host", databaseConfig.getReplicaSet());
		aciEnvironmentVariable.put("collection", databaseConfig.getCollectionName());

		aciEnvironmentVariable.put("accountName", blobAccountConfig.getAccountName());
		aciEnvironmentVariable.put("accountKey", blobAccountConfig.getAccountKey());
		aciEnvironmentVariable.put("blobName", dataExtractStatus.getBlobName() );
		aciEnvironmentVariable.put("containerName", blobAccountConfig.getContainerName());
		aciEnvironmentVariable.put("storageAccessPolicyName", blobAccountConfig.getStorageAccessPolicyName());
		aciEnvironmentVariable.put("accessExpiryInHours", blobAccountConfig.getAccessExpiryInHours());
		aciEnvironmentVariable.put("zipBlobName", dataExtractStatus.getZippedBlobName() );
		aciEnvironmentVariable.put("defaultEndPoint", blobAccountConfig.getDefaultEndPoint());
		aciEnvironmentVariable.put("endPointSuffix", blobAccountConfig.getEndPointSuffix());
		aciEnvironmentVariable.put("extractUrl", dataExtractStatus.getExtractUrl());

        aciEnvironmentVariable.put("blobUrl", productPackDataExtractUtils.getSharedAccessUrl(dataExtractStatus.getBlobName()));
        aciEnvironmentVariable.put("zippedBlobUrl", productPackDataExtractUtils.getSharedAccessUrl(dataExtractStatus.getZippedBlobName()));
        aciEnvironmentVariable.put("eventHubSasKeyName", eventHubConfig.getSasKeyName());
        aciEnvironmentVariable.put("eventHubSasKey", eventHubConfig.getSasKey());
        aciEnvironmentVariable.put("eventHubName", eventHubConfig.getEventHubName());
        aciEnvironmentVariable.put("eventHubNameSpaceName", eventHubConfig.getNameSpaceName());
        aciEnvironmentVariable.put("eventHubCompletionConsumerGroup", eventHubConfig.getCompletionEventConsumerGroup());

		aciEnvironmentVariable.put("statusId", statusId);
        aciEnvironmentVariable.put("transactionId", transactionId);
		aciEnvironmentVariable.put("query", productPackRequest.getDbQuery());
		aciEnvironmentVariable.put("allowDiskUse", productPackRequest.getAllowDiskUse());

		return aciEnvironmentVariable;
	}

}