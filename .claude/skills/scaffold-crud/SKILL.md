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

Method names (derived by stripping `Command` suffix and lowercasing first character of each command name):

| Command | Method |
|---|---|
| `Create{EntityName}Command` | `create{EntityName}` |
| `FindAll{EntityPlural}Command` | `findAll{EntityPlural}` |
| `Find{EntityName}ByIdCommand` | `find{EntityName}ById` |
| `Update{EntityName}Command` | `update{EntityName}` |
| `Delete{EntityName}Command` | `delete{EntityName}` |
| `DeleteAll{EntityPlural}Command` | `deleteAll{EntityPlural}` |

---

## Step 0 — Ensure project structure

Read and execute: .claude/skills/scaffold-project/SKILL.md

(No arguments — scaffold-project is idempotent and skips files that already exist.)

---

## Step 1 — Domain model and SQL migration

Read and execute: .claude/skills/gen-model-and-table/SKILL.md

Arguments: `{EntityName},{fields as-is from input}`

---

## Step 2 — Domain exceptions

Read and execute .claude/skills/gen-domain-exception/SKILL.md twice:

2a. `{EntityName}NotFoundException` (e.g. `ProductNotFoundException`)
2b. `{EntityName}AlreadyExistsException` (e.g. `ProductAlreadyExistsException`)

---

## Step 3 — Register exception handlers

### 3a — Extend ErrorCatalog

Open: springboot-hexagonal-skeleton/driving/rest-api/src/main/java/com/laberit/archetype/rest/advice/ErrorCatalog.java

Add these two entries (skip any that already exist):

```
{ENTITY_UPPER}_NOT_FOUND("ERR_DOMAIN_404_{ENTITY_UPPER}", "{EntityName} not found"),
{ENTITY_UPPER}_ALREADY_EXISTS("ERR_DOMAIN_409_{ENTITY_UPPER}", "{EntityName} already exists"),
```

Example for Product:
```
PRODUCT_NOT_FOUND("ERR_DOMAIN_404_PRODUCT", "Product not found"),
PRODUCT_ALREADY_EXISTS("ERR_DOMAIN_409_PRODUCT", "Product already exists"),
```

### 3b — Add @ExceptionHandler methods to GlobalControllerAdvice

Open: springboot-hexagonal-skeleton/driving/rest-api/src/main/java/com/laberit/archetype/rest/advice/GlobalControllerAdvice.java

Add the following two handler methods (skip any that already exist). Add the corresponding imports for the two domain exception classes (com.laberit.archetype.domain.exception.*) and java.util.List if not already present:

```java
@ResponseStatus(HttpStatus.NOT_FOUND)
@ExceptionHandler({EntityName}NotFoundException.class)
public ErrorResponse handle{EntityName}NotFound({EntityName}NotFoundException ex) {
    return error(ErrorCatalog.{ENTITY_UPPER}_NOT_FOUND, List.of(ex.getMessage()));
}

@ResponseStatus(HttpStatus.CONFLICT)
@ExceptionHandler({EntityName}AlreadyExistsException.class)
public ErrorResponse handle{EntityName}AlreadyExists({EntityName}AlreadyExistsException ex) {
    return error(ErrorCatalog.{ENTITY_UPPER}_ALREADY_EXISTS, List.of(ex.getMessage()));
}
```

---

## Step 4 — Driven port (repository)

Read and execute: .claude/skills/gen-driven-port/SKILL.md

Arguments (substitute EntityName):
```
{EntityName}RepositoryPort,{EntityName}:save({EntityName} entity),Optional<{EntityName}>:findById(Long id),List<{EntityName}>:findAll(),boolean:existsById(Long id),void:deleteById(Long id),void:deleteAll()
```

Example for Product:
```
ProductRepositoryPort,Product:save(Product entity),Optional<Product>:findById(Long id),List<Product>:findAll(),boolean:existsById(Long id),void:deleteById(Long id),void:deleteAll()
```

---

## Step 5 — Command records

Read and execute: .claude/skills/gen-commands/SKILL.md

Arguments (substitute EntityName, EntityPlural, fields, boxedFields):
```
Create{EntityName}Command:{fields as Type:fieldName pairs},FindAll{EntityPlural}Command,Find{EntityName}ByIdCommand:Long:id,Update{EntityName}Command:Long:id:{boxedFields as Type:fieldName pairs},Delete{EntityName}Command:Long:id,DeleteAll{EntityPlural}Command
```

Example for Product with fields `String:name,String:description,double:price,int:quantity,boolean:active`:
```
CreateProductCommand:String:name:String:description:double:price:int:quantity:boolean:active,FindAllProductsCommand,FindProductByIdCommand:Long:id,UpdateProductCommand:Long:id:String:name:String:description:Double:price:Integer:quantity:Boolean:active,DeleteProductCommand:Long:id,DeleteAllProductsCommand
```

---

## Step 6 — Driving port

Read and execute: .claude/skills/gen-driving-port/SKILL.md

Arguments — use the `ReturnType|CommandName` syntax to specify return types explicitly:
```
{EntityName}ServicePort,{EntityName}|Create{EntityName}Command,List<{EntityName}>|FindAll{EntityPlural}Command,{EntityName}|Find{EntityName}ByIdCommand,{EntityName}|Update{EntityName}Command,void|Delete{EntityName}Command,void|DeleteAll{EntityPlural}Command
```

Example for Product:
```
ProductServicePort,Product|CreateProductCommand,List<Product>|FindAllProductsCommand,Product|FindProductByIdCommand,Product|UpdateProductCommand,void|DeleteProductCommand,void|DeleteAllProductsCommand
```

Note: gen-commands has already created all command files in Step 5, so gen-driving-port will skip command record creation and only generate the port interface.

---

## Step 7 — Use case stub

Read and execute: .claude/skills/gen-use-case/SKILL.md

Arguments: `{EntityName}Service,{EntityName}ServicePort,{EntityName}RepositoryPort`

---

## Step 8 — Repository adapter

Read and execute: .claude/skills/gen-repository-adapter/SKILL.md

Arguments: `{EntityName}`

---

## Step 9 — Implement use case methods

Open the use case stub at:
`springboot-hexagonal-skeleton/application/src/main/java/com/laberit/archetype/services/{EntityName}ServiceUseCase.java`

Replace every stub method with a working implementation. Add all necessary imports. The final class must have no `UnsupportedOperationException` remaining.

Method names are derived from the driving port (strip `Command` suffix, lowercase first char):

### create{EntityName}(Create{EntityName}Command command)

Build the domain entity using the builder, mapping each command field. Call save and return the result. Do not set `id` in the builder — the database assigns it.

```java
{EntityName} entity = {EntityName}.builder()
    .<field1>(command.<field1>())
    .<field2>(command.<field2>())
    // one line per entity field
    .build();
return {entityLower}RepositoryPort.save(entity);
```

### findAll{EntityPlural}(FindAll{EntityPlural}Command command)

```java
return {entityLower}RepositoryPort.findAll();
```

### find{EntityName}ById(Find{EntityName}ByIdCommand command)

```java
return {entityLower}RepositoryPort.findById(command.id())
        .orElseThrow(() -> new {EntityName}NotFoundException("{EntityName} not found with id: " + command.id()));
```

### update{EntityName}(Update{EntityName}Command command)

Find the existing entity (throw not-found if absent). Apply only the non-null fields using setters — null means the caller did not include that field in the PATCH request:

```java
{EntityName} existing = {entityLower}RepositoryPort.findById(command.id())
        .orElseThrow(() -> new {EntityName}NotFoundException("{EntityName} not found with id: " + command.id()));
if (command.<field1>() != null) existing.set<Field1>(command.<field1>());
if (command.<field2>() != null) existing.set<Field2>(command.<field2>());
// one null-guarded setter per entity field
return {entityLower}RepositoryPort.save(existing);
```

### delete{EntityName}(Delete{EntityName}Command command)

Confirm existence before deleting:

```java
{entityLower}RepositoryPort.findById(command.id())
        .orElseThrow(() -> new {EntityName}NotFoundException("{EntityName} not found with id: " + command.id()));
{entityLower}RepositoryPort.deleteById(command.id());
```

### deleteAll{EntityPlural}(DeleteAll{EntityPlural}Command command)

```java
{entityLower}RepositoryPort.deleteAll();
```

### Imports to add

- `java.util.List`
- `com.laberit.archetype.domain.exception.{EntityName}NotFoundException`
- All six command types from `com.laberit.archetype.ports.driving.command`

---

## Step 10 — OpenAPI contract

Open and edit:
`springboot-hexagonal-skeleton/driving/rest-api/src/main/resources/contracts/api-spec.yaml`

Preserve all existing content. Add the new path and schema entries below.

### 10a — Paths

Add two path keys under `paths:`. OperationIds must match the method names the driving port exposes (strip `Command` suffix, lowercase first char).

**`{entityPath}:`**

```yaml
  {entityPath}:
    post:
      tags: [{EntityName}]
      operationId: create{EntityName}
      summary: Create a new {entityLower}
      requestBody:
        required: true
        content:
          application/json:
            schema:
              $ref: '#/components/schemas/Create{EntityName}Request'
      responses:
        '201':
          description: Created successfully
          content:
            application/json:
              schema:
                $ref: '#/components/schemas/{EntityName}Response'
        '400':
          description: Bad request
        '409':
          description: '{EntityName} already exists'
      security:
        - bearerAuth: []
    get:
      tags: [{EntityName}]
      operationId: findAll{EntityPlural}
      summary: Retrieve all {entityLower} entries
      responses:
        '200':
          description: OK
          content:
            application/json:
              schema:
                type: array
                items:
                  $ref: '#/components/schemas/{EntityName}Response'
      security:
        - bearerAuth: []
    delete:
      tags: [{EntityName}]
      operationId: deleteAll{EntityPlural}
      summary: Delete all {entityLower} entries
      responses:
        '204':
          description: All entries deleted
      security:
        - bearerAuth: []
```

**`'{entityPath}/{id}':`**

```yaml
  '{entityPath}/{id}':
    get:
      tags: [{EntityName}]
      operationId: find{EntityName}ById
      summary: Retrieve a {entityLower} by id
      parameters:
        - name: id
          in: path
          required: true
          schema:
            type: integer
            format: int64
      responses:
        '200':
          description: OK
          content:
            application/json:
              schema:
                $ref: '#/components/schemas/{EntityName}Response'
        '404':
          description: '{EntityName} not found'
      security:
        - bearerAuth: []
    patch:
      tags: [{EntityName}]
      operationId: update{EntityName}
      summary: Partially update a {entityLower}
      parameters:
        - name: id
          in: path
          required: true
          schema:
            type: integer
            format: int64
      requestBody:
        required: true
        content:
          application/json:
            schema:
              $ref: '#/components/schemas/Update{EntityName}Request'
      responses:
        '200':
          description: Updated successfully
          content:
            application/json:
              schema:
                $ref: '#/components/schemas/{EntityName}Response'
        '400':
          description: Bad request
        '404':
          description: '{EntityName} not found'
      security:
        - bearerAuth: []
    delete:
      tags: [{EntityName}]
      operationId: delete{EntityName}
      summary: Delete a {entityLower} by id
      parameters:
        - name: id
          in: path
          required: true
          schema:
            type: integer
            format: int64
      responses:
        '204':
          description: Deleted successfully
        '404':
          description: '{EntityName} not found'
      security:
        - bearerAuth: []
```

### 10b — Schemas

Map Java field types to OpenAPI types:
- `String` → `type: string`
- `int`/`Integer` → `type: integer`
- `long`/`Long` → `type: integer, format: int64`
- `double`/`Double` → `type: number, format: double`
- `float`/`Float` → `type: number, format: float`
- `boolean`/`Boolean` → `type: boolean`

Add three schemas under `components: schemas:`:

**`Create{EntityName}Request`** — all entity fields, all required:
```yaml
  Create{EntityName}Request:
    type: object
    required: [<field1>, <field2>, ...]
    properties:
      <field1>: <openapi type>
      <field2>: <openapi type>
```

**`Update{EntityName}Request`** — same fields, NO `required` list (all optional for PATCH):
```yaml
  Update{EntityName}Request:
    type: object
    properties:
      <field1>: <openapi type>
      <field2>: <openapi type>
```

**`{EntityName}Response`** — `id` (int64) first, then all entity fields:
```yaml
  {EntityName}Response:
    type: object
    properties:
      id:
        type: integer
        format: int64
      <field1>: <openapi type>
      <field2>: <openapi type>
```

After editing, verify the file is valid OpenAPI 3.0.1 YAML.

---

## Checkpoint — pause for source generation

After completing step 10, print this message and wait for the user to confirm before continuing:

---
Steps 1–10 complete. One manual step is required before proceeding:

  cd springboot-hexagonal-skeleton
  mvn generate-sources -pl driving/rest-api

This generates the {EntityName}Api interface from api-spec.yaml into target/generated-sources.
Reply when done to continue with step 11.
---

Do not proceed to step 11 until the user confirms they have run mvn generate-sources.

---

## Step 11 — REST adapter

Read and execute: .claude/skills/gen-rest-adapter/SKILL.md

Arguments: `{EntityName},{EntityName},{EntityName}ServicePort`

Notes for the REST adapter generation:
- For methods driven by path variable only (find{EntityName}ById, delete{EntityName}, deleteAll{EntityPlural}): create the command inline — e.g. `new Find{EntityName}ByIdCommand(id)` — no mapper method needed
- For update{EntityName} (path variable + request body): create `Update{EntityName}Command` inline combining `id` with the individual body fields — MapStruct cannot merge two sources into a single record
- For findAll{EntityPlural} returning `List<{EntityName}Response>`: add `List<{EntityName}Response> to{EntityName}ResponseList(List<{EntityName}> items)` to the mapper — MapStruct auto-generates the implementation from the element mapping method
- For create{EntityName}: add `Create{EntityName}Command toCreate{EntityName}Command(Create{EntityName}Request request)` to the mapper
- For response mapping: add `{EntityName}Response to{EntityName}Response({EntityName} entity)` to the mapper

---

## Done

After completing step 11, print:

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
