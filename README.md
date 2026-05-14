# aliance-platform-ciam-client

A Spring Boot auto-configuration library that provides CIAM (Customer Identity and Access Management)
client integration for downstream Spring Boot applications.

## Overview

This library auto-configures an Apache HttpClient-backed `RestTemplate` and a URI builder for
communicating with a CIAM service. Downstream applications simply declare the dependency — all
necessary beans are registered automatically via Spring Boot's auto-configuration mechanism.

All beans are annotated with `@ConditionalOnMissingBean`, so any bean can be overridden by the
consuming application.

## Requirements

- Java 8+
- Spring Boot 2.x

## Configuration Properties

### `ciam.*` — Core settings

| Property | Required | Description |
|---|---|---|
| `ciam.baseUrl` | Yes | Base URL of the CIAM service |
| `ciam.apiKey` | No | API key for the CIAM service |
| `ciam.clientId` | No | OAuth2 client ID |
| `ciam.clientSecret` | No | OAuth2 client secret |
| `ciam.username` | No | Username for password-grant OAuth2 |
| `ciam.password` | No | Password for password-grant OAuth2 |
| `ciam.scope` | No | OAuth2 scopes (list) |
| `ciam.authURL` | No | OAuth2 token endpoint URL |
| `ciam.trustStoreContent` | No | Base64-encoded JKS trust store |
| `ciam.trustStorePassword` | No | Trust store password (default: `password`) |
| `ciam.trustStorePath` | No | Classpath/file path to trust store JKS (default: `classpath:stores/truststore.jks`) |
| `ciam.keyStoreContent` | No | Base64-encoded JKS key store (for mutual TLS) |
| `ciam.keyStorePassword` | No | Key store password (default: `password`) |

### `httpclient.ciam.*` — HTTP timeouts

| Property | Default | Description |
|---|---|---|
| `httpclient.ciam.connectionRequestTimeoutInMs` | `10000` | Timeout to acquire a connection from the pool (ms) |
| `httpclient.ciam.connectTimeoutInMs` | `5000` | TCP connection timeout (ms) |
| `httpclient.ciam.socketTimeoutInMs` | `20000` | Socket read timeout (ms) |

### `httppool.ciam.*` — Connection pool

| Property | Default | Description |
|---|---|---|
| `httppool.ciam.maxPerRoute` | `100` | Max connections per route |
| `httppool.ciam.maxTotal` | `100` | Max total connections |
| `httppool.ciam.connectionTimeToLiveInMs` | `180000` | Connection TTL in ms (3 min) |
| `httppool.ciam.validateAfterInactivityInMs` | — | Validate connection after inactivity period (ms) |

## Usage

Inject the auto-configured beans into your service:

```java
@Service
public class CiamService {

    private final RestTemplate ciamRestTemplate;
    private final CiamUriBuilder ciamUriBuilder;

    public CiamService(
            @Qualifier("ciamRestTemplate") RestTemplate ciamRestTemplate,
            CiamUriBuilder ciamUriBuilder) {
        this.ciamRestTemplate = ciamRestTemplate;
        this.ciamUriBuilder = ciamUriBuilder;
    }

    public SomeResponse fetchUser(String userId) {
        URI uri = ciamUriBuilder.builder()
                .pathSegment("users", userId)
                .build()
                .toUri();
        return ciamRestTemplate.getForObject(uri, SomeResponse.class);
    }
}
```

### Overriding a bean

Any bean can be replaced by declaring your own:

```java
@Bean
public RestTemplate ciamRestTemplate(HttpClient ciamHttpClient) {
    // custom implementation
}
```

## SSL Configuration

### Production

Provide a trust store via one of the following (in order of precedence):

1. **`ciam.trustStoreContent`** — Base64-encoded JKS supplied through application config
2. **`ciam.trustStorePath`** — File or classpath path to a JKS file
3. JVM default trust material (used when neither of the above is configured)

For mutual TLS, additionally set `ciam.keyStoreContent` and `ciam.keyStorePassword`.

```yaml
ciam:
  baseUrl: https://ciam.example.com
  trustStoreContent: <Base64-encoded JKS>
  trustStorePassword: changeit
  # Mutual TLS (optional)
  keyStoreContent: <Base64-encoded JKS>
  keyStorePassword: changeit
```

## Logging

The `ciamRestTemplate` bean expects a `LoggingClientHttpRequestInterceptor` bean (qualified as
`"loggingClientHttpRequestInterceptor"`) to be present in the application context. This interceptor
must be provided by the consuming application.

## User-Agent

Requests are sent with a User-Agent header formatted as:

```
{spring.application.name}.{CF_INSTANCE_INDEX}
```

This follows Cloud Foundry conventions. `CF_INSTANCE_INDEX` defaults to `0` if not set.
