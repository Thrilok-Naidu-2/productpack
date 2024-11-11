package com.marksandspencer.extractor.extensions.services.containers;

import com.github.dockerjava.api.DockerClient;
import com.github.dockerjava.api.exception.DockerException;
import com.github.dockerjava.api.model.ExposedPort;
import com.github.dockerjava.api.model.Ports;
//import com.marksandspencer.test.utils.extensions.services.CreateContainerCommand;
import com.marksandspencer.extractor.extensions.services.CreateContainerCommand;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.security.SecureRandom;

public class Container {

    private static final Logger LOGGER = LoggerFactory.getLogger(Container.class);

    private final String id;

    private final String name;

    private final int port;

    private final String imageId;

    public Container(String id, String name, int port, String imageId) {
        this.id = id;
        this.name = name;
        this.port = port;
        this.imageId = imageId;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getPort() {
        return port;
    }

    public String getImageId() {
        return imageId;
    }

    public static <T extends Container> T onRandomPort(CreateContainerCommand<T> command) {
        int attempts = 0;

        while (attempts++ < 5) {
            try {
                return command.createContainer(randomPort());
            } catch (DockerException ignored) {
                ignored.printStackTrace();
            }
        }

        throw new IllegalStateException("Unable to find available port on host.");
    }

    private static int randomPort() {
        return new SecureRandom().nextInt(32767) + 32768;
    }

    public static Ports mapPorts(ExposedPort tcp, Ports.Binding binding) {
        Ports ports = new Ports();
        ports.bind(tcp, binding);
        return ports;
    }

    public void startContainer(DockerClient dockerClient) {
        dockerClient.startContainerCmd(id).exec();
    }

    public void stopAndRemoveContainer(DockerClient dockerClient) {
        try {
            dockerClient.killContainerCmd(id);
            dockerClient.removeContainerCmd(id).withForce(true).exec();
        } catch (Exception exception) {
            LOGGER.info("Tried to remove non-existent containerId/image ", exception);
        }
    }
}
