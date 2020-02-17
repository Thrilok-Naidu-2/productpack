package com.marksandspencer.extractor.handler;

import com.marksandspencer.extractor.domain.persistence.ProductPack;
import com.marksandspencer.extractor.factory.ProductPackFactory;
import com.marksandspencer.extractor.repository.ProductPackRepository;
import com.marksandspencer.common.service.EventHubService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;


import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.springframework.test.util.ReflectionTestUtils.setField;


public class ProductPackUpdateHandlerTest {

	private static final String BASE_URL = "baseUrl";

	private static final String URL = "product-service.dev.platform.mnscorp.net";

	private static final ProductPack PRODUCTPACK = ProductPackFactory.getDefaultProductPack();

	private static final ProductPack PRODUCT_PACK_UPDATED = ProductPackFactory.getUpdatedProductPack();

	private final ProductPackRepository productPackRepository = mock(ProductPackRepository.class);

	private final EventHubService eventHubService = mock(EventHubService.class);

	private final ProductPackUpdateHandler productPackUpdateHandler = new ProductPackUpdateHandler();

	@BeforeEach
	public void before() {
		setField(productPackUpdateHandler, "sendEvents", true);
		productPackUpdateHandler.setProductPackRepository(productPackRepository);
	}

	@Test
	public void testHandlerIfProductIsUpdatedInDb() throws Exception {
		productPackUpdateHandler.saveProductPack(PRODUCT_PACK_UPDATED, PRODUCTPACK);

		verify(productPackRepository, times(1)).save(PRODUCT_PACK_UPDATED);
	}
	
	@Test
	public void testHandlerIfProductIsUpdatedInDb1() throws Exception {
		productPackUpdateHandler.saveProductPack(PRODUCT_PACK_UPDATED, PRODUCTPACK);

		verify(productPackRepository, times(1)).save(PRODUCT_PACK_UPDATED);
	}

}
