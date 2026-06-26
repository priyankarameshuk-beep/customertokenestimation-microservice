# Feature Specification: Spring Boot Customer Management Microservice

**Feature Branch**: `001-customer-mgmt-microservice`

**Created**: 2026-06-25

**Status**: Draft

**Input**: Java Spring Boot microservice for customer data management with REST APIs, authentication, and AI-based cost estimation

## User Scenarios & Testing *(mandatory)*

### User Story 1 - API Consumer Creates a New Customer (Priority: P1)

An external system or application needs to register a new customer in the platform by submitting customer information. This is the foundational operation that enables all customer-centric features.

**Why this priority**: Customer creation is the entry point for the entire system. Without the ability to create customers, no other operations are meaningful. This is critical for business operations.

**Independent Test**: Can be fully tested by calling POST /customers with valid customer data and verifying a customer record is created and returned with an ID. Delivers immediate value by enabling customer onboarding.

**Acceptance Scenarios**:

1. **Given** a valid customer creation request with all required fields (firstName, lastName, email, phone, address, city, state, zip, country, dateOfBirth, accountType), **When** POST /customers is called with Bearer Token authentication, **Then** a customer record is created with HTTP 201 response and returned with system-generated id, registrationDate, status (ACTIVE), and loyaltyPoints (0).

2. **Given** a customer creation request with missing required fields, **When** POST /customers is called, **Then** the system returns HTTP 400 with validation error messages for each missing field.

3. **Given** a valid customer request but invalid Bearer Token or no token, **When** POST /customers is called, **Then** the system returns HTTP 401 Unauthorized.

4. **Given** two identical customer creation requests, **When** POST /customers is called twice, **Then** the system creates two separate customer records (no automatic deduplication at API level).

---

### User Story 2 - Retrieve Customer Details (Priority: P1)

An application needs to fetch detailed information about a specific customer by ID to display in a dashboard, perform operations, or verify customer status.

**Why this priority**: After creating customers, the system must support retrieving customer details. This is essential for any system integration and customer-facing features. Core to the microservice functionality.

**Independent Test**: Can be fully tested by calling GET /customers/{id} with a valid customer ID and Bearer Token, verifying all customer attributes are returned correctly.

**Acceptance Scenarios**:

1. **Given** a valid customer ID exists in the system, **When** GET /customers/{id} is called with valid Bearer Token, **Then** the system returns HTTP 200 with complete customer data including all 20+ attributes.

2. **Given** a non-existent customer ID, **When** GET /customers/{id} is called, **Then** the system returns HTTP 404 with error message "Customer not found".

3. **Given** valid Bearer Token is not provided, **When** GET /customers/{id} is called without authentication, **Then** the system returns HTTP 401 Unauthorized.

4. **Given** a customer ID that is malformed or invalid format, **When** GET /customers/{id} is called, **Then** the system returns HTTP 400 with validation error.

---

### User Story 3 - Update Customer Information (Priority: P1)

An application needs to modify customer attributes (e.g., email, phone, address, accountType, loyaltyPoints, customerTier) after initial creation. Updates must be atomic and consistent.

**Why this priority**: Customer information changes frequently (contact updates, account type changes, loyalty point updates). Supporting updates is essential for maintaining accurate customer records and is core to microservice value.

**Independent Test**: Can be fully tested by calling PUT /customers/{id} with modified customer data and verifying the updates are persisted and returned correctly.

**Acceptance Scenarios**:

1. **Given** an existing customer and valid update payload with modified fields (e.g., email, phone, address, accountType), **When** PUT /customers/{id} is called with valid Bearer Token, **Then** the system updates only the provided fields, preserves immutable fields (id, registrationDate, dateOfBirth), updates lastModifiedDate, and returns HTTP 200 with updated customer.

2. **Given** an update request that sets email or phone to a value already used by another customer, **When** PUT /customers/{id} is called, **Then** the system validates uniqueness and returns HTTP 409 Conflict or HTTP 400 with appropriate error message (depending on business rules).

3. **Given** an update request modifying read-only fields (id, registrationDate), **When** PUT /customers/{id} is called, **Then** the system ignores read-only fields and updates only editable fields without error.

4. **Given** a partial update payload (only 3 of 20+ fields), **When** PUT /customers/{id} is called, **Then** the system updates only provided fields and returns HTTP 200 with complete customer object.

---

### User Story 4 - List Customers with Pagination (Priority: P2)

An administrator or reporting application needs to retrieve a list of customers with filtering and pagination capabilities to view customer base, generate reports, or monitor activity.

**Why this priority**: Listing with pagination is essential for scalability and admin operations, but secondary to core CRUD operations. Enables bulk operations and reporting.

**Independent Test**: Can be fully tested by calling GET /customers with pagination parameters (page, size) and Bearer Token, verifying correct page of results is returned with metadata.

**Acceptance Scenarios**:

1. **Given** multiple customers exist in the system, **When** GET /customers is called with pagination parameters (page=0, size=20) and valid Bearer Token, **Then** the system returns HTTP 200 with an array of 20 customers (or fewer if fewer available), total count, and pagination metadata.

2. **Given** a request for page beyond available data, **When** GET /customers?page=999&size=20 is called, **Then** the system returns HTTP 200 with empty array and accurate total count.

3. **Given** no pagination parameters provided, **When** GET /customers is called, **Then** the system applies default pagination (e.g., page=0, size=20) and returns first 20 customers.

4. **Given** invalid pagination parameters (page=-1, size=0, size>1000), **When** GET /customers is called, **Then** the system returns HTTP 400 with validation error.

5. **Given** valid Bearer Token is not provided, **When** GET /customers is called, **Then** the system returns HTTP 401 Unauthorized.

---

### User Story 5 - Delete Customer (Priority: P2)

An application needs to remove a customer record from the system, either due to user request (GDPR compliance) or business logic (account closure).

**Why this priority**: Delete functionality is necessary for compliance and account management, but less frequent than create/read/update. Secondary to core operations.

**Independent Test**: Can be fully tested by calling DELETE /customers/{id} with valid Bearer Token, verifying customer is no longer retrievable via GET.

**Acceptance Scenarios**:

1. **Given** an existing customer ID, **When** DELETE /customers/{id} is called with valid Bearer Token, **Then** the system removes the customer record and returns HTTP 204 No Content.

2. **Given** a customer ID that doesn't exist, **When** DELETE /customers/{id} is called, **Then** the system returns HTTP 404 Not Found.

3. **Given** a deleted customer ID, **When** GET /customers/{id} is called after deletion, **Then** the system returns HTTP 404 Not Found.

4. **Given** valid Bearer Token is not provided, **When** DELETE /customers/{id} is called, **Then** the system returns HTTP 401 Unauthorized.

---

### User Story 6 - View API Documentation (Priority: P2)

Developers need to access the OpenAPI 3.0 specification for the microservice to understand available endpoints, data models, authentication, and parameters.

**Why this priority**: OpenAPI documentation is important for developer experience and API adoption, but doesn't directly impact core functionality. Secondary to API implementation.

**Independent Test**: Can be fully tested by accessing GET /v3/api-docs (Swagger UI or OpenAPI endpoint) without authentication and verifying complete API specification is returned in OpenAPI 3.0 format.

**Acceptance Scenarios**:

1. **Given** the microservice is running, **When** GET /v3/api-docs is accessed, **Then** the system returns complete OpenAPI 3.0 specification with all endpoints, request/response schemas, authentication requirements, and examples.

2. **Given** access to Swagger UI endpoint, **When** /swagger-ui.html is accessed, **Then** the system displays interactive API documentation with request/response examples and try-it-out capability.

---

### User Story 7 - Track API Usage and Estimate Costs (Priority: P3)

The platform needs to track API consumption (token usage) for each operation and provide cost estimates using Claude API integration. This supports billing, usage monitoring, and resource optimization.

**Why this priority**: Cost estimation is important for business analytics and billing, but doesn't affect user-facing functionality. Tertiary to core API operations. Enhances platform value for cost-conscious users.

**Independent Test**: Can be fully tested by executing API operations and verifying cost estimation report is generated with token counts and estimated costs per operation.

**Acceptance Scenarios**:

1. **Given** API operations are executed, **When** the cost estimation report is generated, **Then** the system displays token consumption, estimated cost per operation, total session cost, and breakdown by operation type.

2. **Given** multiple requests to create, read, update operations, **When** cost estimation is calculated, **Then** the system accurately reflects that CREATE operations consume more tokens than READ operations due to payload size.

---

### Edge Cases

- What happens when a customer with the same email already exists during creation?
- How does the system handle extremely large pagination requests (size=10000)?
- How are timestamps handled across different time zones (considering timezone attribute)?
- What happens if Bearer Token is expired or revoked mid-operation?
- How does the system handle concurrent updates to the same customer record?
- What is the maximum length for text fields (firstName, lastName, email, address)?
- How are nullable fields handled (optional vs required)?
- What happens if the database connection fails during an API request?
- How does cost estimation behave if Claude API is unavailable?

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: System MUST support creating a customer via POST /customers with the following attributes: id (auto-generated), firstName, lastName, email, phone, address, city, state, zip, country, dateOfBirth, accountType, registrationDate (auto-generated), lastLoginDate (nullable), status (ACTIVE by default), customerTier, loyaltyPoints (default 0), preferredLanguage, timezone, and metadata (JSON object for extensibility).

- **FR-002**: System MUST validate all required fields on customer creation and return HTTP 400 with specific field validation errors when validation fails.

- **FR-003**: System MUST enforce Bearer Token authentication on all endpoints (/customers and /customers/{id}) and return HTTP 401 for missing or invalid tokens.

- **FR-004**: System MUST support retrieving a customer by ID via GET /customers/{id}, returning all customer attributes and HTTP 404 if customer not found.

- **FR-005**: System MUST support updating customer attributes via PUT /customers/{id}, allowing partial updates while preserving immutable fields (id, registrationDate, dateOfBirth), and updating an optional lastModifiedDate field.

- **FR-006**: System MUST support deleting a customer via DELETE /customers/{id}, returning HTTP 204 on success and HTTP 404 if customer not found.

- **FR-007**: System MUST support listing customers via GET /customers with mandatory pagination parameters (page, size), returning paginated results with total count and pagination metadata.

- **FR-008**: System MUST validate pagination parameters (page >= 0, size between 1 and 1000) and return HTTP 400 with error messages for invalid values.

- **FR-009**: System MUST persist all customer data in a PostgreSQL database accessible via freesqldatabase.com.

- **FR-010**: System MUST generate and expose an OpenAPI 3.0 specification documenting all endpoints, request/response schemas, authentication requirements, and error responses via GET /v3/api-docs and Swagger UI.

- **FR-011**: System MUST track API token consumption for each operation (POST, GET, PUT, DELETE, LIST) using Claude API integration.

- **FR-012**: System MUST calculate cost estimates for API operations based on token consumption and provide a cost estimation report.

- **FR-013**: System MUST handle unique constraints on email and phone fields (optional business rule clarification: are duplicates allowed?).

- **FR-014**: System MUST return timestamps in ISO 8601 format (UTC) for all date/time fields (registrationDate, lastLoginDate, lastModifiedDate).

- **FR-015**: System MUST validate email format (RFC 5322 standard) and phone format (international format support).

### Key Entities *(include if feature involves data)*

- **Customer**: Represents a customer profile with 20+ attributes including personal information (firstName, lastName, email, phone, dateOfBirth), address details (address, city, state, zip, country), account information (accountType, status, registrationDate, lastLoginDate), and preferences (preferredLanguage, timezone, customerTier, loyaltyPoints, metadata).
  - Attributes: id (UUID/Long - PRIMARY KEY), firstName (String, max 100), lastName (String, max 100), email (String, max 255, possibly UNIQUE), phone (String, max 20, possibly UNIQUE), address (String, max 255), city (String, max 100), state (String, max 50), zip (String, max 20), country (String, max 100), dateOfBirth (Date), accountType (ENUM: PERSONAL, BUSINESS, PREMIUM, etc.), registrationDate (DateTime, immutable), lastLoginDate (DateTime, nullable), lastModifiedDate (DateTime, auto-updated), status (ENUM: ACTIVE, INACTIVE, SUSPENDED, DELETED), customerTier (ENUM: BASIC, SILVER, GOLD, PLATINUM), loyaltyPoints (Integer, default 0), preferredLanguage (String, max 10, default EN), timezone (String, max 50, default UTC), metadata (JSON object for extensibility).
  - Relationships: None specified in initial requirements (potential future relationships to Orders, Transactions, Support Tickets).

- **APIOperationLog**: Tracks each API operation for billing and analytics purposes.
  - Attributes: id (UUID - PRIMARY KEY), customerId (FK to Customer), operationType (ENUM: CREATE, READ, UPDATE, DELETE, LIST), tokenConsumed (Integer), estimatedCost (Decimal), timestamp (DateTime), endpoint (String), httpStatusCode (Integer).

- **CostEstimationReport**: Aggregates cost data for reporting and analytics.
  - Attributes: id (UUID - PRIMARY KEY), reportDate (Date), totalOperations (Integer), totalTokensConsumed (Long), totalEstimatedCost (Decimal), operationBreakdown (JSON: {CREATE: cost, READ: cost, UPDATE: cost, DELETE: cost, LIST: cost}).

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: All five core CRUD operations (create, retrieve, update, delete, list) successfully execute with valid Bearer Token authentication within 500ms per request.

- **SC-002**: System achieves 80% or higher code coverage with JUnit 5 tests, measured by standard code coverage tools (JaCoCo or similar).

- **SC-003**: Mutation testing with PIT (Pitest) achieves 70% or higher mutation score, indicating robust test quality.

- **SC-004**: API can handle 1000 concurrent requests per second for listing customers (GET /customers with pagination) without degradation.

- **SC-005**: All API responses comply with OpenAPI 3.0 specification; response schemas and status codes match documented contract.

- **SC-006**: Cost estimation accuracy is within 10% variance when compared to actual Claude API token counts.

- **SC-007**: Database queries return results in under 200ms for single customer retrieval (GET /customers/{id}).

- **SC-008**: Pagination with default page size (20) returns results in under 500ms even with 100,000+ customers in database.

- **SC-009**: Bearer Token validation fails appropriately for missing, invalid, or expired tokens; system returns HTTP 401 for all invalid authentication scenarios.

- **SC-010**: Validation errors on POST /customers with invalid data are returned within 50ms with clear, field-specific error messages.

- **SC-011**: API documentation (Swagger UI) is accessible and displays correctly with all endpoints, parameters, and request/response examples.

- **SC-012**: Cost estimation reports are generated within 5 seconds for sessions with up to 10,000 API operations.

## Assumptions

- **Technology Stack**: Java 17 is the runtime, Spring Boot 3.x is the framework, PostgreSQL is the database, and JUnit 5 is the testing framework (as specified in requirements).

- **Database Access**: Free tier of freesqldatabase.com provides sufficient performance for initial development; connection pooling (HikariCP) is configured for optimal performance.

- **Bearer Token Authentication**: Tokens are pre-validated by an upstream API Gateway or OAuth2 provider; microservice validates token format and presence but does not generate or revoke tokens.

- **Claude API Integration**: API key is securely managed (environment variables or secrets management); integration is optional and does not block core API functionality if unavailable.

- **Email/Phone Uniqueness**: Initial assumption is that email and phone MAY be shared across multiple customers (no unique constraint), but FR-013 may clarify this business rule requirement.

- **Pagination Defaults**: Default page size is 20 customers per page; maximum allowed page size is 1000 to prevent resource exhaustion.

- **Timezone Handling**: All server-side timestamps are stored in UTC; client timezone conversion is client-side responsibility using the customer's timezone attribute.

- **Soft Delete vs Hard Delete**: Initial assumption is hard delete (complete record removal); soft delete (logical deletion) may be required for audit compliance (to be clarified).

- **Concurrency**: Row-level locking or optimistic locking (version fields) will be implemented to handle concurrent updates to the same customer; last-write-wins strategy is assumed.

- **Security**: HTTPS/TLS encryption is enforced at the transport layer; Bearer Token is validated on every request; no API key rate limiting is specified but should be implemented as best practice.

- **Audit Trail**: API operations are logged for billing and debugging; detailed audit trail of customer attribute changes is not required but may be implemented via lastModifiedDate field.

- **Extensibility**: The metadata field (JSON) allows for future customer attributes without schema migration; this supports product evolution without API versioning.

- **Error Handling**: All error responses include standard HTTP status codes and JSON error payloads with error code and message for client-side error handling.

- **API Versioning**: Initial version is v1; no future API versioning strategy is specified but should follow semantic versioning conventions.

## Architecture & Design Overview

### Technology Stack

- **Language**: Java 17
- **Framework**: Spring Boot 3.x (Spring Web, Spring Data JPA, Spring Security)
- **Database**: PostgreSQL (hosted on freesqldatabase.com)
- **Testing**: JUnit 5, Mockito, TestContainers (for integration tests), PIT (Pitest for mutation testing)
- **API Documentation**: SpringDoc OpenAPI 2.0+ (auto-generates OpenAPI 3.0 spec)
- **Build Tool**: Maven or Gradle
- **Container**: Docker (optional for deployment)
- **API Gateway**: External Bearer Token validation (assumed to be managed upstream)

### High-Level Architecture

```
┌─────────────────────────────────────────────────────────────────┐
│                      Client Application                          │
│                  (External System / Web UI)                       │
└────────────────────────────┬────────────────────────────────────┘
                             │ HTTP + Bearer Token
                             │
        ┌────────────────────▼───────────────────────┐
        │  Spring Boot Microservice (Port 8080)      │
        │                                             │
        │  ┌──────────────────────────────────────┐  │
        │  │ REST Controller Layer                │  │
        │  │ - POST /customers                    │  │
        │  │ - GET /customers/{id}                │  │
        │  │ - PUT /customers/{id}                │  │
        │  │ - DELETE /customers/{id}             │  │
        │  │ - GET /customers (paginated)         │  │
        │  │ - GET /v3/api-docs                   │  │
        │  └──────────────────────────────────────┘  │
        │                   │                         │
        │  ┌────────────────▼──────────────────────┐  │
        │  │ Service Layer                        │  │
        │  │ - CustomerService                    │  │
        │  │ - AuthenticationService              │  │
        │  │ - CostEstimationService              │  │
        │  └────────────────┬──────────────────────┘  │
        │                   │                         │
        │  ┌────────────────▼──────────────────────┐  │
        │  │ Repository Layer (JPA)               │  │
        │  │ - CustomerRepository                 │  │
        │  │ - APIOperationLogRepository          │  │
        │  └────────────────┬──────────────────────┘  │
        │                   │                         │
        └───────────────────┼─────────────────────────┘
                            │
        ┌───────────────────▼──────────────────────┐
        │  PostgreSQL Database                     │
        │  (freesqldatabase.com)                   │
        │  Tables:                                 │
        │  - customers                             │
        │  - api_operation_logs                    │
        │  - cost_estimation_reports               │
        └──────────────────────────────────────────┘
                            │
        ┌───────────────────▼──────────────────────┐
        │  Claude API (Anthropic)                  │
        │  - Token counting for cost estimation    │
        │  - Batch processing for reports          │
        └──────────────────────────────────────────┘
```

### Database Schema Overview

**customers** table:
- id (UUID or Long, PRIMARY KEY)
- first_name (VARCHAR 100, NOT NULL)
- last_name (VARCHAR 100, NOT NULL)
- email (VARCHAR 255, NOT NULL, UNIQUE?)
- phone (VARCHAR 20, UNIQUE?)
- address (VARCHAR 255)
- city (VARCHAR 100)
- state (VARCHAR 50)
- zip (VARCHAR 20)
- country (VARCHAR 100)
- date_of_birth (DATE)
- account_type (ENUM: PERSONAL, BUSINESS, PREMIUM)
- registration_date (TIMESTAMP, DEFAULT CURRENT_TIMESTAMP)
- last_login_date (TIMESTAMP, NULL)
- last_modified_date (TIMESTAMP, DEFAULT CURRENT_TIMESTAMP)
- status (ENUM: ACTIVE, INACTIVE, SUSPENDED, DELETED)
- customer_tier (ENUM: BASIC, SILVER, GOLD, PLATINUM)
- loyalty_points (INTEGER, DEFAULT 0)
- preferred_language (VARCHAR 10, DEFAULT 'EN')
- timezone (VARCHAR 50, DEFAULT 'UTC')
- metadata (JSONB)
- created_at (TIMESTAMP)
- updated_at (TIMESTAMP)

### Authentication & Authorization

- **Method**: Bearer Token (JWT or OAuth2 tokens)
- **Validation**: Token is validated on every request via Spring Security filter
- **Header**: Authorization: Bearer {token}
- **Error Response**: HTTP 401 Unauthorized for missing/invalid tokens
- **Token Management**: Assumed to be handled by upstream system (not microservice responsibility)

### Testing Strategy

1. **Unit Tests (JUnit 5)**: Test individual methods in isolation with mocked dependencies (Mockito)
   - Controller layer: Mock Service layer
   - Service layer: Mock Repository layer
   - Repository layer: Mock EntityManager or use in-memory H2 database

2. **Integration Tests**: Test full request/response cycle with real database (TestContainers with PostgreSQL)
   - Test API endpoints with various payloads
   - Verify database persistence
   - Test authentication/authorization

3. **Mutation Testing (PIT/Pitest)**: Introduce code mutations to verify test quality
   - Aim for 70%+ mutation score
   - Identify weak test cases that don't catch mutations
   - Improve test assertions to catch more mutations

4. **Coverage Goals**:
   - 80%+ line coverage (JaCoCo)
   - 70%+ mutation score (PIT)

### Cost Estimation Methodology

1. **Token Counting**: Integrate Claude API to count tokens for each API operation
   - Request tokens: Size of request payload + metadata
   - Response tokens: Size of response payload
   - Total tokens = request + response + model overhead

2. **Cost Calculation**:
   - Define cost per 1K tokens (e.g., $0.003 for Claude 3 Haiku)
   - Calculate: Operation Cost = (tokens / 1000) * cost_per_1k_tokens

3. **Aggregation**:
   - Log each operation's token count and cost
   - Generate cost estimation report with breakdown by operation type
   - Provide summary metrics for billing and analytics

4. **Report Generation**: Scheduled or on-demand reports showing:
   - Total tokens consumed in period
   - Total estimated cost
   - Cost breakdown by operation type (CREATE, READ, UPDATE, DELETE, LIST)
   - Cost per operation average
   - Trends over time

### Security Considerations

- **Input Validation**: All inputs validated for type, length, format (email, phone)
- **SQL Injection Prevention**: Use parameterized queries via JPA/Hibernate
- **CORS**: Configure CORS for frontend integration (if applicable)
- **HTTPS/TLS**: Enforce HTTPS for all communications
- **Secrets Management**: API keys, database credentials stored in environment variables or secrets vault
- **Rate Limiting**: Implement rate limiting on API Gateway level (not microservice level)
- **Logging**: Log all API operations for audit trail; mask sensitive data in logs

### Performance Considerations

- **Connection Pooling**: HikariCP configured for optimal database connection management
- **Caching**: Consider caching for frequently accessed customers (Redis, optional)
- **Pagination**: Always use pagination for list endpoints to prevent large payload transfers
- **Indexing**: Database indexes on email, phone, and customer ID for fast lookups
- **Async Operations**: Cost estimation can be async to avoid blocking API responses

### Error Handling & Response Format

All API responses follow standard JSON format:

**Success Response (2xx)**:
```json
{
  "data": { ... },
  "message": "Operation successful",
  "timestamp": "2026-06-25T12:34:56Z"
}
```

**Error Response (4xx/5xx)**:
```json
{
  "error": {
    "code": "CUSTOMER_NOT_FOUND",
    "message": "Customer with ID 123 not found",
    "details": { ... }
  },
  "timestamp": "2026-06-25T12:34:56Z"
}
```

---

## Development Phases (Reference Only - Not Part of Spec)

**Phase 1**: Implement core CRUD operations (FR-001 to FR-008)
**Phase 2**: Add OpenAPI documentation and Swagger UI (FR-010)
**Phase 3**: Implement cost estimation integration (FR-011, FR-012)
**Phase 4**: Comprehensive testing and coverage goals (80%+ unit test coverage, 70%+ mutation score)
**Phase 5**: Performance testing and optimization (SC-004, SC-008)
**Phase 6**: Documentation, deployment, and production hardening
