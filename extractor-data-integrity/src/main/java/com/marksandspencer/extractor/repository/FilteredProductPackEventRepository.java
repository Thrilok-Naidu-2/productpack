package com.marksandspencer.extractor.repository;

//import com.marksandspencer.extractor.domain.persistence.DataIntegrityResult;
//import com.marksandspencer.extractor.domain.persistence.DataIntegrityResult;
import com.marksandspencer.extractor.domain.persistence.FilteredProductPack;
import org.springframework.data.mongodb.repository.MongoRepository;
//import org.springframework.data.mongodb.repository.Query;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;

//import java.time.Instant;
//import java.util.List;


@Repository
public interface FilteredProductPackEventRepository extends MongoRepository<FilteredProductPack, String> {
    FilteredProductPack findByIdocNo(String idocNo);

    @Query("{lastUpdated : {$lt : ?0} }")
    List<FilteredProductPack> findByLastUpdatedLessThan(Instant lastUpdated);

}

