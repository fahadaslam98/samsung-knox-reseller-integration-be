package com.org.knox.knox;

import com.org.knox.KnoxJwtService;
import com.org.knox.PemUtils;
import com.org.knox.common.api.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.security.PrivateKey;
import java.util.Map;

/**
 * Endpoints to exercise Samsung Knox legacy cloud authentication (AMS) and a KCS call using the obtained token.
 */
@RestController
@RequestMapping("/api/knox/ams")
@Tag(name = "Knox AMS", description = "Samsung Knox legacy cloud authentication flow (AMS)")
@SecurityRequirement(name = "bearer-jwt")
public class KnoxAmsController {

    private final KnoxAuthService authService;
    private final KnoxKcsClient kcsClient;

    public KnoxAmsController(KnoxAuthService authService, KnoxKcsClient kcsClient) {
        this.authService = authService;
        this.kcsClient = kcsClient;
    }

    @PostMapping("/authenticate")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    @Operation(summary = "Run AMS legacy auth flow", description = "Generates client-identifier JWT, requests an accessToken, signs it (RS256) → returns all artifacts.")
    public ResponseEntity<ApiResponse<KnoxAuthResult>> authenticate(HttpServletRequest request) {
        KnoxAuthResult result = authService.authenticate();
        return ResponseEntity.ok(ApiResponse.of(result, request.getRequestURI()));
    }
    @PostMapping("/authenticate/v2")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    @Operation(summary = "Run AMS legacy auth flow", description = "Generates client-identifier JWT, requests an accessToken, signs it (RS256) → returns all artifacts.")
    public ResponseEntity<ApiResponse<KnoxAuthResult>> v2(HttpServletRequest request) throws Exception {
        KnoxAuthResult result = authService.test();
        return ResponseEntity.ok(ApiResponse.of(result, request.getRequestURI()));
    }

    @GetMapping("/devices-via-auth")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    @Operation(
            summary = "List KCS devices using x-knox-apitoken from AMS auth",
            description = "Performs auth, then calls GET /kcs/v1/rp/devices with header x-knox-apitoken=<signedAccessToken>. If 'resellerId' is omitted, uses knox.reseller-id."
    )
    public ResponseEntity<ApiResponse<Map<String, Object>>> devicesViaAuth(
            @RequestParam(required = false) String resellerId,
            HttpServletRequest request
    ) {
        KnoxAuthResult auth = authService.authenticate();
        Map<String, Object> body = kcsClient.listDevices(resellerId, auth.getSignedAccessToken());
        return ResponseEntity.ok(ApiResponse.of(body, request.getRequestURI()));
    }

}
