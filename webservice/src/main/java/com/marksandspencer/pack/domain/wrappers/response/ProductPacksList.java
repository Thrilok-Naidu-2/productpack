package com.marksandspencer.pack.domain.wrappers.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.marksandspencer.pack.domain.ProductPack;
import org.apache.commons.lang3.builder.ToStringBuilder;

import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)

public class ProductPacksList {

    @JsonProperty
    private List<ProductPack> packs;

    public ProductPacksList(List<ProductPack> packs) {
        this.packs = packs;
    }

    public List<ProductPack> getPacks() {
        return packs;
    }

    public void setPacks(List<ProductPack> packs) {
        this.packs = packs;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this)
                .append("packs", packs)
                .toString();
    }


}
