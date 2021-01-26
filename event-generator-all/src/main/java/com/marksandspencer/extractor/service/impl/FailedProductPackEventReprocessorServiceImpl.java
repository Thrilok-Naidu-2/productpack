package com.marksandspencer.extractor.service.impl;

import com.marksandspencer.extractor.domain.kafka.EventOutput;
import com.marksandspencer.extractor.kafka.KafkaMessageSender;
import com.marksandspencer.extractor.repository.FailedProductPackEventRepository;
import com.marksandspencer.extractor.service.FailedEventReprocessorService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FailedProductPackEventReprocessorServiceImpl implements FailedEventReprocessorService {

	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	private final FailedProductPackEventRepository failedProductPackEventRepository;

	private final KafkaMessageSender kafkaMessageSender;

	@Autowired
	public FailedProductPackEventReprocessorServiceImpl(FailedProductPackEventRepository failedProductPackEventRepository, KafkaMessageSender kafkaMessageSender) {
		this.failedProductPackEventRepository = failedProductPackEventRepository;
		this.kafkaMessageSender = kafkaMessageSender;
	}

	@Override
	public void reprocessFailedEvents() {
		logger.info("Start job - FailedProductPackEventReprocessor");
		List<EventOutput> failedProductPackEvents;
		do {
			failedProductPackEvents = failedProductPackEventRepository.findAll();
			if (hasMoreEventsToBeReprocessed(failedProductPackEvents)) {
				failedProductPackEvents.forEach(this::resendProductPackEventToKafka);
			}
		} while (hasMoreEventsToBeReprocessed(failedProductPackEvents));
		logger.info("End job - FailedProductPackEventReprocessor");
	}

	private void resendProductPackEventToKafka(EventOutput failedProductPackEvent) {
		try {
			kafkaMessageSender.sendMessage(failedProductPackEvent);
			failedProductPackEventRepository.delete(failedProductPackEvent);
		} catch (Exception e) {
			logger.error("Re-processing event failed.", e);
		}
	}

	private boolean hasMoreEventsToBeReprocessed(List<EventOutput> failedProductPackEvents) {
		return ((failedProductPackEvents != null) && !(failedProductPackEvents.isEmpty()));
	}
}