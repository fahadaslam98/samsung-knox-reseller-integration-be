package com.org.knox.knox;

import com.org.knox.knox.exception.KnoxExceptions.KnoxForbiddenException;
import com.org.knox.knox.exception.KnoxExceptions.KnoxRateLimitException;
import com.org.knox.knox.exception.KnoxExceptions.KnoxUnauthorizedException;
import com.org.knox.knox.exception.KnoxExceptions.KnoxUpstreamException;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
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
import java.util.StringJoiner;

/**
 * Minimal HTTP client for Samsung Knox using Spring RestClient.
 */
@Service
public class KnoxClient {

    private final RestClient restClient;
    private final KnoxAuthHeadersFactory headersFactory;
    private final KnoxProperties props;

    public KnoxClient(RestClient.Builder builder, KnoxAuthHeadersFactory headersFactory, KnoxProperties props) {
        this.headersFactory = headersFactory;
        this.props = props;

        // Configure timeouts via SimpleClientHttpRequestFactory
        SimpleClientHttpRequestFactory rf = new SimpleClientHttpRequestFactory();
        try {
            rf.setConnectTimeout(Duration.ofMillis(props.getConnectTimeoutMs()));
            rf.setReadTimeout(Duration.ofMillis(props.getReadTimeoutMs()));
        } catch (NoSuchMethodError e) {
            // Fallback for older signatures accepting int (shouldn't happen on Spring 6.2)
            // rf.setConnectTimeout(props.getConnectTimeoutMs());
            // rf.setReadTimeout(props.getReadTimeoutMs());
        }

        this.restClient = builder
                .baseUrl(props.getBaseUrl())
                .requestFactory(rf)
                .build();
    }

    public Map<String, Object> get(String path, Map<String, String> queryParams) {
        String url = buildUrl(path, queryParams);
        HttpHeaders authHeaders = headersFactory.create();
        long start = System.currentTimeMillis();
        try {
            return restClient.get()
                    .uri(URI.create(url))
                    .accept(MediaType.APPLICATION_JSON)
                    .headers(h -> h.addAll(authHeaders))
                    .retrieve()
                    .onStatus(HttpStatusCode::isError, (req, res) ->
                            new KnoxUpstreamException(res.getStatusCode().value(), "Knox upstream error: " + res.getStatusCode()))
                    .body(new ParameterizedTypeReference<Map<String, Object>>() {})
                    ;
        } finally {
            long dur = System.currentTimeMillis() - start;
            // Consider logging at INFO/DEBUG if needed
        }
    }

    private String buildUrl(String path, Map<String, String> query) {
        String base = props.getBaseUrl();
        String normalizedPath = path.startsWith("/") ? path : "/" + path;
        StringBuilder sb = new StringBuilder();
        sb.append(base).append(normalizedPath);
        if (query != null && !query.isEmpty()) {
            StringJoiner sj = new StringJoiner("&");
            for (Map.Entry<String, String> e : query.entrySet()) {
                if (e.getKey() == null) continue;
                String key = urlEncode(e.getKey());
                String val = e.getValue() == null ? "" : urlEncode(e.getValue());
                sj.add(key + "=" + val);
            }
            sb.append("?").append(sj);
        }
        return sb.toString();
    }

    private static String urlEncode(String s) {
        return URLEncoder.encode(s, StandardCharsets.UTF_8);
    }
}
