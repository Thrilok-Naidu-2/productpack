package com.marksandspencer.pack.domain.wrappers.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.fasterxml.jackson.annotation.JsonRootName;
import com.fasterxml.jackson.annotation.JsonTypeName;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.marksandspencer.pack.domain.ProductPack;
import org.springframework.data.domain.PageImpl;

import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder( {
        "listing"
        })
@JsonRootName(value = "productPacks")
@JsonTypeName("productPacks")
public class ProductPackList {

    @JsonProperty("listing")
    private PageImpl<ProductPack> listing;

    public ProductPackList() {
    }

    public ProductPackList(final PageImpl<ProductPack> listing) {
        this.listing = listing;
    }

    public PageImpl<ProductPack> getListing() {
        final List<ProductPack> productPackListings = listing.getContent();
        System.out.println("getListing :" + productPackListings.toString());
        return this.listing;
    }


    public void setListing(final PageImpl<ProductPack> listing) {
        this.listing = listing;
    }

    @Override
    public String toString() {
        return "ProductPackList{"
                + "listing=" + listing.toString() + this.getListing()
                + '}';
    }

}
