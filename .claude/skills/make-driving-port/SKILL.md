---
name: make-driving-port
description: |
  Creates a driving port interface and its command records in the application module.
  Usage: make-driving-port ServicePortName,CommandName:Type:field:Type:field,...
  Each command after the port name is CommandName:Type1:field1:Type2:field2...
  Example: make-driving-port AuthServicePort,RegisterUserCommand:String:username:String:email:String:password,LoginCommand:String:username:String:password,RefreshTokenCommand:String:refreshToken
---

Parse $ARGUMENTS:
- First token: driving port interface name (PascalCase)
- Remaining tokens: command definitions, each in format CommandName:Type1:field1:Type2:field2...

Validate:
- Fewer than 2 tokens → stop: "Provide port name and at least one command."
- Each command token must start with a PascalCase name followed by at least one :Type:field pair

---

## Task 1 — Command Records

For each command definition, create:
springboot-hexagonal-skeleton/application/src/main/java/com/laberit/archetype/ports/driving/command/<CommandName>.java

Each command must:
- Be in package com.laberit.archetype.ports.driving.command
- Be a Java record with the specified fields in the given order
- No annotations, no Lombok (records are immutable value types by default)
- Import java.* types as needed

## Task 2 — Driving Port Interface

Create:
springboot-hexagonal-skeleton/application/src/main/java/com/laberit/archetype/ports/driving/<ServicePortName>.java

The interface must:
- Be in package com.laberit.archetype.ports.driving
- Declare one method per command. Infer the return type by convention:
  - Command name starts with Register/Create/Add → return the matching domain model (e.g. User) or void if no domain type is obvious
  - Command name starts with Login/Authenticate/Refresh → return AuthToken (from com.laberit.archetype.domain.model)
  - Command name starts with Find/Get → return Optional<DomainType>
  - All other commands → return void
- Each method takes its command record as the sole parameter
- Import command types from com.laberit.archetype.ports.driving.command
- Import domain model types from com.laberit.archetype.domain.model as needed
- No framework annotations
