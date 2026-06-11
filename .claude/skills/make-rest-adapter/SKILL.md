---
name: make-rest-adapter
description: |
  Creates a MapStruct mapper and REST controller adapter implementing a generated OpenAPI interface.
  Usage: make-rest-adapter ControllerName,ApiTag,ServicePortName
  Example: make-rest-adapter Auth,Auth,AuthServicePort
  Prerequisites: make-api-contract must have been run and mvn generate-sources must have been executed so the generated interface exists in target/generated-sources.
---

Parse $ARGUMENTS:
- First token: controller base name (e.g. Auth → AuthRestAdapter.java and AuthRestMapper.java)
- Second token: API tag matching what was passed to make-api-contract (e.g. Auth → generated interface is AuthApi at com.laberit.archetype.rest.generated.api.AuthApi)
- Third token: service port to delegate to (e.g. AuthServicePort)

Validate:
- Fewer than 3 tokens → stop: "Provide controller name, API tag, and service port. Example: make-rest-adapter Auth,Auth,AuthServicePort"

Read the generated API interface to discover its method signatures and parameter types:
springboot-hexagonal-skeleton/driving/rest-api/target/generated-sources/openapi/com/laberit/archetype/rest/generated/api/<ApiTag>Api.java

Read the service port interface to discover the methods and return types it provides:
springboot-hexagonal-skeleton/application/src/main/java/com/laberit/archetype/ports/driving/<ServicePortName>.java

Scan the generated model classes to understand the request/response DTOs:
springboot-hexagonal-skeleton/driving/rest-api/target/generated-sources/openapi/com/laberit/archetype/rest/generated/model/

---

## Task 1 — MapStruct Mapper

Create:
springboot-hexagonal-skeleton/driving/rest-api/src/main/java/com/laberit/archetype/rest/mapper/<ControllerName>RestMapper.java

Rules:
- Package: com.laberit.archetype.rest.mapper
- @Mapper(componentModel = "spring") from org.mapstruct
- For each generated request model (e.g. LoginRequest): add a mapping method to the corresponding command type
  - Method name: to<CommandName>(RequestModel request)
- For each domain type returned by the service port (e.g. AuthToken): add a mapping method to the corresponding generated response model
  - Method name: to<ResponseModelName>(DomainType domain)
- Imports: generated model types from com.laberit.archetype.rest.generated.model, domain model types from com.laberit.archetype.domain.model, command types from com.laberit.archetype.ports.driving.command

## Task 2 — REST Controller Adapter

Create:
springboot-hexagonal-skeleton/driving/rest-api/src/main/java/com/laberit/archetype/rest/adapter/<ControllerName>RestAdapter.java

Rules:
- Package: com.laberit.archetype.rest.adapter
- @RestController @RequiredArgsConstructor
- Implements <ApiTag>Api from com.laberit.archetype.rest.generated.api
- Inject private final <ServicePortName> (from com.laberit.archetype.ports.driving) and <ControllerName>RestMapper (from com.laberit.archetype.rest.mapper)
- Implement each method from the generated interface:
  - Map the request body DTO to the command using the mapper
  - Call the service port with the command
  - If the method returns a value: map the result to the response DTO using the mapper, return ResponseEntity.ok(dto)
  - If the method returns void / no content: return ResponseEntity.noContent().build()
- Imports: generated api interface, org.springframework.http.ResponseEntity, org.springframework.web.bind.annotation.RestController, lombok.RequiredArgsConstructor
