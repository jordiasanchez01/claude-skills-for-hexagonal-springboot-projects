---
name: wire-jwt-filter
description: |
  One-time setup skill. Replaces the JwtAuthenticationFilter stub with a real implementation that validates Bearer tokens using TokenValidatorPort and populates the SecurityContext.
  No arguments required.
  Prerequisites: TokenValidatorPort must exist in application/ports/driven/token/. make-jwt-provider must have been run so there is a concrete implementation to inject.
---

No argument parsing needed.

## Task 1 — Replace JwtAuthenticationFilter

Overwrite the file at:
springboot-hexagonal-skeleton/driving/rest-api/src/main/java/com/laberit/archetype/security/jwt/JwtAuthenticationFilter.java

Write this exact implementation:
- Package: com.laberit.archetype.security.jwt
- @Component @RequiredArgsConstructor
- Extends OncePerRequestFilter
- Inject private final TokenValidatorPort tokenValidatorPort (com.laberit.archetype.ports.driven.token)
- doFilterInternal logic:
  1. String authHeader = request.getHeader("Authorization");
  2. If authHeader == null or !authHeader.startsWith("Bearer "): call filterChain.doFilter(request, response) and return
  3. String token = authHeader.substring(7);
  4. If !tokenValidatorPort.validateToken(token): call filterChain.doFilter(request, response) and return
  5. String username = tokenValidatorPort.extractUsername(token);
  6. If username != null && SecurityContextHolder.getContext().getAuthentication() == null:
     - UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(username, null, Collections.emptyList());
     - auth.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
     - SecurityContextHolder.getContext().setAuthentication(auth);
  7. filterChain.doFilter(request, response);
- Imports:
  com.laberit.archetype.ports.driven.token.TokenValidatorPort,
  jakarta.servlet.FilterChain, jakarta.servlet.ServletException, jakarta.servlet.http.HttpServletRequest, jakarta.servlet.http.HttpServletResponse,
  lombok.RequiredArgsConstructor,
  org.springframework.security.authentication.UsernamePasswordAuthenticationToken,
  org.springframework.security.core.context.SecurityContextHolder,
  org.springframework.security.web.authentication.WebAuthenticationDetailsSource,
  org.springframework.stereotype.Component,
  org.springframework.web.filter.OncePerRequestFilter,
  java.io.IOException, java.util.Collections
