package com.marksandspencer.stack.configuration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

import javax.annotation.PostConstruct;

@Configuration("DatabaseConfig")
public class DatabaseConfig {

    @Value("${spring.data.mongodb.host}")
    private String host;

    @Value("${spring.data.mongodb.database}")
    private String database;

    @Value("${spring.data.mongodb.username}")
    private String username;

    @Value("${spring.data.mongodb.password}")
    private String password;

    @Value("${spring.data.mongodb.replicaSet}")
    private String replicaSet;

    @Value("${spring.data.mongodb.maxConnectionIdleTimeInMs}")
    private long maxConnectionIdleTimeInMs;

    @Value("${security.azureConn:false}")
    private boolean azureConn;

    private String uri;

    @PostConstruct
    public void generateMongoUri() {
        if (this.host.contains("localhost")) {
            this.uri = "mongodb://" + getHost();
        } else {
            this.uri = "mongodb+srv://"
                    + getUsername() + ":"
                    + getPassword() + "@"
                    + getHost() + "/?replicaSet="
                    + getReplicaSet();
        }
    }

    public String getHost() {
        return host;
    }

    public void setHost(String host) {
        this.host = host;
    }

    public String getDatabase() {
        return database;
    }

    public void setDatabase(String database) {
        this.database = database;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getReplicaSet() {
        return replicaSet;
    }

    public void setReplicaSet(String replicaSet) {
        this.replicaSet = replicaSet;
    }

    public long getMaxConnectionIdleTimeInMs() {
        return maxConnectionIdleTimeInMs;
    }

    public void setMaxConnectionIdleTimeInMs(long maxConnectionIdleTimeInMs) {
        this.maxConnectionIdleTimeInMs = maxConnectionIdleTimeInMs;
    }

    public boolean isAzureConn() {
        return azureConn;
    }

    public void setAzureConn(boolean azureConn) {
        this.azureConn = azureConn;
    }

    public String getUri() {
        return uri;
    }

    public void setUri(String uri) {
        this.uri = uri;
    }
}
