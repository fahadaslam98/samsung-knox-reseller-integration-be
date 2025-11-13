package com.org.knox.knox;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import org.springframework.stereotype.Component;

import java.security.PrivateKey;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

/**
 * Produces a JWS (RS256) signature payload for Knox requests.
 * The exact payload shape can be adjusted later per API family; for now we
 * include the clientIdentifier and iat (issued-at) epoch seconds.
 */
@Component
public class KnoxSigner {

    private final KnoxKeyProvider keyProvider;
    private final KnoxProperties properties;

    public KnoxSigner(KnoxKeyProvider keyProvider, KnoxProperties properties) {
        this.keyProvider = keyProvider;
        this.properties = properties;
    }

    /**
     * Build a default payload for signing based on the client identifier.
     */
    public Map<String, Object> defaultPayload(String clientIdentifier) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("clientIdentifier", clientIdentifier);
        claims.put("iat", Instant.now().getEpochSecond());
        return claims;
    }

    /**
     * Sign the given claims as a compact JWS (RS256) with kid header set to Keys.json Identifier.
     */
    public String sign(Map<String, Object> claims) {
        PrivateKey privateKey = keyProvider.getPrivateKey();
        String kid = keyProvider.getKeyId();
        // Only RS256 supported at the moment per defaults
        return Jwts.builder()
                .setHeaderParam("kid", kid)
                .addClaims(claims)
                .signWith(privateKey, SignatureAlgorithm.RS256)
                .compact();
    }
}
