package com.marksandspencer.extractor.processor;

import com.marksandspencer.extractor.domain.kafka.I0882Message;
import com.marksandspencer.extractor.domain.persistence.DataIntegrityResult;
import com.marksandspencer.extractor.factory.DataIntegrityResultFactory;
import com.marksandspencer.extractor.repository.ProductPackRepository;
import com.marksandspencer.extractor.util.I0882MessageCreator;
import com.marksandspencer.helper.product.DataReconciliationHelper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.kafka.test.EmbeddedKafkaBroker;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.time.Instant;


@ExtendWith(SpringExtension.class)
@SpringBootTest
@DirtiesContext
@ActiveProfiles("dev")
@ComponentScan(basePackages = "com.marksandspencer.extractor.processor.ProductDataIntegrityProcessor")
@EmbeddedKafka
@TestPropertySource(properties = {"kafka.bootstrap-server=${spring.embedded.kafka.brokers}"})
public class ProductDataIntegrityProcessorTest {

	public static final Instant startTime = DataReconciliationHelper.getInstantForDateTime("20180601000000", "yyyyMMddHHmmss");

	public static final Instant endTime = DataReconciliationHelper.getInstantForDateTime("20180629235959", "yyyyMMddHHmmss");

	@Autowired
	private DataIntegrityProcessor dataIntegrityProcessor;

	@Autowired
	private ProductPackRepository productPackRepository;

	@Autowired
	public EmbeddedKafkaBroker embeddedKafka;

	public static I0882Message productMessage;

	public static I0882Message.MdInterface mdInterface;

	@BeforeAll
	public static void setUpBeforeClass() {
		System.setProperty("appender", "logstashConsoleAppender");
		System.setProperty("elasticSearchUrl", "");
	}

	@AfterEach
	public void tearUp() {
		productPackRepository.deleteAll();
	}

	@Test
	public void testDataIntegrityResult() {

		productPackRepository.saveAll(DataIntegrityResultFactory.createProductData());
		productMessage = I0882MessageCreator.createBareMinimumI0882MessageForI0016();
		mdInterface = I0882MessageCreator.getMdInterface(productMessage, 0);

		DataIntegrityResult dataIntegrityResult = dataIntegrityProcessor.getDataIntegrityResult(mdInterface, startTime, endTime);

	}
}