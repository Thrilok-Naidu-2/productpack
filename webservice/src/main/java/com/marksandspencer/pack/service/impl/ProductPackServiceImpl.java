package com.marksandspencer.pack.service.impl;


import com.marksandspencer.pack.domain.ProductPack;
import com.marksandspencer.pack.repository.ProductPackRepository;
import com.marksandspencer.pack.service.ProductPackService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductPackServiceImpl implements ProductPackService {

    private final ProductPackRepository productPackRepository;

    public ProductPackServiceImpl(ProductPackRepository productPackRepository) {
        this.productPackRepository = productPackRepository;
    }

    @Override
    public List<ProductPack> getPacksByProductId(String productId) {

        final List<ProductPack> productPacks = productPackRepository.findProductPacksByProductId(productId);

        return productPacks;
    }
}
