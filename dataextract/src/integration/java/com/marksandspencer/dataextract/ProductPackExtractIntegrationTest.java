package com.marksandspencer.dataextract;

import com.marksandspencer.dataextract.configuration.ProductPackExtractProcessingConfig;
import com.marksandspencer.dataextract.domain.ProductPack;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Collection;

public class ProductPackExtractIntegrationTest extends AbstractProductPackExtractIntegrationTest {

    private static final String EXTRACT_NAME = "productpack";

    private static final String DATA_EXTRACT_PATH = "/api/packs/v1/dataextract";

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
    protected ProductPackExtractProcessingConfig getProcessingConfig() {
        return processingConfig;
    }

    @Override
    protected Collection<ProductPack> getExpectedProductPacks() {
        return allElementsOf(productPacks);
    }

}