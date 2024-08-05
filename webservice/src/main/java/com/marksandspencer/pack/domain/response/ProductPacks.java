package com.marksandspencer.pack.domain.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonRootName;
import com.marksandspencer.pack.domain.ProductPack;

import java.util.List;


@JsonRootName(value = "productPacks")
public class ProductPacks {

    @JsonProperty("productPacks")
    private List<ProductPack> productPacks;

    public ProductPacks() {

    }

    public ProductPacks(final List<ProductPack> productPacks) {
        this.productPacks = productPacks;
    }

    public List<ProductPack> getProductPacks() {
        return productPacks;
    }

    public void setProductPacks(final List<ProductPack> productPacks) {
        this.productPacks = productPacks;
    }

    @Override
    public String toString() {
        return "ProductPacks{"
                +
                "productPacks="
                +
                productPacks
                +
                '}';
    }
}
