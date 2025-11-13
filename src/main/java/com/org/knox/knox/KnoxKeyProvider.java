package com.org.knox.knox;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;

/**
 * Loads RSA key material from a Keys.json file and exposes the private key and key identifier.
 */
@Component
public class KnoxKeyProvider {

    private final KnoxProperties properties;
    private final ObjectMapper objectMapper;

    private volatile PrivateKey privateKey; // lazy-loaded
    private volatile String keyId;
    private volatile String publicKeyBase64Clean; // from Keys.json 'Public' field (cleaned)

    public KnoxKeyProvider(KnoxProperties properties) {
        this.properties = properties;
        this.objectMapper = new ObjectMapper();
    }

    public synchronized void loadIfNecessary() {
        if (privateKey != null && keyId != null) {
            return;
        }
        String path = properties.getKeys();
        if (path == null || path.isBlank()) {
            throw new IllegalStateException("knox.keys.json-path is not configured");
        }
        // Normalize common prefixes and separators so both filesystem and classpath lookups work.
        String normalizedPath = path.trim();
        if (normalizedPath.startsWith("classpath:")) {
            normalizedPath = normalizedPath.substring("classpath:".length());
            if (normalizedPath.startsWith("/")) {
                normalizedPath = normalizedPath.substring(1);
            }
        }
        normalizedPath = normalizedPath.replace('\\', '/');

        File file = new File(normalizedPath);
        byte[] jsonBytes;
        try {
            if (file.exists()) {
                jsonBytes = Files.readAllBytes(file.toPath());
            } else {
                // Fallback to classpath resource; try a few common variants
                org.springframework.core.io.ClassPathResource cpr = new org.springframework.core.io.ClassPathResource(normalizedPath);
                if (!cpr.exists()) {
                    String alt = normalizedPath;
                    if (alt.startsWith("resources/")) alt = alt.substring("resources/".length());
                    if (alt.startsWith("/")) alt = alt.substring(1);
                    cpr = new org.springframework.core.io.ClassPathResource(alt);
                }
                if (!cpr.exists()) {
                    throw new IllegalStateException("Keys.json not found at file path or classpath: " + path);
                }
                try (java.io.InputStream is = cpr.getInputStream()) {
                    jsonBytes = is.readAllBytes();
                }
            }
            KnoxKeys keys = objectMapper.readValue(jsonBytes, KnoxKeys.class);

            if (keys.getPrivateKeyBase64() == null || keys.getPrivateKeyBase64().isBlank()) {
                throw new IllegalStateException("Keys.json missing 'Private'");
            }
            if (keys.getIdentifier() == null || keys.getIdentifier().isBlank()) {
                throw new IllegalStateException("Keys.json missing 'Identifier'");
            }

            byte[] privateDer = Base64.getDecoder().decode(clean(keys.getPrivateKeyBase64()));
            PKCS8EncodedKeySpec pkcs8 = new PKCS8EncodedKeySpec(privateDer);
            KeyFactory kf = KeyFactory.getInstance("RSA");
            this.privateKey = kf.generatePrivate(pkcs8);
            this.keyId = keys.getIdentifier();

            // Optional: validate and store public key clean base64 if provided
            if (keys.getPublicKeyBase64() != null && !keys.getPublicKeyBase64().isBlank()) {
                try {
                    String cleaned = clean(keys.getPublicKeyBase64());
                    byte[] publicDer = Base64.getDecoder().decode(cleaned);
                    X509EncodedKeySpec x509 = new X509EncodedKeySpec(publicDer);
                    kf.generatePublic(x509);
                    this.publicKeyBase64Clean = cleaned; // keep for PEM export
                } catch (Exception ignored) {
                    // Ignore public key parse errors in dev; we only need private for signing
                }
            }
        } catch (IOException e) {
            throw new IllegalStateException("Failed to read Keys.json: " + e.getMessage(), e);
        } catch (Exception e) {
            throw new IllegalStateException("Failed to parse Keys.json RSA private key: " + e.getMessage(), e);
        }
    }

    public PrivateKey getPrivateKey() {
        loadIfNecessary();
        return privateKey;
    }

    public String getKeyId() {
        loadIfNecessary();
        return keyId;
    }

    /**
     * Returns the public key in PEM format (-----BEGIN PUBLIC KEY----- ... -----END PUBLIC KEY-----)
     * or null if not present in Keys.json.
     */
    public String getPublicKeyPem() {
        loadIfNecessary();
        if (publicKeyBase64Clean == null || publicKeyBase64Clean.isBlank()) return null;
        return toPem("PUBLIC KEY", publicKeyBase64Clean);
    }

    private static String toPem(String type, String base64) {
        StringBuilder sb = new StringBuilder();
        sb.append("-----BEGIN ").append(type).append("-----\n");
        int idx = 0;
        while (idx < base64.length()) {
            int end = Math.min(idx + 64, base64.length());
            sb.append(base64, idx, end).append("\n");
            idx = end;
        }
        sb.append("-----END ").append(type).append("-----\n");
        return sb.toString();
    }

    private static String clean(String s) {
        // Remove PEM header/footer if present and any whitespace
        return s
                .replace("-----BEGIN PRIVATE KEY-----", "")
                .replace("-----END PRIVATE KEY-----", "")
                .replace("-----BEGIN PUBLIC KEY-----", "")
                .replace("-----END PUBLIC KEY-----", "")
                .replaceAll("\\s", "");
    }
}
