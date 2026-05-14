package com.acms.platform.ciam.client;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "httpclient.ciam")
public class CiamHttpClientProperties {
    private int connectionRequestTimeoutInMs = 10_000;
    private int connectTimeoutInMs = 5_000;
    private int socketTimeoutInMs = 20_000;

    public int getConnectionRequestTimeoutInMs() { return connectionRequestTimeoutInMs; }

    public CiamHttpClientProperties setConnectionRequestTimeoutInMs(Integer connectionRequestTimeoutInMs) {
        this.connectionRequestTimeoutInMs = connectionRequestTimeoutInMs;
        return this;
    }

    public int getConnectTimeoutInMs() { return connectTimeoutInMs; }

    public CiamHttpClientProperties setConnectTimeoutInMs(Integer connectTimeoutInMs) {
        this.connectTimeoutInMs = connectTimeoutInMs;
        return this;
    }

    public int getSocketTimeoutInMs() { return socketTimeoutInMs; }

    public CiamHttpClientProperties setSocketTimeoutInMs(Integer socketTimeoutInMs) {
        this.socketTimeoutInMs = socketTimeoutInMs;
        return this;
    }
}