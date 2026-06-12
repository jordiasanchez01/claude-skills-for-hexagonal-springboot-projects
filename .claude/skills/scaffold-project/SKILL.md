---
name: scaffold-project
description: |
  Bootstrap orchestrator. Scans springboot-hexagonal-skeleton/ and creates every missing Maven multi-module infrastructure file: root pom.xml, all module pom.xml files, Application entry point, JacksonConfig, SecurityConfig, JWT filter stub, error-handling classes, OpenAPI resource config, all application YAML profiles, docker-compose.yml, Flyway baseline migration, minimal api-spec.yaml skeleton, lombok.config, ApplicationContextTest, and skeleton directory placeholders.
  No arguments required. Every step is idempotent — existing files are never overwritten.
---

No argument parsing needed. For every step below, check whether the target file already exists. If it exists, skip it and continue. Only create files that are missing.

The project root is: springboot-hexagonal-skeleton/

---

## Step 1 — Root pom.xml

Check: springboot-hexagonal-skeleton/pom.xml

If missing, create with this exact content:

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <parent>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-parent</artifactId>
        <version>4.0.3</version>
        <relativePath/>
    </parent>

    <groupId>com.laberit</groupId>
    <artifactId>springboot-hexagonal-skeleton</artifactId>
    <version>0.0.1-SNAPSHOT</version>
    <packaging>pom</packaging>

    <name>springboot-hexagonal-skeleton</name>
    <description>Empty Spring Boot hexagonal architecture skeleton</description>

    <modules>
        <module>application</module>
        <module>driving/rest-api</module>
        <module>driven/postgres-repository</module>
        <module>driven/security-provider</module>
        <module>boot</module>
    </modules>

    <properties>
        <java.version>21</java.version>
        <mapstruct.version>1.6.3</mapstruct.version>
        <springdoc.version>2.8.4</springdoc.version>
        <openapi-generator.version>7.10.0</openapi-generator.version>
        <jjwt.version>0.12.6</jjwt.version>
        <lombok-mapstruct-binding.version>0.2.0</lombok-mapstruct-binding.version>
    </properties>

    <dependencyManagement>
        <dependencies>
            <dependency>
                <groupId>com.laberit</groupId>
                <artifactId>application</artifactId>
                <version>${project.version}</version>
            </dependency>
            <dependency>
                <groupId>com.laberit</groupId>
                <artifactId>rest-api</artifactId>
                <version>${project.version}</version>
            </dependency>
            <dependency>
                <groupId>com.laberit</groupId>
                <artifactId>postgres-repository</artifactId>
                <version>${project.version}</version>
            </dependency>
            <dependency>
                <groupId>com.laberit</groupId>
                <artifactId>security-provider</artifactId>
                <version>${project.version}</version>
            </dependency>
            <dependency>
                <groupId>org.mapstruct</groupId>
                <artifactId>mapstruct</artifactId>
                <version>${mapstruct.version}</version>
            </dependency>
            <dependency>
                <groupId>org.springdoc</groupId>
                <artifactId>springdoc-openapi-starter-webmvc-ui</artifactId>
                <version>${springdoc.version}</version>
            </dependency>
            <dependency>
                <groupId>io.jsonwebtoken</groupId>
                <artifactId>jjwt-api</artifactId>
                <version>${jjwt.version}</version>
            </dependency>
            <dependency>
                <groupId>io.jsonwebtoken</groupId>
                <artifactId>jjwt-impl</artifactId>
                <version>${jjwt.version}</version>
                <scope>runtime</scope>
            </dependency>
            <dependency>
                <groupId>io.jsonwebtoken</groupId>
                <artifactId>jjwt-jackson</artifactId>
                <version>${jjwt.version}</version>
                <scope>runtime</scope>
            </dependency>
        </dependencies>
    </dependencyManagement>

    <build>
        <pluginManagement>
            <plugins>
                <plugin>
                    <groupId>org.apache.maven.plugins</groupId>
                    <artifactId>maven-compiler-plugin</artifactId>
                    <configuration>
                        <annotationProcessorPaths>
                            <path>
                                <groupId>org.mapstruct</groupId>
                                <artifactId>mapstruct-processor</artifactId>
                                <version>${mapstruct.version}</version>
                            </path>
                            <path>
                                <groupId>org.projectlombok</groupId>
                                <artifactId>lombok</artifactId>
                                <version>${lombok.version}</version>
                            </path>
                            <path>
                                <groupId>org.projectlombok</groupId>
                                <artifactId>lombok-mapstruct-binding</artifactId>
                                <version>${lombok-mapstruct-binding.version}</version>
                            </path>
                        </annotationProcessorPaths>
                    </configuration>
                </plugin>
            </plugins>
        </pluginManagement>
    </build>
</project>
```

---

## Step 2 — Module pom.xml files

Create any missing pom.xml for the five sub-modules.

### 2a. application/pom.xml

Check: springboot-hexagonal-skeleton/application/pom.xml

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <parent>
        <groupId>com.laberit</groupId>
        <artifactId>springboot-hexagonal-skeleton</artifactId>
        <version>0.0.1-SNAPSHOT</version>
        <relativePath>../pom.xml</relativePath>
    </parent>

    <artifactId>application</artifactId>
    <name>application</name>
    <description>Domain model, ports and use cases</description>

    <dependencies>
        <dependency>
            <groupId>org.springframework</groupId>
            <artifactId>spring-context</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework</groupId>
            <artifactId>spring-tx</artifactId>
        </dependency>
        <dependency>
            <groupId>org.slf4j</groupId>
            <artifactId>slf4j-api</artifactId>
        </dependency>
        <dependency>
            <groupId>org.projectlombok</groupId>
            <artifactId>lombok</artifactId>
            <optional>true</optional>
        </dependency>
    </dependencies>
</project>
```

### 2b. driving/rest-api/pom.xml

Check: springboot-hexagonal-skeleton/driving/rest-api/pom.xml

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <parent>
        <groupId>com.laberit</groupId>
        <artifactId>springboot-hexagonal-skeleton</artifactId>
        <version>0.0.1-SNAPSHOT</version>
        <relativePath>../../pom.xml</relativePath>
    </parent>

    <artifactId>rest-api</artifactId>
    <name>driving/rest-api</name>
    <description>REST driving adapter</description>

    <dependencies>
        <dependency>
            <groupId>com.laberit</groupId>
            <artifactId>application</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-web</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-security</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-validation</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springdoc</groupId>
            <artifactId>springdoc-openapi-starter-webmvc-ui</artifactId>
        </dependency>
        <dependency>
            <groupId>org.mapstruct</groupId>
            <artifactId>mapstruct</artifactId>
        </dependency>
        <dependency>
            <groupId>org.projectlombok</groupId>
            <artifactId>lombok</artifactId>
            <optional>true</optional>
        </dependency>
    </dependencies>

    <build>
        <plugins>
            <plugin>
                <groupId>org.openapitools</groupId>
                <artifactId>openapi-generator-maven-plugin</artifactId>
                <version>${openapi-generator.version}</version>
                <executions>
                    <execution>
                        <id>generate-rest-contract</id>
                        <goals>
                            <goal>generate</goal>
                        </goals>
                        <configuration>
                            <inputSpec>${project.basedir}/src/main/resources/contracts/api-spec.yaml</inputSpec>
                            <generatorName>spring</generatorName>
                            <apiPackage>com.laberit.archetype.rest.generated.api</apiPackage>
                            <modelPackage>com.laberit.archetype.rest.generated.model</modelPackage>
                            <generateSupportingFiles>false</generateSupportingFiles>
                            <configOptions>
                                <interfaceOnly>true</interfaceOnly>
                                <useSpringBoot3>true</useSpringBoot3>
                                <useJakartaEe>true</useJakartaEe>
                                <useTags>true</useTags>
                                <openApiNullable>false</openApiNullable>
                                <dateLibrary>java8</dateLibrary>
                                <hideGenerationTimestamp>true</hideGenerationTimestamp>
                                <skipDefaultInterface>true</skipDefaultInterface>
                            </configOptions>
                        </configuration>
                    </execution>
                </executions>
            </plugin>
        </plugins>
    </build>
</project>
```

### 2c. driven/postgres-repository/pom.xml

Check: springboot-hexagonal-skeleton/driven/postgres-repository/pom.xml

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <parent>
        <groupId>com.laberit</groupId>
        <artifactId>springboot-hexagonal-skeleton</artifactId>
        <version>0.0.1-SNAPSHOT</version>
        <relativePath>../../pom.xml</relativePath>
    </parent>

    <artifactId>postgres-repository</artifactId>
    <name>driven/postgres-repository</name>
    <description>PostgreSQL driven adapter</description>

    <dependencies>
        <dependency>
            <groupId>com.laberit</groupId>
            <artifactId>application</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-data-jpa</artifactId>
        </dependency>
        <dependency>
            <groupId>org.mapstruct</groupId>
            <artifactId>mapstruct</artifactId>
        </dependency>
        <dependency>
            <groupId>org.projectlombok</groupId>
            <artifactId>lombok</artifactId>
            <optional>true</optional>
        </dependency>
    </dependencies>
</project>
```

### 2d. driven/security-provider/pom.xml

Check: springboot-hexagonal-skeleton/driven/security-provider/pom.xml

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <parent>
        <groupId>com.laberit</groupId>
        <artifactId>springboot-hexagonal-skeleton</artifactId>
        <version>0.0.1-SNAPSHOT</version>
        <relativePath>../../pom.xml</relativePath>
    </parent>

    <artifactId>security-provider</artifactId>
    <name>driven/security-provider</name>
    <description>Security driven adapters</description>

    <dependencies>
        <dependency>
            <groupId>com.laberit</groupId>
            <artifactId>application</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework</groupId>
            <artifactId>spring-context</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.security</groupId>
            <artifactId>spring-security-crypto</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.security</groupId>
            <artifactId>spring-security-core</artifactId>
        </dependency>
        <dependency>
            <groupId>io.jsonwebtoken</groupId>
            <artifactId>jjwt-api</artifactId>
        </dependency>
        <dependency>
            <groupId>io.jsonwebtoken</groupId>
            <artifactId>jjwt-impl</artifactId>
            <scope>runtime</scope>
        </dependency>
        <dependency>
            <groupId>io.jsonwebtoken</groupId>
            <artifactId>jjwt-jackson</artifactId>
            <scope>runtime</scope>
        </dependency>
        <dependency>
            <groupId>org.projectlombok</groupId>
            <artifactId>lombok</artifactId>
            <optional>true</optional>
        </dependency>
    </dependencies>
</project>
```

### 2e. boot/pom.xml

Check: springboot-hexagonal-skeleton/boot/pom.xml

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <parent>
        <groupId>com.laberit</groupId>
        <artifactId>springboot-hexagonal-skeleton</artifactId>
        <version>0.0.1-SNAPSHOT</version>
        <relativePath>../pom.xml</relativePath>
    </parent>

    <artifactId>boot</artifactId>
    <name>boot</name>
    <description>Application entry point and configuration</description>

    <dependencies>
        <dependency>
            <groupId>com.laberit</groupId>
            <artifactId>application</artifactId>
        </dependency>
        <dependency>
            <groupId>com.laberit</groupId>
            <artifactId>rest-api</artifactId>
        </dependency>
        <dependency>
            <groupId>com.laberit</groupId>
            <artifactId>postgres-repository</artifactId>
        </dependency>
        <dependency>
            <groupId>com.laberit</groupId>
            <artifactId>security-provider</artifactId>
        </dependency>
        <dependency>
            <groupId>org.postgresql</groupId>
            <artifactId>postgresql</artifactId>
            <scope>runtime</scope>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-flyway</artifactId>
        </dependency>
        <dependency>
            <groupId>org.flywaydb</groupId>
            <artifactId>flyway-database-postgresql</artifactId>
            <scope>runtime</scope>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-actuator</artifactId>
        </dependency>
        <dependency>
            <groupId>org.projectlombok</groupId>
            <artifactId>lombok</artifactId>
            <optional>true</optional>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-test</artifactId>
            <scope>test</scope>
        </dependency>
        <dependency>
            <groupId>com.h2database</groupId>
            <artifactId>h2</artifactId>
            <scope>test</scope>
        </dependency>
        <dependency>
            <groupId>org.springframework.security</groupId>
            <artifactId>spring-security-test</artifactId>
            <scope>test</scope>
        </dependency>
    </dependencies>

    <build>
        <plugins>
            <plugin>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-maven-plugin</artifactId>
                <configuration>
                    <excludes>
                        <exclude>
                            <groupId>org.projectlombok</groupId>
                            <artifactId>lombok</artifactId>
                        </exclude>
                    </excludes>
                </configuration>
            </plugin>
        </plugins>
    </build>
</project>
```

---

## Step 3 — Application entry point

Check: springboot-hexagonal-skeleton/boot/src/main/java/com/laberit/archetype/Application.java

If missing, create:

- Package: com.laberit.archetype
- @SpringBootApplication(scanBasePackages = "com.laberit.archetype")
- Standard main method calling SpringApplication.run(Application.class, args)

---

## Step 4 — Boot configuration classes

### 4a. JacksonConfig

Check: springboot-hexagonal-skeleton/boot/src/main/java/com/laberit/archetype/config/JacksonConfig.java

If missing, create:
- Package: com.laberit.archetype.config
- @Configuration
- @Bean ObjectMapper that registers JavaTimeModule (com.fasterxml.jackson.datatype.jsr310)

### 4b. SecurityConfig

Check: springboot-hexagonal-skeleton/boot/src/main/java/com/laberit/archetype/config/SecurityConfig.java

If missing, create:
- Package: com.laberit.archetype.config
- @Configuration @EnableWebSecurity @RequiredArgsConstructor
- Inject: JwtAuthenticationFilter (com.laberit.archetype.security.jwt), RestAuthenticationEntryPoint and RestAccessDeniedHandler (com.laberit.archetype.rest.advice)
- @Bean SecurityFilterChain filterChain(HttpSecurity http):
  - csrf disabled
  - sessionManagement: STATELESS
  - exceptionHandling: authenticationEntryPoint + accessDeniedHandler
  - authorizeHttpRequests:
    - permitAll POST: /auth/register, /auth/login, /auth/refresh
    - permitAll: /swagger-ui.html, /swagger-ui/**, /docs/**, /v3/api-docs/**, /v3/api-docs.yaml, /actuator/**
    - anyRequest authenticated
  - addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
  - return http.build()
- Imports: HttpMethod, AbstractHttpConfigurer, SessionCreationPolicy, SecurityFilterChain, HttpSecurity

---

## Step 5 — Error-handling infrastructure (driving/rest-api)

### 5a. ErrorCatalog

Check: springboot-hexagonal-skeleton/driving/rest-api/src/main/java/com/laberit/archetype/rest/advice/ErrorCatalog.java

If missing, create:
- Package: com.laberit.archetype.rest.advice
- @Getter @RequiredArgsConstructor enum with fields: String code, String message
- Initial entries:
  - AUTHENTICATION_REQUIRED("ERR_AUTH_401_000", "Authentication is required")
  - ACCESS_DENIED("ERR_AUTH_403_001", "Access denied")
  - INTERNAL_ERROR("ERR_INTERNAL_500", "Internal server error")

### 5b. GlobalControllerAdvice

Check: springboot-hexagonal-skeleton/driving/rest-api/src/main/java/com/laberit/archetype/rest/advice/GlobalControllerAdvice.java

If missing, create:
- Package: com.laberit.archetype.rest.advice
- @Slf4j @RestControllerAdvice
- Inner record: ErrorResponse(String code, String message, List<String> details, OffsetDateTime timestamp)
- Private helper: ErrorResponse error(ErrorCatalog catalog, List<String> details)
- @ResponseStatus(INTERNAL_SERVER_ERROR) @ExceptionHandler(Exception.class) handleGeneric — logs at ERROR level, returns error(ErrorCatalog.INTERNAL_ERROR, List.of(exception.getMessage()))

### 5c. RestAuthenticationEntryPoint

Check: springboot-hexagonal-skeleton/driving/rest-api/src/main/java/com/laberit/archetype/rest/advice/RestAuthenticationEntryPoint.java

If missing, create:
- Package: com.laberit.archetype.rest.advice
- @Component @RequiredArgsConstructor implements AuthenticationEntryPoint
- Inject ObjectMapper
- Two public constants: AUTH_ERROR_ATTRIBUTE = "auth_error", AUTH_ERROR_DETAILS_ATTRIBUTE = "auth_error_details"
- commence: reads ErrorCatalog from request attribute AUTH_ERROR_ATTRIBUTE (falls back to AUTHENTICATION_REQUIRED if null); reads detail string from AUTH_ERROR_DETAILS_ATTRIBUTE; writes ErrorResponse JSON to response with 401 status and MediaType.APPLICATION_JSON_VALUE

### 5d. RestAccessDeniedHandler

Check: springboot-hexagonal-skeleton/driving/rest-api/src/main/java/com/laberit/archetype/rest/advice/RestAccessDeniedHandler.java

If missing, create:
- Package: com.laberit.archetype.rest.advice
- @Component @RequiredArgsConstructor implements AccessDeniedHandler
- Inject ObjectMapper
- handle: writes ErrorResponse JSON for ErrorCatalog.ACCESS_DENIED with 403 status and MediaType.APPLICATION_JSON_VALUE

---

## Step 6 — OpenAPI resource config

Check: springboot-hexagonal-skeleton/driving/rest-api/src/main/java/com/laberit/archetype/openapi/OpenApiResourceConfig.java

If missing, create:
- Package: com.laberit.archetype.openapi
- @Configuration implements WebMvcConfigurer
- addResourceHandlers: maps /docs/v1/** → classpath:/contracts/

---

## Step 7 — JWT filter stub

Check: springboot-hexagonal-skeleton/driving/rest-api/src/main/java/com/laberit/archetype/security/jwt/JwtAuthenticationFilter.java

If missing, create a no-op stub:
- Package: com.laberit.archetype.security.jwt
- @Component extends OncePerRequestFilter
- doFilterInternal: calls filterChain.doFilter(request, response) and returns immediately
- No port dependencies — this stub is replaced by wire-jwt-filter once TokenValidatorPort exists

---

## Step 8 — Application YAML profiles

### 8a. application.yaml

Check: springboot-hexagonal-skeleton/boot/src/main/resources/application.yaml

If missing, create:

```yaml
spring:
  application:
    name: ${APPLICATION_NAME:springboot-hexagonal-skeleton}
  profiles:
    active: ${SPRING_PROFILES_ACTIVE:local}
  jpa:
    open-in-view: false

management:
  endpoints:
    web:
      exposure:
        include: health, info, metrics
  endpoint:
    health:
      show-details: when-authorized

server:
  port: 8080

springdoc:
  swagger-ui:
    disable-swagger-default-url: true
    urls:
      - name: Hexagonal Skeleton API
        url: /docs/v1/api-spec.yaml
```

### 8b. application-local.yaml

Check: springboot-hexagonal-skeleton/boot/src/main/resources/application-local.yaml

If missing, create:

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:55432/skeleton_db
    username: skeleton_user
    password: skeleton_pass
  jpa:
    show-sql: true
    hibernate:
      ddl-auto: validate
    properties:
      hibernate:
        format_sql: true
  flyway:
    enabled: true
    locations: classpath:db/migration

security:
  jwt:
    secret: "archetype-local-secret-key-must-be-at-least-256-bits-long-hmac-sha256"
    access-expiration-ms: 900000
    refresh-expiration-ms: 604800000

logging:
  level:
    com.laberit: DEBUG
    org.hibernate.SQL: DEBUG
    org.hibernate.orm.jdbc.bind: TRACE
```

### 8c. application-dev.yaml

Check: springboot-hexagonal-skeleton/boot/src/main/resources/application-dev.yaml

If missing, create:

```yaml
spring:
  datasource:
    url: ${DB_URL:jdbc:postgresql://localhost:55432/skeleton_db}
    username: ${DB_USER:skeleton_user}
    password: ${DB_PASS:skeleton_pass}
  jpa:
    hibernate:
      ddl-auto: validate
  flyway:
    enabled: true
    locations: classpath:db/migration

security:
  jwt:
    secret: ${JWT_SECRET:archetype-local-secret-key-must-be-at-least-256-bits-long-hmac-sha256}
    access-expiration-ms: ${JWT_ACCESS_EXPIRATION_MS:900000}
    refresh-expiration-ms: ${JWT_REFRESH_EXPIRATION_MS:604800000}

logging:
  level:
    com.laberit: INFO
```

### 8d. application-test.yaml

Check: springboot-hexagonal-skeleton/boot/src/main/resources/application-test.yaml

If missing, create:

```yaml
spring:
  datasource:
    url: jdbc:h2:mem:skeleton_db;MODE=PostgreSQL;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE
    username: sa
    password:
    driver-class-name: org.h2.Driver
  flyway:
    enabled: true
  jpa:
    hibernate:
      ddl-auto: validate
```

---

## Step 9 — Docker Compose

Check: springboot-hexagonal-skeleton/docker-compose.yml

If missing, create:

```yaml
services:
  postgres:
    image: postgres:16-alpine
    container_name: skeleton_postgres
    environment:
      POSTGRES_DB: skeleton_db
      POSTGRES_USER: skeleton_user
      POSTGRES_PASSWORD: skeleton_pass
    ports:
      - "55432:5432"
    volumes:
      - skeleton_postgres_data:/var/lib/postgresql/data
    healthcheck:
      test: ["CMD-SHELL", "pg_isready -U skeleton_user -d skeleton_db"]
      interval: 10s
      timeout: 5s
      retries: 5

  pgadmin:
    image: dpage/pgadmin4:latest
    container_name: skeleton_pgadmin
    environment:
      PGADMIN_DEFAULT_EMAIL: admin@admin.com
      PGADMIN_DEFAULT_PASSWORD: admin
    ports:
      - "55050:80"
    depends_on:
      postgres:
        condition: service_healthy

volumes:
  skeleton_postgres_data:
```

---

## Step 10 — Flyway baseline migration

Check: springboot-hexagonal-skeleton/boot/src/main/resources/db/migration/V1.0.0__baseline.sql

If missing, create:

```sql
-- Baseline migration. Add the first real table migration as V1.1.0__create_<name>_table.sql.
```

---

## Step 11 — Minimal OpenAPI spec skeleton

Check: springboot-hexagonal-skeleton/driving/rest-api/src/main/resources/contracts/api-spec.yaml

If missing, create:

```yaml
openapi: 3.0.1
info:
  title: Hexagonal Skeleton API
  description: Contract-first API skeleton.
  version: 1.0.0

servers:
  - url: http://localhost:8080
    description: Local server

paths: {}

components:
  securitySchemes:
    bearerAuth:
      type: http
      scheme: bearer
      bearerFormat: JWT
  schemas: {}
```

---

## Step 12 — Lombok config

Check: springboot-hexagonal-skeleton/lombok.config

If missing, create:

```
config.stopBubbling = true
lombok.addLombokGeneratedAnnotation = true
```

---

## Step 13 — Application context test

Check: springboot-hexagonal-skeleton/boot/src/test/java/com/laberit/archetype/ApplicationContextTest.java

If missing, create:
- Package: com.laberit.archetype
- @ActiveProfiles("test") @SpringBootTest
- Single @Test void contextLoads() with empty body

---

## Step 14 — Skeleton directory placeholders

For each path below, check whether a .gitkeep or any .java file already exists in that directory. If the directory is empty and no .gitkeep exists, create a .gitkeep file:

- springboot-hexagonal-skeleton/application/src/main/java/com/laberit/archetype/domain/model/
- springboot-hexagonal-skeleton/application/src/main/java/com/laberit/archetype/domain/exception/
- springboot-hexagonal-skeleton/application/src/main/java/com/laberit/archetype/ports/driven/
- springboot-hexagonal-skeleton/application/src/main/java/com/laberit/archetype/ports/driven/token/
- springboot-hexagonal-skeleton/application/src/main/java/com/laberit/archetype/ports/driving/
- springboot-hexagonal-skeleton/application/src/main/java/com/laberit/archetype/ports/driving/command/
- springboot-hexagonal-skeleton/application/src/main/java/com/laberit/archetype/services/
- springboot-hexagonal-skeleton/driven/postgres-repository/src/main/java/com/laberit/archetype/driven/repositories/
- springboot-hexagonal-skeleton/driven/postgres-repository/src/main/java/com/laberit/archetype/driven/repositories/models/
- springboot-hexagonal-skeleton/driven/postgres-repository/src/main/java/com/laberit/archetype/driven/repositories/mappers/
- springboot-hexagonal-skeleton/driven/postgres-repository/src/main/java/com/laberit/archetype/driven/repositories/adapters/

---

## Done

After completing all steps, print:

---
Project structure verified. All missing infrastructure files have been created.
The project compiles as a Maven multi-module build with a no-op JWT filter stub.
Next: run /scaffold-auth to scaffold a full JWT authentication feature, or use the individual gen-* skills to add domain logic.
---
