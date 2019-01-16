package com.marksandspencer.dataextract.helper;

import com.marksandspencer.dataextract.domain.ProductPackRequest;
import com.marksandspencer.dataextract.service.ProductPackQueryHelper;

public class ProductPackRequestBuilder {

    private String url;

    private ProductPackQueryHelper productPackQueryHelper;

    public ProductPackRequestBuilder(ProductPackQueryHelper productPackQueryHelper) {
        this.productPackQueryHelper = productPackQueryHelper;
    }
    
    public ProductPackRequestBuilder url(final String url) {
        this.url = url;
        return this;
    }

    public ProductPackRequest build() {
        String query = buildQuery();
        return buildProductPackRequest(query);
    }

    private ProductPackRequest buildProductPackRequest(String query) {
        ProductPackRequest productPackRequest = new ProductPackRequest();
        productPackRequest.setUrl(url);
        productPackRequest.setDbQuery(query);
        productPackRequest.setAllowDiskUse("true");
        return  productPackRequest;
    }

    private String buildQuery() {
        String dbQuery = productPackQueryHelper.getQueryForAllProductPacks();
        return dbQuery;
    }

}
