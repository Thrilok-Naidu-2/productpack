package com.marksandspencer.extractor.handler;

import com.marksandspencer.extractor.domain.event.ProductPack;
import com.marksandspencer.extractor.domain.event.ProductPackEvent;
import com.marksandspencer.extractor.domain.kafka.RawProductPackEvent;
import com.marksandspencer.extractor.kafka.KafkaMessageSender;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Date;

@Component
public class EventCreationHandler {

	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	@Value("${baseProductUrl}")
	private String baseUrl;

	@Value("${kafka.statusEvent.enabled}")
	private boolean sendStatusEvent;

	@Autowired
	private final KafkaMessageSender kafkaMessageSender;


	private static final String SOURCE_PATH = "/api/packs/v1";

	private static final String GET_PACK_PATH = "/api/packs/v1/id/";

	private static final String CONTENT_TYPE = "application/json";

	private static final String TYPE = "enterpriseservices.productpack.all";


	public EventCreationHandler(final KafkaMessageSender kafkaMessageSender ) {
		this.kafkaMessageSender = kafkaMessageSender;
	}

	public void process(final RawProductPackEvent rawProductPackEvent, ProductPack productPack) {
		if (sendStatusEvent) {
			final ProductPackEvent productPackEvent = buildEvent(rawProductPackEvent, productPack);
			try {
				logger.info("Sending ProductPack Event to Kafka :" + productPackEvent.toString());
				kafkaMessageSender.sendMessage(productPackEvent);
			} catch (Exception e) {
				logger.error("Error occurred while sending Event. Event pushed to backout collection.");
			}
		}
	}

	public ProductPackEvent buildEvent(RawProductPackEvent rawProductPackEvent, ProductPack productPack) {
		ProductPackEvent productPackEvent = new ProductPackEvent();
		productPackEvent.setData(productPack);
		productPackEvent.setDataContentType(CONTENT_TYPE);
		if (rawProductPackEvent.getId() != null) {
			productPackEvent.setId(rawProductPackEvent.getId().getData());
		}
		productPackEvent.setIdoc(rawProductPackEvent.getProductPack().getSourceTransactionId());
		productPackEvent.setSource(SOURCE_PATH);
		productPackEvent.setSpecVersion("1.0");
		productPackEvent.setSubject(GET_PACK_PATH + productPack.getPackID());

		if (null != rawProductPackEvent.getClusterTime()) {
			long date = Long.parseLong(rawProductPackEvent.getClusterTime().getTimestamp().getT());
			Date eventTime = new Date(date * 1000 );
			productPackEvent.setTime(eventTime.toInstant());
		}

		productPackEvent.setType(TYPE);
		return productPackEvent;
	}

}
