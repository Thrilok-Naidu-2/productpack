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
import org.apache.commons.lang3.StringUtils;
import org.apache.kafka.clients.consumer.Consumer;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.Producer;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.apache.kafka.common.serialization.StringSerializer;
import org.junit.jupiter.api.extension.AfterAllCallback;
import org.junit.jupiter.api.extension.BeforeAllCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.net.Socket;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ExecutionException;

import static com.github.dockerjava.api.model.Ports.Binding.bindPort;
import static com.marksandspencer.test.utils.extensions.services.containers.Container.mapPorts;
import static com.marksandspencer.test.utils.extensions.services.containers.Container.onRandomPort;
import static com.marksandspencer.test.utils.extensions.utils.DockerConstants.DEFAULT_LOCALHOST;
import static com.marksandspencer.test.utils.extensions.utils.DockerConstants.KAFKA_IMAGE_NAME_KEY;
import static com.marksandspencer.test.utils.extensions.utils.DockerConstants.KAFKA_IMAGE_TAG_KEY;
import static com.marksandspencer.test.utils.extensions.utils.DockerConstants.KAFKA_PORT_NUMBER;
import static com.marksandspencer.test.utils.extensions.utils.DockerConstants.STRING_COLON;
import static com.marksandspencer.test.utils.extensions.utils.DockerConstants.ZOOKEEPER_IMAGE_NAME_KEY;
import static com.marksandspencer.test.utils.extensions.utils.DockerConstants.ZOOKEEPER_IMAGE_TAG_KEY;
import static com.marksandspencer.test.utils.extensions.utils.DockerConstants.ZOOKEEPER_PORT_NUMBER;
import static java.util.UUID.randomUUID;
import static org.apache.kafka.clients.consumer.ConsumerConfig.AUTO_OFFSET_RESET_CONFIG;
import static org.apache.kafka.clients.consumer.ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG;
import static org.apache.kafka.clients.consumer.ConsumerConfig.ENABLE_AUTO_COMMIT_CONFIG;
import static org.apache.kafka.clients.consumer.ConsumerConfig.GROUP_ID_CONFIG;
import static org.apache.kafka.clients.consumer.ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG;
import static org.apache.kafka.clients.consumer.ConsumerConfig.MAX_POLL_RECORDS_CONFIG;
import static org.apache.kafka.clients.consumer.ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG;
import static org.apache.kafka.clients.producer.ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG;
import static org.apache.kafka.clients.producer.ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG;
import static org.awaitility.Awaitility.await;


public class KafkaContainerExtension implements BeforeAllCallback, AfterAllCallback {

    private static final Logger LOGGER = LoggerFactory.getLogger(KafkaContainerExtension.class);

    private static final DockerClient DOCKER_CLIENT = DockerSupport.configureDockerClient();

    private static final DockerProperties DOCKER_PROPERTIES = DockerUtils.parseYml();

    private static final String ZOOKEEPER_IMAGE_NAME = DOCKER_CLIENT.authConfig().getRegistryAddress() + DockerConstants.STRING_SLASH + DOCKER_PROPERTIES.getKafkaMapValue(ZOOKEEPER_IMAGE_NAME_KEY);

    private static final String ZOOKEEPER_IMAGE_TAG = DOCKER_PROPERTIES.getKafkaMapValue(ZOOKEEPER_IMAGE_TAG_KEY);

    private static final String KAFKA_IMAGE_NAME = DOCKER_CLIENT.authConfig().getRegistryAddress() + DockerConstants.STRING_SLASH + DOCKER_PROPERTIES.getKafkaMapValue(KAFKA_IMAGE_NAME_KEY);

    private static final String KAFKA_IMAGE_TAG = DOCKER_PROPERTIES.getKafkaMapValue(KAFKA_IMAGE_TAG_KEY);

    private static final String KAFKA_NETWORK = "kafka-net";

    private Map<String, Object> kafkaConfiguration;

    private com.marksandspencer.test.utils.extensions.services.containers.Container zookeeperContainer;

    private com.marksandspencer.test.utils.extensions.services.containers.Container kafkaContainer;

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
        } catch (InterruptedException e) {
            throw new DockerClientException("", e);
        }

        String networkId = createKafkaBridgeNetwork();
        startZookeeperContainer(networkId);
        startKafkaContainer(networkId);
        this.networkId = networkId;
    }

    @Override
    public void afterAll(ExtensionContext context) throws Exception {
        disconnectContainerFromNetwork(kafkaContainer.getId());
        kafkaContainer.stopAndRemoveContainer(DOCKER_CLIENT);
        disconnectContainerFromNetwork(zookeeperContainer.getId());
        zookeeperContainer.stopAndRemoveContainer(DOCKER_CLIENT);
        DOCKER_CLIENT.removeNetworkCmd(KAFKA_NETWORK).exec();
    }

    private void disconnectContainerFromNetwork(String id) {
        try {
            DOCKER_CLIENT.disconnectFromNetworkCmd().withNetworkId(networkId).withContainerId(id).withForce(true).exec();
        } catch (Exception e) {
            LOGGER.debug("Network disconnect command failed. Ignoring", e);
        }
    }


    public Producer<String, String> createProducer() {
        return new KafkaProducer<>(kafkaConfiguration);
    }

    public Consumer<String, String> createConsumer() {
        return new KafkaConsumer<>(kafkaConfiguration);
    }

    public ProducerRecord<String, String> createRecordFrom(String topic, String message) {
        return new ProducerRecord<>(topic, message);
    }

    public String getHost() {
        return (StringUtils.isBlank(DockerSupport.lookupContainerHost(DOCKER_CLIENT)) ? DEFAULT_LOCALHOST : DockerSupport.lookupContainerHost(DOCKER_CLIENT));
    }

    public int getPort() {
        return kafkaContainer.getPort();
    }

    public String getBootstrapServer() {
        return getHost() + ":" + getPort();
    }

    private com.marksandspencer.test.utils.extensions.services.containers.Container createZookeeperContainer(int port) {
        String name = "zookeeper-" + randomUUID().toString();
        CreateContainerCmd createContainerCmd = DOCKER_CLIENT.createContainerCmd(ZOOKEEPER_IMAGE_NAME + STRING_COLON + ZOOKEEPER_IMAGE_TAG)
                .withName(name);
        Objects.requireNonNull(createContainerCmd.getHostConfig()).withPortBindings(mapPorts(ExposedPort.tcp(ZOOKEEPER_PORT_NUMBER), bindPort(port)));
        CreateContainerResponse response = createContainerCmd.exec();
        return new com.marksandspencer.test.utils.extensions.services.containers.Container(response.getId(), name, port, ZOOKEEPER_IMAGE_NAME + STRING_COLON
                + ZOOKEEPER_IMAGE_TAG);
    }

    private void startZookeeperContainer(String networkId) {
        zookeeperContainer = onRandomPort(this::createZookeeperContainer);
        zookeeperContainer.startContainer(DOCKER_CLIENT);
        connectContainerToNetwork(zookeeperContainer, networkId);
        waitForZookeeperToStart(zookeeperContainer.getPort());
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

    private com.marksandspencer.test.utils.extensions.services.containers.Container createKafkaContainer(int port) {
        String topics = System.getProperty("KAFKA_CREATE_TOPICS");
        String topicsToCreate;
        if (StringUtils.isNotBlank(topics)) {
            String[] topicArray = topics.split(",");
            StringBuilder sb = new StringBuilder();
            for (String topic : topicArray) {
                sb.append(topic).append(":1:1:compact,"); // topic:partitions:replication-factor:cleanup-policy defaults to 1:1:compact
            }
            sb.deleteCharAt(sb.length() - 1);
            topicsToCreate = sb.toString();
        } else {
            topicsToCreate = null;
        }

        List<String> environmentVariableList = new ArrayList<>();
        environmentVariableList.add("KAFKA_ADVERTISED_LISTENERS=PLAINTEXT://" + getHost() + STRING_COLON + port);
        environmentVariableList.add("KAFKA_LISTENERS=PLAINTEXT://:9092");
        environmentVariableList.add("KAFKA_ZOOKEEPER_CONNECT=" + zookeeperContainer.getName() + ":2181");
        if (topicsToCreate != null) {
            environmentVariableList.add("KAFKA_CREATE_TOPICS=" + topicsToCreate);
        }
        String name = "kafka-" + randomUUID().toString();
        CreateContainerCmd createContainerCmd = DOCKER_CLIENT.createContainerCmd(KAFKA_IMAGE_NAME + STRING_COLON + KAFKA_IMAGE_TAG)
                .withName(name)
                .withExposedPorts(new ExposedPort(9092)).withEnv(environmentVariableList.toArray(new String[0]));
        Objects.requireNonNull(createContainerCmd.getHostConfig())
                .withPortBindings(mapPorts(ExposedPort.tcp(KAFKA_PORT_NUMBER), bindPort(port)));
        CreateContainerResponse response = createContainerCmd.exec();
        return new Container(response.getId(), name, port, KAFKA_IMAGE_NAME + STRING_COLON + KAFKA_IMAGE_TAG);
    }

    private void startKafkaContainer(String networkId) {
        kafkaContainer = createKafkaContainer(KAFKA_PORT_NUMBER);
        kafkaContainer.startContainer(DOCKER_CLIENT);
        connectContainerToNetwork(kafkaContainer, networkId);

        kafkaConfiguration = new HashMap<>();
        kafkaConfiguration.put(BOOTSTRAP_SERVERS_CONFIG, getBootstrapServer());
        kafkaConfiguration.put(KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        kafkaConfiguration.put(VALUE_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        kafkaConfiguration.put(GROUP_ID_CONFIG, "Group-" + randomUUID());
        kafkaConfiguration.put(AUTO_OFFSET_RESET_CONFIG, "earliest");
        kafkaConfiguration.put(ENABLE_AUTO_COMMIT_CONFIG, "true");
        kafkaConfiguration.put("serializer.encoding", "UTF8");
        kafkaConfiguration.put(MAX_POLL_RECORDS_CONFIG, "1000");
        kafkaConfiguration.put(KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
        kafkaConfiguration.put(VALUE_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
        waitForKafkaToStart();
    }

    private String createKafkaBridgeNetwork() {
        return DOCKER_CLIENT.createNetworkCmd().withName(KAFKA_NETWORK).exec().getId();
    }

    private void waitForKafkaToStart() {
        runProducer(randomUUID().toString(), "Hello");
    }

    public void runProducer(final String topic, final String message) {
        try (Producer<String, String> kafkaProducer = createProducer()) {
            kafkaProducer.send(new ProducerRecord<>(topic, message)).get();
        } catch (InterruptedException | ExecutionException e) {
            e.printStackTrace();
            throw new RuntimeException(e.getMessage(), e);
        }
    }

}
