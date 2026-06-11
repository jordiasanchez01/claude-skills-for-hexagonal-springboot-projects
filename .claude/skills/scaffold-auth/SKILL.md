---
name: scaffold-auth
description: |
  One-shot orchestrator. Scaffolds the complete JWT auth feature from an empty skeleton: User domain model, AuthToken value object, domain exceptions, driven/driving ports, use case, persistence adapter, JWT infrastructure, filter wiring, OpenAPI contract, REST adapter, and fully implemented use case methods.
  No arguments required. Executes all auth sub-skills in the correct dependency order.
  Pauses at the mvn generate-sources checkpoint — the REST adapter and use case implementation run after that step completes.
---

No argument parsing needed. Execute the following steps in order. For each step, read the referenced SKILL.md and follow its instructions exactly as if that skill had been invoked with the given arguments.

---

## Step 1 — User domain model and SQL migration

Read and execute: .claude/skills/make-model-and-table/SKILL.md

Arguments: User,String:username,String:email,String:passwordHash,boolean:enabled

---

## Step 2 — AuthToken domain value object

Create this file directly (no skill needed — AuthToken is a value object with no table):

File: springboot-hexagonal-skeleton/application/src/main/java/com/laberit/archetype/domain/model/AuthToken.java

Contents:
```
package com.laberit.archetype.domain.model;

public record AuthToken(String accessToken, String refreshToken, long expiresIn) {}
```

---

## Step 3 — Domain exceptions

Read and execute .claude/skills/make-domain-exception/SKILL.md once for each of the following names:
- UserNotFoundException
- UserAlreadyExistsException
- InvalidCredentialsException
- InvalidTokenException

---

## Step 4 — Driven port interfaces

Read and execute .claude/skills/make-driven-port/SKILL.md four times with these arguments:

4a. UserRepositoryPort,User:save(User user),Optional<User>:findByUsername(String username),Optional<User>:findByEmail(String email),boolean:existsByUsername(String username),boolean:existsByEmail(String email)

4b. PasswordEncoderPort,String:encode(String rawPassword),boolean:matches(String rawPassword,String encodedPassword)

4c. TokenGeneratorPort,String:generateAccessToken(String username),String:generateRefreshToken(String username)

4d. TokenValidatorPort,boolean:validateToken(String token),String:extractUsername(String token),boolean:isTokenExpired(String token)

---

## Step 5 — Driving port and command records

Read and execute: .claude/skills/make-driving-port/SKILL.md

Arguments: AuthServicePort,RegisterUserCommand:String:username:String:email:String:password,LoginCommand:String:username:String:password,RefreshTokenCommand:String:refreshToken

---

## Step 6 — Use case stub

Read and execute: .claude/skills/make-use-case/SKILL.md

Arguments: AuthService,AuthServicePort,UserRepositoryPort,PasswordEncoderPort,TokenGeneratorPort

---

## Step 7 — Repository adapter

Read and execute: .claude/skills/make-repository-adapter/SKILL.md

Arguments: User

---

## Step 8 — JWT security infrastructure

Read and execute: .claude/skills/make-jwt-provider/SKILL.md

(No arguments)

---

## Step 9 — Complete JWT filter

Read and execute: .claude/skills/wire-jwt-filter/SKILL.md

(No arguments)

---

## Step 10 — OpenAPI contract

Read and execute: .claude/skills/make-api-contract/SKILL.md

Arguments: Auth,POST:/auth/register:RegisterRequest(username:string,email:string,password:string):AuthTokenResponse(accessToken:string,refreshToken:string,expiresIn:integer),POST:/auth/login:LoginRequest(username:string,password:string):AuthTokenResponse,POST:/auth/refresh:RefreshTokenRequest(refreshToken:string):AuthTokenResponse

---

## Checkpoint — pause for source generation

After completing step 10, print this message and wait for the user to confirm before continuing:

---
Steps 1–10 complete. One manual step is required before proceeding:

  cd springboot-hexagonal-skeleton
  mvn generate-sources -pl driving/rest-api

This generates the AuthApi interface from api-spec.yaml into target/generated-sources.
Reply when done to continue with steps 11 and 12.
---

Do not proceed to step 11 until the user confirms they have run mvn generate-sources.

---

## Step 11 — REST adapter

Read and execute: .claude/skills/make-rest-adapter/SKILL.md

Arguments: Auth,Auth,AuthServicePort

---

## Step 12 — Implement use case methods

Read and execute: .claude/skills/implement-use-case/SKILL.md

Arguments: AuthServiceUseCase

---

## Done

After completing step 12, print:

---
Scaffold complete. All endpoints are fully functional.
The three auth endpoints (POST /auth/register, /auth/login, /auth/refresh) are wired end-to-end.
Start the application with docker-compose up -d (PostgreSQL) then mvn spring-boot:run -pl boot.
---
