---
name: scaffold-auth
description: |
  One-shot orchestrator. Scaffolds the complete JWT auth feature from an empty project folder: ensures Maven module structure exists, creates User domain model, AuthToken value object, domain exceptions with HTTP error mappings, driven/driving ports, use case, persistence adapter, JWT infrastructure, filter wiring, OpenAPI contract, REST adapter, and fully implemented use case methods.
  No arguments required. Executes all auth sub-skills in the correct dependency order.
  Pauses at the mvn generate-sources checkpoint — the REST adapter and use case implementation run after that step completes.
---

No argument parsing needed. Execute the following steps in order. For each step, read the referenced SKILL.md and follow its instructions exactly as if that skill had been invoked with the given arguments.

---

## Step 0 — Ensure project structure

Read and execute: .claude/skills/scaffold-project/SKILL.md

(No arguments — scaffold-project is idempotent and skips files that already exist.)

---

## Step 1 — User domain model and SQL migration

Read and execute: .claude/skills/gen-model-and-table/SKILL.md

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

Read and execute .claude/skills/gen-domain-exception/SKILL.md once for each of the following names:
- UserNotFoundException
- UserAlreadyExistsException
- InvalidCredentialsException
- InvalidTokenException

---

## Step 4 — Register domain exception handlers

Domain exceptions must map to proper HTTP status codes. Update the two error-handling files in driving/rest-api.

### 4a — Extend ErrorCatalog

Open: springboot-hexagonal-skeleton/driving/rest-api/src/main/java/com/laberit/archetype/rest/advice/ErrorCatalog.java

Add these four entries to the enum (before the semicolon that closes the last existing entry, or append if there is no trailing semicolon):

```
USER_ALREADY_EXISTS("ERR_DOMAIN_409_001", "User already exists"),
USER_NOT_FOUND("ERR_DOMAIN_404_001", "User not found"),
INVALID_CREDENTIALS("ERR_AUTH_401_001", "Invalid credentials"),
INVALID_TOKEN("ERR_AUTH_401_002", "Invalid or expired token"),
```

Do not duplicate entries that already exist.

### 4b — Add @ExceptionHandler methods to GlobalControllerAdvice

Open: springboot-hexagonal-skeleton/driving/rest-api/src/main/java/com/laberit/archetype/rest/advice/GlobalControllerAdvice.java

Add the following four handler methods inside the class, after the existing handleGeneric method. Add the corresponding imports for HttpStatus, the four domain exception classes (com.laberit.archetype.domain.exception.*), and java.util.List if not already present:

```java
@ResponseStatus(HttpStatus.CONFLICT)
@ExceptionHandler(UserAlreadyExistsException.class)
public ErrorResponse handleUserAlreadyExists(UserAlreadyExistsException ex) {
    return error(ErrorCatalog.USER_ALREADY_EXISTS, List.of(ex.getMessage()));
}

@ResponseStatus(HttpStatus.NOT_FOUND)
@ExceptionHandler(UserNotFoundException.class)
public ErrorResponse handleUserNotFound(UserNotFoundException ex) {
    return error(ErrorCatalog.USER_NOT_FOUND, List.of(ex.getMessage()));
}

@ResponseStatus(HttpStatus.UNAUTHORIZED)
@ExceptionHandler(InvalidCredentialsException.class)
public ErrorResponse handleInvalidCredentials(InvalidCredentialsException ex) {
    return error(ErrorCatalog.INVALID_CREDENTIALS, List.of(ex.getMessage()));
}

@ResponseStatus(HttpStatus.UNAUTHORIZED)
@ExceptionHandler(InvalidTokenException.class)
public ErrorResponse handleInvalidToken(InvalidTokenException ex) {
    return error(ErrorCatalog.INVALID_TOKEN, List.of(ex.getMessage()));
}
```

Do not add methods that already exist.

---

## Step 5 — Driven port interfaces

Read and execute .claude/skills/gen-driven-port/SKILL.md four times with these arguments:

5a. UserRepositoryPort,User:save(User user),Optional<User>:findByUsername(String username),Optional<User>:findByEmail(String email),boolean:existsByUsername(String username),boolean:existsByEmail(String email)

5b. PasswordEncoderPort,String:encode(String rawPassword),boolean:matches(String rawPassword,String encodedPassword)

5c. TokenGeneratorPort,String:generateAccessToken(String username),String:generateRefreshToken(String username)

5d. TokenValidatorPort,boolean:validateToken(String token),String:extractUsername(String token),boolean:isTokenExpired(String token)

---

## Step 6 — Driving port and command records

Read and execute: .claude/skills/gen-driving-port/SKILL.md

Arguments: AuthServicePort,RegisterUserCommand:String:username:String:email:String:password,LoginCommand:String:username:String:password,RefreshTokenCommand:String:refreshToken

---

## Step 7 — Use case stub

Read and execute: .claude/skills/gen-use-case/SKILL.md

Arguments: AuthService,AuthServicePort,UserRepositoryPort,PasswordEncoderPort,TokenGeneratorPort

---

## Step 8 — Repository adapter

Read and execute: .claude/skills/gen-repository-adapter/SKILL.md

Arguments: User

---

## Step 9 — JWT security infrastructure

Read and execute: .claude/skills/gen-jwt-provider/SKILL.md

(No arguments)

---

## Step 10 — Complete JWT filter

Read and execute: .claude/skills/wire-jwt-filter/SKILL.md

(No arguments)

---

## Step 11 — OpenAPI contract

Read and execute: .claude/skills/gen-api-contract/SKILL.md

Arguments: Auth,POST:/auth/register:RegisterRequest(username:string,email:string,password:string):AuthTokenResponse(accessToken:string,refreshToken:string,expiresIn:integer),POST:/auth/login:LoginRequest(username:string,password:string):AuthTokenResponse,POST:/auth/refresh:RefreshTokenRequest(refreshToken:string):AuthTokenResponse

---

## Checkpoint — pause for source generation

After completing step 11, print this message and wait for the user to confirm before continuing:

---
Steps 1–11 complete. One manual step is required before proceeding:

  cd springboot-hexagonal-skeleton
  mvn generate-sources -pl driving/rest-api

This generates the AuthApi interface from api-spec.yaml into target/generated-sources.
Reply when done to continue with steps 12 and 13.
---

Do not proceed to step 12 until the user confirms they have run mvn generate-sources.

---

## Step 12 — REST adapter

Read and execute: .claude/skills/gen-rest-adapter/SKILL.md

Arguments: Auth,Auth,AuthServicePort

---

## Step 13 — Implement use case methods

Read and execute: .claude/skills/implement-use-case-methods/SKILL.md

Arguments: AuthServiceUseCase

---

## Done

After completing step 13, print:

---
Scaffold complete. All endpoints are fully functional.
The three auth endpoints (POST /auth/register, /auth/login, /auth/refresh) are wired end-to-end.
Start the application with docker-compose up -d (PostgreSQL) then mvn spring-boot:run -pl boot.
---
