---
name: make-domain-exception
description: |
  Creates a domain exception class in application/domain/exception/.
  Usage: make-domain-exception ExceptionName
  Example: make-domain-exception UserNotFoundException
---

Parse $ARGUMENTS as a single PascalCase class name.

Validate:
- If empty or blank, stop and say: "Provide an exception class name. Example: make-domain-exception UserNotFoundException"

Create the file at:
springboot-hexagonal-skeleton/application/src/main/java/com/laberit/archetype/domain/exception/<ExceptionName>.java

The class must:
- Be in package com.laberit.archetype.domain.exception
- Extend RuntimeException
- Have exactly two constructors:
  - public <ExceptionName>(String message) { super(message); }
  - public <ExceptionName>(String message, Throwable cause) { super(message, cause); }
- No framework annotations, no Lombok, no extra fields
