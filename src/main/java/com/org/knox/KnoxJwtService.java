package com.org.knox;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import java.security.PrivateKey;
import java.time.Instant;
import java.util.Date;
import java.util.UUID;

public class KnoxJwtService {

    private final String clientId;
    private final String audienceUrl;
    private final PrivateKey privateKey;

    public KnoxJwtService(String clientId, String audienceUrl, PrivateKey privateKey) {
        this.clientId = clientId;
        this.audienceUrl = audienceUrl;
        this.privateKey = privateKey;
    }

    public String generateClientIdentifierJwt() {
        Instant now = Instant.now();
        Instant expiry = now.plusSeconds(600); // valid 10 minutes

        return Jwts.builder()
                .claim("client_id", clientId)
                .setIssuer(clientId)
                .setAudience(audienceUrl)
                .setId(UUID.randomUUID().toString()) // unique jti each time
                .setIssuedAt(Date.from(now))
                .setExpiration(Date.from(expiry))
                .signWith(privateKey, SignatureAlgorithm.RS256)
                .compact();
    }
}
