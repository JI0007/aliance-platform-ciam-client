package com.acms.platform.ciam.client;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

@ConfigurationProperties(prefix = "ciam")
public class CiamProperties {

    private String baseUrl;
    private String apiKey;
    private String clientId;
    private String clientSecret;
    private String username;
    private String password;
    private List<String> scope;
    private String authURL;
    private String keyStoreContent;
    private String keyStorePassword = "password";
    private String trustStoreContent;
    private String trustStorePassword = "password";

    public String getBaseUrl() {
        return baseUrl;
    }

    public void setBaseUrl(String baseUrl) { this.baseUrl = baseUrl; }

    public String getApiKey() { return apiKey; }

    public void setApiKey(String apiKey) { this.apiKey = apiKey; }

    public String getClientId() { return clientId; }

    public void setClientId(String clientId) { this.clientId = clientId; }

    public String getUsername() { return username; }

    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }

    public void setPassword(String password) { this.password = password; }

    public List<String> getScope() { return scope; }

    public void setScope(List<String> scope) { this.scope = scope; }

    public String getClientSecret() { return clientSecret; }

    public void setClientSecret(String clientSecret) { this.clientSecret = clientSecret; }

    public String getAuthURL() { return authURL; }

    public CiamProperties setAuthURL(String authURL) {
        this.authURL = authURL;
        return this;
    }

    public String getKeyStoreContent() { return keyStoreContent; }

    public void setKeyStoreContent(String keyStoreContent) { this.keyStoreContent = keyStoreContent; }

    public String getKeyStorePassword() { return keyStorePassword; }

    public void setKeyStorePassword(String keyStorePassword) { this.keyStorePassword = keyStorePassword; }

    public String getTrustStoreContent() { return trustStoreContent; }

    public void setTrustStoreContent(String trustStoreContent) { this.trustStoreContent = trustStoreContent; }

    public String getTrustStorePassword() { return trustStorePassword; }

    public void setTrustStorePassword(String trustStorePassword) { this.trustStorePassword = trustStorePassword; }
}