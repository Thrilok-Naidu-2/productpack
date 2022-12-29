package com.marksandspencer.extractor.util;

import com.marksandspencer.extractor.domain.kafka.I0882Message;
import com.marksandspencer.helper.product.ParserUtils;
import com.marksandspencer.utils.files.FileUtils;
import com.marksandspencer.utils.xstream.XStreamFactory;
import com.thoughtworks.xstream.XStream;

public class I0882MessageCreator {

	public static final String FILE_NAME_PRODUCT = "sample-I0016.xml";

	public static XStream xStream = XStreamFactory.buildXStream(I0882Message.class);

	public static I0882Message createBareMinimumI0882MessageForI0016() {
		String xml = FileUtils.readFile(FILE_NAME_PRODUCT);
		return (I0882Message) xStream.fromXML(xml);
	}

	public static I0882Message createI0882MessageWithDateRangeExceedsMaximum() {
		String xml = FileUtils.readFile(FILE_NAME_PRODUCT_DATE_RANGE_EXCEEDS_MAXIMUM);
		return (I0882Message) xStream.fromXML(xml);
	}

	public static I0882Message.MdInterface getMdInterface(final I0882Message productMessage, final int index) {
		return ParserUtils.getMdHeaderFromI0882Message(productMessage).getMdInterfaces().get(index);
	}
}
