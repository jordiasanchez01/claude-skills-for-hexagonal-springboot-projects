package com.laberit.archetype.ports.driven.token;

public interface TokenValidatorPort {

    boolean validateToken(String token);

    String extractUsername(String token);

    boolean isTokenExpired(String token);
}
