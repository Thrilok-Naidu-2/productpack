package com.marksandspencer.dataextract.service;

import com.marksandspencer.dataextract.domain.ProductPackRequest;
import com.marksandspencer.dataextract.domain.status.DataExtractStatus;

public interface DataExtractService {

    DataExtractStatus extractData(ProductPackRequest productPackRequest);
}
