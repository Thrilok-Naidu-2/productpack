package com.marksandspencer.extractor.handler;

import com.marksandspencer.extractor.domain.kafka.RawProductPackEvent;
import com.marksandspencer.extractor.factory.events.ProductPackInputEventFactory;
import com.marksandspencer.extractor.parser.InputEventParser;
import com.marksandspencer.utils.xstream.CommonUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;


import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

public class ProductPackHandlerTest {

	private static final RawProductPackEvent EVENTINPUT = ProductPackInputEventFactory.buildInputEvent();

	private final InputEventParser inputEventParser = mock(InputEventParser.class);

	private final EventCreationHandler eventCreationHandler = mock(EventCreationHandler.class);

	private final CommonUtils commonUtils = mock(CommonUtils.class);


	private final ProductPackHandler productPackHandler = new ProductPackHandler();


	@BeforeEach
	public void before() {
		productPackHandler.setEventCreationHandler(eventCreationHandler);
		productPackHandler.setInputEventParser(inputEventParser);
	}

	@Test
	public void testHandlerIfSendEventsFlagIsTrueAndProductStatusEventHandlerIsInvoked() throws Exception {

		//System.out.println("productPackHandler in test -------------------------" + productPackHandler);

		productPackHandler.processProductPack(EVENTINPUT);

		verify(eventCreationHandler, times(1)).process(any(), any());
	}

}
