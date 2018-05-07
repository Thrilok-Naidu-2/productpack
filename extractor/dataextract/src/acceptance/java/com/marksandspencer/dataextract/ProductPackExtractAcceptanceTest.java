package com.marksandspencer.dataextract;

import com.marksandspencer.dataextract.configuration.DataExtractBlobContext;
import com.marksandspencer.dataextract.configuration.ProcessingConfig;
import com.marksandspencer.dataextract.configuration.ProductPackExtractConfig;
import com.marksandspencer.dataextract.configuration.ProductPackExtractProcessingConfig;
import com.marksandspencer.dataextract.domain.ProductPack;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;

import java.util.Collection;

public class ProductPackExtractAcceptanceTest extends AbstractProductPackExtractAcceptanceTest {

    private static final String EXTRACT_NAME = ProductPackExtractConfig.EXTRACT_STATUS_RECORD_NAME;

    private static final String DATA_EXTRACT_PATH = "/api/packs/v1/dataextract";

    @Autowired
    @Qualifier("productPackExtractBlobContext")
    private DataExtractBlobContext blobContext;

    @Autowired
    private ProductPackExtractProcessingConfig processingConfig;


    @Override
    protected String getExtractName() {
        return EXTRACT_NAME;
    }

    @Override
    protected String getRequestPath() {
        return DATA_EXTRACT_PATH;
    }

    @Override
    protected DataExtractBlobContext getBlobContext() {
        return blobContext;
    }

    @Override
    protected ProcessingConfig getProcessingConfig() {
        return processingConfig;
    }

    @Override
    protected Collection<ProductPack> getExpectedProductPacks() {
        return allElementsOf(productPacks);
    }

}
