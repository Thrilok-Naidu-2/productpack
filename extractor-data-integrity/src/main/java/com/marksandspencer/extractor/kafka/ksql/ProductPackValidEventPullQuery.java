package com.marksandspencer.extractor.kafka.ksql;

import io.confluent.ksql.api.client.Client;
import io.confluent.ksql.api.client.Row;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.HashMap;
import java.util.List;
import java.util.ArrayList;
import java.util.Collections;
import java.util.stream.Collectors;

@Component
public class ProductPackValidEventPullQuery {

    @Value("${ksqlDB.productPackFullDocumentEventStream}")
    private String productPackFullDocumentEventStream;

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    public  final String pullQuerySql1 = "SELECT PRODUCTID, IDOC FROM";

    public  final String pullQuerySql2 = " WHERE ROWTIME > ";

    public  final String pullQuerySql3 = " AND ROWTIME < ";

    public  final String pullQuerySql4 = ";";

    public  final String productId = "PRODUCTID";

    public final String idoc = "IDOC";



    @Autowired
    public Client client;

    public Map<String, List<String>> getValidProductPackEvents(long startTime, long endTime) {
        String pullQuerySql = new StringBuilder(pullQuerySql1).append(productPackFullDocumentEventStream).append(pullQuerySql2).append(startTime)
                .append(pullQuerySql3).append(endTime).append(pullQuerySql4).toString();

        Map<String, List<String>> streamDataMap1 = new HashMap<>();

        try {
            Map<String, Object> properties = Collections.singletonMap("auto.offset.reset", "earliest");
            List<Row> streamData = client.executeQuery(pullQuerySql, properties).get();
            streamDataMap1 = streamData.stream().map(row -> row.asObject()).collect(
                    Collectors
                            .groupingBy(
                                    obj -> obj.getString(idoc),
                                    Collectors
                                            .mapping(
                                                    obj1 -> obj1.getString(productId),
                                                    Collectors
                                                            .toList())));

        } catch (Exception e) {
            logger.error("Event recon failed", e);
        }
        logger.info("Valid streamDataMap size:" + streamDataMap1.size());
        return streamDataMap1;
    }

}
