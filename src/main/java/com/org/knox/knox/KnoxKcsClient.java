package com.org.knox.knox;

import com.org.knox.knox.exception.KnoxExceptions.KnoxForbiddenException;
import com.org.knox.knox.exception.KnoxExceptions.KnoxRateLimitException;
import com.org.knox.knox.exception.KnoxExceptions.KnoxUnauthorizedException;
import com.org.knox.knox.exception.KnoxExceptions.KnoxUpstreamException;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Map;

/**
 * Client for Samsung Knox Cloud Services (KCS) API-token based endpoints.
 * Example target endpoint: GET /kcs/v1/rp/devices?resellerId=...
 */
@Service
public class KnoxKcsClient {

    private final RestClient restClient;
    private final KnoxProperties props;

    public KnoxKcsClient(RestClient.Builder builder, KnoxProperties props) {
        this.props = props;
        SimpleClientHttpRequestFactory rf = new SimpleClientHttpRequestFactory();
        try {
            rf.setConnectTimeout(Duration.ofMillis(props.getConnectTimeoutMs()));
            rf.setReadTimeout(Duration.ofMillis(props.getReadTimeoutMs()));
        } catch (NoSuchMethodError e) {
            // Fallback for legacy signatures (unlikely on Spring 6.2)
        }
        this.restClient = builder
                .baseUrl(props.getKcs().getBaseUrl())
                .requestFactory(rf)
                .build();
    }

    /**
     * Lists KCS devices for a given resellerId.
     * @param resellerId reseller identifier (falls back to knox.reseller-id if null/blank)
     * @return parsed JSON as a Map
     */
    public Map<String, Object> listDevices(String resellerId) {
        return listDevices(resellerId, null);
    }

    /**
     * Variant that allows supplying a runtime API token (x-knox-apitoken) override.
     */
    public Map<String, Object> listDevices(String resellerId, String apiTokenOverride) {
        String effectiveReseller = (resellerId == null || resellerId.isBlank()) ? props.getResellerId() : resellerId;
        if (effectiveReseller == null || effectiveReseller.isBlank()) {
            throw new IllegalArgumentException("resellerId is required (provide param or configure knox.reseller-id)");
        }
        String url = props.getKcs().getBaseUrl() + "/kcs/v1/rp/devices?resellerId=" + urlEncode(effectiveReseller);

        HttpHeaders headers = buildKcsHeaders(apiTokenOverride);

        return restClient.get()
                .uri(URI.create(url))
                .accept(MediaType.APPLICATION_JSON)
                .headers(h -> h.addAll(headers))
                .retrieve()
                .onStatus(this::isUnauthorized, (req, res) -> new KnoxUnauthorizedException("KCS unauthorized: " + res.getStatusCode()))
                .onStatus(this::isForbidden, (req, res) -> new KnoxForbiddenException("KCS forbidden: " + res.getStatusCode()))
                .onStatus(this::isRateLimited, (req, res) -> new KnoxRateLimitException("KCS rate limited", parseRetryAfter(res.getHeaders())))
                .onStatus(HttpStatusCode::isError, (req, res) -> new KnoxUpstreamException(res.getStatusCode().value(), "KCS upstream error: " + res.getStatusCode()))
                .body(new ParameterizedTypeReference<Map<String, Object>>() {})
                ;
    }

    private boolean isUnauthorized(HttpStatusCode code) { return code.value() == HttpStatus.UNAUTHORIZED.value(); }
    private boolean isForbidden(HttpStatusCode code) { return code.value() == HttpStatus.FORBIDDEN.value(); }
    private boolean isRateLimited(HttpStatusCode code) { return code.value() == 429; }

    private int parseRetryAfter(HttpHeaders headers) {
        try {
            String v = headers.getFirst("Retry-After");
            return v != null ? Integer.parseInt(v.trim()) : 0;
        } catch (Exception e) {
            return 0;
        }
    }

    private static String urlEncode(String s) {
        return URLEncoder.encode(s, StandardCharsets.UTF_8);
    }

    private HttpHeaders buildKcsHeaders() {
        return buildKcsHeaders(null);
    }

    private HttpHeaders buildKcsHeaders(String apiTokenOverride) {
        HttpHeaders h = new HttpHeaders();
        h.setAccept(java.util.List.of(MediaType.APPLICATION_JSON));
        h.setContentType(MediaType.APPLICATION_JSON);
        String tokenHeader = props.getKcs().getHeaders().getApiToken();
        String token = (apiTokenOverride != null && !apiTokenOverride.isBlank()) ? apiTokenOverride : props.getKcs().getApiToken();
        if (token == null || token.isBlank()) {
            throw new IllegalStateException("knox.kcs.api-token is not configured and no override token provided");
        }
        h.add(tokenHeader, token);
        String cacheHeader = props.getKcs().getHeaders().getCacheControl();
        String cacheVal = props.getKcs().getHeaders().getCacheControlValue();
        if (cacheHeader != null && !cacheHeader.isBlank() && cacheVal != null && !cacheVal.isBlank()) {
            h.add(cacheHeader, cacheVal);
        }
        return h;
    }
}
