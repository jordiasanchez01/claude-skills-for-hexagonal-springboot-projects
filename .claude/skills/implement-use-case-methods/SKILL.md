---
name: implement-use-case-methods
description: |
  Reads a use-case stub class and implements all UnsupportedOperationException stub methods with working logic.
  Infers intent from method names, command fields, return types, and available port operations.
  Detects and adds missing port dependencies, and extends port interfaces (plus their adapters) when a method needs something the port doesn't yet expose.
  Usage: implement-use-case UseCaseName
  Example: implement-use-case AuthServiceUseCase
---

Parse $ARGUMENTS as a use case class name. Normalize: if it doesn't end in UseCase, append it.

Locate the stub class at:
springboot-hexagonal-skeleton/application/src/main/java/com/laberit/archetype/services/<UseCaseName>.java

---

## Step 1 — Read the stub class

Read the file. Extract:
- The driving port interface it implements
- All driven port fields (the private final fields)
- Every method whose body is `throw new UnsupportedOperationException(...)`
- For each stub method: name, return type, command parameter type and its record fields

Do not touch methods that are already implemented.

---

## Step 2 — Read all dependencies

Read in parallel:
- The driving port interface from com.laberit.archetype.ports.driving/
- Every driven port interface currently injected, from com.laberit.archetype.ports.driven/ (and .token/ subpackage for token ports)
- Every command record referenced in the stub methods, from com.laberit.archetype.ports.driving/command/
- Every domain model appearing in return types or port method signatures, from com.laberit.archetype.domain.model/
- All domain exceptions from com.laberit.archetype.domain.exception/

---

## Step 3 — Detect missing port dependencies

Examine each stub method and determine whether the implementation will require a driven port that is NOT currently injected. Rules:

| Method name pattern | Port required |
|---|---|
| refresh / rotate / renew (token in command) | TokenValidatorPort |
| login / authenticate / signIn | PasswordEncoderPort |
| register / create / add (password in command) | PasswordEncoderPort |
| Any method that saves or queries an entity | The matching RepositoryPort |
| Any method that returns a token type | TokenGeneratorPort |

For each missing port: add `private final <PortType> <portField>;` to the field list. @RequiredArgsConstructor injects it automatically — do not add a constructor.

Read the missing port interface so you understand its available methods before implementing.

---

## Step 4 — Detect missing port methods

Before implementing, check whether the logic will need a method that doesn't exist on a port yet.

**Token expiration**: If any method returns a token-type domain record (e.g. AuthToken) that has an expiresIn field, the implementation needs to populate it. Check whether TokenGeneratorPort declares `long getAccessExpirationMs()`. If it does not:

1. Add it to TokenGeneratorPort:
   springboot-hexagonal-skeleton/application/src/main/java/com/laberit/archetype/ports/driven/token/TokenGeneratorPort.java

2. Find the adapter that implements TokenGeneratorPort (search in driven/security-provider for a class that implements TokenGeneratorPort). Add the implementation:
   ```java
   @Override
   public long getAccessExpirationMs() {
       return accessExpirationMs;  // the @Value-injected field
   }
   ```
   The adapter already has `@Value("${security.jwt.access-expiration-ms}") private long accessExpirationMs;` — return it directly.

Do not add any other port methods unless you can identify a clear, specific gap the same way.

---

## Step 5 — Implement each stub method

Use the following patterns based on the method name. Apply judgment where names deviate from these patterns.

### register / create / add

1. For each field in the command that represents a unique identifier (username, email, name, code, slug):
   - Call the matching `existsByX` on the repository port
   - If true: throw the appropriate `*AlreadyExistsException` from domain/exception
2. If the command contains a `password` field:
   - Replace its value with `passwordEncoderPort.encode(command.password())`
3. Build the domain entity using `.builder()`, mapping all command fields
   - Set `enabled = true` if the domain model has an `enabled` field
4. Call `repositoryPort.save(entity)`
5. If the return type is a token type: `return buildAuthToken(command.<primaryIdentifier>())`
   If the return type is the domain entity: return the saved entity

### login / authenticate / signIn

1. Find the user by their primary identifier (username, email) using `findByX` on the repository port
   - `.orElseThrow(() -> new InvalidCredentialsException("Invalid username or password"))`
   - Use the *same* message for not-found and wrong-password to prevent username enumeration
2. If the domain model has an `enabled` field: check `if (!user.isEnabled())` → throw `InvalidCredentialsException("Account is disabled")`
3. Verify the password: `if (!passwordEncoderPort.matches(command.password(), user.getPasswordHash()))` → throw `InvalidCredentialsException("Invalid username or password")`
4. `return buildAuthToken(user.getUsername())`

### refresh / rotate / renew (token-based)

1. `if (!tokenValidatorPort.validateToken(command.<tokenField>())) throw new InvalidTokenException("... is invalid or expired")`
2. `String username = tokenValidatorPort.extractUsername(command.<tokenField>())`
3. Verify the user exists and is enabled via the repository port:
   `repositoryPort.findByUsername(username).filter(User::isEnabled).orElseThrow(() -> new InvalidTokenException("User not found or account disabled"))`
4. `return buildAuthToken(username)`

### find / get

1. Query via repository port
2. `.orElseThrow(() -> new <Entity>NotFoundException("..."))`
3. Return the domain entity

### update

1. Find the existing entity — throw `NotFoundException` if absent
2. Apply command fields to the found entity (use setters or build a new instance)
3. Save and return the updated entity

### delete / remove

1. Find the entity to confirm it exists — throw `NotFoundException` if absent
2. Call the delete method on the repository port

---

## Step 6 — Extract private helpers

If two or more methods produce the same token-type return value, extract a private helper instead of duplicating the construction:

```java
private <TokenType> buildAuthToken(String username) {
    return new <TokenType>(
            tokenGeneratorPort.generateAccessToken(username),
            tokenGeneratorPort.generateRefreshToken(username),
            tokenGeneratorPort.getAccessExpirationMs() / 1000
    );
}
```

Adjust `<TokenType>` and field order to match the actual domain record constructor. Only extract this helper if getAccessExpirationMs() exists on the port (either pre-existing or added in Step 4).

---

## Step 7 — Write the final class

Rewrite the use case file with:
- All stub methods replaced by the implementations from Steps 5–6
- Any new private final field dependencies added alongside the existing ones
- The private helper method appended after the public methods
- All imports added (domain exceptions, domain models, new port types)
- No `UnsupportedOperationException` remaining

Do not change the class name, package, annotations, or any already-implemented methods.

If any ports were extended in Step 4, confirm those files have been written before finishing.
