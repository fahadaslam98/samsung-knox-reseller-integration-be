# Knox Reseller Auth Integration Backend

A Spring Boot service that integrates with Samsung Knox cloud APIs to obtain and use Knox access tokens for downstream API calls. It exposes REST endpoints for:

- Executing the Knox legacy AMS authentication flow to obtain a client access token and a signed API token
- Interacting with Knox Cloud Services (KCS) via a simple HTTP client
- Basic authentication/login scaffolding with JWT
- CSV upload and parsing utilities for simple data ingestion
- A demo integration controller for external API calls

This repository is intended as a starting point or reference for projects that need to securely authenticate with Samsung Knox using a service account approach and then call Knox APIs.


## Key Features

- Samsung Knox Legacy AMS Auth Flow
  - Step 1: Generate a client-identifier JWT (RS256)
  - Step 2: POST it with your public key to AMS to receive an `accessToken`
  - Step 3: Sign the `accessToken` (RS256) to produce the `x-knox-apitoken`
- Spring Boot 3 stack with Spring Security
- OpenAPI/Swagger for interactive API docs
- Structured API responses and global error handling
- Pluggable key management to load private/public keys


## Tech Stack

- Java 17+
- Spring Boot (Web, Security)
- Jackson for JSON, RestClient for HTTP
- `io.jsonwebtoken` (jjwt) and Nimbus JOSE+JWT for JWT creation/signing
- Gradle build
- OpenAPI/Swagger


## Project Layout

```
C:/Reviewly AI/backend/knox
├─ build.gradle
├─ settings.gradle
├─ src/
│  ├─ main/java/com/org/knox
│  │  ├─ KnoxApplication.java            # Spring Boot entry point
│  │  ├─ Main.java                       # Auxiliary main (utility/demo)
│  │  ├─ PemUtils.java                   # PEM key helpers
│  │  ├─ KnoxJwtService.java             # JWT utilities (project-level)
│  │  ├─ auth/…                          # Login DTOs + controller
│  │  ├─ common/…                        # API response + exception handling
│  │  ├─ config/                         # Security + OpenAPI config
│  │  ├─ integration/                    # External integration demo
│  │  ├─ knox/                           # Samsung Knox integration
│  │  │  ├─ KnoxAuthService.java         # Implements AMS auth flow
│  │  │  ├─ KnoxKcsClient.java           # KCS HTTP client
│  │  │  ├─ KnoxKeyProvider.java         # Loads keys and key id (kid)
│  │  │  ├─ KnoxProperties.java          # Strongly-typed config mapping
│  │  │  ├─ Controllers (AMS/KCS/etc.)   # REST endpoints
│  │  │  └─ exception/KnoxExceptions.java
│  └─ main/resources/
│     ├─ application.properties          # App configuration
│     └─ keys.json                       # Local dev keys (DO NOT COMMIT IN PROD)
└─ src/test/java/…                        # Basic Spring context test
```


## How the Knox Authentication Works

The legacy Samsung Knox AMS flow (implemented in `KnoxAuthService`) follows this sequence:

1) Generate Client Identifier JWT
- RS256 signed JWT using your service account private key
- `iss` and `sub` are your client identifier
- `aud` is the AMS access token endpoint (base + path)
- includes `iat`, `nbf`, `exp` (~5 minutes), and a unique `jti`

2) Request Access Token from AMS
- POST JSON body: `{ "clientIdentifier": <jwt>, "publicKey": <your-public-key-PEM> }`
- AMS responds with `{ "accessToken": "..." }`

3) Produce Knox API Token
- Sign the `accessToken` again with RS256 to create a token for the `x-knox-apitoken` header

The service bundles these three artifacts in `KnoxAuthResult` for convenience.


## Configuration

Application properties (see `src/main/resources/application.properties`):

- `server.port` – HTTP port (default 8080)
- `knox.region` – Optional region name used to construct AMS base URL
- `knox.client-identifier` – Your Knox client identifier (if not set, `knox.ams.client-id` is used)
- `knox.kid` – The key id (kid) associated with your public key registered in Knox
- `knox.ams.base-url` – AMS base URL (region-specific)
- `knox.ams.access-token-path` – Path to the AMS access token endpoint (default `/ams/v1/users/accesstoken`)
- `knox.ams.client-id` – Client identifier (alternative location)
- `knox.kcs.base-url` – Base URL for Knox Cloud Services you plan to call

Keys
- Local development reads from `src/main/resources/keys.json` by default (see `KnoxKeyProvider`)
- Expected JSON fields: `Private` (PKCS#8 PEM), `Public` (SubjectPublicKeyInfo PEM), and optionally `Identifier`
- Never commit real production keys. Use environment variables, vaults, or a secrets manager in production.

Environment variables
- Any property can be overridden by environment variables using Spring Boot’s relaxed binding, e.g. `KNOX_AMS_BASE_URL`, `KNOX_CLIENT_IDENTIFIER`, `KNOX_KID`, etc.


## Building and Running

Prerequisites
- Java 17+
- Gradle Wrapper (included)

Commands

- Build:
  ```bash
  ./gradlew clean build
  ```
  On Windows:
  ```powershell
  .\gradlew.bat clean build
  ```

- Run (dev):
  ```bash
  ./gradlew bootRun
  ```
  Windows:
  ```powershell
  .\gradlew.bat bootRun
  ```

Swagger / OpenAPI
- Once running, navigate to `http://localhost:8080/swagger-ui.html` or `/swagger-ui/index.html`


## Core Endpoints (high level)

Exact paths may vary; refer to Swagger UI for the authoritative list.

- Knox Auth and Tokens
  - AMS auth orchestration: returns `clientIdentifierJwt`, `accessToken`, and `signedAccessToken`
  - Headers factory to build `x-knox-apitoken` for downstream calls

- Knox Cloud Services (KCS)
  - Example proxy/read endpoints using `KnoxKcsClient`

- Authentication (local app)
  - Basic login issuing an application JWT (separate from Knox tokens)

- CSV Upload
  - Upload CSV and preview/parse into table-like DTOs

- External Integration
  - Simple demo endpoint calling an external service (template/stub)


## Security Model

- Spring Security configured via `SecurityConfig`
- Supports application-level JWT (not the same as Knox tokens) for protecting custom endpoints
- Global exception handling ensures consistent API error shapes


## Development Notes

- Uniqueness of `jti`: The code uses a UUID plus timestamp to avoid AMS duplicate detection (400 errors). If AMS returns 400 due to non-unique `jti`, the flow retries once with a new client-identifier JWT.
- Audience (`aud`) normalization: The service normalizes base URL and path to a single-slash format for the JWT audience claim.
- Headers: Downstream Knox calls should include `x-knox-apitoken: <signedAccessToken>` and any other headers required by the specific Knox API.


## Running Against Real Knox

1) Obtain client credentials and register your public key (kid) in Samsung Knox
2) Set `knox.client-identifier`, `knox.kid`, `knox.ams.base-url`, and optionally `knox.ams.access-token-path`
3) Provide private key (PKCS#8) securely to the app (avoid embedding in files for production)
4) Start the service and call the AMS auth endpoint to get tokens
5) Use `x-knox-apitoken` in subsequent KCS requests


## Testing

- Unit/Smoke tests can be run with:
  ```bash
  ./gradlew test
  ```


## Troubleshooting

- 400 from AMS with API_KEY_NON_UNIQUE_JWTID
  - Cause: Reused `jti` in client-identifier JWT
  - Resolution: The service already retries once with a new `jti`. Ensure system clocks are sane and tokens aren’t cached incorrectly.

- "Public key not available in Keys.json"
  - Ensure `src/main/resources/keys.json` has a `Public` field with the PEM-encoded public key.

- Signature or key errors
  - Verify that your private key is PKCS#8 format and matches the registered public key and `kid`.

- Swagger not loading
  - Confirm the app started on the expected port and the OpenAPI config is enabled.


## Production Hardening Checklist

- Do not store real keys in the repository or the container image
- Inject secrets using environment variables or a secret manager
- Enforce HTTPS and proper CORS as required
- Add request/response logging with redaction
- Add retries/backoff and circuit breakers for upstream calls
- Tighten Spring Security configuration for your threat model
- Add health checks and readiness probes


## License

Proprietary. All rights reserved unless a LICENSE file is added stating otherwise.


## Contact / Maintainers

- Team: Reviewly AI
- Module: Knox Backend
- Created: 2025-11-13
