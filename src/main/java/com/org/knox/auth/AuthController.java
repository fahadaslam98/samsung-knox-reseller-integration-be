package com.org.knox.auth;

import com.org.knox.auth.dto.LoginRequest;
import com.org.knox.auth.dto.LoginResponse;
import com.org.knox.common.api.ApiResponse;
import com.org.knox.security.JwtService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Arrays;
import java.util.List;

/**
 * Authentication controller exposing a simple login flow with no database.
 * Credentials are validated against application.properties.
 */
@RestController
@RequestMapping("/api/auth")
@Tag(name = "Authentication", description = "Endpoints for login and retrieving current user")
public class AuthController {

    private final JwtService jwtService;

    // Demo credentials from properties (no DB)
    private final String demoUsername;
    private final String demoPassword;
    private final List<String> demoRoles;

    public AuthController(
            JwtService jwtService,
            @Value("${app.demo-user.username:demo}") String demoUsername,
            @Value("${app.demo-user.password:demo}") String demoPassword,
            @Value("${app.demo-user.roles:USER}") String rolesCsv
    ) {
        this.jwtService = jwtService;
        this.demoUsername = demoUsername;
        this.demoPassword = demoPassword;
        this.demoRoles = Arrays.stream(rolesCsv.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toList();
    }

    /**
     * Logs a user in using the configured demo credentials, then returns a JWT.
     */
    @PostMapping("/login")
    @Operation(summary = "Login and receive a JWT token", security = {})
    public ResponseEntity<ApiResponse<LoginResponse>> login(@Valid @RequestBody LoginRequest request, HttpServletRequest httpRequest) {
        if (demoUsername.equals(request.getUsername()) && demoPassword.equals(request.getPassword())) {
            String token = jwtService.generateToken(demoUsername, demoRoles);
            LoginResponse payload = new LoginResponse(token, demoUsername, demoRoles);
            return ResponseEntity.ok(ApiResponse.of(payload, httpRequest.getRequestURI()));
        }
        throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid username or password");
    }

    /**
     * Returns the current authenticated principal from the SecurityContext.
     * Requires a valid JWT in the Authorization header.
     */
    @GetMapping("/me")
    @Operation(summary = "Get the current authenticated user (from JWT)")
    public ResponseEntity<ApiResponse<LoginResponse>> me(HttpServletRequest httpRequest) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Unauthorized");
        }
        LoginResponse payload = new LoginResponse(
                null, // Do not echo token here
                auth.getName(),
                auth.getAuthorities().stream().map(a -> a.getAuthority().replace("ROLE_", "")).toList()
        );
        return ResponseEntity.ok(ApiResponse.of(payload, httpRequest.getRequestURI()));
    }
}
