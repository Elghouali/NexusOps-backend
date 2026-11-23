# NexusOps — Agency Operations API

**Spring Boot backend prototype for a multi-tenant agency-management application.**

[![Java](https://img.shields.io/badge/Java-17-ED8B00?logo=openjdk&logoColor=white)](https://openjdk.org/)
[![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.2-6DB33F?logo=springboot&logoColor=white)](https://spring.io/projects/spring-boot)
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-Database-4169E1?logo=postgresql&logoColor=white)](https://www.postgresql.org/)

> **Status: development prototype.** This repository has not been verified as an end-to-end working SaaS deployment. Do not use it for real customer data or production accounts without a security and reliability review.

## Overview

NexusOps explores how an agency could manage operational projects and related business functions through a single API. The Java source is organized into modules covering **projects, organizations, marketing, DevOps, and telemetry**.

## Technology

| Area | Implementation |
| --- | --- |
| API | Java 17, Spring Boot, Spring Web |
| Persistence | Spring Data JPA, PostgreSQL |
| Authentication components | Spring Security, JWT |
| Configuration | Environment variables, application.yml |
| Local infrastructure | Dockerfile and a work-in-progress Compose definition |

## Repository structure

```text
src/main/java/com/nexusops/backend/
├── config/
├── modules/
│   ├── project/
│   ├── organization/
│   ├── marketing/
│   ├── devops/
│   └── telemetry/
└── security/
    ├── jwt/
    └── tenant/
```

## Development setup

1. Install **JDK 17**, **Maven**, and **PostgreSQL**.
2. Create a local PostgreSQL database named `nexusops`.
3. Provide the required environment variables, especially `DATABASE_URL`, `DB_USER`, `DB_PASSWORD`, and `JWT_SECRET`.
4. Review `src/main/resources/application.yml`; the current defaults are **development placeholders** and must be replaced.
5. Open the project in IntelliJ IDEA or run:

```bash
mvn clean test
mvn spring-boot:run
```

The intended API port is **8080**. See the companion [NexusOps frontend](https://github.com/Elghouali/nexusops-frontend).

## Known gaps and security notes

- The checked-in Compose definition needs validation/correction before it can be treated as a working full-stack startup path.
- `application.yml` includes fallback development database credentials and a fallback JWT key. **Replace these; do not deploy with the defaults.**
- Review tenant isolation and authorization boundaries before allowing real users or multiple tenants.
- Add CI checks, repeatable integration tests, documented endpoint examples, and deployment verification.

**Author:** [Zakariae Elghouali](https://github.com/Elghouali)
