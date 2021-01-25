package com.marksandspencer.extractor.handler;

import com.marksandspencer.extractor.domain.kafka.EventInput;
import com.marksandspencer.extractor.factory.events.ProductPackInputEventFactory;
import com.marksandspencer.extractor.handler.event.EventOutputSender;
import com.marksandspencer.extractor.parser.InputEventParser;
import com.marksandspencer.utils.xstream.CommonUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;


import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.springframework.test.util.ReflectionTestUtils.setField;

public class ProductPackHandlerTest {

	private static final EventInput EVENTINPUT = ProductPackInputEventFactory.buildInputEvent();

	private final InputEventParser inputEventParser = mock(InputEventParser.class);

	private final EventOutputSender eventOutputSender = mock(EventOutputSender.class);

	private final CommonUtils commonUtils = mock(CommonUtils.class);


	private final ProductPackHandler productPackHandler = new ProductPackHandler();

	private static final String SEND_KAFKA_EVENTS_FLAG = "sendKafkaEvents";

	@BeforeEach
	public void before() {
		productPackHandler.setEventOutputSender(eventOutputSender);
		productPackHandler.setInputEventParser(inputEventParser);
	}

	@Test
	public void testHandlerIfSendEventsFlagIsTrueAndProductStatusEventHandlerIsInvoked() throws Exception {

		//System.out.println("productPackHandler in test -------------------------" + productPackHandler);
		setField(productPackHandler, SEND_KAFKA_EVENTS_FLAG, true);

		productPackHandler.processProductPack(EVENTINPUT);

		verify(eventOutputSender, times(1)).process(any(), any());
	}

}
