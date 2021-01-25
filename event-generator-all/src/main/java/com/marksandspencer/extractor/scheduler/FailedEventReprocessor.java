package com.marksandspencer.extractor.scheduler;

import com.marksandspencer.extractor.service.FailedEventReprocessorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class FailedEventReprocessor {

	@Autowired
	FailedEventReprocessorService failedEventReprocessorService;

	/* Runs with a fixed delay of one hour */
	@Scheduled(fixedDelayString = "#{applicationConfig.getFailedStatusEventReprocessorDelay()}")
	public void reprocessFailedProductStatusEvents() {
		failedEventReprocessorService.reprocessFailedEvents();
	}
}