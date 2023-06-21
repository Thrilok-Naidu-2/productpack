package com.marksandspencer.extractor.scheduler;

import com.marksandspencer.extractor.domain.persistence.DataIntegrityResult;
import com.marksandspencer.extractor.repository.DataIntegrityRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class ProductPackDataIntegrityScheduler {
    @Autowired
    DataIntegrityRepository dataIntegrityRepository;

    @Value("${scheduler.timezone}")
    private String timeZone;

    @Value("${scheduler.retentionPeriod}")
    private long retentionPeriod;

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Scheduled(cron = "0 48 11 * * ?")
    public void removeDataIntegrityDocument() {
        Instant cutOffDate = LocalDateTime.now(ZoneId.of(timeZone)).minusDays(retentionPeriod).toInstant(ZoneOffset.UTC);
        List<DataIntegrityResult> results = dataIntegrityRepository.findByLastUpdatedLessThan(cutOffDate);
        List<String> sourceTransactionIds = results.stream().map((result -> result.getSourceTransactionId())).collect(Collectors.toList());
        if (!CollectionUtils.isEmpty(results)) {
            dataIntegrityRepository.deleteAll(results);
            logger.debug("List of deleted promotion recon document by scheduler: " + sourceTransactionIds);
        } else {
            logger.debug("There is no document to delete for scheduler : " + sourceTransactionIds);
        }
    }
}
