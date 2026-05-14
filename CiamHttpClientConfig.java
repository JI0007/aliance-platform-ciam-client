package com.acms.platform.ciam.client;

import org.apache.http.ssl.SSLContextBuilder;
import org.springframework.core.io.Resource;
import org.apache.http.client.HttpClient;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.config.Registry;
import org.apache.http.config.RegistryBuilder;
import org.apache.http.conn.HttpClientConnectionManager;
import org.apache.http.conn.socket.ConnectionSocketFactory;
import org.apache.http.conn.socket.PlainConnectionSocketFactory;
import org.apache.http.conn.ssl.SSLConnectionSocketFactory;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.impl.conn.PoolingHttpClientConnectionManager;
import org.apache.http.ssl.SSLContexts;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.net.ssl.SSLContext;
import java.io.IOException;
import java.io.InputStream;
import java.security.KeyStore;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.security.cert.CertificateException;
import java.util.concurrent.TimeUnit;

@Configuration
@EnableConfigurationProperties({CiamProperties.class, CiamHttpClientProperties.class, CiamHttpConnectionPoolProperties.class})
public class CiamHttpClientConfig {

    private static final Logger LOGGER = LoggerFactory.getLogger(CiamHttpClientConfig.class);

    private final CiamProperties properties;
    private final CiamHttpClientProperties httpClientProperties;
    private final CiamHttpConnectionPoolProperties poolProperties;

    private final Resource truststore;

    private final KeyStoreBuilder keyStoreBuilder;

    public CiamHttpClientConfig(CiamProperties properties,
                                CiamHttpClientProperties httpClientProperties,
                                CiamHttpConnectionPoolProperties poolProperties,
                                @Value("${ciam.trustStorePath:classpath:stores/truststore.jks}") Resource truststore) {
        this.properties = properties;
        this.httpClientProperties = httpClientProperties;
        this.poolProperties = poolProperties;
        this.truststore = truststore;
        this.keyStoreBuilder = new KeyStoreBuilder();
    }

    @Bean(name = "ciamHttpClient")
    @ConditionalOnMissingBean(name = "ciamHttpClient")
    public HttpClient httpClient(@Value("${cf.instance.index:0}") String instanceIndex,
                                 @Value("${spring.application.name:undefined}") String appName,
                                 @Qualifier("ciamSslConnectionSocketFactory") SSLConnectionSocketFactory ciamSslConnectionSocketFactory,
                                 @Qualifier("ciamHttpClientConnectionManager") HttpClientConnectionManager ciamHttpClientConnectionManager) {

        RequestConfig requestConfig = RequestConfig.custom()
                .setConnectionRequestTimeout(httpClientProperties.getConnectionRequestTimeoutInMs())
                .setConnectTimeout(httpClientProperties.getConnectTimeoutInMs())
                .setSocketTimeout(httpClientProperties.getSocketTimeoutInMs())
                .build();

        return HttpClients
                .custom()
                .setSSLSocketFactory(ciamSslConnectionSocketFactory)
                .setConnectionManager(ciamHttpClientConnectionManager)
                .setDefaultRequestConfig(requestConfig)
                .setUserAgent(formatUserAgentValue(appName, instanceIndex))
                .build();
    }

    @Bean(name = "ciamHttpClientConnectionManager")
    @ConditionalOnMissingBean(name = "ciamHttpClientConnectionManager")
    public HttpClientConnectionManager ciamHttpClientConnectionManager(
            @Qualifier("ciamSslConnectionSocketFactory") SSLConnectionSocketFactory sslSocketFactory
    ) {
        Registry<ConnectionSocketFactory> registry = RegistryBuilder.<ConnectionSocketFactory>create()
                .register("http", PlainConnectionSocketFactory.getSocketFactory())
                .register("https", sslSocketFactory)
                .build();

        PoolingHttpClientConnectionManager poolingHttpClientConnectionManager =
                new PoolingHttpClientConnectionManager(registry,
                        null,
                        null,
                        null,
                        poolProperties.getConnectionTimeToLiveInMs(),
                        TimeUnit.MILLISECONDS);

        poolingHttpClientConnectionManager.setDefaultMaxPerRoute(poolProperties.getMaxPerRoute());
        poolingHttpClientConnectionManager.setMaxTotal(poolProperties.getMaxTotal());
        if (poolProperties.getValidateAfterInactivityInMs() != null) {
            poolingHttpClientConnectionManager.setValidateAfterInactivity(poolProperties.getValidateAfterInactivityInMs());
        }

        return poolingHttpClientConnectionManager;
    }

    @Bean(name = "ciamSslConnectionSocketFactory")
    @ConditionalOnMissingBean(name = "ciamSslConnectionSocketFactory")
    public SSLConnectionSocketFactory ciamSslConnectionSocketFactory() {
        try {
            KeyStore trustStore = resolveTrustStore();
            KeyStore keyStore = resolveKeyStore();

            SSLContextBuilder sslContextBuilder = SSLContexts.custom()
                    .loadTrustMaterial(trustStore, null);

            if (keyStore != null) {
                String keyStorePassword = properties.getKeyStorePassword();
                sslContextBuilder.loadKeyMaterial(keyStore,
                        keyStorePassword != null ? keyStorePassword.toCharArray() : new char[0]);
            }

            SSLContext sslContext = sslContextBuilder.build();
            return new SSLConnectionSocketFactory(sslContext);
        } catch (Exception e) {
            throw new IllegalStateException("Error creating SSLConnectionSocketFactory", e);
        }
    }

    private KeyStore resolveTrustStore() throws CertificateException, NoSuchAlgorithmException, KeyStoreException, IOException {
        String content = properties.getTrustStoreContent();
        if (content != null && !content.isEmpty()) {
            LOGGER.info("Loading CIAM trust store from ciam.trustStoreContent");
            return keyStoreBuilder.loadKeyStore(content, properties.getTrustStorePassword());
        }
        if (truststore != null && truststore.exists()) {
            LOGGER.info("Loading CIAM trust store from {}", truststore);
            return loadKeyStore(truststore, properties.getTrustStorePassword().toCharArray());
        }
        LOGGER.warn("No CIAM trust store configured; using JVM default trust material");
        return null;
    }

    private KeyStore resolveKeyStore() throws CertificateException, NoSuchAlgorithmException, KeyStoreException, IOException {
        String content = properties.getKeyStoreContent();
        if (content != null && !content.isEmpty()) {
            LOGGER.info("Loading CIAM key store from ciam.keyStoreContent");
            return keyStoreBuilder.loadKeyStore(content, properties.getKeyStorePassword());
        }
        return null;
    }

    private static String formatUserAgentValue(String appName, String cfInstanceIndex) {
        return String.format("%s.%s", appName, cfInstanceIndex);
    }

    private static KeyStore loadKeyStore(Resource resource, char[] pwd) throws CertificateException, NoSuchAlgorithmException, KeyStoreException, IOException {
        KeyStore keyStore = KeyStore.getInstance("JKS");
        try (InputStream stream = resource.getInputStream()) {
            keyStore.load(stream, pwd);
            return keyStore;
        }
        catch (Exception e) {
            LOGGER.error("Unable to load store with resource.getURL().openStream(): {}", e.getMessage());
            throw e;
        }
    }
}