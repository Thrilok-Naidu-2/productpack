package com.marksandspencer.dataextract.configuration;

import com.marksandspencer.dataextract.controller.ResponseBuilder;
import com.marksandspencer.dataextract.helper.DataExtractTimeUtils;
import com.marksandspencer.dataextract.helper.DataExtractUtils;
import com.marksandspencer.dataextract.helper.ProductPackRequestBuilder;
import com.marksandspencer.dataextract.repository.DataExtractStatusRepository;
import com.marksandspencer.dataextract.service.DataExtractService;
import com.marksandspencer.dataextract.service.DataExtractHelper;
import com.marksandspencer.dataextract.service.DataExtractStatusHelper;
import com.marksandspencer.dataextract.service.ProductPackQueryHelper;
import com.marksandspencer.dataextract.service.impl.DataExtractServiceImpl;
import com.marksandspencer.utils.serverless.domain.ContainerResource;
import com.marksandspencer.utils.serverless.domain.KubernetesParameters;
import com.marksandspencer.utils.serverless.helper.KubernetesHelper;
import com.marksandspencer.utils.serverless.service.KubernetesPodService;
import io.kubernetes.client.openapi.models.V1PodSecurityContext;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Arrays;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

@Configuration
public class ProductPackExtractConfig {

	//This is a global name that needs to be unique across all services.
	public static final String EXTRACT_STATUS_NAME = "productpack";

    @Value("${product.numberOfThreads}")
    private int numberOfThreads;

    @Bean
    public Executor executorService() {
        return Executors.newFixedThreadPool(numberOfThreads);
    }


    @Bean
    public DataExtractTimeUtils parallelExtractDataExtractTimeUtils(final ProductPackExtractProcessingConfig processingConfig) {
        return new DataExtractTimeUtils(processingConfig);
    }


    @Bean
    public ResponseBuilder productPackExtractResponseBuilder(DataExtractTimeUtils productPackExtractDataExtractTimeUtils,
                                                                     DataExtractUtils dataExtractUtils) {
        return new ResponseBuilder(productPackExtractDataExtractTimeUtils, dataExtractUtils);
    }

    @Bean
    public ProductPackQueryHelper productPackQueryHelper() {
        return new ProductPackQueryHelper();
    }


    @Bean
    public ProductPackRequestBuilder productPackExtractRequestBuilder(ProductPackQueryHelper productPackQueryHelper) {
        return new ProductPackRequestBuilder(productPackQueryHelper);
    }

    @Bean
    public DataExtractService productPackExtractDataExtractService(final DataExtractStatusHelper dataExtractStatusHelper,
                                                                   final KubernetesPodService kubernetesPodService,
                                                                   final DataExtractHelper dataExtractHelper,
                                                                   final KubernetesParameters kubernetesParameters) {
        return new DataExtractServiceImpl(dataExtractStatusHelper, kubernetesPodService, dataExtractHelper,
                kubernetesParameters, executorService());
    }

    @Bean
    public ContainerResource resourceRequest(@Value("${dataextract.kubernetes.resourceRequest.cpu:1}") final String resourceRequestCpu, @Value("${dataextract.kubernetes.resourceRequest.memory:1Gi}") final String resourceRequestMemory) {
        return new ContainerResource(resourceRequestCpu, resourceRequestMemory);
    }

    @Bean
    public ContainerResource resourceLimit(@Value("${dataextract.kubernetes.resourceLimit.cpu:2}") final String resourceLimitCpu, @Value("${dataextract.kubernetes.resourceLimit.memory:3Gi}") final String resourceLimitMemory) {
        return new ContainerResource(resourceLimitCpu, resourceLimitMemory);
    }

    @Bean
    public V1PodSecurityContext securityContext(@Value("${dataextract.kubernetes.setSecurityContext.runAsNonRoot:true}") final boolean runAsNonRoot, @Value("${dataextract.kubernetes.setSecurityContext.runAsUser:5128}") final Long runAsUser ) {
        V1PodSecurityContext v1PodSecurityContext = new V1PodSecurityContext();
        v1PodSecurityContext.setRunAsNonRoot(runAsNonRoot);
        v1PodSecurityContext.setRunAsUser(runAsUser);
        return v1PodSecurityContext;
    }

    @Bean
    public KubernetesParameters kubernetesParameters(@Value("${dataextract.kubernetes.configFileName}") final String configFileName, @Value("${dataextract.kubernetes.podName}") final String podName,
                                                     @Value("${dataextract.kubernetes.imagePullSecrets}") final String imagePullSecrets,
                                                     @Value("${dataextract.kubernetes.namespace}") final String namespace, @Value("${dataextract.kubernetes.service}") final String service,
                                                     @Value("${dataextract.kubernetes.image}") final String image,  @Value("${dataextract.kubernetes.configFileLocation}") final String configFileLocation,
                                                     final ContainerResource resourceRequest, final ContainerResource resourceLimit, final V1PodSecurityContext securityContext) {
        String[] imagePullSecretsArray = StringUtils.split(imagePullSecrets, ",");
        return new KubernetesParameters(configFileName, podName, namespace, service, image, Arrays.asList(imagePullSecretsArray), configFileLocation, resourceRequest, resourceLimit, securityContext);
    }

    @Bean
    public KubernetesPodService kubernetesPodService(final KubernetesHelper kubernetesHelper) {
        return new KubernetesPodService(kubernetesHelper);
    }

    @Bean
    public KubernetesHelper kubernetesHelper() {
        return new KubernetesHelper();
    }

    @Bean
    public DataExtractStatusHelper productPackDataExtractStatusHelper(
            final DataExtractStatusRepository dataExtractStatusRepository,
            final DataExtractTimeUtils dataExtractTimeUtils,
            final ProductPackExtractProcessingConfig processingConfig) {
        return new DataExtractStatusHelper(dataExtractStatusRepository, dataExtractTimeUtils , EXTRACT_STATUS_NAME, processingConfig);
    }

    @Bean
    public DataExtractHelper productPackExtractDataExtractStatusHelper(final DataExtractStatusHelper dataExtractStatusHelper,
                                               final BlobAccountConfig blobAccountConfig, final DatabaseConfig databaseConfig,
                                               final EventHubConfig eventHubConfig,
                                               final DataExtractUtils dataExtractUtils, KafkaConfig kafkaConfig) {
        return new DataExtractHelper(dataExtractStatusHelper, blobAccountConfig, databaseConfig, eventHubConfig, dataExtractUtils, kafkaConfig);
    }

}
