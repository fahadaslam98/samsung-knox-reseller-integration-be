package com.org.knox.integration;

import com.org.knox.common.api.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpServletRequest;
import java.util.Map;

/**
 * Example protected controller that calls an external API using the
 * ExternalIntegrationService. Requires a valid JWT (ROLE_USER by default).
 */
@RestController
@RequestMapping("/api/integration")
@Tag(name = "Integration", description = "Examples for calling external APIs")
public class IntegrationController {

    private final ExternalIntegrationService service;

    public IntegrationController(ExternalIntegrationService service) {
        this.service = service;
    }

    @GetMapping("/echo")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    @Operation(summary = "Proxy a GET request to an external JSON endpoint")
    public ResponseEntity<ApiResponse<Map<String, Object>>> echo(@RequestParam String url, HttpServletRequest httpRequest) {
        Map<String, Object> body = service.callExampleApi(url);
        return ResponseEntity.ok(ApiResponse.of(body, httpRequest.getRequestURI()));
    }
}
