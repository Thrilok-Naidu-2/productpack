package com.marksandspencer.extractor.extensions.services.containers;

import com.github.dockerjava.api.DockerClient;
import com.github.dockerjava.api.command.CreateContainerCmd;
import com.github.dockerjava.api.command.CreateContainerResponse;
import com.github.dockerjava.api.command.PullImageResultCallback;
import com.github.dockerjava.api.exception.DockerClientException;
import com.github.dockerjava.api.model.ExposedPort;
import com.marksandspencer.test.utils.extensions.services.containers.Container;
import com.marksandspencer.test.utils.extensions.utils.DockerConstants;
import com.marksandspencer.test.utils.extensions.utils.DockerProperties;
import com.marksandspencer.test.utils.extensions.utils.DockerSupport;
import com.marksandspencer.test.utils.extensions.utils.DockerUtils;
import com.mongodb.ConnectionString;
import com.mongodb.MongoException;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import io.confluent.ksql.api.client.ClientOptions;
import org.apache.commons.lang3.StringUtils;
import org.awaitility.Awaitility;
import org.bson.Document;
import org.junit.jupiter.api.extension.AfterAllCallback;
import org.junit.jupiter.api.extension.BeforeAllCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.Socket;
import java.net.URL;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

import static com.github.dockerjava.api.model.Ports.Binding.bindPort;
import static com.marksandspencer.test.utils.extensions.services.containers.Container.mapPorts;
import static com.marksandspencer.test.utils.extensions.services.containers.Container.onRandomPort;
import static com.marksandspencer.test.utils.extensions.utils.DockerConstants.*;
import static com.marksandspencer.test.utils.extensions.utils.DockerConstants.MONGO_IMAGE_TAG_KEY;
import static java.util.UUID.randomUUID;
import static java.util.concurrent.TimeUnit.SECONDS;
import static org.awaitility.Awaitility.await;
import static org.hamcrest.CoreMatchers.notNullValue;

public class KsqlContainerExtension implements BeforeAllCallback, AfterAllCallback {

    private static final Logger LOGGER = LoggerFactory.getLogger(KsqlContainerExtension.class);

    private static final DockerClient DOCKER_CLIENT = DockerSupport.configureDockerClient();

    private static final DockerProperties DOCKER_PROPERTIES = DockerUtils.parseYml();

    private static final String ZOOKEEPER_IMAGE_NAME = DOCKER_CLIENT.authConfig().getRegistryAddress() + DockerConstants.STRING_SLASH + DOCKER_PROPERTIES.getKsqlMapValue(KSQL_ZOOKEEPER_IMAGE_NAME_KEY);

    private static final String ZOOKEEPER_IMAGE_TAG = DOCKER_PROPERTIES.getKsqlMapValue(KSQL_ZOOKEEPER_IMAGE_TAG_KEY);

    private static final String KAFKA_IMAGE_NAME = DOCKER_CLIENT.authConfig().getRegistryAddress() + DockerConstants.STRING_SLASH + DOCKER_PROPERTIES.getKsqlMapValue(KSQL_KAFKA_IMAGE_NAME_KEY);

    private static final String KAFKA_IMAGE_TAG = DOCKER_PROPERTIES.getKsqlMapValue(KSQL_KAFKA_IMAGE_TAG_KEY);

    private static final String KSQL_IMAGE_NAME = DOCKER_CLIENT.authConfig().getRegistryAddress() + DockerConstants.STRING_SLASH + DOCKER_PROPERTIES.getKsqlMapValue(KSQL_IMAGE_NAME_KEY);

    private static final String KSQL_IMAGE_TAG = DOCKER_PROPERTIES.getKsqlMapValue(KSQL_IMAGE_TAG_KEY);

    private static final String MONGO_IMAGE_NAME = DOCKER_CLIENT.authConfig().getRegistryAddress() + DockerConstants.STRING_SLASH + DOCKER_PROPERTIES.getMongoMapValue(MONGO_IMAGE_NAME_KEY);

    private static final String MONGO_IMAGE_TAG = DOCKER_PROPERTIES.getMongoMapValue(MONGO_IMAGE_TAG_KEY);

    private static final String KAFKA_NETWORK = "ksql-net";

    private static final int KSQL_PORT_NUMBER = 8088;

    private com.marksandspencer.test.utils.extensions.services.containers.Container zookeeperContainer;

    private com.marksandspencer.test.utils.extensions.services.containers.Container kafkaContainer;

    private com.marksandspencer.test.utils.extensions.services.containers.Container ksqlContainer;

//    private com.marksandspencer.test.utils.extensions.services.containers.Container mongoContainer;

    private ClientOptions options;


    private String networkId;

    @Override
    public void beforeAll(ExtensionContext context) throws Exception {
        try {
            // Pull Zookeeper
            DOCKER_CLIENT.pullImageCmd(ZOOKEEPER_IMAGE_NAME)
                    .withTag(ZOOKEEPER_IMAGE_TAG)
                    .exec(new PullImageResultCallback())
                    .awaitCompletion();

            // Pull Kafka
            DOCKER_CLIENT.pullImageCmd(KAFKA_IMAGE_NAME)
                    .withTag(KAFKA_IMAGE_TAG)
                    .exec(new PullImageResultCallback())
                    .awaitCompletion();
            //Pull KSQL DB
            DOCKER_CLIENT.pullImageCmd(KSQL_IMAGE_NAME)
                    .withTag(KSQL_IMAGE_TAG)
                    .exec(new PullImageResultCallback())
                    .awaitCompletion();
            //Pull Mongo DB
//            DOCKER_CLIENT.pullImageCmd(MONGO_IMAGE_NAME)
//                    .withTag(MONGO_IMAGE_TAG)
//                    .exec(new PullImageResultCallback())
//                    .awaitCompletion();
        } catch (InterruptedException e) {
            throw new DockerClientException("", e);
        }

        String networkId = createKafkaBridgeNetwork();
        startZookeeperContainer(networkId);
        startKafkaContainer(networkId);
        startKsqlContainer(networkId);
        this.networkId = networkId;
    }

    public ClientOptions getClientOptions() {
        return options;
    }

    private void startKsqlContainer(String networkId) {
        ksqlContainer = createKsqlContainer(KSQL_PORT_NUMBER);
        ksqlContainer.startContainer(DOCKER_CLIENT);
        connectContainerToNetwork(ksqlContainer, networkId);
        options = ClientOptions.create()
                .setHost("localhost")
                .setPort(8088);
        waitforKsqltoStart(options);
    }

    private void waitforKsqltoStart(ClientOptions options) {
        Awaitility.await().atMost(100000, TimeUnit.MILLISECONDS).until(() -> {
            try {
                String ksqlUrl = "http://localhost:8088";
                URL url = new URL(ksqlUrl);
                HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                connection.setRequestMethod("GET");
                connection.connect();
                int responseCode = connection.getResponseCode();
                return responseCode == HttpURLConnection.HTTP_OK;
            } catch (Exception e) {
                return false;
            }
        });
    }


    private com.marksandspencer.test.utils.extensions.services.containers.Container createKsqlContainer(int port) {
        String name = "ksql-" + randomUUID().toString();
        CreateContainerCmd ksqlDbServerContainerCmd = DOCKER_CLIENT.createContainerCmd(KSQL_IMAGE_NAME + STRING_COLON + KSQL_IMAGE_TAG)
                .withName(name)
                .withExposedPorts(ExposedPort.tcp(8088))
                .withEnv(
                        "KSQL_LISTENERS=http://0.0.0.0:8088",
                        "KSQL_BOOTSTRAP_SERVERS=broker:9093",
                        "KSQL_KSQL_LOGGING_PROCESSING_STREAM_AUTO_CREATE=true",
                        "KSQL_KSQL_LOGGING_PROCESSING_TOPIC_AUTO_CREATE=true"
                );
        Objects.requireNonNull(ksqlDbServerContainerCmd.getHostConfig())
                .withPortBindings(mapPorts(ExposedPort.tcp(8088), bindPort(port)));
        CreateContainerResponse response = ksqlDbServerContainerCmd.exec();
        return new com.marksandspencer.test.utils.extensions.services.containers.Container(response.getId(), name, port, KSQL_IMAGE_NAME + STRING_COLON + KSQL_IMAGE_TAG);
    }


    private String createKafkaBridgeNetwork() {
        return DOCKER_CLIENT.createNetworkCmd().withName(KAFKA_NETWORK).exec().getId();
    }

    private void startZookeeperContainer(String networkId) {
        zookeeperContainer = onRandomPort(this::createZookeeperContainer);
        zookeeperContainer.startContainer(DOCKER_CLIENT);
        connectContainerToNetwork(zookeeperContainer, networkId);
        waitForZookeeperToStart(zookeeperContainer.getPort());
    }

    private com.marksandspencer.test.utils.extensions.services.containers.Container createZookeeperContainer(int port) {
        String name = "zookeeper-" + randomUUID().toString();
        CreateContainerCmd zookeeperContainerCmd = DOCKER_CLIENT.createContainerCmd(ZOOKEEPER_IMAGE_NAME + STRING_COLON + ZOOKEEPER_IMAGE_TAG)
                .withName(name)
                .withHostName("zookeeper")
                .withEnv("ZOOKEEPER_CLIENT_PORT=2181", "ZOOKEEPER_TICK_TIME=2000");
        Objects.requireNonNull(zookeeperContainerCmd.getHostConfig()).withPortBindings(mapPorts(ExposedPort.tcp(ZOOKEEPER_PORT_NUMBER), bindPort(port)));

        CreateContainerResponse response = zookeeperContainerCmd.exec();
        return new com.marksandspencer.test.utils.extensions.services.containers.Container(response.getId(), name, port, ZOOKEEPER_IMAGE_NAME + STRING_COLON
                + ZOOKEEPER_IMAGE_TAG);
    }


    private void connectContainerToNetwork(com.marksandspencer.test.utils.extensions.services.containers.Container container, String networkId) {
        DOCKER_CLIENT.connectToNetworkCmd().withNetworkId(networkId).withContainerId(container.getId()).exec();
    }

    private void waitForZookeeperToStart(int port) {
        await().until(() -> {
            try (Socket ignored = new Socket(getHost(), port)) {
                return true;
            } catch (IOException e) {
                return false;
            }
        });
    }

    public String getHost() {
        return (StringUtils.isBlank(DockerSupport.lookupContainerHost(DOCKER_CLIENT)) ? DEFAULT_LOCALHOST : DockerSupport.lookupContainerHost(DOCKER_CLIENT));
    }

    private void startKafkaContainer(String networkId) {
        kafkaContainer = createKafkaContainer(KSQL_KAFKA_PORT_NUMBER);
        kafkaContainer.startContainer(DOCKER_CLIENT);
        connectContainerToNetwork(kafkaContainer, networkId);
    }

    private com.marksandspencer.test.utils.extensions.services.containers.Container createKafkaContainer(int port) {
        String name = "kafka-" + randomUUID().toString();
        CreateContainerCmd kafkaBrokerContainerCmd = DOCKER_CLIENT.createContainerCmd(KAFKA_IMAGE_NAME + STRING_COLON + KAFKA_IMAGE_TAG)
                .withName(name)
                .withHostName("broker")
                .withEnv(
                        "KAFKA_BROKER_ID=1",
                        "KAFKA_ZOOKEEPER_CONNECT=zookeeper:2181",
                        "KAFKA_LISTENER_SECURITY_PROTOCOL_MAP=PLAINTEXT:PLAINTEXT,PLAINTEXT_HOST:PLAINTEXT",
                        "KAFKA_ADVERTISED_LISTENERS=PLAINTEXT://broker:9093,PLAINTEXT_HOST://localhost:29093",
                        "KAFKA_OFFSETS_TOPIC_REPLICATION_FACTOR=1",
                        "KAFKA_GROUP_INITIAL_REBALANCE_DELAY_MS=0",
                        "KAFKA_TRANSACTION_STATE_LOG_MIN_ISR=1",
                        "KAFKA_TRANSACTION_STATE_LOG_REPLICATION_FACTOR=1"
                );
        Objects.requireNonNull(kafkaBrokerContainerCmd.getHostConfig())
                .withPortBindings(mapPorts(ExposedPort.tcp(KSQL_KAFKA_PORT_NUMBER), bindPort(port)));
        CreateContainerResponse response = kafkaBrokerContainerCmd.exec();
        return new Container(response.getId(), name, port, KAFKA_IMAGE_NAME + STRING_COLON + KAFKA_IMAGE_TAG);
    }

//    private void startContainer() {
//        mongoContainer = createMongoContainer(MONGO_PORT_NUMBER);
//        mongoContainer.startContainer(DOCKER_CLIENT);
//        waitForMongoToStart(mongoContainer.getPort());
//    }
//
//    private void waitForMongoToStart(int port) {
//        await().atMost(100, SECONDS).until(() -> {
//            try (Socket ignored = new Socket(DockerSupport.lookupContainerHost(DOCKER_CLIENT), port)) {
//                return true;
//            } catch (IOException e) {
//                return false;
//            }
//        });
//
//        MongoClient mongoClient = createConnectionToMongo();
//        try {
//            mongoClient.close();
//        } catch (MongoException ignored) {
//            // Intentionally blank
//        }
//    }
//
//    public MongoClient createConnectionToMongo() {
//        return await().atMost(400, SECONDS).until(() -> {
//            try {
//                ConnectionString mongoConnection = new ConnectionString(getConnectionUrl());
//                MongoClient mongoClient = MongoClients.create(mongoConnection);
//                Document serverStatus = mongoClient.getDatabase(MONGO_DB_NAME).runCommand(new Document("serverStatus", 1));
//                Map connectionsMap = (Map) serverStatus.get("connections");
//                int connections = (Integer) connectionsMap.get("current");
//                if (connections >= 1) {
//                    return mongoClient;
//                }
//            } catch (MongoException e) {
//                return null;
//            }
//            return null;
//        }, notNullValue());
//    }
//
//    public String getConnectionUrl() {
//        String mongoHost = (StringUtils.isBlank(getHost()) ? DEFAULT_LOCALHOST : getHost());
//        return "mongodb://" + mongoHost + ":" + getMongoContainer().getPort() + "/" + MONGO_DB_NAME + "?journal=true";
//    }
//
//    public Container getMongoContainer() {
//        return mongoContainer;
//    }
//
//
//
//    private Container createMongoContainer(int port) {
//
//        String name = "mongo-" + randomUUID().toString();
//
//        try (CreateContainerCmd createContainerCommand = DOCKER_CLIENT.createContainerCmd(MONGO_IMAGE_NAME + ":"
//                + MONGO_IMAGE_TAG)) {
//            Objects.requireNonNull(createContainerCommand.withName(name).getHostConfig())
//                    .withPortBindings(Container.mapPorts(ExposedPort.tcp(MONGO_PORT_NUMBER), bindPort(port)));
//            CreateContainerResponse response = createContainerCommand.exec();
//
//
//            return new Container(response.getId(), name, port, MONGO_IMAGE_NAME + ":"
//                    + MONGO_IMAGE_TAG);
//        }
//    }


    @Override
    public void afterAll(ExtensionContext context) throws Exception {
        disconnectContainerFromNetwork(kafkaContainer.getId());
        kafkaContainer.stopAndRemoveContainer(DOCKER_CLIENT);
        disconnectContainerFromNetwork(zookeeperContainer.getId());
        zookeeperContainer.stopAndRemoveContainer(DOCKER_CLIENT);
        disconnectContainerFromNetwork(ksqlContainer.getId());
        ksqlContainer.stopAndRemoveContainer(DOCKER_CLIENT);
        DOCKER_CLIENT.removeNetworkCmd(KAFKA_NETWORK).exec();

    }

    private void disconnectContainerFromNetwork(String id) {
        try {
            DOCKER_CLIENT.disconnectFromNetworkCmd().withNetworkId(networkId).withContainerId(id).withForce(true).exec();
        } catch (Exception e) {
            LOGGER.debug("Network disconnect command failed. Ignoring", e);
        }
    }

}
