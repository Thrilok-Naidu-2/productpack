package com.marksandspencer.pack.configuration;

import ch.qos.logback.access.tomcat.LogbackValve;
import com.marksandspencer.pack.helper.ProductPackEnumMapping;
import com.marksandspencer.utils.enumconverters.EnumConverterFactory;
import com.marksandspencer.utils.enumconverters.EnumToStringConverter;
import com.marksandspencer.utils.logging.LoggingFilter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.embedded.tomcat.TomcatServletWebServerFactory;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.web.PageableHandlerMethodArgumentResolver;
import org.springframework.data.web.config.EnableSpringDataWebSupport;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import org.springframework.data.mongodb.MongoDatabaseFactory;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.convert.DefaultDbRefResolver;
import org.springframework.data.mongodb.core.convert.MappingMongoConverter;
import org.springframework.data.mongodb.core.mapping.MongoMappingContext;

import java.util.List;


@Configuration
@EnableWebMvc
@EnableSpringDataWebSupport
@Order(0)
@ComponentScan(value = {"com.marksandspencer.utils.enumconverters"})
public class ApplicationConfig implements WebMvcConfigurer {

    private static final String SWAGGER_HOME_PAGE = "/swagger-ui/index.html";

    /**
     * This is used in the Product persistence class when setting the name of the collection in the database.
     */

    @Value("${spring.data.mongodb.packCollectionName}")
    private String packCollectionName;

    @Value("${app.uuid.key}")
    private String appUuidKey;

    public static final String APPLICATION_NAME = "productpack-service-webservice";
    
    public static final String TEST_APPLICATION_NAME = "productpack-service-webservice-test";

    public String getPackCollectionName() {
        return packCollectionName;
    }

    public void setPackCollectionName(String packCollectionName) {
        this.packCollectionName = packCollectionName;
    }

    @Override
    public void addViewControllers(ViewControllerRegistry registry) {
        registry.addRedirectViewController("/", SWAGGER_HOME_PAGE);
        registry.addRedirectViewController("/swagger-ui.html", SWAGGER_HOME_PAGE);
    }

    @Override
    public void addArgumentResolvers(final List<HandlerMethodArgumentResolver> argumentResolvers) {
        final PageableHandlerMethodArgumentResolver resolver = new PageableHandlerMethodArgumentResolver();
        resolver.setFallbackPageable(PageRequest.of(0, 7));
        argumentResolvers.add(resolver);
    }

    @Bean
    public FilterRegistrationBean<LoggingFilter> filterBean() {
        final FilterRegistrationBean<LoggingFilter> filterRegBean = new FilterRegistrationBean<>();
        filterRegBean.setFilter(new LoggingFilter(appUuidKey, false));
        filterRegBean.addUrlPatterns("/api/packs/v1/*");
        filterRegBean.setEnabled(Boolean.TRUE);
        filterRegBean.setName("Requestloggingfilter");
        return filterRegBean;
    }

    @Bean
    public TomcatServletWebServerFactory servletContainer() {
        final TomcatServletWebServerFactory  tomcat = new TomcatServletWebServerFactory();
        final LogbackValve logbackValve = new LogbackValve();
        logbackValve.setFilename("logback-access.xml");
        tomcat.addContextValves(logbackValve);
        return tomcat;
    }


//    @Bean
//    public MongoCustomConversions customConversions(EnumToStringConverter enumToStringConverter, EnumConverterFactory enumConverterFactory) {
//        List<Object> converterList = new ArrayList<>(2);
//        converterList.add(enumToStringConverter);
//        converterList.add(enumConverterFactory);
//        return new MongoCustomConversions(converterList);
//    }

    @Bean
    public MongoTemplate mongoTemplate(MongoDatabaseFactory mongoDbFactory, MongoMappingContext context,
                                       EnumToStringConverter enumToStringConverter,
                                       EnumConverterFactory converterFactory, ProductPackEnumMapping enumMap) {

        enumMap.initializeEnumValues();
        MappingMongoConverter mappingMongoConverter = new MappingMongoConverter(new DefaultDbRefResolver(mongoDbFactory), context);


        MongoTemplate mongoTemplate = new MongoTemplate(mongoDbFactory, mappingMongoConverter);
        mappingMongoConverter.afterPropertiesSet();

        return mongoTemplate;

    }


}
