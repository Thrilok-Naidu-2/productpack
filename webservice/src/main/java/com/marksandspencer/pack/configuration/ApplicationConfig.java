package com.marksandspencer.pack.configuration;

import ch.qos.logback.access.tomcat.LogbackValve;
import com.marksandspencer.pack.logging.LoggingFilter;
import com.marksandspencer.pack.repository.ProductPackRepository;
import com.marksandspencer.pack.service.ProductPackService;
import com.marksandspencer.pack.service.impl.ProductPackServiceImpl;
import com.marksandspencer.pack.validation.ValidationService;
import com.marksandspencer.utils.enumconverters.EnumConverterFactory;
import com.marksandspencer.utils.enumconverters.EnumToStringConverter;
import com.mongodb.MongoClient;
import com.mongodb.MongoClientOptions;
import com.mongodb.MongoClientURI;
import io.prometheus.client.exporter.MetricsServlet;
import io.prometheus.client.hotspot.DefaultExports;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.embedded.tomcat.TomcatServletWebServerFactory;
import org.springframework.boot.web.server.WebServerFactory;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.boot.web.servlet.ServletRegistrationBean;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Profile;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.data.convert.CustomConversions;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.mongodb.MongoDbFactory;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.convert.DefaultDbRefResolver;
import org.springframework.data.mongodb.core.convert.MappingMongoConverter;
import org.springframework.data.mongodb.core.mapping.MongoMappingContext;
import org.springframework.data.web.PageableHandlerMethodArgumentResolver;
import org.springframework.data.web.config.EnableSpringDataWebSupport;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.Arrays;
import java.util.List;
import java.util.concurrent.Executor;

@Configuration
@EnableWebMvc
@EnableCaching
@EnableSpringDataWebSupport
@Order(0)
@ComponentScan(value = {"com.marksandspencer.utils.enumconverters"})
public class ApplicationConfig implements WebMvcConfigurer {

    /**
     * This is used in the Product persistence class when setting the name of the collection in the database.
     */

    @Value("${spring.data.mongodb.packCollectionName}")
    private String packCollectionName;

    @Value("${spring.data.mongodb.maxConnectionIdleTimeInMs}")
    private String maxConnectionIdleTimeInMs;

    @Value("${security.azureConn:false}")
    boolean azureConn;

    @Value("${app.uuid.key:transactionId}")
    private String appUuidKey;

    @Value("${gateway.uuid.key}")
    private String gatewayCorrelationidkey;

    public static final String APPLICATION_NAME = "productpack-service-webservice";
    
    public static final String TEST_APPLICATION_NAME = "productpack-service-webservice-test";

    public String getPackCollectionName() {
        return packCollectionName;
    }

    public void setPackCollectionName(String packCollectionName) {
        this.packCollectionName = packCollectionName;
    }

    @Override
    public void addResourceHandlers(final ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/static/**").addResourceLocations("/static/").setCachePeriod(3600);
        registry.addResourceHandler("swagger-ui.html")
                .addResourceLocations("classpath:/META-INF/resources/");
        registry.addResourceHandler("/webjars/**")
                .addResourceLocations("classpath:/META-INF/resources/webjars/");
    }

    @Override
    public void addArgumentResolvers(final List<HandlerMethodArgumentResolver> argumentResolvers) {
        final PageableHandlerMethodArgumentResolver resolver = new PageableHandlerMethodArgumentResolver();
        resolver.setFallbackPageable(PageRequest.of(0, 7));
        argumentResolvers.add(resolver);
    }

    @Bean
    @Profile("!acceptanceTest")
    public MongoClientURI mongoClientURI(final DatabaseConfig databaseConfig) {
        return new MongoClientURI(databaseConfig.getUri(), MongoClientOptions.builder().applicationName(APPLICATION_NAME).sslEnabled(azureConn).maxConnectionIdleTime(Integer.parseInt(maxConnectionIdleTimeInMs)));
    }

    @Bean
    @Profile("!acceptanceTest")
    public MongoClient mongoClient(final DatabaseConfig databaseConfig) {
        return new MongoClient(mongoClientURI(databaseConfig));
    }

    @Bean
    @Profile("acceptanceTest")
    public MongoClientOptions mongoClientOptions() {
        return MongoClientOptions.builder().applicationName(TEST_APPLICATION_NAME).sslEnabled(azureConn).maxConnectionIdleTime(Integer.parseInt(maxConnectionIdleTimeInMs)).build();
    }

    @Bean
    public FilterRegistrationBean filterBean() {
        final FilterRegistrationBean filterRegBean = new FilterRegistrationBean();
        filterRegBean.setFilter(new LoggingFilter(appUuidKey, gatewayCorrelationidkey));
        filterRegBean.addUrlPatterns("/api/packs/v1/*");
        filterRegBean.setEnabled(Boolean.TRUE);
        filterRegBean.setName("Requestloggingfilter");
        return filterRegBean;
    }

    @Bean
    public WebServerFactory  servletContainer() {
        final TomcatServletWebServerFactory  tomcat = new TomcatServletWebServerFactory();
        final LogbackValve logbackValve = new LogbackValve();
        logbackValve.setFilename("logback-access.xml");
        tomcat.addContextValves(logbackValve);
        return tomcat;
    }

    @Bean
    public ProductPackService productPackService(final ProductPackRepository repo, final ValidationService validationService) {
        return new ProductPackServiceImpl(repo, validationService );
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
    public MongoTemplate mongoTemplate(MongoDbFactory mongoDbFactory, MongoMappingContext context,
                                       EnumToStringConverter enumToStringConverter ) {

        MappingMongoConverter mappingMongoConverter = new MappingMongoConverter(new DefaultDbRefResolver(mongoDbFactory), context);
        mappingMongoConverter.setCustomConversions(new CustomConversions(CustomConversions.StoreConversions.NONE, Arrays.asList(enumToStringConverter, new EnumConverterFactory())));

        MongoTemplate mongoTemplate = new MongoTemplate(mongoDbFactory, mappingMongoConverter);
        mappingMongoConverter.afterPropertiesSet();

        return mongoTemplate;
    }

    @Bean
    public Executor getAsyncExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setTaskDecorator(new MdcTaskDecorator());
        executor.initialize();
        return executor;
    }

}
