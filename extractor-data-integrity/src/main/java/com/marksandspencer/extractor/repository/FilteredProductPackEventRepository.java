package com.marksandspencer.extractor.repository;

import com.marksandspencer.extractor.domain.persistence.FilteredProductPackEvent;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;

@Repository
public interface FilteredProductPackEventRepository extends MongoRepository<FilteredProductPackEvent, String> {
    List<FilteredProductPackEvent> findProductPackByLastUpdatedBetween(Instant startTime, Instant endTime);
}
