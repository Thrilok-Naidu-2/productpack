package com.marksandspencer.extractor.extensions.utils;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import com.marksandspencer.test.utils.extensions.utils.DockerProperties;
import com.marksandspencer.test.utils.extensions.utils.DockerSupport;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.URL;

public class DockerUtils {

    private static final Logger logger = LoggerFactory.getLogger(DockerUtils.class);

    public static DockerProperties parseYml() {

        ObjectMapper objectMapper = new ObjectMapper(new YAMLFactory());
        DockerProperties dockerProperties = null;
        try {
            URL resourceUrl = DockerSupport.class.getResource("/default/application-docker-container.yml");
            dockerProperties = objectMapper.readValue(resourceUrl, DockerProperties.class);
            overrideDockerProperties(objectMapper, dockerProperties);
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage(), e);
        }
        return dockerProperties;
    }

    private static void overrideDockerProperties(ObjectMapper mapper, DockerProperties dockerProperties) {
        try {
            URL resourceUrl = DockerSupport.class.getResource("/application-docker-container.yml");
            DockerProperties overriddenDockerProps = mapper.readValue(resourceUrl, DockerProperties.class);
            if (null != overriddenDockerProps.getKafka()) {
                dockerProperties.setKafka(overriddenDockerProps.getKafka());
            }
            if (null != overriddenDockerProps.getMongo()) {
                dockerProperties.setMongo(overriddenDockerProps.getMongo());
            }
            if (null != overriddenDockerProps.getMq()) {
                dockerProperties.setMq(overriddenDockerProps.getMq());
            }
        } catch (Exception e) {
            logger.debug("Override docker properties doesn't exists. Defaults will be loaded.");
        }
    }
}
