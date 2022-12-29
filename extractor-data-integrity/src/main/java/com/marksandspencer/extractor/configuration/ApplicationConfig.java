package com.marksandspencer.extractor.configuration;

import com.marksandspencer.extractor.domain.kafka.I0882Message;
import com.marksandspencer.utils.json.util.ValidationJsonUtils;
import com.marksandspencer.utils.xstream.XStreamFactory;
import com.mongodb.ConnectionString;
import com.mongodb.MongoClientSettings;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.thoughtworks.xstream.XStream;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.FilterType;
import org.springframework.data.mongodb.MongoDatabaseFactory;
import org.springframework.data.mongodb.config.EnableMongoAuditing;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.convert.DefaultDbRefResolver;
import org.springframework.data.mongodb.core.convert.MappingMongoConverter;
import org.springframework.data.mongodb.core.convert.MongoCustomConversions;
import org.springframework.data.mongodb.core.mapping.MongoMappingContext;
import org.springframework.data.mongodb.repository.config.EnableMongoRepositories;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.Arrays;

import static java.util.concurrent.TimeUnit.MILLISECONDS;

@EnableWebMvc
@EnableCaching
@Configuration
@ComponentScan(value = {"com.marksandspencer.utils", "com.marksandspencer.extractor", "com.marksandspencer.helper.*"}, excludeFilters = {
		@ComponentScan.Filter(type = FilterType.REGEX, pattern = "com.marksandspencer.utils.serverless.*")})
public class ApplicationConfig implements WebMvcConfigurer {

	@Value("${spring.data.mongodb.productPackCollectionName}")
	private String productPackCollectionName;

	@Value("${spring.data.mongodb.filteredProductPackCollectionName}")
	private String filteredProductPackCollectionName;

	@Value("${spring.data.mongodb.productPackDataIntegrityResultCollectionName}")
	private String productPackDataIntegrityResultCollectionName;

	@Value("${productPack.dataintegrity.shouldEnableEventStreamRecon:false}")
	private boolean shouldEnableEventStreamRecon;

	@Bean
	public MongoClientSettings mongoClientSettings(final DatabaseConfig databaseConfig) {
		return MongoClientSettings
				.builder().applyConnectionString(new ConnectionString(databaseConfig.getUri()))
				.applyToSslSettings(builder -> builder.enabled(databaseConfig.isAzureConn()))
				.applyToConnectionPoolSettings(builder -> builder.maxConnectionIdleTime(
						databaseConfig.getMaxConnectionIdleTimeInMs(), MILLISECONDS))
				.build();
	}

	@Bean
	public MongoClient mongoClient(final DatabaseConfig databaseConfig) {
		return MongoClients.create(mongoClientSettings(databaseConfig));
	}

	public boolean isShouldEnableEventStreamRecon() {
		return shouldEnableEventStreamRecon;
	}

	public void setShouldEnableEventStreamRecon(boolean shouldEnableEventStreamRecon) {
		this.shouldEnableEventStreamRecon = shouldEnableEventStreamRecon;
	}

	public String getProductPackCollectionName() {
		return productPackCollectionName;
	}

	public void setProductPackCollectionName(String productPackCollectionName) {
		this.productPackCollectionName = productPackCollectionName;
	}

	public String getFilteredProductPackCollectionName() {
		return filteredProductPackCollectionName;
	}

	public void setFilteredLocationCollectionName(String filteredProductPackCollectionName) {
		this.filteredProductPackCollectionName = filteredProductPackCollectionName;
	}

	public String getProductPackDataIntegrityResultCollectionName() {
		return productPackDataIntegrityResultCollectionName;
	}

	public void setProductPackDataIntegrityResultCollectionName(String productPackDataIntegrityResultCollectionName) {
		this.productPackDataIntegrityResultCollectionName = productPackDataIntegrityResultCollectionName;
	}

	@Bean
	public XStream i0882XStream() {
		return XStreamFactory.buildXStream(I0882Message.class);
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
		return new ValidationJsonUtils("resource:data-integrity.schema.json");
	}

}