package com.marksandspencer.extractor.configuration;

import io.confluent.ksql.api.client.Client;
import io.confluent.ksql.api.client.ClientOptions;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;


@Configuration
public class KsqlDbConfig {

    @Value("${ksqlDB.host:pksqlc-pjrx2.northeurope.azure.confluent.cloud}")
    public String ksqlDbHost;

    @Value("${ksqlDB.port:443}")
    public Integer ksqlDbPort;

    @Value("${ksqlDB.executeQuery.maxResultRows:1000000}")
    public Integer maxResultRows;

    @Value("${ksqlDB.api-key}")
    public String ksqlDbApiKey;

    @Value("${ksqlDB.secret}")
    public String ksqlDbSecret;

    @Bean
    public Client ksqlDbClient() {

        ClientOptions options = ClientOptions.create()
                .setBasicAuthCredentials(ksqlDbApiKey, ksqlDbSecret)
                .setHost(ksqlDbHost)
                .setPort(ksqlDbPort)
                .setUseTls(true)
                .setUseAlpn(true)
                .setExecuteQueryMaxResultRows(maxResultRows);
        Client client = Client.create(options);
        return client;
    }

}