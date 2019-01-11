package com.marksandspencer.dataextract.helper;

import com.marksandspencer.blob.service.BlobManager;
import com.marksandspencer.blob.service.CloudBlobService;
import com.marksandspencer.dataextract.configuration.DataExtractBlobContext;
import com.marksandspencer.dataextract.configuration.ProductPackExtractProcessingConfig;
import com.marksandspencer.dataextract.domain.status.DataExtractStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;

public class BlobManagerHelper {

    @Autowired
    public CloudBlobService cloudBlobService;

    @Value("${storage.blob.resourceContext.productPackExtract.storageAccessPolicyName}")
    public String storageAccessPolicyName;

    @Value("${storage.blob.resourceContext.productPackExtract.containerName}")
    public  String containerName;

    private final ProductPackExtractProcessingConfig processingConfig;

    public BlobManagerHelper(final ProductPackExtractProcessingConfig processingConfig) {
        this.processingConfig = processingConfig;

    }

    public String getSharedAccessBlobUrl(final DataExtractStatus dataExtractStatus) {
        return getBlobManager(getDataExtractBlobContext(dataExtractStatus)).getSharedAccessSignatureUriWithPolicy();

    }

    public String getZippedSharedAccessBlobUrl(final DataExtractStatus dataExtractStatus) {

        return getBlobManager(getZippedDataExtractBlobContext(dataExtractStatus)).getSharedAccessSignatureUriWithPolicy();

    }

    private BlobManager getBlobManager(final DataExtractBlobContext blobContext) {
        return new BlobManager(cloudBlobService, blobContext);
    }

    private DataExtractBlobContext getDataExtractBlobContext(final DataExtractStatus dataExtractStatus) {
        return new DataExtractBlobContext(dataExtractStatus.getBlobName() , storageAccessPolicyName, containerName, processingConfig);
    }

    public DataExtractBlobContext getZippedDataExtractBlobContext(final DataExtractStatus dataExtractStatus) {
        return new DataExtractBlobContext(dataExtractStatus.getZippedBlobName() , storageAccessPolicyName, containerName, processingConfig);
    }

}
