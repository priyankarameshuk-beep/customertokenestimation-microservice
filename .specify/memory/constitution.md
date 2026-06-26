# Java Microservice Constitution

## Core Principles

### I. Microservice-First Architecture
Each service must have a single, well-defined responsibility; be independently deployable; and communicate via REST APIs or async messaging. No monolithic dependencies between services; shared code only through libraries.

### II. RESTful API Design
All external communication via REST with versioning (v1, v2); JSON request/response format; proper HTTP status codes (200, 201, 400, 401, 404, 500); OpenAPI/Swagger documentation required.

### III. Test-First (NON-NEGOTIABLE)
Minimum 70% code coverage required; unit tests for all business logic; integration tests for external service calls; TDD approach: red-green-refactor cycle enforced.

### IV. Observability & Monitoring
Structured JSON logging (SLF4J + Logback); correlation IDs for request tracing; health check endpoint (/health); metrics export (Micrometer/Prometheus); errors logged with stack traces to stderr.

### V. Container-Ready Deployment
Dockerfile required; no hardcoded configuration; externalize all config via environment variables; port configurable via env vars; health checks defined in container manifest.

## Technology Stack & Standards

- **Framework**: Spring Boot 3.x LTS or equivalent
- **Build Tool**: Maven or Gradle with consistent versioning
- **Language**: Java 17 LTS minimum
- **Database**: PostgreSQL for relational data; Redis for caching when needed
- **Messaging**: RabbitMQ or Kafka for async communication (if applicable)
- **Logging**: SLF4J with Logback or Log4j2
- **Testing**: JUnit 5, Mockito, TestContainers for integration tests

## Development Workflow

1. Code must pass spotbugs and checkstyle checks before merge
2. All pull requests require minimum one approval and passing CI/CD pipeline
3. Semantic versioning (MAJOR.MINOR.PATCH) enforced via git tags
4. Breaking API changes require major version bump and deprecation notice

## Governance

Constitution supersedes all other practices. All code changes must verify compliance with these principles. Non-compliance must be documented and approved by team lead.

**Version**: 1.0.0 | **Ratified**: 2026-06-25 | **Last Amended**: 2026-06-25
