---
name: make-jwt-provider
description: |
  One-time setup skill. Generates the full JWT security infrastructure: JwtTokenProviderAdapter (TokenGeneratorPort + TokenValidatorPort), PasswordEncoderAdapter (PasswordEncoderPort), UserDetailsServiceAdapter (UserDetailsService), and adds spring-security-core to the security-provider pom.
  No arguments required.
  Prerequisites: TokenGeneratorPort and TokenValidatorPort must exist in application/ports/driven/token/. PasswordEncoderPort must exist in application/ports/driven/. UserRepositoryPort must exist. User domain model must have a passwordHash field.
---

No argument parsing needed. Generate the following files:

## Task 1 — JWT Token Provider Adapter

Create:
springboot-hexagonal-skeleton/driven/security-provider/src/main/java/com/laberit/archetype/security/adapter/JwtTokenProviderAdapter.java

Rules:
- Package: com.laberit.archetype.security.adapter
- @Component
- Implements TokenGeneratorPort (com.laberit.archetype.ports.driven.token) AND TokenValidatorPort (com.laberit.archetype.ports.driven.token)
- Inject configuration via @Value:
  @Value("${security.jwt.secret}") private String secret;
  @Value("${security.jwt.access-expiration-ms}") private long accessExpirationMs;
  @Value("${security.jwt.refresh-expiration-ms}") private long refreshExpirationMs;
- Private helper: SecretKey getKey() { return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8)); }
- generateAccessToken(String username): Jwts.builder().subject(username).issuedAt(new Date()).expiration(new Date(System.currentTimeMillis() + accessExpirationMs)).signWith(getKey()).compact()
- generateRefreshToken(String username): same pattern using refreshExpirationMs
- validateToken(String token): try { Jwts.parser().verifyWith(getKey()).build().parseSignedClaims(token); return true; } catch (JwtException e) { return false; }
- extractUsername(String token): Jwts.parser().verifyWith(getKey()).build().parseSignedClaims(token).getPayload().getSubject()
- isTokenExpired(String token): Jwts.parser().verifyWith(getKey()).build().parseSignedClaims(token).getPayload().getExpiration().before(new Date())
- Imports: io.jsonwebtoken.*, io.jsonwebtoken.security.Keys, javax.crypto.SecretKey, java.nio.charset.StandardCharsets, java.util.Date, org.springframework.beans.factory.annotation.Value, org.springframework.stereotype.Component

## Task 2 — Password Encoder Adapter

Create:
springboot-hexagonal-skeleton/driven/security-provider/src/main/java/com/laberit/archetype/security/adapter/PasswordEncoderAdapter.java

Rules:
- Package: com.laberit.archetype.security.adapter
- @Component
- Implements PasswordEncoderPort from com.laberit.archetype.ports.driven
- private final BCryptPasswordEncoder delegate = new BCryptPasswordEncoder();
- encode(String rawPassword): return delegate.encode(rawPassword);
- matches(String rawPassword, String encodedPassword): return delegate.matches(rawPassword, encodedPassword);
- Imports: org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder, org.springframework.stereotype.Component

## Task 3 — UserDetailsService Adapter

Create:
springboot-hexagonal-skeleton/driven/security-provider/src/main/java/com/laberit/archetype/security/adapter/UserDetailsServiceAdapter.java

Rules:
- Package: com.laberit.archetype.security.adapter
- @Service @RequiredArgsConstructor
- Implements org.springframework.security.core.userdetails.UserDetailsService
- Inject private final UserRepositoryPort userRepositoryPort (com.laberit.archetype.ports.driven)
- loadUserByUsername(String username):
  return userRepositoryPort.findByUsername(username)
      .map(user -> org.springframework.security.core.userdetails.User
          .withUsername(user.getUsername())
          .password(user.getPasswordHash())
          .authorities(java.util.Collections.emptyList())
          .build())
      .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));
- Imports: org.springframework.security.core.userdetails.UserDetailsService, org.springframework.security.core.userdetails.UserDetails, org.springframework.security.core.userdetails.UsernameNotFoundException, lombok.RequiredArgsConstructor, org.springframework.stereotype.Service, java.util.Collections

## Task 4 — Update security-provider pom.xml

Open and edit:
springboot-hexagonal-skeleton/driven/security-provider/pom.xml

Add the following dependency inside <dependencies> (required for UserDetailsService, UserDetails, and UsernameNotFoundException):
<dependency>
    <groupId>org.springframework.security</groupId>
    <artifactId>spring-security-core</artifactId>
</dependency>
