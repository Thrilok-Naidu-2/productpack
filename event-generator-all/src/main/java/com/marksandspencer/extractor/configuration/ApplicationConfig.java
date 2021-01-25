package com.marksandspencer.extractor.configuration;

import com.marksandspencer.utils.json.util.ValidationJsonUtils;
import com.mongodb.MongoClient;
import com.mongodb.MongoClientOptions;
import com.mongodb.MongoClientURI;
import io.prometheus.client.CollectorRegistry;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.data.mongodb.config.EnableMongoAuditing;
import org.springframework.data.mongodb.repository.config.EnableMongoRepositories;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@EnableWebMvc
@EnableCaching
@Configuration
@ComponentScan(value = {"com.marksandspencer.utils", "com.marksandspencer.extractor"})
@EnableMongoAuditing
@EnableMongoRepositories(basePackages = "com.marksandspencer.extractor.repository")
@EnableScheduling
public class ApplicationConfig implements WebMvcConfigurer {

	@Value("${spring.data.mongodb.maxConnectionIdleTimeInMs}")
	private int maxConnectionIdleTimeInMs;

	@Value("${scheduler.delay.failedStatusEventReprocessor}")
	private String failedStatusEventReprocessorDelay;

	@Bean
	@Profile(value = {"!test", "!acceptanceTest"})
	public MongoClientURI mongoClientURI(final DatabaseConfig databaseConfig, final SecurityConfig securityConfig) {
		if (securityConfig.getAzureConn()) {
			return new MongoClientURI(databaseConfig.getUri(), MongoClientOptions.builder().applicationName("Product-service-extractor-send-status-event").sslEnabled(true).maxConnectionIdleTime(maxConnectionIdleTimeInMs));
		} else {
			return new MongoClientURI(databaseConfig.getUri(), MongoClientOptions.builder().applicationName("Product-service-extractor-send-status-event").sslEnabled(false).maxConnectionIdleTime(maxConnectionIdleTimeInMs));
		}
	}

	@Bean
	@Profile(value = {"!test", "!acceptanceTest"})
	public MongoClient mongoClient(final DatabaseConfig databaseConfig, final SecurityConfig securityConfig) {
		return new MongoClient(mongoClientURI(databaseConfig, securityConfig));
	}

	@Bean
	@Profile(value = {"test", "acceptanceTest"})
	public MongoClientOptions mongoClientOptions(final SecurityConfig securityConfig) {
		if (securityConfig.getAzureConn()) {
			return MongoClientOptions.builder().applicationName("Product-service-extractor-send-status-event-test").sslEnabled(true).maxConnectionIdleTime(maxConnectionIdleTimeInMs).build();
		} else {
			return MongoClientOptions.builder().applicationName("Product-service-extractor-send-status-event-test").sslEnabled(false).maxConnectionIdleTime(maxConnectionIdleTimeInMs).build();
		}

	}


	public CollectorRegistry collectorRegistry() {
		return CollectorRegistry.defaultRegistry;
	}

	public String getFailedStatusEventReprocessorDelay() {
		return failedStatusEventReprocessorDelay;
	}

	@Override
	public void addCorsMappings(CorsRegistry registry) {
		registry
				.addMapping("/**")
				.allowedOrigins("*")
				.allowedMethods("GET", "POST");
	}

	@Bean
	ValidationJsonUtils validationJsonUtils() {
		return new ValidationJsonUtils("resource:/contract/raml/responses/product.schema.json#/properties/product");
	}
}
