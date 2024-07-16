package com.marksandspencer.dataextract.controller;

import com.marksandspencer.dataextract.domain.ProductPackRequest;
import com.marksandspencer.dataextract.domain.response.DataExtractResponse;
import com.marksandspencer.dataextract.helper.ProductPackRequestBuilder;
import com.marksandspencer.dataextract.service.DataExtractService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpServletRequest;

@RestController
@RequestMapping(value = "/api/packs/v1", produces = MediaType.APPLICATION_JSON_VALUE)
public class ProductPackExtractController extends AbstractExtractController {

    @Autowired
    public ProductPackExtractController(
            @Qualifier("productPackExtractDataExtractService") DataExtractService dataExtractService,
            @Qualifier("productPackExtractResponseBuilder") ResponseBuilder responseBuilder,
            @Qualifier("productPackExtractRequestBuilder") ProductPackRequestBuilder productPackRequestBuilder) {
        super(dataExtractService, responseBuilder, productPackRequestBuilder);
    }

    @RequestMapping(value = "/dataextract", method = RequestMethod.GET)
    public ResponseEntity<DataExtractResponse> getProductPackDataExtract(final HttpServletRequest request) {
        return getDataExtract(request);
    }

    private ResponseEntity<DataExtractResponse> getDataExtract(HttpServletRequest request) {
        final ProductPackRequest productPackRequest =  productPackRequestBuilder
                .url(getRequestUrl(request))
                .build();
        return getDataExtract(productPackRequest);
    }

    private String getRequestUrl(final HttpServletRequest request) {
        return request.getQueryString() != null ? request.getRequestURI() + "?" + request.getQueryString() : request.getRequestURI();
    }

}
