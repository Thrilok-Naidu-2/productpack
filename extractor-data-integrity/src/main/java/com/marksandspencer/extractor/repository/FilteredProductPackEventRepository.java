package com.marksandspencer.extractor.repository;

import com.marksandspencer.extractor.domain.persistence.FilteredProductPack;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;


@Repository
public interface FilteredProductPackEventRepository extends MongoRepository<FilteredProductPack, String> {
    FilteredProductPack findByIdocNo(String idocNo);
}
