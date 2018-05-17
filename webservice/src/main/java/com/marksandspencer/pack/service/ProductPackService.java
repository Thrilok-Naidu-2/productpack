package com.marksandspencer.pack.service;


import com.marksandspencer.pack.domain.ProductPack;

import java.util.List;

public interface ProductPackService {

    List<ProductPack> getPacksByProductId(final String productId);

    ProductPack getPackByPackID(String packId);
}
