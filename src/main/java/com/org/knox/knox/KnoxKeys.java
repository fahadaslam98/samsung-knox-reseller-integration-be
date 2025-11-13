package com.org.knox.knox;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Model representing the structure of Keys.json as provided by the Knox console.
 * We keep the original casing of properties (Private/Public/Identifier).
 */
public class KnoxKeys {

    @JsonProperty("Private")
    private String privateKeyBase64;

    @JsonProperty("Public")
    private String publicKeyBase64;

    @JsonProperty("Identifier")
    private String identifier;

    public String getPrivateKeyBase64() {
        return privateKeyBase64;
    }

    public void setPrivateKeyBase64(String privateKeyBase64) {
        this.privateKeyBase64 = privateKeyBase64;
    }

    public String getPublicKeyBase64() {
        return publicKeyBase64;
    }

    public void setPublicKeyBase64(String publicKeyBase64) {
        this.publicKeyBase64 = publicKeyBase64;
    }

    public String getIdentifier() {
        return identifier;
    }

    public void setIdentifier(String identifier) {
        this.identifier = identifier;
    }
}