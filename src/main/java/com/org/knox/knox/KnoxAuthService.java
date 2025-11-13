package com.org.knox.knox;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.nimbusds.jose.JOSEObjectType;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.RSASSASigner;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import com.org.knox.KnoxJwtService;
import com.org.knox.PemUtils;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.http.HttpStatusCode;
import org.springframework.core.ParameterizedTypeReference;

import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.time.Instant;
import java.util.*;

/**
 * Implements Samsung Knox Cloud Authentication (Legacy) flow using AMS:
 * 1) Build a client-identifier JWT (RS256) with iss/sub=clientId, aud=<amsUrl>, iat/exp(+300s)
 * 2) POST {clientIdentifier, publicKey} to /ams/v1/users/accesstoken to receive accessToken
 * 3) Sign the accessToken again (RS256) to produce the value for x-knox-apitoken
 */
@Service
public class KnoxAuthService {

    private static final org.slf4j.Logger logger = org.slf4j.LoggerFactory.getLogger(KnoxAuthService.class);

    private final KnoxProperties props;
    private final KnoxKeyProvider keyProvider;
    private final RestClient amsClient;

    public KnoxAuthService(KnoxProperties props, RestClient.Builder builder, KnoxKeyProvider keyProvider) {
        this.props = props;
        this.keyProvider = keyProvider;
        // AMS base client (region-specific host)
        this.amsClient = builder
                .baseUrl(props.getAms().getBaseUrl())
                .build();
    }
    private static PrivateKey getPrivateKeyFromPem(String pem) throws Exception {
        String privateKeyPEM = pem
                .replace("-----BEGIN PRIVATE KEY-----", "")
                .replace("-----END PRIVATE KEY-----", "")
                .replaceAll("\\s", "");
        byte[] decoded = Base64.getDecoder().decode(privateKeyPEM);
        PKCS8EncodedKeySpec spec = new PKCS8EncodedKeySpec(decoded);
        KeyFactory kf = KeyFactory.getInstance("RSA");
        return kf.generatePrivate(spec);
    }


    public KnoxAuthResult test() throws Exception {
        // Load your JSON
        ObjectMapper mapper = new ObjectMapper();
        Map<String, Object> keys = mapper.readValue(new File("C://Upwork Clients//knox-integration//keys.json"), HashMap.class);

        String clientIdentifier = (String) keys.get("Identifier");
        String privateKeyPem = (String) keys.get("Private");

        // Convert PEM to PrivateKey
        PrivateKey privateKey = getPrivateKeyFromPem(privateKeyPem);

        // Build JWT header
        JWSHeader header = new JWSHeader.Builder(JWSAlgorithm.RS256)
                .type(JOSEObjectType.JWT)
                .build();

        // Build JWT claims
        Instant now = Instant.now();
        JWTClaimsSet claims = new JWTClaimsSet.Builder()
                .issuer(clientIdentifier)
                .subject(clientIdentifier)
                .claim("clientIdentifier", "your-client-identifier goes here")
                .issueTime(java.util.Date.from(now))
                .expirationTime(java.util.Date.from(now.plusSeconds(600))) // 10 minutes
                .jwtID(java.util.UUID.randomUUID().toString()) // Must be unique
                .build();

        // Sign the JWT
        SignedJWT signedJWT = new SignedJWT(header, claims);
        signedJWT.sign(new RSASSASigner(privateKey));

        String jwt = signedJWT.serialize();

        System.out.println("Generated Client Identifier JWT:");
        System.out.println(jwt);
        return  null;
    }

    /**
     * Orchestrates the full auth flow and returns the three artifacts.
     */
    public KnoxAuthResult authenticate() {
        String clientIdentifierJwt = generateClientIdentifierJWT();
        String accessToken;
        try {
            accessToken = requestAccessToken(clientIdentifierJwt);
        } catch (com.org.knox.knox.exception.KnoxExceptions.KnoxUpstreamException ex) {
            if (ex.getStatus() == 400) {
                // Retry once with a fresh client-identifier JWT to avoid API_KEY_NON_UNIQUE_JWTID (duplicate jti)
                if (logger.isDebugEnabled()) {
                    logger.debug("[Knox AMS] Received 400 from AMS. Retrying once with a fresh Client Identifier JWT (new jti)");
                }
                clientIdentifierJwt = generateClientIdentifierJWT();
                accessToken = requestAccessToken(clientIdentifierJwt);
            } else {
                throw ex;
            }
        }
        String signedAccessToken = signAccessToken(accessToken);
        long now = Instant.now().getEpochSecond();
        long exp = now + 300; // we used +300s for the clientIdentifierJWT
        KnoxAuthResult result = new KnoxAuthResult();
        result.setClientIdentifierJwt(clientIdentifierJwt);
        result.setAccessToken(accessToken);
        result.setSignedAccessToken(signedAccessToken);
        result.setIssuedAtEpochSeconds(now);
        result.setExpiresAtEpochSeconds(exp);
        return result;
    }

    /**
     * STEP 1 – Generate Client Identifier JWT (RS256)
     */
    public String generateClientIdentifierJWT() {
        PrivateKey privateKey = keyProvider.getPrivateKey();
        String clientId = resolveClientId();
        // Normalize audience: <base-url><path> with a single slash between
        String base = props.getAms().getBaseUrl();
        String path = props.getAms().getAccessTokenPath();
        if (path == null || path.isBlank()) {
            path = "/ams/v1/users/accesstoken"; // default legacy path
        }
        if (!path.startsWith("/")) path = "/" + path;
        if (base.endsWith("/")) base = base.substring(0, base.length() - 1);
        String aud = base + path;

        Instant now = Instant.now();
        Date iat = Date.from(now);
        Date nbf = iat;
        Date exp = Date.from(now.plusSeconds(300));

        // Build a highly unique jti to avoid AMS duplicate detection
        String jti = UUID.randomUUID() + "-" + now.toEpochMilli();

        String token = Jwts.builder()
//                .setHeaderParam("kid", keyProvider.getKeyId())
                .setIssuer(clientId)
                .setSubject(clientId)
                .setAudience(aud)
                .setIssuedAt(iat)
                .setNotBefore(nbf)
                .setExpiration(exp)
                .setId(jti)
                .signWith(privateKey, SignatureAlgorithm.RS256)
                .compact();

        if (logger.isDebugEnabled()) {
            logger.debug("[Knox AMS] Generated client-identifier JWT with jti={} aud={}", jti, aud);
        }
        return token;
    }

    /**
     * STEP 2 – POST to AMS to obtain accessToken
     */
    public String requestAccessToken(String clientIdentifierJwt) {
        String publicKeyPem = keyProvider.getPublicKeyPem();
        if (publicKeyPem == null || publicKeyPem.isBlank()) {
            throw new IllegalStateException("Public key not available in Keys.json (field 'Public')");
        }
        Map<String, String> payload = new HashMap<>();
        payload.put("clientIdentifier", clientIdentifierJwt);
        payload.put("publicKey", publicKeyPem);

        String url = props.getAms().getBaseUrl() + props.getAms().getAccessTokenPath();

        Map<String, Object> response = amsClient.post()
                .uri(URI.create(url))
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .body(payload)
                .retrieve()
                .onStatus(HttpStatusCode::isError, (req, res) ->
                        new com.org.knox.knox.exception.KnoxExceptions.KnoxUpstreamException(
                                res.getStatusCode().value(), "AMS upstream error: " + res.getStatusCode()
                        ))
                .body(new ParameterizedTypeReference<Map<String, Object>>() {})
                ;
        Object token = response != null ? response.get("accessToken") : null;
        if (token == null) {
            throw new IllegalStateException("AMS response missing 'accessToken'");
        }
        return token.toString();
    }

    /**
     * STEP 3 – Sign the accessToken again (RS256) to produce x-knox-apitoken
     */
    public String signAccessToken(String accessToken) {
        PrivateKey privateKey = keyProvider.getPrivateKey();
        Map<String, Object> claims = new HashMap<>();
        claims.put("token", accessToken);
        return Jwts.builder()
                .setHeaderParam("kid", keyProvider.getKeyId())
                .addClaims(claims)
                .signWith(privateKey, SignatureAlgorithm.RS256)
                .compact();
    }

    private String resolveClientId() {
        String clientId = props.getAms().getClientId();
        if (clientId == null || clientId.isBlank()) {
            clientId = props.getClientIdentifier();
        }
        if (clientId == null || clientId.isBlank()) {
            throw new IllegalStateException("knox.ams.client-id or knox.client-identifier must be configured");
        }
        return clientId;
    }
}
