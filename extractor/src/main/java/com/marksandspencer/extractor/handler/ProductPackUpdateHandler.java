package com.marksandspencer.extractor.handler;

import com.marksandspencer.extractor.domain.kafka.I0016Message;
import com.marksandspencer.extractor.domain.persistence.ProductPack;
import com.marksandspencer.extractor.parser.I0016UpdateParser;
import com.marksandspencer.extractor.repository.ProductPackRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Collections;
import java.util.List;

@Component
public class ProductPackUpdateHandler {

    private static final String LOGGING_FIELD_PACKID = "packID";

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Autowired
    private ProductPackRepository productPackRepository;

    @Autowired
    private I0016UpdateParser i0016UpdateParser;

    public void processMessage(final I0016Message message) {
        final List<ProductPack> productPacks = getProductPacksFromMessage(message);
        productPacks.forEach(this::processProductPack);
    }


    private boolean productPackIsMoreRecentOrSameAsProductPack(final ProductPack productPack, final ProductPack comparisonProductPack) {
        if (comparisonProductPack == null) {
            return true;
        }
        final Instant productPackCreationTimestamp = productPack.getLastUpdatedSource();
        final Instant comparisonProductPackCreationTimestamp = comparisonProductPack.getLastUpdatedSource();
        final int cmp = productPackCreationTimestamp.compareTo(comparisonProductPackCreationTimestamp);
        if (cmp == 0) {
            logger.debug("Duplicate product pack");
        }
        return comparisonProductPackCreationTimestamp == null || (productPackCreationTimestamp != null && cmp >= 0);
    }


    private List<ProductPack> getProductPacksFromMessage(final I0016Message message) {
        List<ProductPack> productPacks = Collections.emptyList();
        try {
            productPacks = i0016UpdateParser.parseMessageToProductPack(message);
            logger.debug("Successfully parsed record for saving");
        } catch (Exception e) {
            logger.error("Unsuccessfully parsed record for saving", e);
        }
        return productPacks;
    }

    private void processProductPack(final ProductPack productPack) {
        MDC.put(LOGGING_FIELD_PACKID, productPack.getPackID());
        try {
            final ProductPack existingProductPack = productPackRepository.findByPackID(productPack.getPackID());
            if (productPackIsMoreRecentOrSameAsProductPack(productPack, existingProductPack)) {
                saveProductPack(productPack, existingProductPack);
            } else {
                logger.debug("'Product Pack not most recent. Ignoring");
            }
        } finally {
            MDC.remove(LOGGING_FIELD_PACKID);
        }
    }

    protected void saveProductPack(final ProductPack productPack, final ProductPack existingProductPack) {
        if (existingProductPack != null) {
            logger.debug("ProductPack exists in database and will be updated");
        }
        saveProductPack(productPack);
    }

    private void saveProductPack(final ProductPack productPack) {
        try {
            productPackRepository.save(productPack);
            logger.info("ProductPack saved successfully");
        } catch (Exception e) {
            logger.error("ProductPack could not be saved", e);
        }
    }

    public void setProductPackRepository(final ProductPackRepository productPackRepository) {
        this.productPackRepository = productPackRepository;
    }

    public ProductPackRepository getProductPackRepository() {
        return productPackRepository;
    }

}

