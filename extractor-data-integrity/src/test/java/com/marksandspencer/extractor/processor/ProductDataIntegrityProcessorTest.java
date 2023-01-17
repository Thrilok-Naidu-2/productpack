package com.marksandspencer.extractor.processor;

import com.marksandspencer.extractor.configuration.ApplicationConfig;
import com.marksandspencer.extractor.domain.kafka.I0882Message;
import com.marksandspencer.extractor.domain.persistence.DataIntegrityResult;
import com.marksandspencer.extractor.domain.persistence.FilteredProductPack;
import com.marksandspencer.extractor.domain.persistence.ProductPack;
import com.marksandspencer.extractor.factory.DataIntegrityResultFactory;
import com.marksandspencer.extractor.kafka.ksql.ProductPackValidEventPullQuery;
import com.marksandspencer.extractor.repository.FilteredProductPackEventRepository;
import com.marksandspencer.extractor.repository.ProductPackRepository;
import com.marksandspencer.extractor.util.I0882MessageCreator;
import com.marksandspencer.helper.product.DataReconciliationHelper;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;


@ExtendWith(SpringExtension.class)
public class ProductDataIntegrityProcessorTest {

    private final ProductPackRepository productPackRepository = mock(ProductPackRepository.class);

    private final ApplicationConfig applicationConfig = mock(ApplicationConfig.class);

    private final ProductPackValidEventPullQuery productPackValidEventPullQuery = mock(ProductPackValidEventPullQuery.class);

    private final FilteredProductPackEventRepository filteredProductPackEventRepository = mock(FilteredProductPackEventRepository.class);

    DataIntegrityProcessor productPackDataIntegrityProcessor = new ProductPackDataIntegrityProcessor(productPackRepository, productPackValidEventPullQuery, filteredProductPackEventRepository, applicationConfig);

    final List<ProductPack> productPackList = DataIntegrityResultFactory.createProductPackData();

    final FilteredProductPack filteredProductPack = DataIntegrityResultFactory.createProductPactFilteredData();

    public static I0882Message productMessage;

    public static I0882Message locationMessage;

    public static I0882Message.MdInterface mdInterface;

    public static final Instant startTime = DataReconciliationHelper.getInstantForDateTime("12.09.2018 00:00:00", "dd.MM.yyyy HH:mm:ss");

    public static final Instant endTime = DataReconciliationHelper.getInstantForDateTime("13.09.2018 01:00:00", "dd.MM.yyyy HH:mm:ss");

    @BeforeAll
    public static void getMessage() {
        productMessage = I0882MessageCreator.createBareMinimumI0882MessageForI0016();
        locationMessage = I0882MessageCreator.createBareMinimumI0882MessageForI0006();
        mdInterface = I0882MessageCreator.getMdInterface(productMessage, 0);
    }

    @Test
    public void testGetDataIntegrityResult() throws Exception {

        when(productPackRepository.findAllBySourceTransactionId(any())).thenReturn(productPackList);

        when(filteredProductPackEventRepository.findByIdocNo(any())).thenReturn(filteredProductPack);

        when((applicationConfig.isShouldEnableEventStreamRecon())).thenReturn(true);

        DataIntegrityResult dataIntegrityResult = productPackDataIntegrityProcessor.getDataIntegrityResult(mdInterface, startTime, endTime);

        assertEquals(50, dataIntegrityResult.getMissingProductPackEventsCount());

    }
}