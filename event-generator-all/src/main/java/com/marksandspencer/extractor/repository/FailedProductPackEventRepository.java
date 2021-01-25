package com.marksandspencer.extractor.repository;

import com.marksandspencer.extractor.domain.kafka.EventOutput;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FailedProductPackEventRepository extends MongoRepository<EventOutput, String> {


}