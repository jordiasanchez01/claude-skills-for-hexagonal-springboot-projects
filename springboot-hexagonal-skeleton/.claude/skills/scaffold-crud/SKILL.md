---
name: scaffold-crud
description: |
  CRUD orchestrator. Scaffolds a complete REST CRUD feature for a new domain entity: domain model, SQL migration, domain exceptions with HTTP error mappings, driven repository port, command records, driving service port, use case with full CRUD logic, JPA persistence adapter, OpenAPI contract (POST create, GET by id, GET all, PATCH update, DELETE by id, DELETE all), and REST adapter.
  Usage: scaffold-crud EntityName,Type:field,Type:field,...
  Example: scaffold-crud Product,String:name,String:description,double:price,int:quantity,boolean:active
  Prerequisite: scaffold-auth must have been run first. CRUD endpoints fall under anyRequest().authenticated() in SecurityConfig, so they require a valid JWT to be accessible. Without scaffold-auth the real JwtAuthenticationFilter is not wired and every CRUD request returns 401.
---

## Parse arguments

Parse $ARGUMENTS as a comma-separated list:
- First token: entity class name in PascalCase (e.g. `Product`)
- Remaining tokens: field definitions in `Type:fieldName` format (e.g. `String:name`, `double:price`)

Validate:
- Fewer than 2 tokens → stop: "Provide an entity name and at least one field. Example: scaffold-crud Product,String:name,double:price"
- Any token after the first that does not match `Type:fieldName` → list the offending tokens and stop

**Double field warning:** Scan the field list for `double` or `Double` types. For each one found, print before proceeding (do not stop — informational only):

> ⚠ Warning: `{EntityName}.{fieldName}` is typed `Double`. `Double` uses floating-point representation and cannot exactly store most decimal values — rounding errors accumulate silently, making it unsuitable for monetary amounts or any field where exact decimal precision matters. Consider `BigDecimal` instead — it maps to `DECIMAL(19,2)` in Postgres and is supported end-to-end.

Derive all names used throughout this skill:

| Variable | Rule | Example (input: Product) |
|---|---|---|
| **EntityName** | First token as-is (PascalCase) | `Product` |
| **entityLower** | EntityName with first letter lowercased | `product` |
| **entityUpper** | EntityName fully uppercased | `PRODUCT` |
| **entityPath** | Lowercase plural URL path — apply English pluralization: consonant+y → ies; ends in s/x/z/ch/sh → add es; otherwise add s | `/products` |
| **EntityPlural** | PascalCase plural (same rule as entityPath but PascalCase) | `Products` |
| **fields** | All field definitions from the input | `String:name, String:description, double:price, int:quantity, boolean:active` |
| **boxedFields** | Same fields with Java primitives replaced by boxed types (int→Integer, long→Long, double→Double, float→Float, boolean→Boolean, char→Character) | `String:name, String:description, Double:price, Integer:quantity, Boolean:active` |

---

## Execution strategy

This skill uses parallel subagents to reduce wall-clock time. Execution proceeds in three phases:

- **Phase 1 (blocking):** one `domain-architect` agent builds all domain contracts. Nothing else starts until it finishes.
- **Phase 2 (parallel):** three agents run simultaneously, each writing to its own isolated directory slice. The `rest-adapter-builder` in this phase writes the OpenAPI contract only and then stops — generated sources do not exist yet.
- **[Checkpoint]:** user runs `mvn generate-sources -pl driving/rest-api`.
- **Phase 3 (sequential):** `rest-adapter-builder` is invoked again; it detects the generated sources and produces the REST mapper and controller.

---

## Phase 1 — Domain contracts (blocking)

Spawn agent: `domain-architect`

Prompt:
```
{EntityName},{fields as-is from $ARGUMENTS}
```

Wait for this agent to complete before proceeding. It produces:
- Domain model class + SQL migration
- Domain exception classes
- ErrorCatalog entries + GlobalControllerAdvice handler methods
- Driven repository port interface
- Command record classes
- Driving service port interface

---

## Phase 2 — Parallel adapters

After Phase 1 completes, spawn the following THREE agents simultaneously in a single message (multiple Agent tool calls in one response):

### Agent 1 — application-service-builder

Prompt:
```
{EntityName},{fields as-is from $ARGUMENTS}
```

Writes to: `application/services/`

### Agent 2 — persistence-adapter-builder

Prompt:
```
{EntityName}
```

Writes to: `driven/postgres-repository/`

### Agent 3 — rest-adapter-builder (Phase A — contract only)

Prompt:
```
{EntityName},{fields as-is from $ARGUMENTS}
```

Writes to: `driving/rest-api/src/main/resources/contracts/api-spec.yaml`

This agent will self-detect that the generated API interface does not yet exist and will write the OpenAPI contract entries only, then stop.

Wait for all three agents to complete before continuing.

---

## Checkpoint — pause for source generation

After all Phase 2 agents have finished, print this message and wait for the user to confirm before continuing:

---
Phase 1 and Phase 2 complete. One manual step is required before proceeding:

  mvn generate-sources -pl driving/rest-api

This compiles the OpenAPI contract into the {EntityName}Api interface under target/generated-sources.
Reply when done to continue with Phase 3 (REST adapter generation).
---

Do not proceed to Phase 3 until the user confirms they have run mvn generate-sources.

---

## Phase 3 — REST adapter

Spawn agent: `rest-adapter-builder`

Prompt:
```
{EntityName},{fields as-is from $ARGUMENTS}
```

This agent will self-detect that the generated API interface now exists and will produce:
- `driving/rest-api/src/main/java/com/laberit/archetype/rest/mapper/{EntityName}RestMapper.java`
- `driving/rest-api/src/main/java/com/laberit/archetype/rest/adapter/{EntityName}RestAdapter.java`

Wait for this agent to complete.

---

## Done

After Phase 3 completes, derive `entityPath` using the same pluralisation rule above and print:

---
Scaffold complete. {EntityName} CRUD endpoints are fully wired end-to-end.

Endpoints created:
  POST   {entityPath}         — create a new {entityLower}
  GET    {entityPath}         — list all {entityLower} entries
  GET    {entityPath}/{id}    — get a single {entityLower} by id
  PATCH  {entityPath}/{id}    — partially update a {entityLower}
  DELETE {entityPath}/{id}    — delete a {entityLower} by id
  DELETE {entityPath}         — delete all {entityLower} entries

Start the application with docker-compose up -d then mvn spring-boot:run -pl boot.
---
