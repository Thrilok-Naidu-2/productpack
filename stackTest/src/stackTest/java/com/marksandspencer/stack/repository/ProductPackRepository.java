package com.marksandspencer.stack.repository;

import com.marksandspencer.stack.domain.ProductPackPlaceholder;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProductPackRepository extends MongoRepository<ProductPackPlaceholder, String> {


}
