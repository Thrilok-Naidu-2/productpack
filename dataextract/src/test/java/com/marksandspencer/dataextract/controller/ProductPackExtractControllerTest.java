package com.marksandspencer.dataextract.controller;

import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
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
