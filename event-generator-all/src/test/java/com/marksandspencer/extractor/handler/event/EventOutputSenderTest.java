package com.marksandspencer.extractor.handler.event;

import com.marksandspencer.extractor.domain.ProductPack;
import com.marksandspencer.extractor.domain.kafka.EventInput;
import com.marksandspencer.extractor.domain.kafka.EventOutput;
import com.marksandspencer.extractor.factory.PackFactory;
import com.marksandspencer.extractor.factory.events.ProductPackInputEventFactory;
import com.marksandspencer.extractor.kafka.KafkaMessageSender;
import com.marksandspencer.extractor.repository.FailedProductPackEventRepository;
import org.junit.jupiter.api.Test;


import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.springframework.test.util.ReflectionTestUtils.setField;

public class EventOutputSenderTest {

    private final KafkaMessageSender kafkaMessageSender = mock(KafkaMessageSender.class);

    private final FailedProductPackEventRepository failedProductPackEventRepository = mock(FailedProductPackEventRepository.class);

    private final EventOutputSender eventOutputSender = new EventOutputSender(kafkaMessageSender, failedProductPackEventRepository);

    private String pathToProduct = "product-service.dev.platform.mnscorp.net/api/products/v1/details/id/";

    private static final String BASE_URL = "baseUrl";

    private static final String ID = "8260080C7E0000003A2B022C0100296E5A10046B764F4FF50D483E9366C1640CB5F9D2463C5F6964003C303030303030303030303231313234353338000004";

    private static final String DEFAULT_PACK_ID = "000000020026058002DIS";

    private static final String DEFAULT_IDOC_NO = "0000001798198162";


    private static final String URL = "product-service.dev.platform.mnscorp.net";

    private static final String SEND_PRODUCT_STATUS_EVENT_FLAG = "sendStatusEvent";

    private static final EventInput EVENTINPUT = ProductPackInputEventFactory.buildInputEvent();

    private static final ProductPack PRODUCT_PACK = PackFactory.getProductPack();

    @Test
    public void testEventSenderIfProductPackEventIsEmitted() throws Exception {
        setField(eventOutputSender, SEND_PRODUCT_STATUS_EVENT_FLAG, true);

        eventOutputSender.process(EVENTINPUT, PRODUCT_PACK);

        verify(kafkaMessageSender, times(1)).sendMessage(any());
    }

    @Test
    public void testEventSenderIfEventAttributesAreValid() throws Exception {

        final EventOutput eventOutput = eventOutputSender.buildEvent(EVENTINPUT, PRODUCT_PACK);
        assertEquals(ID, eventOutput.getId());
        assertNotNull(eventOutput.getData());
        assertEquals(DEFAULT_PACK_ID, eventOutput.getData().getPackID());
        assertEquals(DEFAULT_IDOC_NO, eventOutput.getIdoc());
    }
}
