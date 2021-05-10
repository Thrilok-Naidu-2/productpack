package com.marksandspencer.pack.configuration;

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

    @Value("${spring.data.mongodb.maxConnectionIdleTimeInMs}")
    private long maxConnectionIdleTimeInMs;

    @Value("${security.azureConn:false}")
    boolean azureConn;

    private String uri;

    @PostConstruct
    public void setMongoUri() throws Exception {
        if (host.startsWith("localhost")) {
            this.uri = "mongodb://" + getHost();
        } else {
            this.uri = "mongodb+srv://" + getUsername() + ":" + getPassword() + "@" + getHost() + "/?replicaSet=" + getReplicaSet();

        }
    }

    public String getHost() {
        return host;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    public String getUri() {
        return this.uri;
    }

    public String getReplicaSet() {
        return replicaSet;
    }

    public long getMaxConnectionIdleTimeInMs() {
        return maxConnectionIdleTimeInMs;
    }

    public boolean isAzureConn() {
        return azureConn;
    }
}
