package com.marksandspencer.pack;

import com.marksandspencer.pack.exception.ApplicationNameHeaderMissing;
import com.marksandspencer.pack.interceptor.LoggerInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.data.mongodb.repository.config.EnableMongoRepositories;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.handler.MappedInterceptor;

import java.util.HashMap;
import java.util.Map;

@SpringBootApplication
@EnableConfigurationProperties
@EnableMongoRepositories
public class WebServiceMetaApplication {
    public static void main(final String[] args) {
        SpringApplication.run(WebServiceMetaApplication.class, args);
    }

    @Bean
    @Autowired
    public MappedInterceptor getMappedInterceptor(LoggerInterceptor loggerInterceptor) {
        return new MappedInterceptor(new String[] { "/api/**/*" }, loggerInterceptor);
    }

    @ControllerAdvice
    public static class MyExceptionHandler {
        @ExceptionHandler(ApplicationNameHeaderMissing.class)
        @ResponseBody
        public Map<String, Object> handler() {
            Map<String, Object> errorMap = new HashMap<String, Object>();
            errorMap.put("status", "error");
            errorMap.put("message", "Sorry, your request is missing the 'Application-Name' header.");
            return errorMap;
        }
    }

}