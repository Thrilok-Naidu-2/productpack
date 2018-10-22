package com.marksandspencer.stack.configuration;

import com.mongodb.MongoClient;
import com.mongodb.MongoClientOptions;
import com.mongodb.MongoClientURI;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.data.mongodb.repository.config.EnableMongoRepositories;

@EnableAutoConfiguration()
@EnableMongoRepositories(basePackages = "com.marksandspencer.stack.repository")
public class MongoConfig {

    /*@Bean
    public MongoClientOptions mongoClientOptions(final SecurityConfig securityConfig) {
        return MongoClientOptions.builder().sslEnabled(true).build();
    }*/

    @Bean
    public MongoClientURI mongoClientURI(final DatabaseConfig databaseConfig, final SecurityConfig securityConfig) {
        return new MongoClientURI(databaseConfig.getUri(), MongoClientOptions.builder().sslEnabled(true));
    }

    @Bean
    public MongoClient mongoClient(final DatabaseConfig databaseConfig, final SecurityConfig securityConfig) {
        return new MongoClient(mongoClientURI(databaseConfig, securityConfig));
    }

}

