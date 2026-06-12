package com.laberit.archetype.ports.driven.token;

public interface TokenGeneratorPort {

    String generateAccessToken(String username);

    String generateRefreshToken(String username);

    long getAccessExpirationMs();
}
