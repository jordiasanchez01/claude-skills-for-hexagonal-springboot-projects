---
name: make-repository-adapter
description: |
  Creates the full JPA persistence stack for a domain model: JPA entity, Spring Data repository, MapStruct mapper, and repository adapter implementing the domain port.
  Usage: make-repository-adapter EntityName
  Example: make-repository-adapter User
  Prerequisites: run make-model-and-table for EntityName first. Run make-driven-port for EntityNameRepositoryPort first.
---

Parse $ARGUMENTS as a single PascalCase entity name.

Validate:
- If empty, stop: "Provide an entity name. Example: make-repository-adapter User"

Read the domain model to discover its fields:
springboot-hexagonal-skeleton/application/src/main/java/com/laberit/archetype/domain/model/<EntityName>.java

Read the driven port interface to discover the methods the adapter must implement:
springboot-hexagonal-skeleton/application/src/main/java/com/laberit/archetype/ports/driven/<EntityName>RepositoryPort.java

---

## Task 1 — JPA Entity

Create:
springboot-hexagonal-skeleton/driven/postgres-repository/src/main/java/com/laberit/archetype/driven/repositories/models/<EntityName>Entity.java

Rules:
- Package: com.laberit.archetype.driven.repositories.models
- Annotations: @Entity @Table(name = "<snake_case_entity_name>") @Data @NoArgsConstructor @AllArgsConstructor @Builder
- id field: @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id
- Mirror all other fields from the domain model with the same names and types
- No domain logic, no custom methods
- Imports: jakarta.persistence.*, lombok.*

## Task 2 — Spring Data Repository

Create:
springboot-hexagonal-skeleton/driven/postgres-repository/src/main/java/com/laberit/archetype/driven/repositories/<EntityName>JpaRepository.java

Rules:
- Package: com.laberit.archetype.driven.repositories
- Extends JpaRepository<<EntityName>Entity, Long>
- Add Optional<<EntityName>Entity> findByX(Type x) derived query methods for each String field that is a logical identifier (username, email, name, code, slug)
- Add boolean existsByX(Type x) for the same fields
- Imports: org.springframework.data.jpa.repository.JpaRepository, java.util.Optional

## Task 3 — MapStruct Mapper

Create:
springboot-hexagonal-skeleton/driven/postgres-repository/src/main/java/com/laberit/archetype/driven/repositories/mappers/<EntityName>EntityMapper.java

Rules:
- Package: com.laberit.archetype.driven.repositories.mappers
- @Mapper(componentModel = "spring") from org.mapstruct
- <EntityName> toDomain(<EntityName>Entity entity)
- <EntityName>Entity toEntity(<EntityName> domain)
- Imports: domain model from com.laberit.archetype.domain.model, entity from driven.repositories.models

## Task 4 — Repository Adapter

Create:
springboot-hexagonal-skeleton/driven/postgres-repository/src/main/java/com/laberit/archetype/driven/repositories/adapters/<EntityName>RepositoryAdapter.java

Rules:
- Package: com.laberit.archetype.driven.repositories.adapters
- @Repository @RequiredArgsConstructor
- Implements <EntityName>RepositoryPort from com.laberit.archetype.ports.driven
- Inject private final <EntityName>JpaRepository jpaRepository and <EntityName>EntityMapper mapper
- Implement every method declared in the port interface by delegating to jpaRepository and mapping domain↔entity with mapper
- Imports: all relevant packages
