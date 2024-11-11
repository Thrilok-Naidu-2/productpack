package com.marksandspencer.extractor.extensions.utils;

import java.util.Map;

public class DockerProperties {

    private Map<String, String> kafka;

    private Map<String, String> mongo;

    private Map<String, String> mq;

    private Map<String, String> ksql;

    public String getKafkaMapValue(String key) {
        return kafka.get(key);
    }

    public String getMongoMapValue(String key) {
        return mongo.get(key);
    }

    public String getKsqlMapValue(String key) {
        return ksql.get(key);
    }

    public String getMqMapValue(String key) {
        return mq.get(key);
    }

    public Map<String, String> getKafka() {
        return kafka;
    }

    public void setKafka(Map<String, String> kafka) {
        this.kafka = kafka;
    }

    public Map<String, String> getMongo() {
        return mongo;
    }

    public void setMongo(Map<String, String> mongo) {
        this.mongo = mongo;
    }

    public Map<String, String> getMq() {
        return mq;
    }

    public void setMq(Map<String, String> mq) {
        this.mq = mq;
    }

    public Map<String, String> getKsql() {
        return ksql;
    }

    public void setKsql(Map<String, String> ksql) {
        this.ksql = ksql;
    }
}
