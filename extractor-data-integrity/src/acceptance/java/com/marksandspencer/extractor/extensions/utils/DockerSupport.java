package com.marksandspencer.extractor.extensions.utils;

import com.github.dockerjava.api.DockerClient;
import com.github.dockerjava.core.DefaultDockerClientConfig;
import com.github.dockerjava.core.DockerClientConfig;
import com.github.dockerjava.core.DockerClientImpl;
import com.github.dockerjava.core.SSLConfig;
import com.github.dockerjava.httpclient5.ApacheDockerHttpClient;
import com.github.dockerjava.transport.DockerHttpClient;
import com.marksandspencer.test.utils.extensions.utils.SimpleSslConfig;

import java.net.Inet4Address;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.UnknownHostException;
import java.time.Duration;

import static com.github.dockerjava.core.DefaultDockerClientConfig.createDefaultConfigBuilder;
import static java.lang.Integer.parseInt;
import static java.lang.System.getProperty;
import static org.apache.commons.lang3.StringUtils.trim;

public class DockerSupport {

    private static final String DOCKER_SUPPORT_KEY_ENV_VAR = "DOCKER_SUPPORT_KEY";

    private static final String DOCKER_SUPPORT_CERT_ENV_VAR = "DOCKER_SUPPORT_CERT";

    private static final String DOCKER_SUPPORT_CA_ENV_VAR = "DOCKER_SUPPORT_CA";

    private static final String ALTERNATE_DOCKER_HOST_ENV_VAR = "ALTERNATE_DOCKER_HOST";

    public static String lookupContainerHost(DockerClient dockerClient) {
        if (dockerHostEnvVarSet()) {
            try {
                return new URI(System.getenv(ALTERNATE_DOCKER_HOST_ENV_VAR)).getHost();
            } catch (URISyntaxException e) {
                throw new IllegalStateException("Malformed ALTERNATE_DOCKER_HOST URL: "
                        + System.getenv(ALTERNATE_DOCKER_HOST_ENV_VAR));
            }
        } else if (runningOnMac()) {
            try {
                return Inet4Address.getLocalHost().getHostAddress();
            } catch (UnknownHostException e) {
                throw new IllegalStateException(e.getMessage(), e);
            }
        } else {
            String networkId = dockerClient.listNetworksCmd().withNameFilter("bridge").exec().get(0)
                    .getId();
            return dockerClient.inspectNetworkCmd().withNetworkId(networkId).exec()
                    .getIpam().getConfig().get(0).getGateway();
        }
    }

    public static DockerClient configureDockerClient() {
        DefaultDockerClientConfig.Builder dockerClientConfigBuilder = createDefaultConfigBuilder()
                .withDockerHost(lookupDockerHost());

        if (sslEnvVarsSet()) {
            dockerClientConfigBuilder
                    .withCustomSslConfig(new SimpleSslConfig(lookupKeyEnvVar(), lookupCertEnvVar(), lookupCaEnvVar()));
        }
        DockerClientConfig dockerClientConfig = dockerClientConfigBuilder.build();
        int maxConnections;
        int connectionTimeout;
        int responseTimeout;
        try {
            maxConnections = parseInt(trim(getProperty("dockerJava.http.maxConnection", "100")));
            connectionTimeout = parseInt(trim(getProperty("dockerJava.http.connectionTimeout", "30")));
            responseTimeout =  parseInt(trim(getProperty("dockerJava.http.responseTimeout", "45")));
        } catch (NumberFormatException nfe) {
            throw new IllegalArgumentException("'dockerJava.http' configurations should be valid numbers", nfe);
        }
        DockerHttpClient httpClient = new ApacheDockerHttpClient.Builder()
                .dockerHost(dockerClientConfig.getDockerHost())
                .sslConfig(dockerClientConfig.getSSLConfig())
                .maxConnections(maxConnections)
                .connectionTimeout(Duration.ofSeconds(connectionTimeout))
                .responseTimeout(Duration.ofSeconds(responseTimeout))
                .build();

        return DockerClientImpl.getInstance(dockerClientConfig, httpClient);
    }

    private static boolean runningOnMac() {
        return getProperty("os.name").toLowerCase().contains("mac");
    }

    private static boolean dockerHostEnvVarSet() {
        return System.getenv().containsKey(ALTERNATE_DOCKER_HOST_ENV_VAR);
    }

    private static String lookupDockerHost() {
        return dockerHostEnvVarSet()
                ? System.getenv(ALTERNATE_DOCKER_HOST_ENV_VAR) : "unix:///var/run/docker.sock";
    }

    private static boolean sslEnvVarsSet() {
        return System.getenv().containsKey(DOCKER_SUPPORT_KEY_ENV_VAR)
                || System.getenv().containsKey(DOCKER_SUPPORT_CERT_ENV_VAR)
                || System.getenv().containsKey(DOCKER_SUPPORT_CA_ENV_VAR);
    }

    private static String lookupCaEnvVar() {
        return lookupEnvVar(DOCKER_SUPPORT_CA_ENV_VAR);
    }

    private static String lookupCertEnvVar() {
        return lookupEnvVar(DOCKER_SUPPORT_CERT_ENV_VAR);
    }

    private static String lookupKeyEnvVar() {
        return lookupEnvVar(DOCKER_SUPPORT_KEY_ENV_VAR);
    }

    private static String lookupEnvVar(String envVarKey) {
        if (!System.getenv().containsKey(envVarKey)) {
            throw new IllegalStateException("Expected " + envVarKey + " env var to be set.");
        }
        return System.getenv(envVarKey);
    }

    private DockerSupport() {
    }



}
