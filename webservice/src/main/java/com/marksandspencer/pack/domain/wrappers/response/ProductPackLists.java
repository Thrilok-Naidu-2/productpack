package com.marksandspencer.pack.domain.wrappers.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonRootName;
import com.marksandspencer.pack.domain.ProductPack;
import org.apache.commons.lang3.builder.ToStringBuilder;

import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)

@JsonRootName("packs")
public class ProductPackLists {

    @JsonProperty("packs")
    private List<ProductPack> packs;

    public ProductPackLists() {
    }

    public ProductPackLists(List<ProductPack> packs) {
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

