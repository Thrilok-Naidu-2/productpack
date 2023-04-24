package com.marksandspencer.extractor.configuration;

import com.marksandspencer.extractor.domain.kafka.I0882Message;
import com.marksandspencer.utils.json.util.ValidationJsonUtils;
import com.marksandspencer.utils.xstream.XStreamFactory;
import com.thoughtworks.xstream.XStream;
import com.thoughtworks.xstream.security.NoTypePermission;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.FilterType;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;


@Configuration
@ComponentScan(value = {"com.marksandspencer.utils", "com.marksandspencer.extractor", "com.marksandspencer.helper.*"}, excludeFilters = @ComponentScan.Filter(type = FilterType.REGEX, pattern = "com.marksandspencer.utils.serverless.*"))
public class ApplicationConfig implements WebMvcConfigurer {

    @Value("${spring.data.mongodb.productPackCollectionName}")
    private String productPackCollectionName;

    @Value("${spring.data.mongodb.filteredProductPackCollectionName}")
    private String filteredProductPackCollectionName;

    @Value("${spring.data.mongodb.productPackDataIntegrityResultCollectionName}")
    private String productPackDataIntegrityResultCollectionName;

    @Value("${productpack.dataintegrity.shouldEnableEventStreamRecon}")
    private boolean shouldEnableEventStreamRecon;

    public boolean isShouldEnableEventStreamRecon() {
        return shouldEnableEventStreamRecon;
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
        XStream xStream = XStreamFactory.buildXStream(I0882Message.class);
        xStream.addPermission(NoTypePermission.NONE); //forbid everything
        xStream.allowTypes(new Class[] {I0882Message.class});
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
        return new ValidationJsonUtils("resource:data-integrity.schema.json");
    }

}