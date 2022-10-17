package com.marksandspencer.extractor;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;


@SpringBootApplication
@EnableConfigurationProperties
@EnableAutoConfiguration
public class ExtractorApplication {

    public static void main(final String[] args) {
        SpringApplication.run(ExtractorApplication.class, args);
    }
}
