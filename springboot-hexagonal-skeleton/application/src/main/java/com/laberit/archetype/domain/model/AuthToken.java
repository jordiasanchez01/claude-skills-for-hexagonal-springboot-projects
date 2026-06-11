package com.laberit.archetype.domain.model;

public record AuthToken(String accessToken, String refreshToken, long expiresIn) {}
