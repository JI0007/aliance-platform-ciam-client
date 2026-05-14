# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

This is a **Spring Boot auto-configuration library** (`aliance-platform-ciam-client`) that provides CIAM (Customer Identity and Access Management) client integration for downstream Spring Boot applications. It is likely a module in a larger Maven/Gradle multi-module project — no standalone build file (pom.xml/build.gradle) is present in this directory.

All source files live at the root level under the implicit package `com.acms.platform.ciam.client`.

## Architecture

The library exposes three Spring Boot `@Configuration` classes and one utility class:

| Class | Purpose |
|---|---|
| `CiamConfig` | Top-level config; defines `ciamRestTemplate` and `ciamUriBuilder` beans |
| `CiamHttpClientConfig` | Configures the underlying Apache HttpClient with SSL/TLS and connection pooling |
| `CiamProperties` | `@ConfigurationProperties(prefix="ciam")` — base URL, API key, OAuth2 credentials, keystore |
| `CiamHttpClientProperties` | `@ConfigurationProperties(prefix="httpclient.ciam")` — request/connect/socket timeouts |
| `CiamHttpConnectionPoolProperties` | `@ConfigurationProperties(prefix="httppool.ciam")` — pool size, TTL, inactivity validation |
| `CiamUriBuilder` | Thin helper; returns a `UriComponentsBuilder` seeded from `CiamProperties.baseUrl` |
| `KeyStoreBuilder` | Loads a JKS keystore from Base64-encoded config — currently unused (trust-all SSL is active) |

### Key design decisions

- `@ConditionalOnMissingBean` on all beans — consumers can override any bean.
- SSL validation is **disabled** (`trustAll` strategy in `CiamHttpClientConfig`). `KeyStoreBuilder` / proper trust chain is implemented but commented out.
- The `ciamRestTemplate` bean adds a `LoggingClientHttpRequestInterceptor` (expected to be provided by the host application, qualified as `"loggingClientHttpRequestInterceptor"`).
- User-Agent is formatted using `spring.application.name` + `CF_INSTANCE_INDEX` (Cloud Foundry).

### Configuration properties reference

```yaml
ciam:
  baseUrl:
  apiKey:
  clientId:
  clientSecret:
  username:
  password:
  scope:
  authURL:
  keyStoreContent:   # Base64-encoded JKS
  keyStorePassword:
  trustStoreContent: # Base64-encoded JKS
  trustStorePassword:

httpclient.ciam:
  connectionRequestTimeoutInMs: 10000  # default
  connectTimeoutInMs: 5000             # default
  socketTimeoutInMs: 20000             # default

httppool.ciam:
  maxPerRoute: 100                     # default
  maxTotal: 100                        # default
  connectionTimeToLiveInMs: 180000     # default (3 min)
  validateAfterInactivityInMs:         # optional
```

## SSL / Security

`CiamHttpClientConfig` currently uses a trust-all `SSLContext` — intentional for development but must be replaced with proper certificate validation before production use. `KeyStoreBuilder.loadKeyStore()` is the prepared replacement path.
