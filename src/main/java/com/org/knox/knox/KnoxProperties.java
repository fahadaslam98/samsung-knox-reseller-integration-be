package com.org.knox.knox;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Configuration properties for Samsung Knox integrations.
 * These are intentionally broad and property-driven so we can
 * accommodate both Knox Mobile Enrollment (KME) and Knox Guard
 * without code changes.
 */
@Component
@ConfigurationProperties(prefix = "knox")
public class KnoxProperties {

    /** Base URL for the Knox API (region/env specific). */
    private String baseUrl = "https://kme.samsungknox.com"; // default, can be overridden

    /** API family: KME or GUARD (string to keep flexible). */
    private String apiFamily = "KME";

    /** Client Identifier from the Knox console. */
    private String clientIdentifier;

    /** Reseller ID, if applicable for the endpoints you call. */
    private String resellerId;

    /** Customer ID, if applicable for the endpoints you call. */
    private String customerId;

    /** Absolute path to Keys.json containing Private/Public/Identifier. */
    private String keys;

    /** Timeouts for outbound HTTP calls (milliseconds). */
    private int connectTimeoutMs = 5000;
    private int readTimeoutMs = 15000;

    /** Algorithm for request signature (currently RS256 supported). */
    private String authAlgorithm = "RS256";

    /** Header names (property-driven, can be changed to match docs). */
    private Headers headers = new Headers();

    /**
     * Knox Cloud Services (KCS) configuration for API-token based calls (e.g., /kcs/v1/...).
     */
    private Kcs kcs = new Kcs();

    /**
     * Knox Authentication & Management Service (AMS) configuration for legacy cloud auth flow.
     */
    private Ams ams = new Ams();

    public static class Headers {
        /** Header used to send the client identifier. */
        private String clientId = "X-Client-Identifier";
        /** Header used to send the signature/JWS. */
        private String signature = "X-Signature";
        /** Header for key id, if required in addition to JOSE header. */
        private String keyId = "X-Key-Id";
        /** Optional headers for reseller and customer IDs. */
        private String resellerId = "X-Reseller-Id";
        private String customerId = "X-Customer-Id";

        public String getClientId() { return clientId; }
        public void setClientId(String clientId) { this.clientId = clientId; }
        public String getSignature() { return signature; }
        public void setSignature(String signature) { this.signature = signature; }
        public String getKeyId() { return keyId; }
        public void setKeyId(String keyId) { this.keyId = keyId; }
        public String getResellerId() { return resellerId; }
        public void setResellerId(String resellerId) { this.resellerId = resellerId; }
        public String getCustomerId() { return customerId; }
        public void setCustomerId(String customerId) { this.customerId = customerId; }
    }

    public static class Kcs {
        /** Base URL for KCS region (e.g., https://us-kcs-api.samsungknox.com) */
        private String baseUrl = "https://us-kcs-api.samsungknox.com";
        /** API token used in x-knox-apitoken header */
        private String apiToken;
        /** Header names for KCS */
        private KcsHeaders headers = new KcsHeaders();

        public static class KcsHeaders {
            /** Header name that carries the API token */
            private String apiToken = "x-knox-apitoken";
            /** Cache-Control header name (optional) */
            private String cacheControl = "Cache-Control";
            /** Cache-Control value to use (optional) */
            private String cacheControlValue = "no-cache";

            public String getApiToken() { return apiToken; }
            public void setApiToken(String apiToken) { this.apiToken = apiToken; }
            public String getCacheControl() { return cacheControl; }
            public void setCacheControl(String cacheControl) { this.cacheControl = cacheControl; }
            public String getCacheControlValue() { return cacheControlValue; }
            public void setCacheControlValue(String cacheControlValue) { this.cacheControlValue = cacheControlValue; }
        }

        public String getBaseUrl() { return baseUrl; }
        public void setBaseUrl(String baseUrl) { this.baseUrl = baseUrl; }
        public String getApiToken() { return apiToken; }
        public void setApiToken(String apiToken) { this.apiToken = apiToken; }
        public KcsHeaders getHeaders() { return headers; }
        public void setHeaders(KcsHeaders headers) { this.headers = headers; }
    }

    public static class Ams {
        /** Base URL for AMS (same regional host as KCS), e.g., https://us-kcs-api.samsungknox.com */
        private String baseUrl = "https://us-kcs-api.samsungknox.com";
        /** Access token request path */
        private String accessTokenPath = "/ams/v1/users/accesstoken";
        /** Client ID used for iss/sub in the client-identifier JWT. Defaults to knox.client-identifier if unset. */
        private String clientId;

        public String getBaseUrl() { return baseUrl; }
        public void setBaseUrl(String baseUrl) { this.baseUrl = baseUrl; }
        public String getAccessTokenPath() { return accessTokenPath; }
        public void setAccessTokenPath(String accessTokenPath) { this.accessTokenPath = accessTokenPath; }
        public String getClientId() { return clientId; }
        public void setClientId(String clientId) { this.clientId = clientId; }
    }

    public String getBaseUrl() { return baseUrl; }
    public void setBaseUrl(String baseUrl) { this.baseUrl = baseUrl; }
    public String getApiFamily() { return apiFamily; }
    public void setApiFamily(String apiFamily) { this.apiFamily = apiFamily; }
    public String getClientIdentifier() { return clientIdentifier; }
    public void setClientIdentifier(String clientIdentifier) { this.clientIdentifier = clientIdentifier; }
    public String getResellerId() { return resellerId; }
    public void setResellerId(String resellerId) { this.resellerId = resellerId; }
    public String getCustomerId() { return customerId; }
    public void setCustomerId(String customerId) { this.customerId = customerId; }
    public String getKeys() { return keys; }
    public void setKeys(String keys) { this.keys = keys; }
    public int getConnectTimeoutMs() { return connectTimeoutMs; }
    public void setConnectTimeoutMs(int connectTimeoutMs) { this.connectTimeoutMs = connectTimeoutMs; }
    public int getReadTimeoutMs() { return readTimeoutMs; }
    public void setReadTimeoutMs(int readTimeoutMs) { this.readTimeoutMs = readTimeoutMs; }
    public String getAuthAlgorithm() { return authAlgorithm; }
    public void setAuthAlgorithm(String authAlgorithm) { this.authAlgorithm = authAlgorithm; }
    public Headers getHeaders() { return headers; }
    public void setHeaders(Headers headers) { this.headers = headers; }
    public Kcs getKcs() { return kcs; }
    public void setKcs(Kcs kcs) { this.kcs = kcs; }
    public Ams getAms() { return ams; }
    public void setAms(Ams ams) { this.ams = ams; }
}
