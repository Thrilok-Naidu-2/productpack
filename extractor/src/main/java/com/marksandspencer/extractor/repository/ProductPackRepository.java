package com.marksandspencer.extractor.repository;

import com.marksandspencer.extractor.domain.persistence.ProductPack;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;


@Repository
public interface ProductPackRepository extends MongoRepository<ProductPack, String> {

    ProductPack findByPackID(String packID);

    ProductPack findFirstByProductId(String productId);

    void deleteByProductId(String productId);
}
