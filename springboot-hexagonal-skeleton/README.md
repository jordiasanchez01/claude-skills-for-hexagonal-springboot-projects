# Spring Boot Hexagonal Skeleton

Empty multi-module Spring Boot skeleton using hexagonal architecture, Maven, Java 21, PostgreSQL, Flyway, MapStruct, Spring Security, SpringDoc, and contract-first OpenAPI generation.

## Modules

| Module | Responsibility |
|---|---|
| `application` | Domain, commands, driving ports, driven ports, and use-case services. |
| `driving/rest-api` | HTTP adapter, OpenAPI contract, generated API/model classes, REST mappers, security helpers, and error handling. |
| `driven/postgres-repository` | PostgreSQL/JPA adapter structure. |
| `driven/security-provider` | JWT/password/hash adapter structure. |
| `boot` | Spring Boot startup, configuration, Flyway migrations, and Dockerfile. |

## Run Locally

Start infrastructure:

```bash
docker compose up -d
```

Run the application:

```bash
./mvnw spring-boot:run -pl boot -Dspring-boot.run.profiles=local
```

Useful URLs:

- App: `http://localhost:8080`
- Swagger UI: `http://localhost:8080/swagger-ui.html`
- OpenAPI contract: `http://localhost:8080/docs/v1/api-spec.yaml`
- Actuator health: `http://localhost:8080/actuator/health`
- pgAdmin: `http://localhost:55050`

## Database

Local PostgreSQL runs on host port `55432` to avoid collisions with other projects using PostgreSQL on `5432`.

| Field | Value |
|---|---|
| Host | `localhost` |
| Port | `55432` |
| Database | `skeleton_db` |
| Username | `skeleton_user` |
| Password | `skeleton_pass` |

For pgAdmin, connect to host `postgres`, port `5432`, database `skeleton_db`.

## Profiles

Both `local` and `dev` are ready to use with the skeleton database by default. `dev` still allows environment overrides:

| Variable | Default |
|---|---|
| `DB_URL` | `jdbc:postgresql://localhost:55432/skeleton_db` |
| `DB_USER` | `skeleton_user` |
| `DB_PASS` | `skeleton_pass` |
| `JWT_SECRET` | local development secret |
| `JWT_ACCESS_EXPIRATION_MS` | `900000` |
| `JWT_REFRESH_EXPIRATION_MS` | `604800000` |

## Contract-first API

The OpenAPI source of truth is:

```text
driving/rest-api/src/main/resources/contracts/api-spec.yaml
```

Generated files are created during Maven build under:

```text
driving/rest-api/target/generated-sources/openapi/
```

Do not edit generated files manually.

## Add Your First Feature

1. Add domain models in `application/domain/model`.
2. Add commands in `application/ports/driving/command`.
3. Add a driving port in `application/ports/driving`.
4. Add driven ports in `application/ports/driven`.
5. Implement the use case in `application/services`.
6. Add JPA entities/repositories/adapters in `driven/postgres-repository`.
7. Add a Flyway migration in `boot/src/main/resources/db/migration`.
8. Update `driving/rest-api/src/main/resources/contracts/api-spec.yaml`.
9. Implement the generated API in `driving/rest-api/rest/adapter`.
10. Add REST mappers in `driving/rest-api/rest/mapper`.
