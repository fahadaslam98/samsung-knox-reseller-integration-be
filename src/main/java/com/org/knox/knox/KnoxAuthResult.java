package com.org.knox.knox;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Result DTO for the Samsung Knox legacy cloud authentication flow.
 */
@Schema(description = "Artifacts returned from Knox AMS legacy authentication flow")
public class KnoxAuthResult {

    @Schema(description = "Client Identifier JWT (step 1)")
    private String clientIdentifierJwt;

    @Schema(description = "Access token returned by AMS (step 2)")
    private String accessToken;

    @Schema(description = "Signed access token to use as x-knox-apitoken (step 3)")
    private String signedAccessToken;

    @Schema(description = "Issued-at time in epoch seconds for clientIdentifierJwt")
    private long issuedAtEpochSeconds;

    @Schema(description = "Expiry time in epoch seconds for clientIdentifierJwt")
    private long expiresAtEpochSeconds;

    public String getClientIdentifierJwt() {
        return clientIdentifierJwt;
    }

    public void setClientIdentifierJwt(String clientIdentifierJwt) {
        this.clientIdentifierJwt = clientIdentifierJwt;
    }

    public String getAccessToken() {
        return accessToken;
    }

    public void setAccessToken(String accessToken) {
        this.accessToken = accessToken;
    }

    public String getSignedAccessToken() {
        return signedAccessToken;
    }

    public void setSignedAccessToken(String signedAccessToken) {
        this.signedAccessToken = signedAccessToken;
    }

    public long getIssuedAtEpochSeconds() {
        return issuedAtEpochSeconds;
    }

    public void setIssuedAtEpochSeconds(long issuedAtEpochSeconds) {
        this.issuedAtEpochSeconds = issuedAtEpochSeconds;
    }

    public long getExpiresAtEpochSeconds() {
        return expiresAtEpochSeconds;
    }

    public void setExpiresAtEpochSeconds(long expiresAtEpochSeconds) {
        this.expiresAtEpochSeconds = expiresAtEpochSeconds;
    }
}
