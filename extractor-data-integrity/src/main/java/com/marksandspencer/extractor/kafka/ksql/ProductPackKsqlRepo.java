package com.marksandspencer.extractor.kafka.ksql;

import io.confluent.ksql.api.client.Client;
import io.confluent.ksql.api.client.Row;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
public class ProductPackKsqlRepo {

    @Value("${ksqlDB.productPackFullDocumentEventStream}")
    private String productPackFullDocumentEventStream;

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    public static final String PULL_QUERY_SQL_1 = "SELECT PRODUCTID, IDOC FROM ";

    public static final String PULL_QUERY_SQL_2 = " WHERE ROWTIME > ";

    public static final String PULL_QUERY_SQL_3 = " AND ROWTIME < ";

    public static final String PULL_QUERY_SQL_4 = ";";

    public static final String PRODUCT_ID = "PRODUCTID";

    public static final String IDOC = "IDOC";


    @Autowired
    public Client client;

    public Map<String, List<String>> getValidProductPackEvents(long startTime, long endTime) {
        String pullQuerySql = new StringBuilder(PULL_QUERY_SQL_1).append(productPackFullDocumentEventStream).append(PULL_QUERY_SQL_2).append(startTime)
                .append(PULL_QUERY_SQL_3).append(endTime).append(PULL_QUERY_SQL_4).toString();

        Map<String, List<String>> streamDataMap1 = new HashMap<>();

        try {
            Map<String, Object> properties = Collections.singletonMap("auto.offset.reset", "earliest");
            List<Row> streamData = client.executeQuery(pullQuerySql, properties).get();
            streamDataMap1 = streamData.stream().map(row -> row.asObject()).collect(
                    Collectors
                            .groupingBy(
                                    obj -> obj.getString(IDOC),
                                    Collectors
                                            .mapping(
                                                    obj1 -> obj1.getString(PRODUCT_ID),
                                                    Collectors
                                                            .toList())));

        } catch (Exception e) {
            logger.error("Event recon failed", e);
            Thread.currentThread().interrupt();
        }
        logger.info("Valid streamDataMap size:{}" , streamDataMap1.size());
        return streamDataMap1;
    }

}
