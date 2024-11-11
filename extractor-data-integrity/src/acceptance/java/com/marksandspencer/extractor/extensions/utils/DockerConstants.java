package com.marksandspencer.extractor.extensions.utils;

public final class DockerConstants {

    public static final String STRING_COLON = ":";

    public static final String STRING_SLASH = "/";

    public static final String DEFAULT_LOCALHOST = "127.0.0.1";

    public static final String ZOOKEEPER_IMAGE_NAME_KEY = "zookeeperImageName";

    public static final String ZOOKEEPER_IMAGE_TAG_KEY = "zookeeperImageTag";

    public static final String KAFKA_IMAGE_NAME_KEY = "kafkaImageName";

    public static final String KAFKA_IMAGE_TAG_KEY = "kafkaImageTag";

    public static final int ZOOKEEPER_PORT_NUMBER = 2181;

    public static final int KAFKA_PORT_NUMBER = 9092;

    public static final String MONGO_IMAGE_NAME_KEY = "mongoImageName";

    public static final String MONGO_IMAGE_TAG_KEY = "mongoImageTag";

    public static final int MONGO_PORT_NUMBER = 27017;

    public static final String MONGO_DB_NAME = "regDB";

    public static final String MQ_IMAGE_NAME_KEY = "ibmMqImageName";

    public static final String MQ_IMAGE_TAG_KEY = "ibmMqImageTag";

    public static final int MQ_TCP_PORT_NUMBER = 1414;

    /**
     * IBM_MQ_QUEUE_NAME, IBM_MQ_QUEUE_CHANNEL_NAME and IBM_MQ_USER_ID
     * are default value for Ibm Mq docker container.
     * Hence should not be changed.
     **/
    public static final String MQ_QUEUE_MANAGER = "QM1";

    public static final String MQ_QUEUE_NAME = "DEV.QUEUE.1";

    public static final String MQ_QUEUE_CHANNEL_NAME = "DEV.APP.SVRCONN";

    public static final String MQ_USER_ID = "app";

    public static final String KSQL_IMAGE_NAME_KEY = "ksqlImageName";

    public static final String KSQL_IMAGE_TAG_KEY = "ksqlImageTag";

    public static final String KSQL_ZOOKEEPER_IMAGE_NAME_KEY = "ksqlZookeeperImageName";

    public static final String KSQL_ZOOKEEPER_IMAGE_TAG_KEY = "ksqlZookeeperImageTag";

    public static final String KSQL_KAFKA_IMAGE_NAME_KEY = "ksqlKafkaImageName";

    public static final String KSQL_KAFKA_IMAGE_TAG_KEY = "ksqlKafkaImageTag";

    public static final int KSQL_KAFKA_PORT_NUMBER = 9093;

    private DockerConstants() {
    }
}
