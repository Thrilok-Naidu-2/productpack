package com.marksandspencer.extractor.configuration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.marksandspencer.utils.json.util.JsonValidationUtils;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;



@Configuration
@ComponentScan(value = {"com.marksandspencer.extractor"})
public class ApplicationConfig  {

    @Bean
    JsonValidationUtils jsonValidationUtils() {
        return new JsonValidationUtils("contract/raml/responses/product-pack.schema.json", new ObjectMapper());
    }
}
