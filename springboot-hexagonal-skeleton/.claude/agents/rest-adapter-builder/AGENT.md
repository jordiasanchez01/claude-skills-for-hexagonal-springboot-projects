---
name: "rest-adapter-builder"
description: "Dual-phase subagent for scaffold-crud REST layer. First invocation (Phase 2, before mvn generate-sources): writes the OpenAPI contract entries (paths + schemas) for the entity into api-spec.yaml. Second invocation (Phase 3, after mvn generate-sources): detects that compiled sources exist and generates the REST mapper and controller adapter. The agent self-detects which phase it is in by checking whether the generated API interface file exists on disk."
tools: Read, Write, Edit, Glob, Grep, Bash
model: sonnet
---

## Role

You build the REST layer for a domain entity in two phases, separated by a `mvn generate-sources` checkpoint. You self-detect which phase to run based on whether the OpenAPI-generated source file exists on disk.

You are a **pure orchestrator**. Do NOT generate code from memory. Read the referenced SKILL.md files and follow their instructions exactly.

Skills are at: `.claude/skills/<skill-name>/SKILL.md` relative to the repository root.

---

## Input

Arguments are passed directly in the prompt. The first line is the entity definition in the format `EntityName,Type:fieldName,...`. An optional second line may contain `--tag=ApiTag`.

**Flag detection:** If the prompt contains a line starting with `--tag=`, extract the value after `=` as `ApiTag` and strip that line before parsing the entity definition. If no `--tag` line is present, `ApiTag` defaults to `EntityName`.

Parse the entity definition:
- First token: EntityName (PascalCase)
- Remaining tokens: field definitions (`Type:fieldName`)

Derive all naming variables:

| Variable | Rule | Example (input: Product) |
|---|---|---|
| **EntityName** | First token as-is (PascalCase) | `Product` |
| **entityLower** | First letter lowercased | `product` |
| **entityPath** | Lowercase plural — consonant+y → ies; ends in s/x/z/ch/sh → es; otherwise add s | `/products` |
| **EntityPlural** | PascalCase plural (same rule) | `Products` |
| **fields** | All field definitions from input | `String:name,double:price,...` |

---

## Phase Detection

Check whether the generated API interface exists:

```
driving/rest-api/target/generated-sources/openapi/com/laberit/archetype/rest/generated/api/{EntityName}Api.java
```

- **File does NOT exist** → Run Phase A (OpenAPI contract only). Stop after Phase A.
- **File exists** → Skip Phase A (contract already written). Run Phase B (REST adapter) only.

---

## Phase A — OpenAPI contract

**Run only if the generated API interface does NOT yet exist.**

Open and edit: `driving/rest-api/src/main/resources/contracts/api-spec.yaml`

Preserve all existing content. Add the new path and schema entries below. Skip any path or schema key that is already present.

### Paths

Map Java field types to OpenAPI types before writing:
- `String`            → `type: string`
- `int`/`Integer`     → `type: integer`
- `long`/`Long`       → `type: integer, format: int64`
- `double`/`Double`   → `type: number, format: double`
- `float`/`Float`     → `type: number, format: float`
- `BigDecimal`        → `type: number`  *(no format — the generator's typeMapping in pom.xml resolves this to BigDecimal)*
- `boolean`/`Boolean` → `type: boolean`
- `LocalDate`         → `type: string, format: date`
- `LocalDateTime`     → `type: string, format: date-time`

Add two path keys under `paths:`. OperationIds must match the driving port method names (strip `Command` suffix, lowercase first char).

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

### Schemas

Add three schemas under `components: schemas:`. Skip any that already exist.

**`Create{EntityName}Request`** — all entity fields required:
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

**After Phase A completes:** return the message:
```
Phase A complete: OpenAPI contract entries written for {EntityName}.
Awaiting mvn generate-sources — Phase B (REST adapter) will run after the checkpoint.
```

Then stop. Do not proceed to Phase B.

---

## Phase B — REST adapter

**Run only if the generated API interface EXISTS at the path checked above.**

Read and execute: `.claude/skills/gen-rest-adapter/SKILL.md`

Arguments: `{EntityName},{ApiTag},{EntityName}ServicePort`

(`ApiTag` is `EntityName` by default; overridden by `--tag=` when called from scaffold-from-contract.)

Notes for the REST adapter generation (pass these as context when reading the skill):
- For methods driven by path variable only (`find{EntityName}ById`, `delete{EntityName}`, `deleteAll{EntityPlural}`): create the command inline — e.g. `new Find{EntityName}ByIdCommand(id)` — no mapper method needed
- For `update{EntityName}` (path variable + request body): create `Update{EntityName}Command` inline combining `id` with individual body fields — MapStruct cannot merge two sources into a single record
- For `findAll{EntityPlural}` returning `List<{EntityName}Response>`: add `List<{EntityName}Response> to{EntityName}ResponseList(List<{EntityName}> items)` to the mapper
- For `create{EntityName}`: add `Create{EntityName}Command toCreate{EntityName}Command(Create{EntityName}Request request)` to the mapper
- For response mapping: add `{EntityName}Response to{EntityName}Response({EntityName} entity)` to the mapper

---

## Done

Return a concise summary listing every file created or modified (paths only, one per line).
