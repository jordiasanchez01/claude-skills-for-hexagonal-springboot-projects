---
name: gen-driving-port
description: |
  Creates a driving port interface and its command records in the application module.
  Usage: gen-driving-port ServicePortName,CommandName:Type:field:Type:field,...
  Each command token is CommandName:Type1:field1:Type2:field2...
  A bare CommandName (no colon-separated fields) creates an empty record.
  Prefix any command token with ReturnType| to override the inferred return type: List<Product>|FindAllProductsCommand
  Example: gen-driving-port AuthServicePort,RegisterUserCommand:String:username:String:email:String:password,LoginCommand:String:username:String:password,RefreshTokenCommand:String:refreshToken
  Example with explicit return types: gen-driving-port ProductServicePort,Product|CreateProductCommand,List<Product>|FindAllProductsCommand,void|DeleteProductCommand:Long:id
---

Parse $ARGUMENTS:
- First token: driving port interface name (PascalCase)
- Remaining tokens: command definitions, each in one of these forms:
  - `CommandName:Type1:field1:Type2:field2...` — command with fields and inferred return type
  - `CommandName` — empty command record with inferred return type
  - `ReturnType|CommandName:Type1:field1:Type2:field2...` — command with fields and explicit return type
  - `ReturnType|CommandName` — command with no fields and explicit return type

Validate:
- Fewer than 2 tokens → stop: "Provide port name and at least one command."
- Each token (after stripping an optional `ReturnType|` prefix) must start with a PascalCase name

---

## Task 1 — Command Records

For each command token, extract the command definition (the part after `ReturnType|` if that prefix is present, otherwise the full token).

Derive the target file path:
`springboot-hexagonal-skeleton/application/src/main/java/com/laberit/archetype/ports/driving/command/<CommandName>.java`

**If the file already exists, skip it.** Do not overwrite existing command records.

If the file does not exist, create it:
- Package: `com.laberit.archetype.ports.driving.command`
- A `public record` with the specified fields in the given order (or no fields for an empty record)
- No annotations, no Lombok
- Import java.* types as needed

---

## Task 2 — Driving Port Interface

Create:
`springboot-hexagonal-skeleton/application/src/main/java/com/laberit/archetype/ports/driving/<ServicePortName>.java`

The interface must:
- Be in package `com.laberit.archetype.ports.driving`
- Declare one method per command using these rules:

**Method name:** strip the `Command` suffix from the command name and lowercase the first character.
  - `CreateProductCommand` → `createProduct`
  - `FindAllProductsCommand` → `findAllProducts`
  - `FindProductByIdCommand` → `findProductById`
  - `LoginCommand` → `login`
  - `RegisterUserCommand` → `registerUser`

**Return type:** use the explicit return type from the `ReturnType|` prefix if present; otherwise infer:
  - Command name starts with `Register`/`Create`/`Add` → domain model matching the name, or `void` if no domain type is obvious
  - Command name starts with `Login`/`Authenticate`/`Refresh` → `AuthToken` (from `com.laberit.archetype.domain.model`)
  - Command name starts with `Find`/`Get` → `Optional<DomainType>`
  - All other commands → `void`

- Each method takes its command record as the sole parameter
- Import command types from `com.laberit.archetype.ports.driving.command`
- Import domain model types from `com.laberit.archetype.domain.model` as needed
- Import `java.util.List` and `java.util.Optional` as needed
- No framework annotations
