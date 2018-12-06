package com.marksandspencer.pack.service.impl;


import com.marksandspencer.pack.domain.ProductPack;
import com.marksandspencer.pack.domain.enums.TradeItemFormat;
import com.marksandspencer.pack.exception.NoPackFoundException;
import com.marksandspencer.pack.helper.DateTimeExtractUtils;
import com.marksandspencer.pack.repository.ProductPackRepository;
import com.marksandspencer.pack.service.ProductPackService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.apache.commons.lang3.StringUtils.isNotEmpty;

@Service
public class ProductPackServiceImpl implements ProductPackService {

    private final ProductPackRepository productPackRepository;

    public ProductPackServiceImpl(ProductPackRepository productPackRepository) {
        this.productPackRepository = productPackRepository;
    }

    @Override
    public List<ProductPack> getPacksByProductIdsInAndTradeItemFormat(final List<String> productId, final TradeItemFormat tradeItemFormat) {
        final List<ProductPack> productPacks = productPackRepository.findProductPacksByProductIdInAndTradeItemFormat(productId, tradeItemFormat);
        if (CollectionUtils.isEmpty(productPacks)) {
            throw new NoPackFoundException("No productPack found with id(s) matching tradeItemFormat " + productId);
        }
        return productPacks;
    }

    @Override
    public List<ProductPack> getPacksByProductIdsWithoutTradeItemFormat(final List<String> productId) {
        List<ProductPack> productPacks = new ArrayList<>();
        for (String id : productId) {
            ProductPack productPack = productPackRepository.findProductPackByProductId(id);
            productPacks.add(productPack);
        }
        return productPacks;
    }

    @Override
    public List<ProductPack> getPacksByProductId(String productId) {

        final List<ProductPack> productPacks = productPackRepository.findProductPacksByProductId(productId);

        return productPacks;
    }

    @Override
    public ProductPack getPackByPackID(String packID) {
        final ProductPack productPack = productPackRepository.findProductPackByPackID(packID);
        if (null == productPack) {
            throw new NoPackFoundException("Pack with id " + packID + " could not be found.");
        }
        return productPack;
    }

    @Override
    public Page<ProductPack> getProductPacksListing(final Pageable pageable, final String updatedFromDate, String updatedToDate) {

        Page<ProductPack> pageProduct = null;
        if (isNotEmpty(updatedFromDate) || isNotEmpty(updatedToDate)) {

            final Optional<Instant> updatedFrom = Optional.ofNullable(DateTimeExtractUtils.getInstantFromParsedDate(updatedFromDate));
            final Optional<Instant> updatedTo = Optional.ofNullable(DateTimeExtractUtils.getInstantFromParsedDate(updatedToDate));
            pageProduct = productPackRepository.listProductPackByLastUpdatedSource(updatedFrom, updatedTo, pageable);
        } else {
            pageProduct = productPackRepository.findAll(pageable);
        }
        return pageProduct;
    }
}
