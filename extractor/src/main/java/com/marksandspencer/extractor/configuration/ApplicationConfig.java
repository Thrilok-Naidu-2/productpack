package com.marksandspencer.extractor.configuration;

import com.marksandspencer.common.service.EventHubService;
import com.marksandspencer.extractor.domain.kafka.I0016Message;
import com.marksandspencer.helper.product.ProductPackEnumMapping;
import com.marksandspencer.utils.enumconverters.EnumConverterFactory;
import com.marksandspencer.utils.enumconverters.EnumToStringConverter;
import com.marksandspencer.utils.json.util.ValidationJsonUtils;
import com.marksandspencer.utils.xstream.XStreamFactory;
import com.mongodb.MongoClient;
import com.mongodb.MongoClientOptions;
import com.mongodb.MongoClientURI;
import com.thoughtworks.xstream.XStream;
import io.prometheus.client.exporter.MetricsServlet;
import io.prometheus.client.hotspot.DefaultExports;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.servlet.ServletRegistrationBean;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Profile;
import org.springframework.context.annotation.FilterType;
import org.springframework.data.convert.CustomConversions;
import org.springframework.data.mongodb.MongoDbFactory;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.convert.DefaultDbRefResolver;
import org.springframework.data.mongodb.core.convert.MappingMongoConverter;
import org.springframework.data.mongodb.core.mapping.MongoMappingContext;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.data.mongodb.config.EnableMongoAuditing;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import io.prometheus.client.CollectorRegistry;

import java.util.Arrays;

@EnableWebMvc
@EnableCaching
@EnableMongoAuditing
@Configuration
@ComponentScan(value = {"com.marksandspencer.utils", "com.marksandspencer.extractor", "com.marksandspencer.helper.*"}, excludeFilters = {
        @ComponentScan.Filter(type = FilterType.REGEX, pattern = "com.marksandspencer.utils.serverless.*")})
public class ApplicationConfig implements WebMvcConfigurer  {

	/**
	 * This is used in the ProductPack persistence class when setting the name of the collection in the database.
	 */
	@Value("${spring.data.mongodb.collectionName}")
	private String collectionName;

	@Value("${spring.data.mongodb.maxConnectionIdleTimeInMs}")
	private int maxConnectionIdleTimeInMs;

	@Value("${security.azureConn:false}")
	boolean azureConn;

	@Bean
	public EventHubService eventHubService(@Value("${eventhub.sasKey}") final String sasKey,
	                                       @Value("${eventhub.sasKeyName}") final String sasKeyName,
	                                       @Value("${eventhub.nameSpaceName}") final String nameSpaceName,
	                                       @Value("${eventhub.eventHubName}") final String eventHubName) {
		return new EventHubService(sasKey, sasKeyName, nameSpaceName, eventHubName);
	}

	@Bean
	@Profile("!acceptanceTest")
	public MongoClientURI mongoClientURI(final DatabaseConfig databaseConfig) {
		return new MongoClientURI(databaseConfig.getUri(),
				MongoClientOptions
						.builder()
						.sslEnabled(azureConn)
						.applicationName("productpack-service-extractor")
						.maxConnectionIdleTime(maxConnectionIdleTimeInMs));
	}

	@Bean
	@Profile("!acceptanceTest")
	public MongoClient mongoClient(final DatabaseConfig databaseConfig) {
		return new MongoClient(mongoClientURI(databaseConfig));
	}

	@Bean
	@Profile("acceptanceTest")
	public MongoClientOptions mongoClientOptions() {
		return MongoClientOptions
                .builder()
                .sslEnabled(azureConn)
                .applicationName("productpack-service-extractor-test")
                .maxConnectionIdleTime(maxConnectionIdleTimeInMs)
                .build();
	}

	public String getCollectionName() {
		return collectionName;
	}

	public void setCollectionName(final String collectionName) {
		this.collectionName = collectionName;
	}

	@Bean
	public XStream i0016XStream() {
		return XStreamFactory.buildXStream(I0016Message.class);
	}

    @Bean
    public CollectorRegistry collectorRegistry() {
        return CollectorRegistry.defaultRegistry;
    }

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry
                .addMapping("/**")
                .allowedOrigins("*")
                .allowedMethods("GET", "POST");
    }

    /**
     * Servlet registration bean.
     *
     * @return the servlet registration bean
     */
    @Bean
    ServletRegistrationBean servletRegistrationBean() {
        DefaultExports.initialize();
        return new ServletRegistrationBean(new MetricsServlet(), "/metrics");
    }

	@Bean
	ValidationJsonUtils validationJsonUtils() {
		return new ValidationJsonUtils("resource:/contract/raml/responses/product-pack.schema.json");
	}

	@Bean
	public MongoTemplate mongoTemplate(MongoDbFactory mongoDbFactory, MongoMappingContext context,
                                       EnumToStringConverter enumToStringConverter,
									   ProductPackEnumMapping enumMap) {

		enumMap.initializeEnumValues();
		MappingMongoConverter mappingMongoConverter = new MappingMongoConverter(new DefaultDbRefResolver(mongoDbFactory), context);
		mappingMongoConverter.setCustomConversions(new CustomConversions(CustomConversions.StoreConversions.NONE, Arrays.asList(enumToStringConverter, new EnumConverterFactory())));

		MongoTemplate mongoTemplate = new MongoTemplate(mongoDbFactory, mappingMongoConverter);
		mappingMongoConverter.afterPropertiesSet();

		return mongoTemplate;
	}

}
