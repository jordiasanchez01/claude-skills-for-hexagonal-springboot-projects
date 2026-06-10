---
name: make-model-and-table
description: |
  Creates a Java domain model class and matching SQL table for this project.
  Usage: create-domain-model ClassName,Type:fieldName,Type:fieldName,...
  Example: create-domain-model Product,String:productName,int:quantity,double:price,boolean:isActive
  Fields use comma-separated Type:fieldName notation. No spaces allowed.
---

Parse $ARGUMENTS as a comma-separated list:
- The first token is the Java class name (PascalCase)
- Every subsequent token must match the pattern Type:fieldName (e.g. String:productName, int:quantity)

Before generating anything, validate the input:
- If fewer than 2 tokens are found, stop and say: "Please provide at least a class name and one field. Example: create-domain-model Product,String:productName,int:quantity"
- If any token after the first does not match the Type:fieldName pattern, list the offending tokens and ask the user to correct them before proceeding.

---

If input is valid, perform both of the following tasks:

## Task 1 — Java domain model class

Create the file at:
Modu/application/src/main/java/com/laberit/Modu/domain/model/<ClassName>.java

The class must:
- Be in package com.laberit.Modu.domain.model
- Have private fields for each Type:fieldName definition
- Have a full constructor (all fields)
- Have a no-args constructor
- Have getters and setters for every field
- Have a toString() override
- Have Javadoc comments on the class and each field

## Task 2 — SQL table

Append to the existing file at:
Modu/boot/src/main/resources/db/migration/V1__init_schema.sql

Do NOT overwrite the file. Append only.

Add a CREATE TABLE statement for the class using snake_case for the table
and column names. Map Java types to SQL types as follows:
- String       → VARCHAR(255)
- int / Integer → INT
- long / Long  → BIGINT
- double / Double → DECIMAL(10,2)
- boolean / Boolean → BOOLEAN
- LocalDate    → DATE
- LocalDateTime → TIMESTAMP

Always include an auto-increment primary key column named id as the first
column, even if the user did not specify one.

If a Java type is not in the mapping table above, make a best-effort SQL
type guess and add an inline comment on that column flagging it for review:
-- TODO: verify SQL type for Java type '<Type>'