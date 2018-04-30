package com.marksandspencer.extractor.repository;

import com.marksandspencer.extractor.domain.persistence.ProductPack;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProductPackRepository extends MongoRepository<ProductPack, String> {

	public ProductPack findByPackID(String packID);

	public ProductPack findByProductId(String productId);

	public void deleteByProductId(String productId);
}
