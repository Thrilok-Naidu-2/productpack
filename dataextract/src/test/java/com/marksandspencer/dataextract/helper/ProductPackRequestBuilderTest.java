package com.marksandspencer.dataextract.helper;

import com.marksandspencer.dataextract.domain.ProductPackRequest;
import com.marksandspencer.dataextract.service.ProductPackQueryHelper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.hamcrest.core.Is.is;
import static org.hamcrest.MatcherAssert.assertThat;


@ExtendWith(MockitoExtension.class)
public class ProductPackRequestBuilderTest {

    @InjectMocks
    private ProductPackRequestBuilder productPackRequestBuilder;

    @Mock
    private ProductPackQueryHelper productPackQueryHelper;

    private ProductPackRequest productPackRequest;

    private final String extractUrl = "/api/packs/v1/dataextract";

    @BeforeEach
    public void setup() {
        productPackRequest = new ProductPackRequest();
    }

    @Test
    public void testProductPackRequest() {

        ProductPackRequest actualProductPackRequest = productPackRequestBuilder.url(extractUrl).build();

        createProductPackRequest(productPackRequest);

        assertProducPackRequestIsAsExpected(productPackRequest, actualProductPackRequest);
    }


    private void assertProducPackRequestIsAsExpected(final ProductPackRequest expectedProductPackRequest, final ProductPackRequest actualProductPackRequest) {
        assertThat(actualProductPackRequest.getAllowDiskUse(), is(expectedProductPackRequest.getAllowDiskUse()));
        assertThat(actualProductPackRequest.getUrl(), is(expectedProductPackRequest.getUrl()));
        assertThat(actualProductPackRequest.getDbQuery(), is(expectedProductPackRequest.getDbQuery()));

    }

    private ProductPackRequest createProductPackRequest(ProductPackRequest productPackRequest) {
        productPackRequest.setUrl(extractUrl);
        productPackRequest.setAllowDiskUse("true");
        return productPackRequest;

    }

}
