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
import org.apache.commons.lang3.StringUtils;
import org.bson.Document;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.extension.AfterAllCallback;
import org.junit.jupiter.api.extension.BeforeAllCallback;
import org.junit.jupiter.api.extension.ExtensionContext;

import java.io.IOException;
import java.net.Socket;
import java.util.Map;
import java.util.Objects;

import static com.github.dockerjava.api.model.Ports.Binding.bindPort;
import static com.marksandspencer.test.utils.extensions.utils.DockerConstants.DEFAULT_LOCALHOST;
import static com.marksandspencer.test.utils.extensions.utils.DockerConstants.MONGO_DB_NAME;
import static com.marksandspencer.test.utils.extensions.utils.DockerConstants.MONGO_IMAGE_NAME_KEY;
import static com.marksandspencer.test.utils.extensions.utils.DockerConstants.MONGO_IMAGE_TAG_KEY;
import static com.marksandspencer.test.utils.extensions.utils.DockerConstants.MONGO_PORT_NUMBER;
import static java.util.UUID.randomUUID;
import static java.util.concurrent.TimeUnit.SECONDS;
import static org.awaitility.Awaitility.await;
import static org.hamcrest.CoreMatchers.notNullValue;

public class MongoContainerExtension implements BeforeAllCallback, AfterAllCallback {

    private static final DockerClient DOCKER_CLIENT = DockerSupport.configureDockerClient();

    private static final DockerProperties DOCKER_PROPERTIES = DockerUtils.parseYml();

    private static final String MONGO_IMAGE_NAME = DOCKER_CLIENT.authConfig().getRegistryAddress() + DockerConstants.STRING_SLASH + DOCKER_PROPERTIES.getMongoMapValue(MONGO_IMAGE_NAME_KEY);

    private static final String MONGO_IMAGE_TAG = DOCKER_PROPERTIES.getMongoMapValue(MONGO_IMAGE_TAG_KEY);

    private com.marksandspencer.test.utils.extensions.services.containers.Container mongoContainer;

    public MongoClient createConnectionToMongo() {
        return await().atMost(400, SECONDS).until(() -> {
            try {
                ConnectionString mongoConnection = new ConnectionString(getConnectionUrl());
                MongoClient mongoClient = MongoClients.create(mongoConnection);
                Document serverStatus = mongoClient.getDatabase(MONGO_DB_NAME).runCommand(new Document("serverStatus", 1));
                Map connectionsMap = (Map) serverStatus.get("connections");
                int connections = (Integer) connectionsMap.get("current");
                if (connections >= 1) {
                    return mongoClient;
                }
            } catch (MongoException e) {
                return null;
            }
            return null;
        }, notNullValue());
    }


    private void startContainer() {
        mongoContainer = createMongoContainer(MONGO_PORT_NUMBER);
        mongoContainer.startContainer(DOCKER_CLIENT);
        waitForMongoToStart(mongoContainer.getPort());
    }


    private void waitForMongoToStart(int port) {
        await().atMost(100, SECONDS).until(() -> {
            try (Socket ignored = new Socket(DockerSupport.lookupContainerHost(DOCKER_CLIENT), port)) {
                return true;
            } catch (IOException e) {
                return false;
            }
        });

        MongoClient mongoClient = createConnectionToMongo();
        try {
            mongoClient.close();
        } catch (MongoException ignored) {
            // Intentionally blank
        }
    }

    public String getHost() {
        return DockerSupport.lookupContainerHost(DOCKER_CLIENT);
    }

    private Container createMongoContainer(int port) {

        String name = "mongo-" + randomUUID().toString();

        try (CreateContainerCmd createContainerCommand = DOCKER_CLIENT.createContainerCmd(MONGO_IMAGE_NAME + ":"
                + MONGO_IMAGE_TAG)) {
            Objects.requireNonNull(createContainerCommand.withName(name).getHostConfig())
                    .withPortBindings(Container.mapPorts(ExposedPort.tcp(MONGO_PORT_NUMBER), bindPort(port)));
            CreateContainerResponse response = createContainerCommand.exec();


            return new Container(response.getId(), name, port, MONGO_IMAGE_NAME + ":"
                    + MONGO_IMAGE_TAG);
        }
    }

    public Container getMongoContainer() {
        return mongoContainer;
    }

    public String getConnectionUrl() {
        String mongoHost = (StringUtils.isBlank(getHost()) ? DEFAULT_LOCALHOST : getHost());
        return "mongodb://" + mongoHost + ":" + getMongoContainer().getPort() + "/" + MONGO_DB_NAME + "?journal=true";
    }

    @Override
    public void beforeAll(ExtensionContext context) throws Exception {
        try {
            DOCKER_CLIENT.pullImageCmd(MONGO_IMAGE_NAME)
                    .withTag(MONGO_IMAGE_TAG)
                    .exec(new PullImageResultCallback())
                    .awaitCompletion();
        } catch (InterruptedException e) {
            throw new DockerClientException("", e);
        }
        startContainer();
    }

    @Override
    public void afterAll(ExtensionContext context) throws Exception {
        mongoContainer.stopAndRemoveContainer(DOCKER_CLIENT);
    }
}
