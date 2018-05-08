package com.marksandspencer.dataextract;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.data.mongodb.repository.config.EnableMongoRepositories;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableConfigurationProperties
@EnableMongoRepositories
@EnableAsync
public class DataextractApplication {
    public static void main(final String[] args) {
        SpringApplication.run(DataextractApplication.class, args);
    }
}