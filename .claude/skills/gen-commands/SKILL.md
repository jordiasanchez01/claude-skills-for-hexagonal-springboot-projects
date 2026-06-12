---
name: gen-commands
description: |
  Creates one or more Java command record classes in application/ports/driving/command/.
  Usage: gen-commands CommandName:Type:field:Type:field,...,EmptyCommand,...
  A bare CommandName token (no colon-separated fields) creates an empty record.
  Example: gen-commands CreateProductCommand:String:name:double:price:boolean:active,FindAllProductsCommand,FindProductByIdCommand:Long:id
  Skips any command whose file already exists.
---

Parse $ARGUMENTS as a comma-separated list of command definitions.

Each token has one of two forms:
- `CommandName:Type1:field1:Type2:field2...` — creates a record with the listed fields
- `CommandName` (no colons) — creates an empty record with no fields

Validate:
- Empty or blank input → stop: "Provide at least one command definition. Example: gen-commands CreateProductCommand:String:name:double:price,FindAllProductsCommand"
- Any token that is not a valid PascalCase name (optionally followed by colon-separated Type:field pairs) → list the offending tokens and stop

For each command definition:

1. Derive the target file path:
   `springboot-hexagonal-skeleton/application/src/main/java/com/laberit/archetype/ports/driving/command/<CommandName>.java`

2. If the file already exists, skip this command and move to the next.

3. If the file does not exist, create it with the following rules:
   - Package: `com.laberit.archetype.ports.driving.command`
   - A `public record` with the name `<CommandName>`
   - Fields declared in the order given (or no fields for an empty record)
   - No annotations, no Lombok
   - Add `import java.*` types as needed (e.g. `java.util.List`, `java.util.Optional` if used)

Examples:

`CreateProductCommand:String:name:double:price:boolean:active` →
```java
package com.laberit.archetype.ports.driving.command;

public record CreateProductCommand(String name, double price, boolean active) {}
```

`FindAllProductsCommand` (empty) →
```java
package com.laberit.archetype.ports.driving.command;

public record FindAllProductsCommand() {}
```
