package com.acms.platform.ciam.client;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.security.KeyStore;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.security.cert.CertificateException;
import java.util.Base64;

public class KeyStoreBuilder {

    private static final Logger LOGGER = LoggerFactory.getLogger(KeyStoreBuilder.class);

    public KeyStore loadKeyStore(String keystoreContent, String keystorePassword) throws CertificateException, NoSuchAlgorithmException, KeyStoreException, IOException {
        try {
            byte[] keystoreByteArray = Base64.getDecoder().decode(keystoreContent);
            KeyStore keyStore = KeyStore.getInstance("JKS");
            keyStore.load(new ByteArrayInputStream(keystoreByteArray), keystorePassword.toCharArray());
            return keyStore;
        }
        catch (Exception e) {
            LOGGER.error("Unable to load keystore: {}", e.getMessage());
            throw e;
        }
    }
}