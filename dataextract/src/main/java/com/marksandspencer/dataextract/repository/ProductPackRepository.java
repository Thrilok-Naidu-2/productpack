package com.marksandspencer.dataextract.repository;

import com.marksandspencer.dataextract.domain.ProductPack;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;


@Repository
public interface ProductPackRepository extends MongoRepository<ProductPack, String> {

}
