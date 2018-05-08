package com.marksandspencer.dataextract.controller;

import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.runners.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class ProductPackExtractControllerTest extends AbstractExtractControllerTest {

    private static final String PRODUCT_PACK_DATAEXTRACT_PATH = "/api/packs/v1/dataextract";

    @InjectMocks
    private ProductPackExtractController productPackExtractController;

    @Override
    protected AbstractExtractController getController() {
        return productPackExtractController;
    }

    @Override
    protected String getPath() {
        return PRODUCT_PACK_DATAEXTRACT_PATH;
    }
}
