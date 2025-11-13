package com.org.knox.integration;

import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.Map;

/**
 * Simple service demonstrating how to integrate with external REST APIs
 * using Spring's RestClient (synchronous calls). In a real integration,
 * you would add authentication headers, retry logic, circuit breakers, etc.
 */
@Service
public class ExternalIntegrationService {

    private final RestClient restClient;

    public ExternalIntegrationService(RestClient.Builder builder) {
        // Configure a base RestClient with sane defaults
        this.restClient = builder.build();
    }

    /**
     * Example GET call to an echo/test endpoint returning JSON.
     */
    public Map<String, Object> callExampleApi(String url) {
        // For demo purposes, we call a public HTTP echo endpoint or the provided URL.
        return restClient.get()
                .uri(url)
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .onStatus(HttpStatusCode::isError, (request, response) ->
                        new RuntimeException("External API error: " + response.getStatusCode()))
                .body(new ParameterizedTypeReference<Map<String, Object>>() {});
    }
}
