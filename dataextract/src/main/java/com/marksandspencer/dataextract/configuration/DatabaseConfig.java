package com.marksandspencer.dataextract.configuration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

import javax.annotation.PostConstruct;
import javax.validation.constraints.NotNull;

@Configuration("DatabaseConfig")
public class DatabaseConfig {

    @Value("${spring.data.mongodb.host}")
    private String host;

    @NotNull
    @Value("${spring.data.mongodb.database}")
    private String database;

    @Value("${spring.data.mongodb.protocol:}")
    private String protocol;

    @Value("${spring.data.mongodb.username:}")
    private String username;

    @Value("${spring.data.mongodb.password:}")
    private String password;

    @Value("${spring.data.mongodb.replicaset:}")
    private String replicaSet;

    @Value("${spring.data.mongodb.authentication-database")
    private String authentication;

    @Value("${spring.data.mongodb.collectionName}")
    private String collectionName;

    private String uri;

    @Value("${spring.data.mongodb.customClusterUrl:#{null}}")
    private String clusterUrl;

    @PostConstruct
    public void setMongoUri()  {
        if (host.startsWith("localhost")) {
            this.uri = "mongodb://" + getHost();
        } else {
            this.uri = "mongodb+srv://" + getUsername() + ":" + getPassword() + "@" + getHost() + "/?replicaSet=" + getReplicaSet();

        }
    }

    public String getProtocol() {
        return protocol;
    }

    public void setProtocol(final String protocol) {
        this.protocol = protocol;
    }

    public String getHost() {
        return host;
    }

    public void setHost(final String host) {
        this.host = host;
    }

    public String getDatabase() {
        return database;
    }

    public void setDatabase(final String database) {
        this.database = database;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(final String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(final String password) {
        this.password = password;
    }

    public String getUri() {
        return this.uri;
    }

    public void setUri(final String uri) {
        this.uri = uri;
    }

    public String getReplicaSet() {
        return replicaSet;
    }

    public void setReplicaSet(final String replicaSet) {
        this.replicaSet = replicaSet;
    }

    public String getCollectionName() {
        return collectionName;
    }

    public void setCollectionName(String collectionName) {
        this.collectionName = collectionName;
    }

    public String getClusterUrl() {
        return clusterUrl;
    }
}
