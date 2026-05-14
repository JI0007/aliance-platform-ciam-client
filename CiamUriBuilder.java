package com.acms.platform.ciam.client;

import org.springframework.web.util.UriComponentsBuilder;

public class CiamUriBuilder {

    private final CiamProperties properties;

    public CiamUriBuilder(CiamProperties properties) {
        this.properties = properties;
    }

    public UriComponentsBuilder init() {
        return UriComponentsBuilder.fromUriString(properties.getBaseUrl());
    }
}