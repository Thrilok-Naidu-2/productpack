package com.marksandspencer.dataextract.configuration;

import com.marksandspencer.blob.model.BlobContext;
import com.marksandspencer.blob.service.BlobManager;
import com.marksandspencer.blob.service.CloudBlobService;
import com.marksandspencer.dataextract.controller.ResponseBuilder;
import com.marksandspencer.dataextract.domain.ProductPack;
import com.marksandspencer.dataextract.helper.DataExtractTimeUtils;
import com.marksandspencer.dataextract.helper.DataExtractUtils;
import com.marksandspencer.dataextract.helper.FailSafeProcessor;
import com.marksandspencer.dataextract.repository.DataExtractStatusRepository;
import com.marksandspencer.dataextract.repository.ProductPackExtractQueries;
import com.marksandspencer.dataextract.service.ChunkExtractor;
import com.marksandspencer.dataextract.service.ChunkedAsyncExtractor;
import com.marksandspencer.dataextract.service.Chunker;
import com.marksandspencer.dataextract.service.DataExtractService;
import com.marksandspencer.dataextract.service.DataExtractStatusHelper;
import com.marksandspencer.dataextract.service.FailSafeChunkExtractor;
import com.marksandspencer.dataextract.service.FailSafeDataExtractStatusHelper;
import com.marksandspencer.dataextract.service.impl.DataExtractServiceImpl;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ProductPackExtractConfig {

	private static final String TEMP_FILE_PREFIX = "product_pack";

	//This is a global name that needs to be unique across all services.
	public static final String EXTRACT_STATUS_RECORD_NAME = "productpack";

	@Bean("productPackExtractBlobContext")
	public DataExtractBlobContext productPackExtractBlobContext(@Value("${storage.blob.resourceContext.productPackExtract.blobName}") String blobName,
											  			@Value("${storage.blob.resourceContext.productPackExtract.storageAccessPolicyName}") String storageAccessPolicyName,
											  			@Value("${storage.blob.resourceContext.productPackExtract.containerName}") String containerName,
														 ProductPackExtractProcessingConfig processingConfig) {
		return new DataExtractBlobContext(blobName, storageAccessPolicyName, containerName, processingConfig);
	}

	@Bean("productPackExtractZippedBlobContext")
	public DataExtractBlobContext productPackExtractZippedBlobContext(@Value("${storage.blob.resourceContext.productPackExtract.blobNameZipped}") String blobName,
	                                                            @Value("${storage.blob.resourceContext.productPackExtract.storageAccessPolicyName}") String storageAccessPolicyName,
	                                                            @Value("${storage.blob.resourceContext.productPackExtract.containerName}") String containerName,
	                                                            ProductPackExtractProcessingConfig processingConfig) {
		return new DataExtractBlobContext(blobName, storageAccessPolicyName, containerName, processingConfig);
	}

	@Bean("productPackExtractBlobManager")
	public BlobManager productPackExtractBlobManager(CloudBlobService cloudBlobService,
	                                                 @Qualifier("productPackExtractBlobContext")
			                                                 BlobContext productPackExtractBlobContext) {
		return new BlobManager(cloudBlobService, productPackExtractBlobContext);
	}

	@Bean("productPackExtractZippedBlobManager")
	public BlobManager productPackExtractZippedBlobManager(CloudBlobService cloudBlobService,
	                                                 @Qualifier("productPackExtractZippedBlobContext")
			                                                 BlobContext productPackExtractZippedBlobContext) {
		return new BlobManager(cloudBlobService, productPackExtractZippedBlobContext);
	}

	@Bean
	public DataExtractTimeUtils productPackExtractDataExtractTimeUtils(ProductPackExtractProcessingConfig processingConfig) {
		return new DataExtractTimeUtils(processingConfig);
	}

	@Bean
	public DataExtractUtils productPackExtractDataExtractUtils() {
		return new DataExtractUtils(TEMP_FILE_PREFIX);
	}

	@Bean
	public ResponseBuilder productPackExtractResponseBuilder(DataExtractTimeUtils productPackExtractDataExtractTimeUtils,
	                                                         @Qualifier("productPackExtractBlobManager")
			                                                         BlobManager productPackExtractBlobManager,
	                                                         @Qualifier("productPackExtractZippedBlobManager")
	                                                            BlobManager productPackExtractZippedBlobManager) {
		return new ResponseBuilder(productPackExtractDataExtractTimeUtils, productPackExtractBlobManager, productPackExtractZippedBlobManager);
	}

	@Bean
	public DataExtractStatusHelper productPackExtractDataExtractStatusHelper(
			DataExtractStatusRepository dataExtractStatusRepository,
			DataExtractTimeUtils productPackExtractDataExtractTimeUtils) {

		return new DataExtractStatusHelper(dataExtractStatusRepository, productPackExtractDataExtractTimeUtils, EXTRACT_STATUS_RECORD_NAME);
	}

	@Bean
	public FailSafeProcessor productPackExtractFailSafeProcessor(ProductPackExtractProcessingConfig processingConfig) {
		return new FailSafeProcessor(processingConfig);
	}

	@Bean
	public FailSafeDataExtractStatusHelper productPackExtractFailSafeDataExtractStatusHelper(
			DataExtractStatusHelper productPackExtractDataExtractStatusHelper,
			FailSafeProcessor productPackExtractFailSafeProcessor) {

		return new FailSafeDataExtractStatusHelper(productPackExtractDataExtractStatusHelper, productPackExtractFailSafeProcessor);
	}

	@Bean
	public Chunker<ProductPack> productPackExtractChunker(ProductPackExtractQueries dataExtractQueries, ProductPackExtractProcessingConfig processingConfig) {
		return new Chunker<>(dataExtractQueries, processingConfig);
	}

	@Bean
	public ChunkExtractor<ProductPack> productPackExtractChunkExtractor(ProductPackExtractQueries dataExtractQueries, DataExtractUtils productPackExtractDataExtractUtils) {
		return new ChunkExtractor<>(dataExtractQueries, productPackExtractDataExtractUtils);
	}

	@Bean
	public FailSafeChunkExtractor<ProductPack> productPackExtractFailSafeChunkExtractor(ChunkExtractor<ProductPack> productPackExtractChunkExtractor, FailSafeProcessor productPackExtractFailSafeProcessor) {
		return new FailSafeChunkExtractor<>(productPackExtractChunkExtractor, productPackExtractFailSafeProcessor);
	}

	@Bean
	public ChunkedAsyncExtractor<ProductPack> productPackExtractChunkedAsyncExtractor(
			@Qualifier("productPackExtractBlobManager") BlobManager productPackExtractBlobManager,
			@Qualifier("productPackExtractZippedBlobManager") BlobManager productPackExtractZippedBlobManager,
			FailSafeDataExtractStatusHelper productPackExtractFailSafeDataExtractStatusHelper,
			DataExtractUtils productPackExtractDataExtractUtils,
			Chunker<ProductPack> productPackExtractChunker,
			FailSafeChunkExtractor<ProductPack> productPackExtractFailSafeChunkExtractor,
			ProductPackExtractProcessingConfig processingConfig) {
		return new ChunkedAsyncExtractor<>(productPackExtractBlobManager, productPackExtractZippedBlobManager, productPackExtractFailSafeDataExtractStatusHelper, productPackExtractDataExtractUtils, productPackExtractChunker, productPackExtractFailSafeChunkExtractor, processingConfig);
	}

	@Bean
	public DataExtractService productPackExtractDataExtractService(
			DataExtractStatusHelper productPackExtractDataExtractStatusHelper,
			ChunkedAsyncExtractor<ProductPack> productPackExtractChunkedAsyncExtractor) {
		return new DataExtractServiceImpl(productPackExtractDataExtractStatusHelper, productPackExtractChunkedAsyncExtractor);
	}

}
