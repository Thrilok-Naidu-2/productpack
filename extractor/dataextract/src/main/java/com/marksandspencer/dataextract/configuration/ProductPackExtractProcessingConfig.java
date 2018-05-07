package com.marksandspencer.dataextract.configuration;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@ConfigurationProperties(prefix = "processing.productPackExtract")
@Configuration
public class ProductPackExtractProcessingConfig extends ChunkedProcessingConfig {
}
