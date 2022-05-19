package com.marksandspencer.pack.service.impl;


import com.marksandspencer.pack.domain.ProductPack;
import com.marksandspencer.pack.domain.enums.AssortmentListType;
import com.marksandspencer.pack.domain.enums.TradeItemFormat;
import com.marksandspencer.pack.exception.NoPackFoundException;
import com.marksandspencer.pack.helper.DateTimeExtractUtils;
import com.marksandspencer.pack.repository.ProductPackRepository;
import com.marksandspencer.pack.service.ProductPackService;
import com.marksandspencer.pack.validation.ValidationService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.apache.commons.lang3.StringUtils.isEmpty;
import static org.apache.commons.lang3.StringUtils.isNotEmpty;

@Service
public class ProductPackServiceImpl implements ProductPackService {

    private final ProductPackRepository productPackRepository;

    private ValidationService productPackServiceValidation;

    private static final String PUNCTUATIONS = ".*";


    public ProductPackServiceImpl(ProductPackRepository productPackRepository, ValidationService productPackServiceValidation) {
        this.productPackRepository = productPackRepository;
        this.productPackServiceValidation = productPackServiceValidation;
    }

    @Override
    public List<ProductPack> getPacksByProductIds(final List<String> productId, final TradeItemFormat tradeItemFormat) {
        if (tradeItemFormat != null) {
            return getPacksByProductIdsInAndTradeItemFormat(productId, tradeItemFormat);
        } else {
            return getPackByProductIds(productId);
        }
    }

    public List<ProductPack> getPacksByProductIdsInAndTradeItemFormat(final List<String> productId, final TradeItemFormat tradeItemFormat) {
        final List<ProductPack> productPacks = productPackRepository.findProductPacksByProductIdInAndTradeItemFormat(productId, tradeItemFormat);
        if (CollectionUtils.isEmpty(productPacks)) {
            throw new NoPackFoundException("No productPack found with id(s)" + productId + "matching tradeItemFormat " + tradeItemFormat);
        }
        return productPacks;
    }


    public List<ProductPack> getPackByProductIds(final List<String> productIds) {
        List<ProductPack> productPacks = productPackRepository.findProductPackByProductIdIn(productIds);
        if (CollectionUtils.isEmpty(productPacks)) {
            throw new NoPackFoundException("No product packs found with product id(s) " + productIds);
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
    public Page<ProductPack> getProductPacksListing(final Pageable pageable, final String updatedFromDate, String updatedToDate, String assortmentListType) {

        Page<ProductPack> pageProduct = null;
        if (isNotEmpty(updatedFromDate) || isNotEmpty(updatedToDate) || isNotEmpty(assortmentListType)) {
            String assortmentListTypeValue = getAssortmentListTypeValue(assortmentListType);

            final Optional<Instant> updatedFrom = Optional.ofNullable(DateTimeExtractUtils.getInstantFromParsedDate(updatedFromDate));
            final Optional<Instant> updatedTo = Optional.ofNullable(DateTimeExtractUtils.getInstantFromParsedDate(updatedToDate));
            final Optional<String> assortmentListTypeOptional = isNotEmpty(assortmentListTypeValue) ? Optional.ofNullable(assortmentListTypeValue) : Optional.empty();

            pageProduct = productPackRepository.listProductPackByLastUpdatedSourceAndAssortmentListType(updatedFrom, updatedTo, assortmentListTypeOptional, pageable);
        } else {
            pageProduct = productPackRepository.findAll(pageable);
        }
        return pageProduct;
    }

    public String getAssortmentListTypeValue(String assortmentType) {
        if (isEmpty(assortmentType)) {
            return null;
        } else if (AssortmentListType.C_AND_H.name().matches(PUNCTUATIONS + assortmentType.toUpperCase() + PUNCTUATIONS)) {
            return AssortmentListType.C_AND_H.name();
        } else if (AssortmentListType.OUTLET.name().matches(PUNCTUATIONS + assortmentType.toUpperCase() + PUNCTUATIONS)) {
            return AssortmentListType.OUTLET.name();
        } else if (AssortmentListType.FOODS.name().matches(PUNCTUATIONS + assortmentType.toUpperCase() + PUNCTUATIONS)) {
            return AssortmentListType.FOODS.name();
        } else if (AssortmentListType.NOT_DEFINED.name().matches(PUNCTUATIONS + assortmentType.toUpperCase() + PUNCTUATIONS)) {
            return AssortmentListType.NOT_DEFINED.name();
        } else if (AssortmentListType.C_AND_H.value().matches(PUNCTUATIONS + assortmentType + PUNCTUATIONS)) {
            return AssortmentListType.C_AND_H.name();
        } else if (AssortmentListType.FOODS.value().matches(PUNCTUATIONS + assortmentType + PUNCTUATIONS)) {
            return AssortmentListType.FOODS.name();
        } else if (AssortmentListType.OUTLET.value().matches(PUNCTUATIONS + assortmentType + PUNCTUATIONS)) {
            return AssortmentListType.OUTLET.name();
        } else if (AssortmentListType.NOT_DEFINED.value().matches(PUNCTUATIONS + assortmentType + PUNCTUATIONS)) {
            return AssortmentListType.NOT_DEFINED.name();
        } else {
            return assortmentType;
        }
    }
}


