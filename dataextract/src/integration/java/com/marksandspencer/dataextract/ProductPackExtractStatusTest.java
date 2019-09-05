package com.marksandspencer.dataextract;


import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.Appender;
import com.marksandspencer.dataextract.configuration.UserConfig;
import com.marksandspencer.dataextract.domain.status.DataExtractStatus;
import com.marksandspencer.dataextract.repository.DataExtractStatusRepository;
import com.marksandspencer.dataextract.repository.ProductPackRepository;
import io.restassured.RestAssured;
import io.restassured.response.ValidatableResponse;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.web.server.LocalServerPort;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.util.concurrent.TimeUnit;

import static io.restassured.RestAssured.basic;
import static io.restassured.RestAssured.when;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.verify;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@ExtendWith(SpringExtension.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
@TestPropertySource(properties = {"security.basic.enabled = false"})
@ActiveProfiles("statusTest")
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class ProductPackExtractStatusTest {

	private String baseUrl = "http://localhost:";

	private static final int HTTP_CODE_ACCEPTED = 202;

	private static final String EXTRACT_NAME = "productpack";

	private static final String DATA_EXTRACT_PATH = "/api/packs/v1/dataextract";

	@Mock
	Appender<ILoggingEvent> appender;

	@Captor
	ArgumentCaptor<ILoggingEvent> captor;

	@LocalServerPort
	private int port;

	@Autowired
	private ProductPackRepository productRepository;

	@Autowired
	private DataExtractStatusRepository dataExtractStatusRepository;

	private String retailRequestUrl;

	@Autowired
	private UserConfig userConfig;

	protected String getPath() {
		return baseUrl + port + DATA_EXTRACT_PATH;
	}

	@BeforeEach
	public void setup() {
		setAuthentication();
		buildTestFixture();
		retailRequestUrl = getPath();
		ch.qos.logback.classic.Logger logger = (ch.qos.logback.classic.Logger) LoggerFactory.getLogger(Logger.ROOT_LOGGER_NAME);
		logger.addAppender(appender);
	}

	public void teardown() {
		clearUpTestFixture();
	}

	@Test
	public void shouldAlertWhenPodFails() {

		final ValidatableResponse body =
				when()
						.get(retailRequestUrl)
						.then()
						.statusCode(HTTP_CODE_ACCEPTED);

		try {
			TimeUnit.SECONDS.sleep(185);
		} catch (InterruptedException e) {
			e.printStackTrace();
		}

		verify(appender, atLeastOnce()).doAppend(captor.capture());
		final String expectedWarning = "DataExtract pod is not responding Extract Url: " + DATA_EXTRACT_PATH;


		boolean b = false;
		for (ILoggingEvent event : captor.getAllValues()) {
			if (Level.ERROR.equals(event.getLevel())) {
				String formattedMessage = event.getFormattedMessage();
				System.out.println("Expected:" + expectedWarning);
				System.out.println("Actual:" + formattedMessage);
				if (expectedWarning.equals(formattedMessage)) {
					b = true;
					break;
				}
			}
		}
		Assertions.assertTrue(
				b
		);

	}

	public void setAuthentication() {
		final UserConfig.User user = userConfig.getUser();
		RestAssured.authentication = basic(user.getName(), user.getPassword());
	}

	public void buildTestFixture() {
		ensureStatusEmpty();
	}

	protected void clearUpTestFixture() {
		ensureStatusEmpty();
	}

	protected void ensureStatusEmpty() {
		final DataExtractStatus dataExtractStatus = dataExtractStatusRepository.findByExtractName(EXTRACT_NAME);
		if (dataExtractStatus != null) {
			dataExtractStatusRepository.deleteById(dataExtractStatus.getId());
		}
	}
}
