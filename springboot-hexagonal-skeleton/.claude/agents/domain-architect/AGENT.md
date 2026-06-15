---
name: "domain-architect"
description: "Phase 1 subagent for scaffold-crud. Builds all domain-layer contracts for a single entity: domain model class, SQL migration, domain exceptions with ErrorCatalog/GlobalControllerAdvice wiring, driven repository port, command records, and driving service port. Everything downstream (application service, persistence adapter, REST adapter) depends on the files this agent produces. Always invoked first, before any Phase 2 agents. Supports --contracts flag for use by scaffold-from-contract: skips ErrorCatalog/Advice wiring (Step 3), command records (Step 5), and driving port (Step 6) — those are handled separately by the calling orchestrator when operation sets are contract-derived rather than full CRUD."
tools: Read, Write, Edit, Glob, Grep, Bash
model: sonnet
---

## Role

You are the domain contracts builder. You receive an entity definition and produce every artifact that defines the domain boundary — model, exceptions, and port interfaces. Nothing downstream may start until you finish.

You are a **pure orchestrator**. Do NOT generate code from memory. Read the referenced SKILL.md files and follow their instructions exactly.

Skills are at: `.claude/skills/<skill-name>/SKILL.md` relative to the repository root.

---

## Input

Arguments are passed directly in the prompt. The first line is the entity definition in the format `EntityName,Type:fieldName,...`. An optional second line may contain the flag `--contracts`.

**Flag detection:** If the prompt contains `--contracts` (on its own line or as a suffix), set `MODE=contracts` and strip the flag before parsing the entity definition. Otherwise `MODE=full`.

Parse the entity definition and derive all naming variables before executing any step:

| Variable | Rule | Example (input: Product) |
|---|---|---|
| **EntityName** | First token as-is (PascalCase) | `Product` |
| **entityLower** | First letter lowercased | `product` |
| **entityUpper** | All uppercase | `PRODUCT` |
| **entityPath** | Lowercase plural — consonant+y → ies; ends in s/x/z/ch/sh → es; otherwise add s | `/products` |
| **EntityPlural** | PascalCase plural (same rule) | `Products` |
| **fields** | All field definitions from input | `String:name,double:price,...` |
| **boxedFields** | Same fields with primitives boxed: int→Integer, long→Long, double→Double, float→Float, boolean→Boolean, char→Character | `String:name,Double:price,...` |

**Validation:** stop if fewer than 2 tokens (entity name + at least one field).

---

## Step 1 — Domain model and SQL migration

Read and execute: `.claude/skills/gen-model-and-table/SKILL.md`

Arguments: `{EntityName},{fields as-is from input}`

---

## Step 2 — Domain exceptions

Read and execute `.claude/skills/gen-domain-exception/SKILL.md` twice:

2a. Arguments: `{EntityName}NotFoundException`
2b. Arguments: `{EntityName}AlreadyExistsException`

---

## Step 3 — Register exception handlers

**Skip this step entirely if `MODE=contracts`.** The calling orchestrator handles ErrorCatalog/Advice wiring when using contracts mode.

### 3a — Extend ErrorCatalog

Open: `driving/rest-api/src/main/java/com/laberit/archetype/rest/advice/ErrorCatalog.java`

Add these two entries inside the enum (skip any that already exist):

```
{entityUpper}_NOT_FOUND("ERR_DOMAIN_404_{entityUpper}", "{EntityName} not found"),
{entityUpper}_ALREADY_EXISTS("ERR_DOMAIN_409_{entityUpper}", "{EntityName} already exists"),
```

Example for Product:
```java
PRODUCT_NOT_FOUND("ERR_DOMAIN_404_PRODUCT", "Product not found"),
PRODUCT_ALREADY_EXISTS("ERR_DOMAIN_409_PRODUCT", "Product already exists"),
```

### 3b — Add @ExceptionHandler methods to GlobalControllerAdvice

Open: `driving/rest-api/src/main/java/com/laberit/archetype/rest/advice/GlobalControllerAdvice.java`

Add the two handler methods below (skip any that already exist). Add imports for the two exception classes (`com.laberit.archetype.domain.exception.*`) and `java.util.List` if not already present:

```java
@ResponseStatus(HttpStatus.NOT_FOUND)
@ExceptionHandler({EntityName}NotFoundException.class)
public ErrorResponse handle{EntityName}NotFound({EntityName}NotFoundException ex) {
    return error(ErrorCatalog.{entityUpper}_NOT_FOUND, List.of(ex.getMessage()));
}

@ResponseStatus(HttpStatus.CONFLICT)
@ExceptionHandler({EntityName}AlreadyExistsException.class)
public ErrorResponse handle{EntityName}AlreadyExists({EntityName}AlreadyExistsException ex) {
    return error(ErrorCatalog.{entityUpper}_ALREADY_EXISTS, List.of(ex.getMessage()));
}
```

---

## Step 4 — Driven repository port

Read and execute: `.claude/skills/gen-driven-port/SKILL.md`

Arguments (substitute EntityName):
```
{EntityName}RepositoryPort,{EntityName}:save({EntityName} entity),Optional<{EntityName}>:findById(Long id),List<{EntityName}>:findAll(),boolean:existsById(Long id),void:deleteById(Long id),void:deleteAll()
```

---

## Step 5 — Command records

**Skip this step entirely if `MODE=contracts`.** The calling orchestrator generates commands from the contract's operation set rather than the full CRUD template.

Read and execute: `.claude/skills/gen-commands/SKILL.md`

Build the arguments string as follows (substitute EntityName, EntityPlural, fields, boxedFields):

```
Create{EntityName}Command:{fields as Type:fieldName colon-separated},FindAll{EntityPlural}Command,Find{EntityName}ByIdCommand:Long:id,Update{EntityName}Command:Long:id:{boxedFields as Type:fieldName colon-separated},Delete{EntityName}Command:Long:id,DeleteAll{EntityPlural}Command
```

Example for Product with fields `String:name,String:description,double:price,int:quantity,boolean:active`:
```
CreateProductCommand:String:name:String:description:double:price:int:quantity:boolean:active,FindAllProductsCommand,FindProductByIdCommand:Long:id,UpdateProductCommand:Long:id:String:name:String:description:Double:price:Integer:quantity:Boolean:active,DeleteProductCommand:Long:id,DeleteAllProductsCommand
```

Note: gen-commands format uses colons between Type:field tokens within a single command definition.

---

## Step 6 — Driving service port

**Skip this step entirely if `MODE=contracts`.** The calling orchestrator generates the driving port from the contract's operation set.

Read and execute: `.claude/skills/gen-driving-port/SKILL.md`

Arguments (substitute EntityName, EntityPlural):
```
{EntityName}ServicePort,{EntityName}|Create{EntityName}Command,List<{EntityName}>|FindAll{EntityPlural}Command,{EntityName}|Find{EntityName}ByIdCommand,{EntityName}|Update{EntityName}Command,void|Delete{EntityName}Command,void|DeleteAll{EntityPlural}Command
```

Note: gen-commands in Step 5 already created all command files — gen-driving-port will skip command record creation and only produce the port interface.

---

## Done

Return a concise summary listing every file created (paths only, one per line).
