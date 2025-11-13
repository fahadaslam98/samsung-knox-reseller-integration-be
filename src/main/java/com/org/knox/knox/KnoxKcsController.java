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

import java.util.Map;

/**
 * Controller exposing Knox Cloud Services (KCS) test endpoints using API-token auth.
 */
@RestController
@RequestMapping("/api/knox/kcs")
@Tag(name = "Knox KCS", description = "Samsung Knox Cloud Services (API token) test endpoints")
@SecurityRequirement(name = "bearer-jwt")
public class KnoxKcsController {

    private final KnoxKcsClient kcsClient;

    public KnoxKcsController(KnoxKcsClient kcsClient) {
        this.kcsClient = kcsClient;
    }

    @GetMapping("/devices")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    @Operation(
            summary = "List KCS devices for a reseller",
            description = "Calls GET /kcs/v1/rp/devices on the configured KCS base URL using the API token header.\n"
                    + "If 'resellerId' is omitted, the value from knox.reseller-id property is used.")
    public ResponseEntity<ApiResponse<Map<String, Object>>> listDevices(
            @RequestParam(required = false) String resellerId,
            HttpServletRequest request
    ) {
        Map<String, Object> body = kcsClient.listDevices(resellerId);
        return ResponseEntity.ok(ApiResponse.of(body, request.getRequestURI()));
    }
}
