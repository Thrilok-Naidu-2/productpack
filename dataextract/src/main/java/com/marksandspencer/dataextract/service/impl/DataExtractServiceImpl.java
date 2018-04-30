package com.marksandspencer.dataextract.service.impl;

import com.marksandspencer.dataextract.domain.status.DataExtractStatus;
import com.marksandspencer.dataextract.service.AsyncExtractor;
import com.marksandspencer.dataextract.service.DataExtractService;
import com.marksandspencer.dataextract.service.DataExtractStatusHelper;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import static com.marksandspencer.dataextract.domain.status.ExtractStatus.IN_PROGRESS;
import static com.marksandspencer.dataextract.domain.status.ExtractStatus.STARTED;

public class DataExtractServiceImpl implements DataExtractService {

    private final Log logger = LogFactory.getLog(getClass());

    private final DataExtractStatusHelper statusHelper;

    private final AsyncExtractor asyncExtractor;

    public DataExtractServiceImpl(
            final DataExtractStatusHelper statusHelper,
            final AsyncExtractor asyncExtractor) {
        this.statusHelper = statusHelper;
        this.asyncExtractor = asyncExtractor;
    }

    @Override
    public DataExtractStatus extractData() {
        DataExtractStatus dataExtractStatus = statusHelper.getDataExtractStatus();
        logger.debug("Extract status at the current data extract request: " + dataExtractStatus);

        if (statusHelper.needNewExtract(dataExtractStatus)) {
            logger.debug("Need new extract");
            dataExtractStatus = startDataExtract();
        } else {
            if (statusHelper.isDataExtractionRunning(dataExtractStatus)) {
                //We dont set IN_PROGRESS status in the db but want to indicate it to the client
                //therefore translating the state in this case
                logger.debug("Setting extract status to " + IN_PROGRESS);
                dataExtractStatus.setExtractStatus(IN_PROGRESS);
            }
        }

        return dataExtractStatus;
    }

    private DataExtractStatus startDataExtract() {
        //The STARTED status is set here and not in the async extractor because we need to return the
        //status that was already set at the status check or what is set as a result of the check. That is needed
        //to be able to return the right status and timing information in the response.
        //While encapsulating it in the async method would be a primary choice it would not make possible (easily) to
        //return the right status on time dues to the async nature.
        logger.debug("Setting extract status to " + STARTED);
        final DataExtractStatus dataExtractStatus = statusHelper.setExtractionStatus(STARTED);

        asyncExtractor.startDataExtractAsync();

        return dataExtractStatus;
    }

}
