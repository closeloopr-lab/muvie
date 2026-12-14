package com.shortreel.controller;

import com.shortreel.security.RequestSigningService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/** Hands out this server's RSA public key so a client can start the signing handshake. */
@RestController
public class HandshakeController {

    private final RequestSigningService signingService;

    public HandshakeController(RequestSigningService signingService) {
        this.signingService = signingService;
    }

    @GetMapping("/api/handshake/public-key")
    public Map<String, String> getPublicKey() {
        return Map.of("rsaPublicKeyBase64", signingService.getServerPublicKeyBase64());
    }
}
