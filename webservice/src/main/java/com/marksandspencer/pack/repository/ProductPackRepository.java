package com.marksandspencer.pack.repository;

import com.marksandspencer.pack.domain.ProductPack;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductPackRepository extends MongoRepository<ProductPack, String>, ProductPackSearchRepository {

    List<ProductPack> findProductPacksByProductId(String productId);

    ProductPack findProductPackByPackID(String packID);

}
