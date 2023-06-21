package com.marksandspencer.extractor.scheduler;

import ch.qos.logback.core.net.SyslogOutputStream;
import com.marksandspencer.extractor.domain.persistence.FilteredProductPack;
import com.marksandspencer.extractor.domain.persistence.ProductPack;
import com.marksandspencer.extractor.repository.FilteredProductPackRepository;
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
public class FilteredProductPackScheduler {
    @Autowired
    FilteredProductPackRepository filteredProductPackRepository;

    @Value("${scheduler.timezone}")
    private String timeZone;

    @Value("${scheduler.retentionPeriod}")
    private long retentionPeriod;

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Scheduled(cron = "0 21 15 * * ?")
    public void removeDataIntegrityDocument() {
        //logger.info("method started");
        Instant cutOffDate = LocalDateTime.now(ZoneId.of(timeZone)).minusDays(retentionPeriod).toInstant(ZoneOffset.UTC);
        List<FilteredProductPack> results = filteredProductPackRepository.findByLastUpdatedLessThan(cutOffDate);
        //logger.info("printing results" + results);
        List<String> sourceTransactionIds = results.stream().map((result -> result.getIdocNo())).collect(Collectors.toList());
        if (!CollectionUtils.isEmpty(results)) {
            filteredProductPackRepository.deleteAll(results);
            logger.info("List of deleted promotion recon document by scheduler: " + sourceTransactionIds);
        } else {
            logger.info("There is no document to delete for scheduler : " + sourceTransactionIds);
        }
    }
}
