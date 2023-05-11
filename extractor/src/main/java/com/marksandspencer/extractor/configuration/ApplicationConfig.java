package com.marksandspencer.extractor.configuration;

import com.marksandspencer.extractor.domain.kafka.I0016Message;
import com.marksandspencer.helper.product.ProductPackEnumMapping;
import com.marksandspencer.utils.enumconverters.EnumConverterFactory;
import com.marksandspencer.utils.enumconverters.EnumToStringConverter;
import com.marksandspencer.utils.json.util.ValidationJsonUtils;
import com.marksandspencer.utils.xstream.XStreamFactory;
import com.thoughtworks.xstream.XStream;
import com.thoughtworks.xstream.security.NoTypePermission;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.FilterType;
import org.springframework.data.convert.CustomConversions;
import org.springframework.data.mongodb.MongoDatabaseFactory;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.convert.DefaultDbRefResolver;
import org.springframework.data.mongodb.core.convert.MappingMongoConverter;
import org.springframework.data.mongodb.core.mapping.MongoMappingContext;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.data.mongodb.config.EnableMongoAuditing;
import org.springframework.web.servlet.config.annotation.CorsRegistry;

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

	@Value("${spring.data.mongodb.filteredProductPackCollectionName}")
	private String filteredProductPackCollectionName;


	public String getCollectionName() {
		return collectionName;
	}

	public void setCollectionName(final String collectionName) {
		this.collectionName = collectionName;
	}

	public String getFilteredProductPackCollectionName() {
		return filteredProductPackCollectionName;
	}

	public void setFilteredProductPackCollectionName(String filteredProductPackCollectionName) {
		this.filteredProductPackCollectionName = filteredProductPackCollectionName;
	}

	@Bean
	public XStream i0016XStream() {
		XStream xStream = XStreamFactory.buildXStream(I0016Message.class);
		xStream.addPermission(NoTypePermission.NONE); //forbid everything
		xStream.allowTypes(new Class[] {I0016Message.class});
		return xStream;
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
		return new ValidationJsonUtils("resource:/contract/raml/responses/product-pack.schema.json");
	}

	@Bean
	public MongoTemplate mongoTemplate(MongoDatabaseFactory mongoDbFactory, MongoMappingContext context,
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
