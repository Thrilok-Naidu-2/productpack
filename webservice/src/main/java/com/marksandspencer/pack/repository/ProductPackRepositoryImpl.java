package com.marksandspencer.pack.repository;


import com.marksandspencer.pack.domain.ProductPack;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;

import java.sql.Date;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static java.sql.Date.*;
import static java.util.Date.from;

public class ProductPackRepositoryImpl implements ProductPackSearchRepository {

    private static final String FIELD_LAST_UPDATE_SOURCE = "lastUpdatedSource";

    private static final String FIELD_ASSORTMENT_LIST_TYPE = "assortmentListType";

    private final MongoTemplate mongoTemplate;

    @Autowired
    public ProductPackRepositoryImpl(final MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    @Override
    public Page<ProductPack> listProductPackByLastUpdatedSourceAndAssortmentListType(Optional<Instant> updatedFrom, final Optional<Instant> updatedTo, Optional<String> assortmentListType, final Pageable pageable) {
        Criteria criteria = new Criteria();
        if (updatedFrom.isPresent() && updatedTo.isPresent()) {
            criteria = Criteria.where(FIELD_LAST_UPDATE_SOURCE).gte(from(updatedFrom.get())).lte(from(updatedTo.get()));
        } else if (updatedFrom.isPresent()) {
            criteria = criteria.and(FIELD_LAST_UPDATE_SOURCE).gte(from(updatedFrom.get()));
        } else if (updatedTo.isPresent()) {
            criteria = criteria.and(FIELD_LAST_UPDATE_SOURCE).lte(from(updatedTo.get()));
        }
        if (assortmentListType.isPresent()) {
            criteria = criteria.and(FIELD_ASSORTMENT_LIST_TYPE).is(assortmentListType.get());
        }

        Query query = new Query().addCriteria(criteria).with(pageable);

        List<ProductPack> productPacks = mongoTemplate.find(query, ProductPack.class);
        long total = mongoTemplate.count(query.skip(-1).limit(-1), ProductPack.class);
        return new PageImpl<ProductPack>(productPacks, pageable, total);
    }



}
