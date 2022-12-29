package com.marksandspencer.extractor.repository;


import org.springframework.data.mongodb.repository.MongoRepository;
import com.marksandspencer.extractor.domain.persistence.ProductPack;
import org.springframework.stereotype.Repository;
import java.time.Instant;
import java.util.List;

/**
 * This class is the list of Mongo queries that return ProductPack objects.
 * NOTE: The @Query annotations will stop working if the attribute name changes in the database.
 */
@Repository
public interface ProductPackRepository extends MongoRepository<ProductPack, String> {

    List<ProductPack> findProductPackByLastUpdatedSourceBetween(Instant startTime, Instant endTime);
}
