package com.marksandspencer.extractor.extensions.services.containers;

import com.github.dockerjava.api.DockerClient;
import com.github.dockerjava.api.command.CreateContainerCmd;
import com.github.dockerjava.api.command.CreateContainerResponse;
import com.github.dockerjava.api.command.PullImageResultCallback;
import com.github.dockerjava.api.exception.DockerClientException;
import com.github.dockerjava.api.model.ExposedPort;
import com.ibm.mq.MQException;
import com.ibm.mq.MQMessage;
import com.ibm.mq.MQPutMessageOptions;
import com.ibm.mq.MQQueue;
import com.ibm.mq.MQQueueManager;
import com.ibm.mq.constants.CMQC;
import com.marksandspencer.test.utils.extensions.services.containers.Container;
import com.marksandspencer.test.utils.extensions.utils.DockerConstants;
import com.marksandspencer.test.utils.extensions.utils.DockerProperties;
import com.marksandspencer.test.utils.extensions.utils.DockerSupport;
import com.marksandspencer.test.utils.extensions.utils.DockerUtils;
import org.apache.commons.lang3.StringUtils;
import org.awaitility.core.ConditionTimeoutException;
import org.junit.jupiter.api.extension.AfterAllCallback;
import org.junit.jupiter.api.extension.BeforeAllCallback;
import org.junit.jupiter.api.extension.ExtensionContext;

import java.io.IOException;
import java.net.Socket;
import java.util.Hashtable;

import static com.github.dockerjava.api.model.Ports.Binding.bindPort;
import static com.ibm.mq.constants.CMQC.CHANNEL_PROPERTY;
import static com.ibm.mq.constants.CMQC.HOST_NAME_PROPERTY;
import static com.ibm.mq.constants.CMQC.PORT_PROPERTY;
import static com.ibm.mq.constants.CMQC.TRANSPORT_MQSERIES_CLIENT;
import static com.ibm.mq.constants.CMQC.TRANSPORT_PROPERTY;
import static com.ibm.mq.constants.CMQC.USER_ID_PROPERTY;
import static com.marksandspencer.test.utils.extensions.services.containers.Container.mapPorts;
import static com.marksandspencer.test.utils.extensions.utils.DockerConstants.DEFAULT_LOCALHOST;
import static com.marksandspencer.test.utils.extensions.utils.DockerConstants.MQ_IMAGE_NAME_KEY;
import static com.marksandspencer.test.utils.extensions.utils.DockerConstants.MQ_IMAGE_TAG_KEY;
import static com.marksandspencer.test.utils.extensions.utils.DockerConstants.MQ_QUEUE_CHANNEL_NAME;
import static com.marksandspencer.test.utils.extensions.utils.DockerConstants.MQ_QUEUE_MANAGER;
import static com.marksandspencer.test.utils.extensions.utils.DockerConstants.MQ_QUEUE_NAME;
import static com.marksandspencer.test.utils.extensions.utils.DockerConstants.MQ_TCP_PORT_NUMBER;
import static com.marksandspencer.test.utils.extensions.utils.DockerConstants.MQ_USER_ID;
import static com.marksandspencer.test.utils.extensions.utils.DockerConstants.STRING_COLON;
import static java.util.UUID.randomUUID;
import static java.util.concurrent.TimeUnit.SECONDS;
import static org.awaitility.Awaitility.await;
import static org.hamcrest.CoreMatchers.notNullValue;

public class MqContainerExtension implements BeforeAllCallback, AfterAllCallback {

    private static final DockerClient DOCKER_CLIENT = DockerSupport.configureDockerClient();

    private static final DockerProperties DOCKER_PROPERTIES = DockerUtils.parseYml();

    private static final String IBM_MQ_IMAGE_NAME = DOCKER_CLIENT.authConfig().getRegistryAddress() + DockerConstants.STRING_SLASH + DOCKER_PROPERTIES.getMqMapValue(MQ_IMAGE_NAME_KEY);

    private static final String IBM_MQ_IMAGE_TAG = DOCKER_PROPERTIES.getMqMapValue(MQ_IMAGE_TAG_KEY);

    private com.marksandspencer.test.utils.extensions.services.containers.Container ibmMqContainer;

    private MQQueue inputQ = null;

    private MQQueueManager queueManager;

    @Override
    public void beforeAll(ExtensionContext context) throws Exception {
        try {
            DOCKER_CLIENT
                    .pullImageCmd(IBM_MQ_IMAGE_NAME)
                    .withTag(IBM_MQ_IMAGE_TAG)
                    .exec(new PullImageResultCallback())
                    .awaitCompletion();
        } catch (InterruptedException e) {
            throw new DockerClientException("", e);
        }
        startIbmMqContainer();
    }

    @Override
    public void afterAll(ExtensionContext context) throws Exception {
        tearDown();
    }

    private void tearDown() {
        try {
            if (queueManager != null) {
                inputQ.close();
                queueManager.disconnect();
            }
        } catch (MQException e) {
            e.printStackTrace();
        }
        ibmMqContainer.stopAndRemoveContainer(DOCKER_CLIENT);
    }

    private com.marksandspencer.test.utils.extensions.services.containers.Container createIbmMqContainer(int port) {
        String name = "IbmMq-" + randomUUID().toString();

        CreateContainerCmd createContainerCmd = DOCKER_CLIENT
                        .createContainerCmd(IBM_MQ_IMAGE_NAME + STRING_COLON + IBM_MQ_IMAGE_TAG)
                        .withName(name)
                        .withEnv("LICENSE=accept", "MQ_QMGR_NAME=" + MQ_QUEUE_MANAGER);
        createContainerCmd.getHostConfig().withPortBindings(mapPorts(ExposedPort.tcp(MQ_TCP_PORT_NUMBER), bindPort(port)));
        CreateContainerResponse response = createContainerCmd.exec();
        return new com.marksandspencer.test.utils.extensions.services.containers.Container(response.getId(), name, port, IBM_MQ_IMAGE_NAME + STRING_COLON + IBM_MQ_IMAGE_TAG);
    }

    private void waitForIbmMqToStart(int port) {
        try {
            await().atMost(10, SECONDS).until(() -> {
                try (Socket ignored = new Socket(DockerSupport.lookupContainerHost(DOCKER_CLIENT), port)) {
                    return true;
                } catch (IOException e) {
                    e.printStackTrace();
                    return false;
                }
            });
        } catch (ConditionTimeoutException e) {
            tearDown();
        }
    }

    private void startIbmMqContainer() throws MQException {
        ibmMqContainer = Container.onRandomPort(this::createIbmMqContainer);
        ibmMqContainer.startContainer(DOCKER_CLIENT);
        waitForIbmMqToStart(ibmMqContainer.getPort());
        setupQueueManager();
    }

    private void setupQueueManager() throws MQException {
        Hashtable<String, Object> params = new Hashtable<>();
        params.put(USER_ID_PROPERTY, MQ_USER_ID);
        params.put(CHANNEL_PROPERTY, MQ_QUEUE_CHANNEL_NAME);
        params.put(HOST_NAME_PROPERTY, getHost());
        params.put(PORT_PROPERTY, getPort());
        params.put(TRANSPORT_PROPERTY, TRANSPORT_MQSERIES_CLIENT);

        queueManager = getQueueManager(params);

        assert queueManager != null;
        inputQ = queueManager.accessQueue(MQ_QUEUE_NAME, CMQC.MQOO_OUTPUT);
    }

    private MQQueueManager getQueueManager(Hashtable<String, Object> params) {
        try {
            return await().atMost(30, SECONDS).until(() -> {
                try {
                    return new MQQueueManager(MQ_QUEUE_MANAGER, params);
                } catch (Exception e) {
                    return null;
                }
            }, notNullValue());
        } catch (ConditionTimeoutException e) {
            tearDown();
        }
        return null;
    }

    public void putMessageInQueue(String message) throws IOException, MQException {
        MQMessage inputMsg = new MQMessage();
        inputMsg.format = CMQC.MQFMT_STRING;
        inputMsg.writeString(message);
        MQPutMessageOptions pmo = new MQPutMessageOptions();
        inputQ.put(inputMsg, pmo);
    }

    public String getMessageFromQueue() throws IOException, MQException {
        MQMessage myMessage = new MQMessage();
        inputQ = queueManager.accessQueue(MQ_QUEUE_NAME, CMQC.MQOO_INPUT_EXCLUSIVE);
        inputQ.get(myMessage);
        int msgLength = myMessage.getMessageLength();
        return myMessage.readStringOfCharLength(msgLength);

    }

    public String getHost() {
        return (StringUtils.isBlank(DockerSupport.lookupContainerHost(DOCKER_CLIENT)) ? DEFAULT_LOCALHOST : DockerSupport.lookupContainerHost(DOCKER_CLIENT));
    }

    public int getPort() {
        return ibmMqContainer.getPort();
    }

    public String getQueueManagerName() {
        return MQ_QUEUE_MANAGER;
    }

    public String getQueueName() {
        return MQ_QUEUE_NAME;
    }

    public String getQueueChannelName() {
        return MQ_QUEUE_CHANNEL_NAME;
    }


}