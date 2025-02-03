package com.marksandspencer.extractor.processor;

import com.marksandspencer.extractor.configuration.ApplicationConfig;
import com.marksandspencer.extractor.domain.kafka.I0882Message;
import com.marksandspencer.extractor.domain.persistence.DataIntegrityResult;
import com.marksandspencer.extractor.domain.persistence.FilteredProductPack;
import com.marksandspencer.extractor.domain.persistence.Product;
import com.marksandspencer.extractor.domain.persistence.ProductPack;
import com.marksandspencer.extractor.factory.DataIntegrityResultFactory;
import com.marksandspencer.extractor.kafka.ksql.ProductPackKsqlRepo;
import com.marksandspencer.extractor.repository.DataIntegrityRepository;
import com.marksandspencer.extractor.repository.FilteredProductPackEventRepository;
import com.marksandspencer.extractor.repository.ProductPackRepository;
import com.marksandspencer.extractor.repository.ProductRepository;
import com.marksandspencer.extractor.util.I0882MessageCreator;
import com.marksandspencer.helper.product.DataReconciliationHelper;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;


@ExtendWith(SpringExtension.class)
public class ProductDataIntegrityProcessorTest {

    private static final String DATA_INTEGRITY_ID = "0000001972329534";

    private final ProductPackRepository productPackRepository = mock(ProductPackRepository.class);

    private final ApplicationConfig applicationConfig = mock(ApplicationConfig.class);

    private final ProductPackKsqlRepo productPackKsqlRepo = mock(ProductPackKsqlRepo.class);

    private final ProductRepository productRepository = mock(ProductRepository.class);

    private final FilteredProductPackEventRepository filteredProductPackEventRepository = mock(FilteredProductPackEventRepository.class);

    private final DataIntegrityRepository dataIntegrityRepository = mock(DataIntegrityRepository.class);

    DataIntegrityProcessor productPackDataIntegrityProcessor = new ProductPackDataIntegrityProcessor(productPackRepository, productPackKsqlRepo, filteredProductPackEventRepository, productRepository, applicationConfig);

    final List<ProductPack> productPackList = DataIntegrityResultFactory.createProductPackData();

    final List<DataIntegrityResult> dataIntegrityResultList = DataIntegrityResultFactory.createDataIntegrityResultsList();

    final FilteredProductPack filteredProductPack = DataIntegrityResultFactory.createProductPactFilteredData();

    final Product product = DataIntegrityResultFactory.createProductData();

    public static I0882Message productMessage;

    public static I0882Message locationMessage;

    public static I0882Message.MdInterface mdInterface;

    private static final String INTERFACE_NAME = "I0882";

    //@Value("${scheduler.timezone}")
    private String timeZone = "Europe/London";

    //@Value("${scheduler.retentionPeriod}")
    private String retentionPeriod = "90";

    @BeforeEach
    public void setup() {
        dataIntegrityRepository.save(createDataIntegrityResultForScheduler());
    }

    private DataIntegrityResult createDataIntegrityResultForScheduler() {
        DataIntegrityResult dataIntegrityResult = new DataIntegrityResult();
        dataIntegrityResult.setSourceTransactionId(DATA_INTEGRITY_ID);
        dataIntegrityResult.setLastUpdated(endTime);
        return dataIntegrityResult;
    }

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

        when(productRepository.findByProductId(any())).thenReturn(product);

        DataIntegrityResult dataIntegrityResult = productPackDataIntegrityProcessor.getDataIntegrityResult(mdInterface, startTime, endTime);

        assertEquals(50, dataIntegrityResult.getMissingProductPackEventsCount());

    }

    @Test
    public void testProductPackDataIntegrityScheduler() throws Exception {

        Instant cutOffDate = LocalDateTime.now(ZoneId.of(timeZone)).minusDays(Long.parseLong(retentionPeriod)).toInstant(ZoneOffset.UTC);

        when(dataIntegrityRepository.findByLastUpdatedLessThan(cutOffDate)).thenReturn(dataIntegrityResultList);

        DataIntegrityResult dataIntegrityResult = productPackDataIntegrityProcessor.getDataIntegrityResult(mdInterface, startTime, endTime);

        assertEquals(2, dataIntegrityResultList.size());

    }
}