---
name: scaffold-app
description: |
  Top-level bootstrap orchestrator. Starts from an empty Maven project folder and delivers a fully working JWT-secured Spring Boot application with one or more CRUD entity endpoints.
  Runs: scaffold-project (Maven infrastructure), scaffold-auth (JWT auth endpoints), then scaffold-crud once per entity (full CRUD endpoints).
  Usage: scaffold-app EntityName1,Type:field,...|EntityName2,Type:field,...
  Separate multiple entities with |. Each entity segment uses the same format as scaffold-crud arguments.
  Example: scaffold-app Product,String:name,String:description,double:price,int:quantity|Order,String:reference,double:total
  Note: Pauses for mvn generate-sources once during auth (after the auth contract is written) and once per entity (after each entity contract is written). The REST adapter cannot be generated until OpenAPI sources are compiled.
---

## Parse arguments

Split $ARGUMENTS on `|` to obtain a list of entity definition strings.

Each entity definition string uses scaffold-crud argument format:
- First token (comma-separated): entity class name in PascalCase (e.g. `Product`)
- Remaining tokens: field definitions as `Type:fieldName` (e.g. `String:name`, `double:price`)

Validate before executing any step:
- Empty or blank input → stop: "Provide at least one entity definition. Example: scaffold-app Product,String:name,double:price"
- Each entity definition must contain at least 2 comma-separated tokens (entity name + at least one field). List any that do not and stop.
- Any field token after the entity name that does not match `Type:fieldName` → list the offending tokens and stop.

---

## Step 1 — Auth scaffold

Read and execute: .claude/skills/scaffold-auth/SKILL.md

No arguments. scaffold-auth calls scaffold-project as its own Step 0, so the full Maven multi-module structure is initialised here.

scaffold-auth contains its own checkpoint: after generating the auth OpenAPI contract it will prompt you to run:

  cd springboot-hexagonal-skeleton && mvn generate-sources -pl driving/rest-api

Wait for user confirmation before scaffold-auth continues to its REST adapter and use case implementation steps.

---

## Step 2 — CRUD entity scaffolds

For each entity definition string (in the order they appear after splitting on `|`):

Read and execute: .claude/skills/scaffold-crud/SKILL.md

Pass the entity definition string as the arguments (the pipe-delimited segment exactly as parsed — commas and all).

Each scaffold-crud execution contains its own checkpoint after generating that entity's OpenAPI contract:

  cd springboot-hexagonal-skeleton && mvn generate-sources -pl driving/rest-api

Wait for user confirmation after each entity before scaffold-crud continues to its REST adapter step.

---

## Done

After all entity scaffolds are complete, print the following summary. For each entity derive `entityPath` using the same pluralisation rule as scaffold-crud (consonant+y → ies; ends in s/x/z/ch/sh → es; otherwise add s; then prepend `/`).

---
Application scaffold complete.

Auth endpoints:
  POST   /auth/register  — register a new user
  POST   /auth/login     — obtain JWT access + refresh tokens
  POST   /auth/refresh   — refresh an access token

CRUD endpoints:
  (For each entity, one block:)
  POST   {entityPath}         — create a new {entityLower}
  GET    {entityPath}         — list all {entityLower} entries
  GET    {entityPath}/{id}    — get a {entityLower} by id
  PATCH  {entityPath}/{id}    — partially update a {entityLower}
  DELETE {entityPath}/{id}    — delete a {entityLower} by id
  DELETE {entityPath}         — delete all {entityLower} entries

Start the application:
  cd springboot-hexagonal-skeleton
  docker-compose up -d
  mvn spring-boot:run -pl boot
---
