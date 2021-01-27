package com.marksandspencer.extractor.handler.event;

import com.marksandspencer.extractor.domain.ProductPack;
import com.marksandspencer.extractor.domain.kafka.EventOutput;
import com.marksandspencer.extractor.domain.kafka.EventInput;
import com.marksandspencer.extractor.kafka.KafkaMessageSender;
import com.marksandspencer.extractor.repository.FailedProductPackEventRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
public class EventOutputSender {

	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	@Value("${baseProductUrl}")
	private String baseUrl;

	@Value("${kafka.statusEvent.enabled}")
	private boolean sendStatusEvent;

	@Autowired
	private final KafkaMessageSender kafkaMessageSender;

	@Autowired
	private final FailedProductPackEventRepository failedProductPackEventRepository;

	private static final String SOURCE_PATH = "/api/packs/v1";

	private static final String GET_PACK_PATH = "/api/packs/v1/id/";

	private static final String CONTENT_TYPE = "application/json";

	private static final String TYPE = "enterpriseservices.productpack.all";


	public EventOutputSender(final KafkaMessageSender kafkaMessageSender, final FailedProductPackEventRepository failedProductPackEventRepository) {
		this.kafkaMessageSender = kafkaMessageSender;
		this.failedProductPackEventRepository = failedProductPackEventRepository;
	}

	public void process(final EventInput eventInput, ProductPack productPack) {
		if (sendStatusEvent) {
			final EventOutput eventOutput = buildEvent(eventInput, productPack);
			try {
				logger.info("Sending ProductPack Event to Kafka :" + eventOutput.toString());
				kafkaMessageSender.sendMessage(eventOutput);
			} catch (Exception e) {
				pushEventToBackoutCollection(eventOutput);
				logger.error("Error occurred while sending Event. Event pushed to backout collection.");
			}
		}
	}

	public EventOutput buildEvent(EventInput eventInput, ProductPack productPack) {
		EventOutput eventOutput = new EventOutput();
		eventOutput.setData(productPack);
		eventOutput.setDataContentType(CONTENT_TYPE);
		if (eventInput.getId() != null) {
			eventOutput.setId(eventInput.getId().getData());
		}
		eventOutput.setIdoc(eventInput.getFullDocument().getSourceTransactionId());
		eventOutput.setSource(SOURCE_PATH);
		eventOutput.setSpecVersion("1.0");
		eventOutput.setSubject(GET_PACK_PATH + productPack.getPackID());
		eventOutput.setTime(Instant.now());
		eventOutput.setType(TYPE);
		return eventOutput;
	}



	private void pushEventToBackoutCollection(EventOutput eventOutput) {
		failedProductPackEventRepository.save(eventOutput);
	}
}
