package com.marksandspencer.pack.service;


import com.marksandspencer.pack.domain.ProductPack;
import com.marksandspencer.pack.domain.enums.TradeItemFormat;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface ProductPackService {

    List<ProductPack> getPacksByProductId(final String productId);

    List<ProductPack> getPacksByProductIdsInAndTradeItemFormat(final List<String> productId, final TradeItemFormat tradeItemFormat);

    List<ProductPack> getPacksByProductIdsWithoutTradeItemFormat(final List<String> productId);

    ProductPack getPackByPackID(String packId);

    Page<ProductPack> getProductPacksListing(final Pageable pageable, final String updatedFromDate, String updatedToDate);

}
