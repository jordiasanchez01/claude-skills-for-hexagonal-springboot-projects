---
name: gen-api-contract
description: |
  Adds paths and request/response schemas to api-spec.yaml (contract-first).
  Usage: gen-api-contract Tag,METHOD:path:RequestSchema(field:type,...):ResponseSchema(field:type,...),...
  Example: gen-api-contract Auth,POST:/auth/login:LoginRequest(username:string,password:string):AuthTokenResponse(accessToken:string,refreshToken:string,expiresIn:integer),POST:/auth/register:RegisterRequest(username:string,email:string,password:string):AuthTokenResponse
  Omit the schema fields if the schema already exists in the file. 204 endpoints need no response schema.
---

Parse $ARGUMENTS:
- First token: tag name (PascalCase). This becomes the generated Java interface name: <Tag>Api.
- Remaining tokens: endpoint definitions, each in format METHOD:path:RequestSchemaName(field:type,...):ResponseSchemaName(field:type,...)
  - RequestSchemaName and fields: omit entirely for GET/DELETE or any endpoint with no request body
  - ResponseSchemaName and fields: omit for 204 no-content endpoints; omit fields if schema already defined

Validate:
- Fewer than 2 tokens → stop: "Provide a tag and at least one endpoint. Example: gen-api-contract Auth,POST:/auth/login:LoginRequest(username:string,password:string):AuthTokenResponse(accessToken:string,refreshToken:string)"

Open and edit:
driving/rest-api/src/main/resources/contracts/api-spec.yaml

Apply the following changes (preserve all existing content — only add new entries):

1. For each endpoint, add a new entry under paths:
   - Path key: the given path
   - Method key: lowercase of METHOD
   - tags: [<Tag>]
   - operationId: camelCase derived from method + path segments (e.g. POST /auth/login → loginUsingPost or just login)
   - summary: short human-readable description derived from the operationId
   - requestBody (if a RequestSchema is given): required: true, content: application/json with $ref to the schema
   - responses:
     - '200' (or '201' for POST register/create): content: application/json with $ref to the response schema — omit if no response schema
     - '204': for no-content endpoints
     - '400': description: Bad request
     - '401': description: Unauthorized
     - '403': description: Forbidden
   - security: [{bearerAuth: []}] on every endpoint whose path does NOT contain /auth/register, /auth/login, or /auth/refresh

2. For each new schema (RequestSchema or ResponseSchema with fields provided), add under components.schemas:
   - type: object
   - properties: one entry per field with the given type mapped to OpenAPI type using this table:
     - `String`           → `type: string`
     - `int`/`Integer`    → `type: integer`
     - `long`/`Long`      → `type: integer, format: int64`
     - `double`/`Double`  → `type: number, format: double`
     - `float`/`Float`    → `type: number, format: float`
     - `BigDecimal`       → `type: number`  *(no format — lets the generator's typeMapping resolve it to BigDecimal)*
     - `boolean`/`Boolean`→ `type: boolean`
     - `LocalDate`        → `type: string, format: date`
     - `LocalDateTime`    → `type: string, format: date-time`
   - required: list all fields

3. Do not duplicate schemas already present in the file.

4. Maintain valid OpenAPI 3.0.1 YAML indentation and structure.

After editing the file, print:
"api-spec.yaml updated. Run 'mvn generate-sources -pl driving/rest-api' from the project root to regenerate the API interfaces before running /gen-rest-adapter."
