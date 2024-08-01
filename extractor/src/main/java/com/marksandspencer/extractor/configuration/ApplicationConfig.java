package com.marksandspencer.extractor.configuration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.marksandspencer.extractor.domain.kafka.I0016Message;
import com.marksandspencer.utils.enumconverters.EnumConverterFactory;
import com.marksandspencer.utils.enumconverters.EnumToStringConverter;
import com.marksandspencer.utils.json.util.JsonValidationUtils;
import com.marksandspencer.utils.xstream.XStreamFactory;
import com.thoughtworks.xstream.XStream;
import com.thoughtworks.xstream.security.NoTypePermission;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.FilterType;
import org.springframework.data.mongodb.config.EnableMongoAuditing;
import org.springframework.data.mongodb.core.convert.MongoCustomConversions;

import java.util.ArrayList;
import java.util.List;


@EnableMongoAuditing
@Configuration
@ComponentScan(value = {"com.marksandspencer.utils", "com.marksandspencer.extractor", "com.marksandspencer.helper.*"}, excludeFilters = {
        @ComponentScan.Filter(type = FilterType.REGEX, pattern = "com.marksandspencer.utils.serverless.*")})
public class ApplicationConfig {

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
        XStream xstream = XStreamFactory.buildXStream(I0016Message.class);
        xstream.addPermission(NoTypePermission.NONE); //forbid everything
        xstream.allowTypes(new Class[] {I0016Message.class});
        return xstream;
    }

    @Bean
    JsonValidationUtils jsonValidationUtils() {
        return new JsonValidationUtils("contract/raml/responses/product-pack.schema.json", new ObjectMapper());
    }

    @Bean
    public MongoCustomConversions customConversions(EnumToStringConverter enumToStringConverter, EnumConverterFactory enumConverterFactory) {
        List<Object> converterList = new ArrayList<>(2);
        converterList.add(enumToStringConverter);
        converterList.add(enumConverterFactory);
        return new MongoCustomConversions(converterList);
    }

}
