package com.org.knox.knox;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * Builds the required authentication and context headers for Knox requests.
 * Header names and inclusion of reseller/customer IDs are property-driven.
 */
@Component
public class KnoxAuthHeadersFactory {

    private final KnoxProperties properties;
    private final KnoxSigner signer;
    private final KnoxKeyProvider keyProvider;

    public KnoxAuthHeadersFactory(KnoxProperties properties, KnoxSigner signer, KnoxKeyProvider keyProvider) {
        this.properties = properties;
        this.signer = signer;
        this.keyProvider = keyProvider;
    }

    /**
     * Create headers for an outbound request.
     * Currently we sign a default payload including the client identifier and iat.
     */
    public HttpHeaders create() {
        HttpHeaders headers = new HttpHeaders();
        headers.setAccept(java.util.List.of(MediaType.APPLICATION_JSON));
        headers.setContentType(MediaType.APPLICATION_JSON);

        // Client identifier
        String clientIdHeader = properties.getHeaders().getClientId();
        if (clientIdHeader != null && !clientIdHeader.isBlank()) {
            headers.add(clientIdHeader, properties.getClientIdentifier());
        }

        // Signature
        Map<String, Object> payload = signer.defaultPayload(properties.getClientIdentifier());
        String jws = signer.sign(payload);
        String sigHeader = properties.getHeaders().getSignature();
        if (sigHeader != null && !sigHeader.isBlank()) {
            headers.add(sigHeader, jws);
        }

        // Optional key id header (kid is already in JOSE header, but allow explicit header if required)
        String keyIdHeader = properties.getHeaders().getKeyId();
        if (keyIdHeader != null && !keyIdHeader.isBlank()) {
            headers.add(keyIdHeader, keyProvider.getKeyId());
        }

        // Optional reseller/customer IDs
        if (properties.getResellerId() != null && !properties.getResellerId().isBlank()) {
            String h = properties.getHeaders().getResellerId();
            if (h != null && !h.isBlank()) headers.add(h, properties.getResellerId());
        }
        if (properties.getCustomerId() != null && !properties.getCustomerId().isBlank()) {
            String h = properties.getHeaders().getCustomerId();
            if (h != null && !h.isBlank()) headers.add(h, properties.getCustomerId());
        }

        return headers;
    }
}
