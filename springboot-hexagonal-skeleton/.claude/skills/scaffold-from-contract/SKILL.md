---
name: scaffold-from-contract
description: |
  Contract-first orchestrator. Reads an existing OpenAPI contract from the contracts directory, resolves any $ref references to other .yaml files, discovers domain entities from path definitions, derives field types from request schemas, and scaffolds the complete hexagonal architecture for each discovered entity.
  Runs after scaffold-auth (calls it automatically if not yet run).
  Handles single-file and multi-file contracts.
  Handles User model conflicts additively (never removes auth fields).
  No arguments. Contract must exist at: driving/rest-api/src/main/resources/contracts/api-spec.yaml
---

No argument parsing needed.

The contracts directory is: `driving/rest-api/src/main/resources/contracts/`

---

## Step 1 — Ensure scaffold-auth prerequisite

Check whether scaffold-auth has already been run by looking for:
`application/src/main/java/com/laberit/archetype/services/AuthServiceUseCase.java`

**If that file does NOT exist** (project not yet scaffolded):

First, preserve the user's contract: copy the resolved contents of the api-spec.yaml into memory before scaffold-auth touches anything.

Then check whether the contract already defines `/auth/*` paths (register, login, refresh) or their schemas (RegisterRequest, LoginRequest, RefreshTokenRequest, AuthTokenResponse):

- If YES: the contract is authoritative for auth. Set a flag **CONTRACT_HAS_AUTH = true**.
  Verify the auth schemas match the standard scaffold-auth signatures:
  - `RegisterRequest` must have: `username` (string), `email` (string), `password` (string)
  - `LoginRequest` must have: `username` (string), `password` (string)
  - `RefreshTokenRequest` must have: `refreshToken` (string)
  - `AuthTokenResponse` must have: `accessToken` (string), `refreshToken` (string), `expiresIn` (integer)
  If any schema exists but has different fields, print a warning:
  > "Warning: your contract defines {SchemaName} with different fields than the standard auth scaffold expects. The generated AuthRestAdapter implements the interface derived from your schema — ensure it is compatible with AuthServicePort."
  Do not abort; proceed and let the user resolve any compile mismatch after generation.

- If NO: scaffold-auth will add standard auth paths/schemas to the contract. Set **CONTRACT_HAS_AUTH = false**.

Now run scaffold-project to create the Maven infrastructure:
- Read and execute: `.claude/skills/scaffold-project/SKILL.md`
- scaffold-project Step 11 creates `api-spec.yaml` only if missing — the user's file is preserved.

Then run scaffold-auth domain layers (Steps 1–10 of scaffold-auth, which create the User model, exceptions, ports, JWT infrastructure, and — if CONTRACT_HAS_AUTH is false — the auth OpenAPI contract entries):
- Read and execute: `.claude/skills/scaffold-auth/SKILL.md`

scaffold-auth has its own checkpoint (mvn generate-sources). **At this checkpoint, the user's entity paths are already present in api-spec.yaml, so `mvn generate-sources` will compile ALL API interfaces — both auth and entity interfaces — in one pass.**

Set a flag: **SOURCES_ALREADY_GENERATED = true**

Wait for user confirmation of the scaffold-auth checkpoint before continuing.

After scaffold-auth completes, continue to Step 2.

**If the file already exists** (scaffold-auth was previously run):

Set **SOURCES_ALREADY_GENERATED = false**. Continue to Step 2.

---

## Step 2 — Read and resolve the contract

Read the root contract file:
`driving/rest-api/src/main/resources/contracts/api-spec.yaml`

Scan the entire file for `$ref` values that point to local files — any `$ref` whose value ends in `.yaml` or `.yml` and does not start with `#`. Examples:
- `$ref: './paths/products.yaml'` → local file
- `$ref: './schemas/pet.yaml'` → local file
- `$ref: '#/components/schemas/Pet'` → internal anchor, skip

For each local `$ref` found:
1. Resolve the path relative to the contracts directory
2. Read that file
3. Merge its content into the working contract model in memory

Repeat until no unresolved local `$ref` values remain (referenced files may themselves reference other files).

The result is a single fully-merged contract model in memory. All further steps operate on this merged model.

---

## Step 3 — Discover entity catalogue

From the merged contract's `paths:` section, collect every path key.

**Filter out auth paths**: discard any path whose first non-empty segment is `auth` (e.g. `/auth/register`, `/auth/login`, `/auth/refresh`).

**Derive entity names** from the remaining paths using this algorithm:
1. Split the path on `/`, discard empty segments and any `{param}` segments
2. Take the first non-param segment (e.g. `/products/{id}` → `products`)
3. Convert to PascalCase: split on `-` and `_`, capitalise each part, rejoin (e.g. `order-lines` → `OrderLines`)
4. Singularise the last word of the PascalCase name using these rules (applied to the last capitalised word only):
   - Ends in `ies` → replace with `y` (e.g. `Categories` → `Category`, `UserCategories` → `UserCategory`)
   - Ends in `ses`, `xes`, `zes`, `ches`, `shes` → remove `es` (e.g. `Addresses` → `Address`)
   - Ends in `s` but not `ss` → remove `s` (e.g. `Products` → `Product`, `Pets` → `Pet`, `OrderLines` → `OrderLine`)
   - Otherwise → leave unchanged
5. Result is the EntityName in PascalCase (e.g. `Pet`, `Product`, `OrderLine`, `Category`)

**Group paths by EntityName**: collect all paths and operations that belong to each entity.

**Collect the API tag** for each entity: from any operation under that entity's paths, take the first element of the `tags` array. If no tag is present, default to the EntityName.

The result is an entity catalogue: a list of `{ EntityName, ApiTag, paths and operations }` entries.

---

## Step 4 — Derive entity field definitions

For each entity in the catalogue, derive its Java field list using this priority order:

**Primary source — `Create{EntityName}Request` schema:**
Look in `components.schemas` for a schema named `Create{EntityName}Request` (or `create_{entity_name}_request`, case-insensitive). If found, use its `properties` as the field list.

**Fallback — `{EntityName}Response` schema:**
If no Create request schema exists, look for `{EntityName}Response`. Use its properties minus any `id` field.

**Fallback — POST requestBody schema:**
If neither schema exists, find the POST operation under the entity's paths and read its `requestBody.content.application/json.schema.properties`.

If no field source is found for an entity, record it as **undetermined** and skip code generation for that entity (print a warning listing the entity name and note that a Create request schema could not be found).

**OpenAPI → Java type mapping:**

| OpenAPI type | format | Java type |
|---|---|---|
| `string` | any | `String` |
| `integer` | (none) or `int32` | `int` |
| `integer` | `int64` | `Long` |
| `number` | `double` or (none) | `double` |
| `number` | `float` | `float` |
| `boolean` | any | `boolean` |
| `string` | `date` | `LocalDate` |
| `string` | `date-time` | `LocalDateTime` |

For unknown types: use `String` and append a `// TODO: verify type for '<original>'` comment in the generated model.

The result per entity is a list of `Type:fieldName` pairs, e.g. `String:name,String:species,int:birthYear,String:owner`.

---

## Step 5 — Classify entities

For each entity in the catalogue, determine its classification:

**Class A — New entity:** No existing domain model file at:
`application/src/main/java/com/laberit/archetype/domain/model/{EntityName}.java`
→ Full scaffold required (Steps 6a through 6i).

**Class B — User conflict:** EntityName is `User` AND the file above exists (scaffold-auth created it).
→ Run conflict resolution (Step 5b), then generate management layers only (Steps 6e through 6i), skipping model, exceptions, and repository layers.

**Class C — Already scaffolded:** Non-User entity where the domain model already exists.
→ Skip all scaffold steps. Print: "Skipping {EntityName} — domain model already exists."

### Step 5b — User conflict resolution

Read the existing User domain model:
`application/src/main/java/com/laberit/archetype/domain/model/User.java`

Extract its current field names. Compare against the contract's derived field list for User.

**Fields in the contract but NOT in the existing model** → these are new fields to add.
**Fields in the existing model but NOT in the contract** → do NOT remove them (auth fields like `passwordHash` and `enabled` are required by the security layer). Print a warning listing them.

If there are new fields to add:
1. Add each new field to `User.java` (append `private {Type} {fieldName};` to the field list)
2. Add each new field to `UserEntity.java` (`driven/postgres-repository/src/main/java/com/laberit/archetype/driven/repositories/models/UserEntity.java`): append `private {Type} {fieldName};`
3. Find the highest existing Flyway migration version in `boot/src/main/resources/db/migration/`. Create a new migration at `V1.<next_minor>.0__add_fields_to_users_table.sql` with `ALTER TABLE users ADD COLUMN` statements for each new field, using the same OpenAPI → SQL type mapping as gen-model-and-table.

If there are no new fields: print "User model is consistent with contract — no changes needed." and proceed.

After conflict resolution, determine the User management operations (non-auth operations on `/users/*`) from the contract. These drive Phase 1b (commands + driving port) and Phase 2 (application-service-builder) for the User entity.

---

## Step 6 — Scaffold each entity

Before processing, derive the following name variants for **each entity** in the catalogue. These are used in all phases below.

| Variable | Rule |
|---|---|
| **EntityName** | PascalCase entity name |
| **entityLower** | first letter lowercased |
| **entityUpper** | fully uppercased |
| **EntityPlural** | consonant+y→ies; ends in s/x/z/ch/sh→add es; else add s |
| **entityPath** | `/{EntityPlural lowercased}` |
| **fields** | `Type:fieldName,...` pairs from Step 4 |
| **boxedFields** | same as fields with primitives boxed: int→Integer, long→Long, double→Double, float→Float, boolean→Boolean |

Derive the **operations** present in the contract for each entity:

| Contract operation | Present? | Command to generate |
|---|---|---|
| POST `{entityPath}` | check | `Create{EntityName}Command:{fields as Type:field:Type:field...}` |
| GET `{entityPath}` | check | `FindAll{EntityPlural}Command` (empty) |
| GET `{entityPath}/{id}` | check | `Find{EntityName}ByIdCommand:Long:id` |
| PATCH `{entityPath}/{id}` | check | `Update{EntityName}Command:Long:id:{boxedFields as Type:field:Type:field...}` |
| DELETE `{entityPath}/{id}` | check | `Delete{EntityName}Command:Long:id` |
| DELETE `{entityPath}` | check | `DeleteAll{EntityPlural}Command` (empty) |

Only include commands for operations that are actually present in the contract.

---

### Phase 0 — Error catalog wiring (inline, sequential)

For each **Class A** entity in catalogue order, update the two shared error-handling files. Process entities one at a time to avoid concurrent file modification.

**ErrorCatalog** — open `driving/rest-api/src/main/java/com/laberit/archetype/rest/advice/ErrorCatalog.java` and add (skip if already present):
```
{entityUpper}_NOT_FOUND("ERR_DOMAIN_404_{entityUpper}", "{EntityName} not found"),
{entityUpper}_ALREADY_EXISTS("ERR_DOMAIN_409_{entityUpper}", "{EntityName} already exists"),
```

**GlobalControllerAdvice** — open `driving/rest-api/src/main/java/com/laberit/archetype/rest/advice/GlobalControllerAdvice.java` and add the imports and handler methods (skip if already present):
```java
import com.laberit.archetype.domain.exception.{EntityName}NotFoundException;
import com.laberit.archetype.domain.exception.{EntityName}AlreadyExistsException;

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

Class B (User) entities: skip Phase 0 — their handlers already exist from scaffold-auth.

---

### Phase 1 — Domain layers (sequential per entity)

For each **Class A** entity in catalogue order, spawn agent `domain-architect` and wait for it to complete before spawning the next. Sequential ordering is required because Flyway migration version numbers are assigned by scanning the directory — concurrent agents would claim the same version slot.

Prompt for each entity:
```
{EntityName},{fields}
--contracts
```

The `--contracts` flag tells domain-architect to build only: domain model + SQL migration (Step 1), domain exceptions (Step 2), and driven repository port (Step 4). It skips ErrorCatalog/Advice wiring (handled in Phase 0 above), command records, and driving port (both handled in Phase 1b below).

Class B (User) entities: skip Phase 1 — domain model, exceptions, and port already exist from scaffold-auth.

---

### Phase 1b — Commands and driving ports (inline)

For each entity in the catalogue (Class A and Class B), execute gen-commands and gen-driving-port inline following the exact argument format from Steps 6e and 6f of the original sequential skill.

**gen-commands** — read and execute `.claude/skills/gen-commands/SKILL.md` with only the commands derived from the contract's operations table (never the full CRUD set if operations are missing).

**gen-driving-port** — read and execute `.claude/skills/gen-driving-port/SKILL.md` using the `ReturnType|CommandName` syntax for each command generated above:

| Command | Return type |
|---|---|
| `Create{EntityName}Command` | `{EntityName}` |
| `FindAll{EntityPlural}Command` | `List<{EntityName}>` |
| `Find{EntityName}ByIdCommand` | `{EntityName}` |
| `Update{EntityName}Command` | `{EntityName}` |
| `Delete{EntityName}Command` | `void` |
| `DeleteAll{EntityPlural}Command` | `void` |

Since each entity's command and port files are entity-specific with no path overlaps, you may write all entities' command and port files simultaneously using multiple Write tool calls in a single message.

---

### Phase 2 — Parallel adapters (all entities simultaneously)

After Phase 1b completes, spawn ALL of the following agents simultaneously in a single message:

- For each **Class A** entity: one `application-service-builder` + one `persistence-adapter-builder`
- For each **Class B** entity: one `application-service-builder` only (persistence adapter exists from scaffold-auth)

Each agent writes to entity-specific paths — no write conflicts.

`application-service-builder` prompt: `{EntityName},{fields}`

`persistence-adapter-builder` prompt: `{EntityName}`

Wait for all Phase 2 agents to complete before continuing.

---

### Checkpoint — pause for source generation

**If SOURCES_ALREADY_GENERATED = true** (scaffold-auth checkpoint already compiled all sources in this run):

Print the following and continue immediately — no user action required:

---
Source generation was already performed during the scaffold-auth checkpoint above.
All entity API interfaces are available in target/generated-sources. Proceeding to REST adapter generation.
---

**If SOURCES_ALREADY_GENERATED = false** (scaffold-auth was pre-existing):

Print the following and wait for user confirmation before proceeding to Phase 3:

---
All entity layers are scaffolded. One manual step is required before generating the REST adapters:

  mvn generate-sources -pl driving/rest-api

This compiles all {EntityName}Api interfaces from the existing api-spec.yaml into target/generated-sources.
Reply when done to continue with REST adapter generation.
---

Do not proceed to Phase 3 until the user confirms (or SOURCES_ALREADY_GENERATED = true).

---

### Phase 3 — REST adapters (all entities simultaneously)

Spawn ALL of the following agents simultaneously in a single message:

For each entity (Class A and Class B): one `rest-adapter-builder`

Prompt for each entity:
```
{EntityName},{fields}
--tag={ApiTag}
```

Where `{ApiTag}` is the tag collected in Step 3 for this entity. If ApiTag equals EntityName the `--tag` line may be omitted.

Each agent self-detects that the generated API interface now exists and runs Phase B (REST mapper + controller). It generates only mapper methods and adapter methods for operations that exist in the contract — gen-rest-adapter reads the generated interface which only contains the methods declared in the contract.

Wait for all Phase 3 agents to complete.

---

## Done

After all REST adapters are complete, print the following summary:

---
Contract scaffold complete.

Entities discovered and scaffolded:
  (for each Class A entity)
  {EntityName} — full CRUD stack generated

  (for Class B User entity, if present)
  User — management endpoints added (auth layer preserved)

  (for each skipped entity)
  {EntityName} — skipped (already exists)

Endpoints wired from contract:
  (for each entity, list each operation as METHOD path — operationId)

Start the application:
  docker-compose up -d
  mvn spring-boot:run -pl boot
---
