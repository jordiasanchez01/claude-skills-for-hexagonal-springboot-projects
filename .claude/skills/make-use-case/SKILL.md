---
name: make-use-case
description: |
  Creates a use-case service class in application/services/.
  Usage: make-use-case ServiceName,DrivingPortName,drivenPort1,drivenPort2,...
  Example: make-use-case AuthService,AuthServicePort,UserRepositoryPort,PasswordEncoderPort,TokenGeneratorPort
---

Parse $ARGUMENTS:
- First token: service base name (e.g. AuthService → creates AuthServiceUseCase.java)
- Second token: driving port this service implements
- Remaining tokens: driven port interfaces injected as dependencies

Validate:
- Fewer than 3 tokens → stop: "Provide service name, driving port, and at least one driven port. Example: make-use-case AuthService,AuthServicePort,UserRepositoryPort,PasswordEncoderPort"

Create the file at:
springboot-hexagonal-skeleton/application/src/main/java/com/laberit/archetype/services/<ServiceName>UseCase.java

The class must:
- Be in package com.laberit.archetype.services
- Annotated with @Service (org.springframework.stereotype.Service)
- Annotated with @RequiredArgsConstructor (lombok.RequiredArgsConstructor)
- Implement the driving port interface
- Declare private final fields for each driven port, in the order given
- Override each method declared in the driving port interface with a stub body:
  throw new UnsupportedOperationException("TODO: implement <methodName>");
- Imports:
  - Driving port from com.laberit.archetype.ports.driving
  - Command types from com.laberit.archetype.ports.driving.command
  - Driven ports from com.laberit.archetype.ports.driven (use .token subpackage for ports whose name contains "Token" or "Jwt")
  - Domain model types from com.laberit.archetype.domain.model
  - Domain exceptions from com.laberit.archetype.domain.exception
  - org.springframework.stereotype.Service
  - lombok.RequiredArgsConstructor
