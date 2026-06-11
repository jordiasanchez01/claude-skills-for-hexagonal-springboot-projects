---
name: make-driven-port
description: |
  Creates a driven port interface in application/ports/driven/.
  Usage: make-driven-port InterfaceName,ReturnType:methodName(ParamType paramName),...
  Example: make-driven-port UserRepositoryPort,User:save(User user),Optional<User>:findByUsername(String username),boolean:existsByUsername(String username)
  Interfaces whose names contain "Token" or "Jwt" are automatically placed in the token/ subpackage.
---

Parse $ARGUMENTS:
- First token: interface name (PascalCase)
- Remaining tokens: method signatures in format ReturnType:methodName(ParamType paramName,...)

Validate:
- Fewer than 2 tokens → stop: "Provide interface name and at least one method. Example: make-driven-port UserRepositoryPort,User:save(User user)"

Determine placement:
- If InterfaceName contains "Token" or "Jwt" → subpackage token, package suffix .token, path subfolder token/
- Otherwise → no subpackage

Create the file at:
springboot-hexagonal-skeleton/application/src/main/java/com/laberit/archetype/ports/driven/[token/]<InterfaceName>.java

The interface must:
- Be in package com.laberit.archetype.ports.driven[.token]
- Be a public Java interface
- Declare each method from the input as a public abstract method signature (no body, no default)
- No framework annotations
- Add necessary imports:
  - Domain model types from com.laberit.archetype.domain.model
  - java.util.Optional if any method uses Optional
  - java.util.List if any method uses List
