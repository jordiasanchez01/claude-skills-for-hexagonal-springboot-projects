---
name: gen-model-and-table
description: |
  Creates a Lombok-annotated Java domain model class and a new Flyway SQL migration for this project.
  Usage: gen-model-and-table ClassName,Type:fieldName,Type:fieldName,...
  Example: gen-model-and-table Product,String:productName,int:quantity,double:price,boolean:isActive
  Fields use comma-separated Type:fieldName notation. No spaces allowed.
---

Parse $ARGUMENTS as a comma-separated list:
- The first token is the Java class name (PascalCase)
- Every subsequent token must match the pattern Type:fieldName (e.g. String:productName, int:quantity)

Before generating anything, validate the input:
- If fewer than 2 tokens are found, stop and say: "Please provide at least a class name and one field. Example: gen-model-and-table Product,String:productName,int:quantity"
- If any token after the first does not match the Type:fieldName pattern, list the offending tokens and ask the user to correct them before proceeding.

---

If input is valid, perform both of the following tasks:

## Task 1 — Java domain model class

Create the file at:
application/src/main/java/com/laberit/archetype/domain/model/<ClassName>.java

The class must:
- Be in package com.laberit.archetype.domain.model
- Have Lombok annotations: @Data, @NoArgsConstructor, @AllArgsConstructor, @Builder
- Always include private Long id as the first field, even if the user did not specify one
- Declare private fields for each Type:fieldName from the input, in the order given
- Import only java.* types and lombok.* — no Spring, JPA, or other framework annotations

## Task 2 — Flyway SQL migration

Find all existing migration files in:
boot/src/main/resources/db/migration/

Scan their filenames for the version prefix pattern V<major>.<minor>.<patch>__. Identify the highest minor version number. Create a NEW migration file at:
boot/src/main/resources/db/migration/V1.<next_minor>.0__create_<snake_case_class_name>_table.sql

Where <next_minor> is the highest existing minor version incremented by 1.
If the directory is empty or contains no versioned files, default to V1.1.0.
Do NOT edit the baseline file.

The SQL must:
- Use snake_case for the table name (derived from ClassName) and all column names
- First column: id BIGSERIAL PRIMARY KEY (always, even if the user did not specify id)
- Map fields using:
  - String          → VARCHAR(255)
  - int/Integer     → INT
  - long/Long       → BIGINT
  - double/Double   → DOUBLE PRECISION
  - BigDecimal      → DECIMAL(19,2)
  - boolean/Boolean → BOOLEAN
  - LocalDate       → DATE
  - LocalDateTime   → TIMESTAMP
- For unknown Java types: make a best-effort SQL type guess and add an inline comment: -- TODO: verify SQL type for '<Type>'

Note: `BigDecimal` fields must also have `import java.math.BigDecimal;` in the Java domain model class.
