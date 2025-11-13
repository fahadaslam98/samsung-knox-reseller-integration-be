package com.org.knox.knox;

import com.org.knox.common.api.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * Minimal controller to verify Samsung Knox connectivity using the configured client.
 */
@RestController
@RequestMapping("/api/knox")
@Tag(name = "Knox", description = "Verify and use Samsung Knox APIs")
@SecurityRequirement(name = "bearer-jwt")
public class KnoxController {

    private final KnoxClient knoxClient;

    public KnoxController(KnoxClient knoxClient) {
        this.knoxClient = knoxClient;
    }

    @GetMapping("/get")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    @Operation(summary = "Proxy a GET to Knox base URL with authentication",
            description = "Provide a relative path under the configured knox.base-url. Optionally provide a raw query string like 'a=1&b=2'.")
    public ResponseEntity<ApiResponse<Map<String, Object>>> get(
            @RequestParam String path,
            @RequestParam(required = false, name = "query") String query,
            HttpServletRequest request
    ) {
        Map<String, String> qp = parseQuery(query);
        Map<String, Object> body = knoxClient.get(path, qp);
        return ResponseEntity.ok(ApiResponse.of(body, request.getRequestURI()));
    }

    private Map<String, String> parseQuery(String query) {
        Map<String, String> map = new HashMap<>();
        if (query == null || query.isBlank()) return map;
        String[] pairs = query.split("&");
        for (String p : pairs) {
            if (p.isBlank()) continue;
            int idx = p.indexOf('=');
            if (idx < 0) {
                map.put(p, "");
            } else {
                String k = p.substring(0, idx);
                String v = p.substring(idx + 1);
                map.put(k, v);
            }
        }
        return map;
    }
}
