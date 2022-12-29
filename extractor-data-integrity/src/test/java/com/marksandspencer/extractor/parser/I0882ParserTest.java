package com.marksandspencer.extractor.parser;

import com.marksandspencer.extractor.constants.DataIntegrityConstants;
import com.marksandspencer.extractor.domain.kafka.I0882Message;
import com.marksandspencer.extractor.domain.persistence.DataIntegrityResult;
import com.marksandspencer.extractor.factory.DataIntegrityResultFactory;
import com.marksandspencer.extractor.processor.DataIntegrityProcessor;
import com.marksandspencer.extractor.processor.ProductDataIntegrityProcessor;
import com.marksandspencer.extractor.util.I0882MessageCreator;
import com.marksandspencer.utils.xstream.CommonUtils;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class I0882ParserTest {

	private final DataIntegrityProcessor productPackDataIntegrityProcessor = mock(ProductPackDataIntegrityProcessor.class);

	private final CommonUtils commonUtils = mock(CommonUtils.class);

	private final I0882Parser i0882Parser = new I0882Parser(commonUtils, productPackDataIntegrityProcessor);

	final List<DataIntegrityResult> defaultDataIntegrityResultsList = DataIntegrityResultFactory.createDataIntegrityResultsList();

	public static I0882Message message;

	public static I0882Message locationMessage;

	public static I0882Message messageWithoutMdInterface;

	public static I0882Message messageWithoutMdHeader;

	public static I0882Message messageWithInvalidDateRange;

	public static I0882Message messageWithDateRangeExceedsMaximum;

	@BeforeAll
	public static void getMessage() {
		message = I0882MessageCreator.createBareMinimumI0882MessageForI0016();
		locationMessage = I0882MessageCreator.createBareMinimumI0882MessageForI0006();
		messageWithoutMdInterface = I0882MessageCreator.createI0882MessageWithoutMdInterface();
		messageWithoutMdHeader = I0882MessageCreator.createI0882MessageWithoutMdHeader();
		messageWithInvalidDateRange = I0882MessageCreator.createI0882MessageWithInvalidDateRange();
		messageWithDateRangeExceedsMaximum = I0882MessageCreator.createI0882MessageWithDateRangeExceedsMaximum();
	}

	@Test
	public void testParseMessageToDataIntegrityResult() throws Exception {
		when(productPackDataIntegrityProcessor.getDataIntegrityResult(
				any(I0882Message.MdInterface.class), any(), any()
		)).thenReturn(defaultDataIntegrityResultsList.get(0));
		final List<DataIntegrityResult> actualResults = i0882Parser.parseMessageToDataIntegrityResult(message);
		assertEquals(1, actualResults.size());
		assertEquals("ZMDB_ARTMAS05_0000001261199301", actualResults.get(0).getSourceTransactionId());
	}

	@Test
	public void testParseMessageToDataIntegrityResultWithoutMdHeader() throws Exception {
		when(productPackDataIntegrityProcessor.getDataIntegrityResult(
				any(I0882Message.MdInterface.class), any(), any()
		)).thenReturn(defaultDataIntegrityResultsList.get(0));
		Throwable exception = assertThrows(Exception.class, () -> i0882Parser.parseMessageToDataIntegrityResult(messageWithoutMdHeader));
		assertEquals(DataIntegrityConstants.MSG_MD_HEADER_IS_NULL_OR_EMPTY, exception.getMessage());
	}

	@Test
	public void testParseMessageToDataIntegrityResultWithoutMdInterface() throws Exception {
		when(productPackDataIntegrityProcessor.getDataIntegrityResult(
				any(I0882Message.MdInterface.class), any(), any()
		)).thenReturn(defaultDataIntegrityResultsList.get(0));
		Throwable exception = assertThrows(Exception.class, () -> i0882Parser.parseMessageToDataIntegrityResult(messageWithoutMdInterface));
		assertEquals(DataIntegrityConstants.MSG_MD_INTERFACE_IS_NULL_OR_EMPTY, exception.getMessage());
	}

	@Test
	public void testParseMessageToDataIntegrityResultForI0006() throws Exception {
		when(productPackDataIntegrityProcessor.getDataIntegrityResult(
				any(I0882Message.MdInterface.class), any(), any()
		)).thenReturn(defaultDataIntegrityResultsList.get(0));
		final List<DataIntegrityResult> actualResults = i0882Parser.parseMessageToDataIntegrityResult(locationMessage);
		verify(productPackDataIntegrityProcessor, times(0)).getDataIntegrityResult(
				any(I0882Message.MdInterface.class), any(), any()
		);
		assertEquals(0, actualResults.size());
	}

	@Test
	public void testParseMessageToDataIntegrityResultWithInvalidDateRange() throws Exception {
		when(productPackDataIntegrityProcessor.getDataIntegrityResult(
				any(I0882Message.MdInterface.class), any(), any()
		)).thenReturn(defaultDataIntegrityResultsList.get(0));
		Throwable exception = assertThrows(Exception.class, () -> i0882Parser.parseMessageToDataIntegrityResult(messageWithInvalidDateRange));
		assertEquals(DataIntegrityConstants.MSG_AS_DATE_RANGE_EXCEEDS_MAXIMUM_DAYS_OR_IS_INVALID, exception.getMessage());
	}

	@Test
	public void testParseMessageToDataIntegrityResultWithDateRangeExceedsMaximum() throws Exception {
		when(productPackDataIntegrityProcessor.getDataIntegrityResult(
				any(I0882Message.MdInterface.class), any(), any()
		)).thenReturn(defaultDataIntegrityResultsList.get(0));
		Throwable exception = assertThrows(Exception.class, () -> i0882Parser.parseMessageToDataIntegrityResult(messageWithDateRangeExceedsMaximum));
		assertEquals(DataIntegrityConstants.MSG_AS_DATE_RANGE_EXCEEDS_MAXIMUM_DAYS_OR_IS_INVALID, exception.getMessage());
	}

	@Test
	public void testParseMessageToDataIntegrityResultWithInvalidFranchiseName() throws Exception {
		when(productPackDataIntegrityProcessor.getDataIntegrityResult(
				any(I0882Message.MdInterface.class), any(), any()
		)).thenReturn(defaultDataIntegrityResultsList.get(0));
		I0882Message i0882Message = message;
		i0882Message.getPayload().getFranchiseDataSet().getIdoc().getMdHeader().setFranchiseName("NOT_ES");
		Throwable exception = assertThrows(Exception.class, () -> i0882Parser.parseMessageToDataIntegrityResult(i0882Message));
		assertEquals(DataIntegrityConstants.MSG_AS_FRANCHISE_NAME_INVALID, exception.getMessage());
	}
}