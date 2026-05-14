package com.acms.platform.ciam.client;

import org.apache.http.client.HttpClient;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.BufferingClientHttpRequestFactory;
import org.springframework.http.client.ClientHttpRequestFactory;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.security.oauth2.client.token.grant.password.ResourceOwnerPasswordResourceDetails;
import org.springframework.web.client.RestTemplate;

@Configuration
@EnableConfigurationProperties({CiamProperties.class})
public class CiamConfig {

    private final CiamProperties properties;

    public CiamConfig(CiamProperties properties) {
        this.properties = properties;
    }

    @Bean(name = "ciamRestTemplate")
    @ConditionalOnMissingBean(name = "ciamRestTemplate")
    public RestTemplate ciamRestTemplate(
            @Qualifier("LoggingClientHttpRequestInterceptor") ClientHttpRequestInterceptor loggingInterceptor,
            @Qualifier("ciamHttpClient") HttpClient httpClient) {

        RestTemplate template = new RestTemplate();
        ClientHttpRequestFactory requestFactory = new HttpComponentsClientHttpRequestFactory(httpClient);
        template.setRequestFactory(new BufferingClientHttpRequestFactory(requestFactory));
        template.getInterceptors().add(loggingInterceptor);
        return template;
    }

    @Bean(name = "ciamUriBuilder")
    @ConditionalOnMissingBean(name = "ciamUriBuilder")
    CiamUriBuilder ciamUriBuilder() {
        return new CiamUriBuilder(properties);
    }

    private ResourceOwnerPasswordResourceDetails createClientCredentialsResourceDetails() {
        ResourceOwnerPasswordResourceDetails resource = new ResourceOwnerPasswordResourceDetails();
        resource.setAccessTokenUri(properties.getAuthURL());
        resource.setClientId(properties.getClientId());
        resource.setClientSecret(properties.getClientSecret());
        resource.setUsername(properties.getUsername());
        resource.setPassword(properties.getPassword());
        resource.setScope(properties.getScope());
        return resource;
    }
}