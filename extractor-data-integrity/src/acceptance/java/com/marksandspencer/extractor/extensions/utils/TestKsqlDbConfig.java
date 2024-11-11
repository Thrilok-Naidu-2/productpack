package com.marksandspencer.extractor.extensions.utils;

import io.confluent.ksql.api.client.Client;
import io.confluent.ksql.api.client.ClientOptions;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class TestKsqlDbConfig {


    @Bean
    public Client ksqlDbClient() {

        ClientOptions options = ClientOptions.create()
                .setHost("localhost")
                .setPort(8088);
        Client client = Client.create(options);
        return client;
    }

}
