package com.acms.platform.ciam.client;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "httppool.ciam")
public class CiamHttpConnectionPoolProperties {

    private int maxPerRoute = 100;
    private int maxTotal = 100;
    private long connectionTimeToLiveInMs = 180_000;
    private Integer validateAfterInactivityInMs;

    public int getMaxPerRoute() { return maxPerRoute; }

    public void setMaxPerRoute(Integer maxPerRoute) { this.maxPerRoute = maxPerRoute; }

    public int getMaxTotal() { return maxTotal; }

    public void setMaxTotal(Integer maxTotal) { this.maxTotal = maxTotal; }

    public long getConnectionTimeToLiveInMs() { return connectionTimeToLiveInMs; }

    public void setConnectionTimeToLiveInMs(Long connectionTimeToLiveInMs) {
        this.connectionTimeToLiveInMs = connectionTimeToLiveInMs;
    }

    public Integer getValidateAfterInactivityInMs() { return validateAfterInactivityInMs; }

    public void setValidateAfterInactivityInMs(Integer validateAfterInactivityInMs) {
        this.validateAfterInactivityInMs = validateAfterInactivityInMs;
    }
}