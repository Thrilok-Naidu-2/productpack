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
        String query = buildQuery("default");
        String allowDiskUse = "true";
        return buildProductPackRequest(query, allowDiskUse);
    }

    private ProductPackRequest buildProductPackRequest(String query, String allowDiskUse) {
        ProductPackRequest productPackRequest = new ProductPackRequest();
        productPackRequest.setUrl(url);
        productPackRequest.setDbQuery(query);
        productPackRequest.setAllowDiskUse(allowDiskUse);
        return  productPackRequest;
    }

    private String buildQuery(String queryType) {
        String dbQuery = productPackQueryHelper.getQueryForAllProductPacks();
        return dbQuery;
    }

    /*private String setAllowDiskUse(String queryType) {
        String allowDiskUse = null;
        if (StringUtils.equalsIgnoreCase(queryType, PriceConstants.NODEID)) {
            allowDiskUse = "true";
        } else if (StringUtils.equalsIgnoreCase(queryType, PriceConstants.COSTPRICE)) {
            allowDiskUse = "false";
        }
        return allowDiskUse;
    }*/
}
