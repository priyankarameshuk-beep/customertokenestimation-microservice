# Tasks: Spring Boot Customer Management Microservice

**Branch**: `001-customer-mgmt-microservice`  
**Status**: Ready for Development  
**Estimated Duration**: 4-6 weeks  
**Team Size**: 2-3 developers  
**Last Updated**: 2026-06-25

---

## Overview

This document contains a complete, dependency-ordered list of actionable tasks for building the Customer Management Microservice. Each task includes:
- **Specific deliverables** - what needs to be built
- **Acceptance criteria** - how to know it's done
- **Estimated effort** - rough time to complete
- **File paths** - where code goes
- **Story mapping** - which user story it delivers

**Quick Stats**:
- Total Tasks: 62
- Phases: 8
- User Stories: 7 (P1: 3, P2: 3, P3: 1)
- Critical Path: Phase 1 → Phase 2 → Phase 3 → Phase 4 → Phase 5 → Phases 6-7 (parallel) → Phase 8

---

## Phase 1: Project Setup & Infrastructure (3-4 days)

### 1.1 Spring Boot Project Initialization

- [ ] T001 Create Maven-based Spring Boot 3.x project structure with Java 17 LTS
  - **File**: `pom.xml`
  - **Effort**: 4 hours
  - **Acceptance**:
    - Project builds successfully with `mvn clean install`
    - Spring Boot 3.x configured in pom.xml
    - Java 17 set as source/target level
    - Maven 3.8.1+ available locally

- [ ] T002 Configure core Spring Boot dependencies in pom.xml
  - **File**: `pom.xml`
  - **Effort**: 2 hours
  - **Acceptance**:
    - `spring-boot-starter-web`, `spring-boot-starter-data-jpa`, `spring-boot-starter-security` added
    - PostgreSQL 42.7.1 driver included
    - Validation dependency configured
    - Lombok optional dependency added
    - Project compiles without dependency conflicts

- [ ] T003 Configure test dependencies for JUnit 5, Mockito, and mutation testing
  - **File**: `pom.xml`
  - **Effort**: 2 hours
  - **Acceptance**:
    - `spring-boot-starter-test` configured for test scope
    - `spring-security-test` added
    - `pitest-parent` 1.14.2 configured
    - `jacoco-maven-plugin` configured for coverage
    - `mvn test` executes successfully

- [ ] T004 Configure Maven plugins for Surefire, JaCoCo, and PIT
  - **File**: `pom.xml`
  - **Effort**: 2 hours
  - **Acceptance**:
    - Maven Surefire plugin configured for unit tests
    - JaCoCo plugin configured to run before tests and generate reports
    - PIT plugin configured for mutation testing
    - Plugins execute correctly: `mvn test`, `mvn jacoco:report`, `mvn org.pitest:pitest-maven:mutationCoverage`

- [ ] T005 Set up main Spring Boot application class with standard configuration
  - **File**: `src/main/java/com/example/customermgmt/CustomerMgmtApplication.java`
  - **Effort**: 1 hour
  - **Acceptance**:
    - Main class annotated with `@SpringBootApplication`
    - Application starts: `mvn spring-boot:run`
    - Server runs on port 8080 (configurable via application.yml)
    - Actuator health endpoint responds

- [ ] T006 Create application.yml with placeholder Spring Boot configuration
  - **File**: `src/main/resources/application.yml`
  - **Effort**: 1 hour
  - **Acceptance**:
    - Spring application name configured
    - Server port set to 8080
    - Logging level configured
    - Placeholder values for database configuration
    - File follows Spring Boot YAML conventions

---

### 1.2 PostgreSQL Database Configuration

- [ ] T007 Register with freesqldatabase.com and create customer_mgmt_db database
  - **File**: Documentation/setup notes
  - **Effort**: 1 hour
  - **Acceptance**:
    - freesqldatabase.com account created and active
    - Database `customer_mgmt_db` created
    - Connection credentials documented (host, port, username, password)
    - Successful connection test from local machine

- [ ] T008 Configure database connection properties in application.yml
  - **File**: `src/main/resources/application.yml`
  - **Effort**: 1 hour
  - **Acceptance**:
    - `spring.datasource.url` configured with PostgreSQL JDBC URL
    - Database username and password configured (from environment variables)
    - HikariCP connection pool configured (max-pool-size: 10, min-idle: 2)
    - JPA Hibernate properties configured for PostgreSQL dialect
    - Database connection successful on startup

- [ ] T009 Set up Liquibase migration framework with directory structure
  - **File**: `pom.xml`, `src/main/resources/db/changelog/`
  - **Effort**: 2 hours
  - **Acceptance**:
    - Liquibase dependency added to pom.xml
    - Migration directory `src/main/resources/db/changelog/` created
    - `db.changelog-master.yaml` created and configured
    - Spring Boot configured to auto-run Liquibase migrations on startup
    - `mvn liquibase:updateSQL` shows generated SQL without errors

- [ ] T010 [P] Create Liquibase migration V001 for customers table
  - **File**: `src/main/resources/db/changelog/migrations/V001__Create_customers_table.sql`
  - **Effort**: 2 hours
  - **Acceptance**:
    - `customers` table created with all 21 columns (id, firstName, lastName, email, phone, address, city, state, zip, country, dateOfBirth, accountType, registrationDate, lastLoginDate, lastModifiedDate, status, customerTier, loyaltyPoints, preferredLanguage, timezone, metadata)
    - Primary key constraint on `id` (UUID type)
    - Unique constraints on `email` and `phone`
    - NOT NULL constraints on required fields
    - Indexes created on `email` and `status` columns
    - Default values set for `registrationDate` (CURRENT_TIMESTAMP), `status` (ACTIVE), `customerTier` (BASIC), `loyaltyPoints` (0)
    - Migration runs successfully: `mvn liquibase:update`

- [ ] T011 [P] Create Liquibase migration V002 for api_operation_logs table
  - **File**: `src/main/resources/db/changelog/migrations/V002__Create_api_operation_logs_table.sql`
  - **Effort**: 1.5 hours
  - **Acceptance**:
    - `api_operation_logs` table created with columns: id, customer_id, operation_type, token_consumed, estimated_cost, timestamp, endpoint, http_status_code
    - Foreign key constraint on `customer_id` → `customers.id` with CASCADE ON DELETE
    - Indexes on `customer_id` and `timestamp`
    - Default timestamp value set to CURRENT_TIMESTAMP
    - Migration runs successfully

- [ ] T012 [P] Create Liquibase migration V003 for cost_estimation_reports table
  - **File**: `src/main/resources/db/changelog/migrations/V003__Create_cost_estimation_reports_table.sql`
  - **Effort**: 1.5 hours
  - **Acceptance**:
    - `cost_estimation_reports` table created with columns: id, customer_id, start_date, end_date, total_operations, total_tokens_consumed, total_estimated_cost, operation_breakdown, report_generated_at
    - Foreign key on `customer_id` with CASCADE ON DELETE
    - Indexes on `customer_id` and `report_generated_at`
    - Migration runs successfully

---

### 1.3 OpenAPI & SpringDoc Configuration

- [ ] T013 Add springdoc-openapi-starter-webmvc-ui dependency to pom.xml
  - **File**: `pom.xml`
  - **Effort**: 30 minutes
  - **Acceptance**:
    - SpringDoc OpenAPI 2.0.4 dependency added
    - Project builds successfully
    - No version conflicts with other dependencies

- [ ] T014 Create OpenAPI configuration class with Security scheme definitions
  - **File**: `src/main/java/com/example/customermgmt/config/OpenApiConfig.java`
  - **Effort**: 1.5 hours
  - **Acceptance**:
    - `@Configuration` class defined with `@Bean public OpenAPI customOpenAPI()`
    - API info configured (title, version, description, contact)
    - Bearer Token security scheme configured (HTTP scheme with JWT format)
    - Security requirement added to all operations
    - Servers section includes production and development URLs
    - Configuration loads without errors on startup

- [ ] T015 Configure Springdoc properties in application.yml for Swagger UI
  - **File**: `src/main/resources/application.yml`
  - **Effort**: 45 minutes
  - **Acceptance**:
    - `springdoc.api-docs.path: /v3/api-docs` configured
    - `springdoc.swagger-ui.path: /swagger-ui.html` configured
    - Swagger UI enabled (`enabled: true`)
    - Operations sorted by method, tags sorted alphabetically
    - `show-actuator: false` configured
    - Accessing `http://localhost:8080/swagger-ui.html` displays Swagger UI (before APIs implemented)

---

### 1.4 Bearer Token Security Foundation

- [ ] T016 Create SecurityConfig class with Spring Security filter chain configuration
  - **File**: `src/main/java/com/example/customermgmt/config/SecurityConfig.java`
  - **Effort**: 2 hours
  - **Acceptance**:
    - `@Configuration` and `@EnableWebSecurity` annotations present
    - `filterChain` bean returns `SecurityFilterChain`
    - CSRF disabled for REST API
    - Public endpoints configured (Swagger UI, OpenAPI docs, actuator/health)
    - All `/customers` endpoints require authentication
    - Bearer token filter registered before `UsernamePasswordAuthenticationFilter`
    - `PasswordEncoder` bean configured with BCrypt
    - Unauthorized error handler returns JSON with 401 status
    - Application starts successfully without security errors

- [ ] T017 Create BearerTokenAuthentication class for Spring Security
  - **File**: `src/main/java/com/example/customermgmt/security/BearerTokenAuthentication.java`
  - **Effort**: 1 hour
  - **Acceptance**:
    - Extends `AbstractAuthenticationToken`
    - Constructor accepts bearer token string
    - `setAuthenticated(true)` called in constructor
    - `getCredentials()` and `getPrincipal()` return token
    - Can be instantiated and used in filter chain

- [ ] T018 Create BearerTokenValidator component with validation logic
  - **File**: `src/main/java/com/example/customermgmt/security/BearerTokenValidator.java`
  - **Effort**: 2 hours
  - **Acceptance**:
    - `@Component` annotation present
    - `validateToken(String token)` method returns boolean
    - Validates token format (non-null, non-empty)
    - Checks token expiration logic (placeholder for JWT expansion)
    - Configuration properties for token secret and expiration
    - Unit tests pass for valid/invalid/expired tokens

- [ ] T019 Create BearerTokenAuthenticationFilter component
  - **File**: `src/main/java/com/example/customermgmt/security/BearerTokenAuthenticationFilter.java`
  - **Effort**: 2 hours
  - **Acceptance**:
    - Extends `OncePerRequestFilter`
    - `doFilterInternal()` extracts Bearer token from Authorization header
    - Validates token using `BearerTokenValidator`
    - Sets authentication in `SecurityContextHolder` if valid
    - Returns 401 JSON error response if invalid/missing
    - `shouldNotFilter()` excludes Swagger UI, OpenAPI docs, and health endpoints
    - Filter chain continues to next filter

---

**Phase 1 Deliverables Checklist**:
- ✓ Maven project structure with all dependencies configured
- ✓ Spring Boot 3.x application running on port 8080
- ✓ PostgreSQL database created and connected
- ✓ Database migrations (3 tables) created and executable
- ✓ OpenAPI/Swagger UI configuration complete
- ✓ Bearer Token security foundation implemented
- ✓ `mvn clean install`, `mvn test`, `mvn spring-boot:run` all work

---

## Phase 2: Core Entity & Repository Layer (2-3 days)

### 2.1 Customer Entity & Enums

- [ ] T020 Create AccountType enum (PERSONAL, BUSINESS, PREMIUM, ENTERPRISE)
  - **File**: `src/main/java/com/example/customermgmt/model/enums/AccountType.java`
  - **Effort**: 30 minutes
  - **Acceptance**:
    - Enum with 4 values defined
    - Can be used in JPA `@Enumerated` annotations
    - String representation works for API responses

- [ ] T021 Create CustomerStatus enum (ACTIVE, INACTIVE, SUSPENDED, DELETED)
  - **File**: `src/main/java/com/example/customermgmt/model/enums/CustomerStatus.java`
  - **Effort**: 30 minutes
  - **Acceptance**:
    - Enum with 4 values defined
    - Default value mappable to ACTIVE
    - Proper string representation for persistence

- [ ] T022 Create CustomerTier enum (BASIC, SILVER, GOLD, PLATINUM)
  - **File**: `src/main/java/com/example/customermgmt/model/enums/CustomerTier.java`
  - **Effort**: 30 minutes
  - **Acceptance**:
    - Enum with 4 values defined
    - Default value mappable to BASIC
    - Proper string representation for persistence

- [ ] T023 Create Customer JPA entity with 21 attributes and validation
  - **File**: `src/main/java/com/example/customermgmt/model/entity/Customer.java`
  - **Effort**: 3 hours
  - **Acceptance**:
    - `@Entity` and `@Table(name = "customers")` annotations present
    - All 21 fields correctly typed and annotated:
      - `id` (UUID, auto-generated)
      - `firstName`, `lastName` (String, max 100, @NotBlank)
      - `email` (String, max 255, @Email, unique)
      - `phone` (String, max 20, unique)
      - `address` (String, max 255, nullable)
      - `city`, `state`, `zip`, `country` (String, nullable)
      - `dateOfBirth` (LocalDate, @NotNull)
      - `accountType` (@Enumerated, @NotNull)
      - `registrationDate` (LocalDateTime, auto-generated, immutable)
      - `lastLoginDate` (LocalDateTime, nullable)
      - `lastModifiedDate` (LocalDateTime, auto-updated)
      - `status` (@Enumerated, default ACTIVE)
      - `customerTier` (@Enumerated, default BASIC)
      - `loyaltyPoints` (Integer, default 0)
      - `preferredLanguage` (String, default "EN")
      - `timezone` (String, default "UTC")
      - `metadata` (JSONB using Hibernate Types)
    - Indexes on `email` and `status`
    - `@PreUpdate` method updates `lastModifiedDate`
    - `@CreationTimestamp` and `@UpdateTimestamp` annotations configured
    - Entity compiles and can be instantiated
    - Validation annotations work correctly

- [ ] T024 [P] Create CustomerCreateRequest DTO for API input
  - **File**: `src/main/java/com/example/customermgmt/dto/CustomerCreateRequest.java`
  - **Effort**: 1.5 hours
  - **Acceptance**:
    - All required fields present with @NotBlank/@NotNull annotations
    - Email field validated with @Email
    - Optional fields have sensible defaults (preferredLanguage="EN", timezone="UTC")
    - Can be deserialized from JSON
    - @Validated works with controller parameter

- [ ] T025 [P] Create CustomerUpdateRequest DTO for partial updates
  - **File**: `src/main/java/com/example/customermgmt/dto/CustomerUpdateRequest.java`
  - **Effort**: 1 hour
  - **Acceptance**:
    - All fields are Optional (nullable in DTO)
    - No @NotNull annotations (all fields optional)
    - Can partially update customer
    - Deserializes correctly from JSON

- [ ] T026 [P] Create CustomerResponse DTO for API output
  - **File**: `src/main/java/com/example/customermgmt/dto/CustomerResponse.java`
  - **Effort**: 1.5 hours
  - **Acceptance**:
    - All 21 customer attributes included
    - Uses @Data and @Builder annotations
    - Serializes to JSON correctly
    - Matches OpenAPI schema definition

---

### 2.2 APIOperationLog Entity

- [ ] T027 Create OperationType enum (CREATE, READ, UPDATE, DELETE, LIST)
  - **File**: `src/main/java/com/example/customermgmt/model/enums/OperationType.java`
  - **Effort**: 30 minutes
  - **Acceptance**:
    - Enum with 5 values defined
    - Can be persisted as string in database
    - String representation correct

- [ ] T028 Create APIOperationLog JPA entity for tracking operations
  - **File**: `src/main/java/com/example/customermgmt/model/entity/APIOperationLog.java`
  - **Effort**: 1.5 hours
  - **Acceptance**:
    - `@Entity` and `@Table` annotations present
    - All fields defined:
      - `id` (UUID, auto-generated)
      - `customer` (ManyToOne relationship to Customer, nullable)
      - `operationType` (@Enumerated)
      - `tokenConsumed` (Integer, nullable)
      - `estimatedCost` (BigDecimal, precision 10/4)
      - `timestamp` (LocalDateTime, auto-generated)
      - `endpoint` (String, max 255, nullable)
      - `httpStatusCode` (Integer, nullable)
    - Indexes on `customer_id` and `timestamp`
    - Foreign key cascade delete configured
    - Entity compiles and can be instantiated

- [ ] T029 Create CostEstimationReport entity for aggregated cost data
  - **File**: `src/main/java/com/example/customermgmt/model/entity/CostEstimationReport.java`
  - **Effort**: 1.5 hours
  - **Acceptance**:
    - All fields defined (id, customerId, startDate, endDate, totalOperations, totalTokensConsumed, totalEstimatedCost, operationBreakdown, reportGeneratedAt)
    - Can be persisted and retrieved from database
    - `operationBreakdown` uses JSONB for flexible storage
    - Entity compiles successfully

- [ ] T030 Create CostEstimationReport DTO for API responses
  - **File**: `src/main/java/com/example/customermgmt/dto/CostEstimationReportResponse.java`
  - **Effort**: 1 hour
  - **Acceptance**:
    - All fields needed for cost report included
    - Serializes to JSON with proper formatting
    - Can map from entity using ModelMapper

---

### 2.3 Repository Layer

- [ ] T031 Create CustomerRepository extending JpaRepository
  - **File**: `src/main/java/com/example/customermgmt/repository/CustomerRepository.java`
  - **Effort**: 1.5 hours
  - **Acceptance**:
    - Extends `JpaRepository<Customer, UUID>`
    - `@Repository` annotation present
    - Custom query methods defined:
      - `Optional<Customer> findByEmail(String email)`
      - `Optional<Customer> findByPhone(String phone)`
      - `Page<Customer> findByStatus(CustomerStatus status, Pageable pageable)`
      - `Page<Customer> findByCustomerTier(CustomerTier tier, Pageable pageable)`
      - `List<Customer> findByStatusAndLastLoginDateBefore(CustomerStatus status, LocalDateTime date)`
    - All methods compile and can be tested with mock data
    - Pagination methods return Page<Customer>

- [ ] T032 Create APIOperationLogRepository extending JpaRepository
  - **File**: `src/main/java/com/example/customermgmt/repository/APIOperationLogRepository.java`
  - **Effort**: 1.5 hours
  - **Acceptance**:
    - Extends `JpaRepository<APIOperationLog, UUID>`
    - `@Repository` annotation present
    - Custom query methods defined:
      - `List<APIOperationLog> findByCustomerId(UUID customerId)`
      - `Page<APIOperationLog> findByCustomerId(UUID customerId, Pageable pageable)`
      - `List<APIOperationLog> findByOperationTypeAndTimestampBetween(...)`
      - `@Query` method for summing tokens by customer
    - Methods compile and work with JPA
    - JPQL queries correct

- [ ] T033 Create CostEstimationReportRepository extending JpaRepository
  - **File**: `src/main/java/com/example/customermgmt/repository/CostEstimationReportRepository.java`
  - **Effort**: 1 hour
  - **Acceptance**:
    - Extends `JpaRepository<CostEstimationReport, UUID>`
    - Basic CRUD methods available
    - Custom methods for report queries
    - Repository compiles and is injectable

---

### 2.4 Entity Mapping Configuration

- [ ] T034 Create ModelMapper bean configuration for entity ↔ DTO mapping
  - **File**: `src/main/java/com/example/customermgmt/config/MapperConfig.java`
  - **Effort**: 1 hour
  - **Acceptance**:
    - `@Configuration` class with `@Bean public ModelMapper modelMapper()`
    - ModelMapper properly configured for bidirectional mapping
    - Handles null values correctly
    - Can map Customer → CustomerResponse
    - Can map CustomerCreateRequest → Customer
    - Bean is injectable into services

---

**Phase 2 Deliverables Checklist**:
- ✓ All enums created (AccountType, CustomerStatus, CustomerTier, OperationType)
- ✓ Customer entity with 21 validated attributes
- ✓ APIOperationLog entity for tracking operations
- ✓ CostEstimationReport entity for reporting
- ✓ All DTOs created (CustomerCreateRequest, CustomerUpdateRequest, CustomerResponse, etc.)
- ✓ All repositories with custom query methods
- ✓ ModelMapper bean configured
- ✓ All code compiles without errors
- ✓ Database migrations ready to run

---

## Phase 3: REST API Endpoints (3-4 days)

### 3.1 Customer Controller - CRUD Endpoints

- [ ] T035 [US1] Create CustomerController with POST endpoint for customer creation
  - **File**: `src/main/java/com/example/customermgmt/controller/CustomerController.java`
  - **Effort**: 2 hours
  - **Acceptance**:
    - Controller mapped to `/customers`
    - POST endpoint creates new customer from CustomerCreateRequest
    - Returns HTTP 201 with CustomerResponse in body
    - Validates input (@Valid annotation)
    - Requires Bearer Token authentication
    - OpenAPI annotations present (@Operation, @ApiResponse, etc.)
    - Logs operation for tracking
    - Can test with cURL: `curl -X POST http://localhost:8080/customers -H "Authorization: Bearer token" -H "Content-Type: application/json" -d '{...}'`

- [ ] T036 [US2] Add GET /{id} endpoint for retrieving single customer
  - **File**: `src/main/java/com/example/customermgmt/controller/CustomerController.java`
  - **Effort**: 1 hour
  - **Acceptance**:
    - GET `/customers/{id}` endpoint implemented
    - Returns HTTP 200 with complete CustomerResponse
    - Returns HTTP 404 if customer not found
    - Validates UUID format for {id}
    - Requires authentication
    - OpenAPI annotations complete
    - Can test with cURL: `curl -X GET http://localhost:8080/customers/{id} -H "Authorization: Bearer token"`

- [ ] T037 [US3] Add PUT /{id} endpoint for updating customer
  - **File**: `src/main/java/com/example/customermgmt/controller/CustomerController.java`
  - **Effort**: 2 hours
  - **Acceptance**:
    - PUT `/customers/{id}` endpoint implemented
    - Accepts CustomerUpdateRequest (partial update)
    - Returns HTTP 200 with updated CustomerResponse
    - Returns HTTP 404 if customer not found
    - Preserves immutable fields (id, dateOfBirth, registrationDate)
    - Updates lastModifiedDate automatically
    - Requires authentication
    - OpenAPI annotations complete
    - Can test with cURL: `curl -X PUT http://localhost:8080/customers/{id} -H "Authorization: Bearer token" -H "Content-Type: application/json" -d '{...}'`

- [ ] T038 [US5] Add DELETE /{id} endpoint for deleting customer
  - **File**: `src/main/java/com/example/customermgmt/controller/CustomerController.java`
  - **Effort**: 1 hour
  - **Acceptance**:
    - DELETE `/customers/{id}` endpoint implemented
    - Returns HTTP 204 No Content on success
    - Returns HTTP 404 if customer not found
    - Requires authentication
    - OpenAPI annotations complete
    - Can test with cURL: `curl -X DELETE http://localhost:8080/customers/{id} -H "Authorization: Bearer token"`

- [ ] T039 [US4] Add GET (paginated) endpoint for listing customers
  - **File**: `src/main/java/com/example/customermgmt/controller/CustomerController.java`
  - **Effort**: 2 hours
  - **Acceptance**:
    - GET `/customers` endpoint implemented with pagination
    - Accepts `page` (default 0) and `size` (default 20) query parameters
    - Validates pagination params (page >= 0, 1 <= size <= 1000)
    - Returns HTTP 200 with Page<CustomerResponse>
    - Includes pagination metadata (totalElements, totalPages, currentPage, etc.)
    - Returns HTTP 400 for invalid pagination parameters
    - Requires authentication
    - OpenAPI annotations complete
    - Can test with cURL: `curl -X GET "http://localhost:8080/customers?page=0&size=20" -H "Authorization: Bearer token"`

---

### 3.2 Global Exception Handling

- [ ] T040 Create ErrorResponse DTO for consistent error formatting
  - **File**: `src/main/java/com/example/customermgmt/dto/ErrorResponse.java`
  - **Effort**: 1 hour
  - **Acceptance**:
    - Fields: timestamp, status, error, message, path, validationErrors
    - Uses @Data, @Builder annotations
    - Serializes to JSON correctly
    - Can be used in exception handlers

- [ ] T041 Create GlobalExceptionHandler for centralized error handling
  - **File**: `src/main/java/com/example/customermgmt/exception/GlobalExceptionHandler.java`
  - **Effort**: 2.5 hours
  - **Acceptance**:
    - `@RestControllerAdvice` annotation present
    - Exception handlers for:
      - `EntityNotFoundException` → HTTP 404
      - `MethodArgumentNotValidException` → HTTP 400 with field errors
      - `DataIntegrityViolationException` → HTTP 409 Conflict
      - `IllegalArgumentException` → HTTP 400
      - Generic `Exception` → HTTP 500
    - All handlers return ErrorResponse with appropriate status codes
    - Validation error details included in response
    - Error messages are user-friendly
    - Logging present for all errors
    - Can be tested by triggering each exception type

- [ ] T042 Create EntityNotFoundException custom exception class
  - **File**: `src/main/java/com/example/customermgmt/exception/EntityNotFoundException.java`
  - **Effort**: 30 minutes
  - **Acceptance**:
    - Extends RuntimeException
    - Can be thrown with custom message
    - Can be caught by GlobalExceptionHandler
    - Used throughout service layer

---

### 3.3 Controller Testing Setup

- [ ] T043 [US1] Create unit test stub for customer creation validation
  - **File**: `src/test/java/com/example/customermgmt/controller/CustomerControllerTest.java`
  - **Effort**: 1.5 hours
  - **Acceptance**:
    - Test class uses MockMvc for testing controller
    - Tests for POST endpoint with valid request
    - Tests for invalid request (missing required fields)
    - Tests for missing authentication
    - Can execute: `mvn test -Dtest=CustomerControllerTest`

---

**Phase 3 Deliverables Checklist**:
- ✓ CustomerController with 5 endpoints (POST, GET /{id}, PUT /{id}, DELETE /{id}, GET paginated)
- ✓ All endpoints return correct HTTP status codes
- ✓ All endpoints require Bearer Token authentication
- ✓ OpenAPI annotations on all endpoints
- ✓ Global exception handling with ErrorResponse DTOs
- ✓ Validation of input data
- ✓ All endpoints tested with basic unit tests
- ✓ Swagger UI shows all 5 endpoints with proper documentation

---

## Phase 4: Service Layer & Business Logic (3-4 days)

### 4.1 Customer Service

- [ ] T044 [US1] Create CustomerService with createCustomer() business logic
  - **File**: `src/main/java/com/example/customermgmt/service/CustomerService.java`
  - **Effort**: 2.5 hours
  - **Acceptance**:
    - Service class with `@Service` and `@Transactional` annotations
    - `createCustomer(CustomerCreateRequest request)` method implemented
    - Validates email uniqueness (throws exception if exists)
    - Validates phone uniqueness (throws exception if exists)
    - Creates Customer entity with request data
    - Sets defaults: status=ACTIVE, tier=BASIC, loyaltyPoints=0
    - Persists to database via CustomerRepository.save()
    - Logs operation via APIOperationLogService
    - Returns CustomerResponse
    - Comprehensive logging at info level
    - Can be tested with unit tests using mocked repositories

- [ ] T045 [US2] Add getCustomer() method to retrieve customer by ID
  - **File**: `src/main/java/com/example/customermgmt/service/CustomerService.java`
  - **Effort**: 1 hour
  - **Acceptance**:
    - `getCustomer(UUID id)` method implemented
    - Queries CustomerRepository.findById()
    - Throws EntityNotFoundException if not found
    - Logs operation
    - Returns CustomerResponse
    - Marked as `@Transactional(readOnly = true)`

- [ ] T046 [US3] Add updateCustomer() method for partial updates
  - **File**: `src/main/java/com/example/customermgmt/service/CustomerService.java`
  - **Effort**: 2 hours
  - **Acceptance**:
    - `updateCustomer(UUID id, CustomerUpdateRequest request)` method implemented
    - Retrieves customer, throws 404 if not found
    - Updates only non-null fields from request
    - Preserves immutable fields (id, dateOfBirth, registrationDate)
    - Automatically updates lastModifiedDate
    - Validates email/phone uniqueness if being updated
    - Persists changes to database
    - Logs operation
    - Returns updated CustomerResponse
    - Comprehensive logging

- [ ] T047 [US5] Add deleteCustomer() method
  - **File**: `src/main/java/com/example/customermgmt/service/CustomerService.java`
  - **Effort**: 1 hour
  - **Acceptance**:
    - `deleteCustomer(UUID id)` method implemented
    - Checks if customer exists (404 if not)
    - Deletes from database via repository
    - Logs operation
    - Doesn't return anything (void)

- [ ] T048 [US4] Add listCustomers() method with pagination and sorting
  - **File**: `src/main/java/com/example/customermgmt/service/CustomerService.java`
  - **Effort**: 1.5 hours
  - **Acceptance**:
    - `listCustomers(int page, int size)` method implemented
    - Validates pagination params: page >= 0, 1 <= size <= 1000
    - Throws IllegalArgumentException for invalid params
    - Queries repository with PageRequest and sorting by registrationDate descending
    - Returns Page<CustomerResponse>
    - Logs operation
    - Marked as `@Transactional(readOnly = true)`

- [ ] T049 Create ModelMapper integration for DTO conversion
  - **File**: `src/main/java/com/example/customermgmt/service/CustomerService.java` (integrated)
  - **Effort**: 1 hour
  - **Acceptance**:
    - ModelMapper injected into service
    - `mapToResponse()` private method converts Customer → CustomerResponse
    - Bidirectional mapping works correctly
    - All tests pass

---

### 4.2 API Operation Log Service

- [ ] T050 Create APIOperationLogService for logging and cost estimation
  - **File**: `src/main/java/com/example/customermgmt/service/APIOperationLogService.java`
  - **Effort**: 2 hours
  - **Acceptance**:
    - Service class with `@Service` and `@Slf4j` annotations
    - `logOperation()` overloaded methods:
      - `logOperation(UUID customerId, OperationType type)` - basic logging
      - `logOperation(UUID customerId, OperationType type, String endpoint, Integer httpStatusCode)` - detailed logging
    - Calls ClaudeTokenService (Phase 7) for token estimation
    - Creates APIOperationLog entity
    - Persists to database via repository
    - Handles errors gracefully (doesn't fail if logging fails)
    - Can be tested with unit tests

- [ ] T051 Add getCustomerOperations() method for retrieving operation history
  - **File**: `src/main/java/com/example/customermgmt/service/APIOperationLogService.java`
  - **Effort**: 1 hour
  - **Acceptance**:
    - `getCustomerOperations(UUID customerId)` returns List<APIOperationLog>
    - `getCustomerOperationsPaged()` returns paginated results
    - Queries via APIOperationLogRepository
    - Marked as `@Transactional(readOnly = true)`

---

### 4.3 Service Testing

- [ ] T052 [P] Create CustomerServiceTest for unit testing business logic
  - **File**: `src/test/java/com/example/customermgmt/service/CustomerServiceTest.java`
  - **Effort**: 3 hours
  - **Acceptance**:
    - Uses JUnit 5 and Mockito
    - Mocks CustomerRepository and APIOperationLogService
    - Tests for createCustomer():
      - Valid creation succeeds
      - Duplicate email throws exception
      - Duplicate phone throws exception
    - Tests for getCustomer():
      - Valid ID returns customer
      - Invalid ID throws EntityNotFoundException
    - Tests for updateCustomer():
      - Valid update succeeds
      - Non-existent customer throws 404
      - Immutable fields preserved
    - Tests for deleteCustomer():
      - Valid delete succeeds
      - Invalid ID throws 404
    - Tests for listCustomers():
      - Valid pagination works
      - Invalid pagination throws exception
    - All tests marked with `@Test` and use `@ExtendWith(MockitoExtension.class)`
    - Tests execute: `mvn test -Dtest=CustomerServiceTest`
    - Coverage target: 80%+ for service class

- [ ] T053 [P] Create APIOperationLogServiceTest for operation logging
  - **File**: `src/test/java/com/example/customermgmt/service/APIOperationLogServiceTest.java`
  - **Effort**: 1.5 hours
  - **Acceptance**:
    - Tests for logOperation() methods
    - Verifies repository.save() called
    - Tests token estimation
    - Tests cost calculation
    - All tests pass

---

**Phase 4 Deliverables Checklist**:
- ✓ CustomerService with all 5 business methods (create, get, update, delete, list)
- ✓ All business logic validated and exception handling in place
- ✓ APIOperationLogService for operation tracking
- ✓ ModelMapper integrated for DTO conversion
- ✓ Comprehensive unit tests for both services
- ✓ All tests passing with >80% coverage on service layer
- ✓ All code implements proper logging and error handling

---

## Phase 5: Authentication & Security (2-3 days)

### 5.1 Bearer Token Authentication Implementation

- [ ] T054 Implement BearerTokenAuthenticationFilter doFilterInternal() logic
  - **File**: `src/main/java/com/example/customermgmt/security/BearerTokenAuthenticationFilter.java`
  - **Effort**: 1.5 hours
  - **Acceptance**:
    - Extends `OncePerRequestFilter`
    - `doFilterInternal()` implemented with full logic:
      - Extracts Authorization header
      - Extracts token after "Bearer " prefix
      - Calls `tokenValidator.validateToken()`
      - If valid: creates BearerTokenAuthentication and sets in SecurityContextHolder
      - If invalid: returns 401 with error JSON
      - Continues filter chain on success
    - `shouldNotFilter()` excludes public endpoints (Swagger, OpenAPI, health)
    - Error responses are JSON formatted
    - Can be tested with integration tests

- [ ] T055 Implement BearerTokenValidator token validation logic
  - **File**: `src/main/java/com/example/customermgmt/security/BearerTokenValidator.java`
  - **Effort**: 1.5 hours
  - **Acceptance**:
    - `validateToken()` implements validation logic:
      - Checks for null/empty token
      - Validates token format (e.g., minimum length)
      - Checks expiration (if JWT)
      - Returns boolean true/false
    - Configuration properties injected via @Value
    - Comprehensive logging
    - Can be unit tested

- [ ] T056 Configure SecurityConfig to enforce authentication on /customers endpoints
  - **File**: `src/main/java/com/example/customermgmt/config/SecurityConfig.java` (update)
  - **Effort**: 1 hour
  - **Acceptance**:
    - `filterChain()` bean configured with:
      - CSRF disabled
      - `/customers/**` requires authentication
      - `/v3/api-docs/**`, `/swagger-ui/**`, `/actuator/health` are public
      - BearerTokenAuthenticationFilter added before UsernamePasswordAuthenticationFilter
    - Unauthorized requests return 401
    - Unauthenticated requests return 401
    - Spring Security applied globally

---

### 5.2 Security Testing

- [ ] T057 Create SecurityIntegrationTest for authentication validation
  - **File**: `src/test/java/com/example/customermgmt/security/SecurityIntegrationTest.java`
  - **Effort**: 2.5 hours
  - **Acceptance**:
    - Uses MockMvc and @SpringBootTest
    - Tests with @WithMockUser or custom authentication
    - Verifies:
      - POST /customers requires Bearer Token (401 without auth)
      - GET /customers/{id} requires Bearer Token
      - PUT /customers/{id} requires Bearer Token
      - DELETE /customers/{id} requires Bearer Token
      - GET /customers requires Bearer Token
      - Swagger UI endpoints accessible without auth
      - OpenAPI docs accessible without auth
      - Health endpoint accessible without auth
    - Tests pass with valid token, fail with invalid token
    - Tests execute: `mvn test -Dtest=SecurityIntegrationTest`

- [ ] T058 Create BearerTokenValidatorTest for unit testing token validation
  - **File**: `src/test/java/com/example/customermgmt/security/BearerTokenValidatorTest.java`
  - **Effort**: 1.5 hours
  - **Acceptance**:
    - Tests for `validateToken()` with:
      - Valid token format
      - Invalid token format (too short, wrong prefix, etc.)
      - Null token
      - Empty token
      - Expired token (if JWT)
    - All tests pass
    - Tests execute: `mvn test -Dtest=BearerTokenValidatorTest`

---

**Phase 5 Deliverables Checklist**:
- ✓ Bearer token extraction and validation working
- ✓ All /customers endpoints require authentication
- ✓ Public endpoints (Swagger, health) accessible without auth
- ✓ Proper 401 error responses for auth failures
- ✓ Security filter chain correctly configured
- ✓ Security integration and unit tests passing
- ✓ Authentication working end-to-end

---

## Phase 6: API Documentation (2-3 days)

### 6.1 OpenAPI Annotations on Endpoints

- [ ] T059 [US6] Add comprehensive OpenAPI annotations to POST /customers
  - **File**: `src/main/java/com/example/customermgmt/controller/CustomerController.java` (update)
  - **Effort**: 1 hour
  - **Acceptance**:
    - `@Operation(summary = "...", description = "...")`
    - `@ApiResponse(responseCode = "201", description = "...")`
    - `@ApiResponse(responseCode = "400", description = "...")`
    - `@ApiResponse(responseCode = "401", description = "...")`
    - `@RequestBody` annotated with @io.swagger.v3.oas.annotations.parameters.RequestBody
    - Swagger UI shows endpoint with request/response examples
    - OpenAPI spec includes endpoint documentation

- [ ] T060 [P] [US6] Add OpenAPI annotations to GET /customers/{id}
  - **File**: `src/main/java/com/example/customermgmt/controller/CustomerController.java` (update)
  - **Effort**: 45 minutes
  - **Acceptance**:
    - Operation summary and description present
    - Response codes 200, 404, 401 documented
    - Parameter documentation for {id}
    - Swagger UI shows complete endpoint

- [ ] T061 [P] [US6] Add OpenAPI annotations to PUT /customers/{id}
  - **File**: `src/main/java/com/example/customermgmt/controller/CustomerController.java` (update)
  - **Effort**: 45 minutes
  - **Acceptance**:
    - Operation and responses documented
    - Request body schema shown
    - Swagger UI complete

- [ ] T062 [P] [US6] Add OpenAPI annotations to DELETE /customers/{id}
  - **File**: `src/main/java/com/example/customermgmt/controller/CustomerController.java` (update)
  - **Effort**: 30 minutes
  - **Acceptance**:
    - Operation and responses documented
    - Swagger UI complete

- [ ] T063 [P] [US6] Add OpenAPI annotations to GET /customers (list)
  - **File**: `src/main/java/com/example/customermgmt/controller/CustomerController.java` (update)
  - **Effort**: 1 hour
  - **Acceptance**:
    - Operation summary and description
    - Response codes 200, 400, 401 documented
    - Query parameter documentation (page, size)
    - Pagination examples in Swagger UI
    - Response schema shows Page<CustomerResponse>

---

### 6.2 API Documentation Files

- [ ] T064 [US6] Create README.md with service overview and quick start guide
  - **File**: `README.md`
  - **Effort**: 2 hours
  - **Acceptance**:
    - Service name and purpose clearly stated
    - Quick start section with:
      - Prerequisites (Java 17, Maven, PostgreSQL)
      - Setup instructions (clone, build, run)
      - Accessing Swagger UI at `/swagger-ui.html`
      - Accessing OpenAPI spec at `/v3/api-docs`
    - Technology stack documented
    - Project structure explanation
    - Authentication section explaining Bearer Token usage
    - Example API calls (cURL, Postman)
    - Error code reference
    - Contributing guidelines
    - License information

- [ ] T065 [US6] Create API_GUIDE.md with detailed endpoint documentation
  - **File**: `API_GUIDE.md`
  - **Effort**: 2 hours
  - **Acceptance**:
    - Detailed documentation for each endpoint:
      - Request format and required fields
      - Response format with all attributes
      - HTTP status codes and error messages
      - Example requests/responses
    - Authentication section with token format and placement
    - Pagination examples and best practices
    - Error handling guide with common errors
    - Rate limiting information (if applicable)
    - Versioning information

- [ ] T066 [US6] Create AUTHENTICATION.md for token setup and usage
  - **File**: `AUTHENTICATION.md`
  - **Effort**: 1 hour
  - **Acceptance**:
    - Bearer Token authentication explained
    - Token acquisition/generation process
    - How to include token in requests (Authorization header)
    - Token format and validation rules
    - Token expiration and refresh (if applicable)
    - Common authentication errors and troubleshooting
    - Security best practices

---

**Phase 6 Deliverables Checklist**:
- ✓ All 5 REST endpoints fully documented with OpenAPI annotations
- ✓ Swagger UI displays all endpoints with complete documentation
- ✓ OpenAPI spec accessible and valid
- ✓ README.md with quick start and overview
- ✓ API_GUIDE.md with detailed endpoint documentation
- ✓ AUTHENTICATION.md for token usage
- ✓ Example API calls and cURL commands documented
- ✓ Error codes and messages documented

---

## Phase 7: Token & Cost Estimation (2-3 days)

**Note**: This phase can run in parallel with Phase 6. Tasks marked [P] can be done in parallel.

### 7.1 Claude Token Counting & Cost Estimation

- [ ] T067 [P] [US7] Create ClaudeTokenService for token estimation
  - **File**: `src/main/java/com/example/customermgmt/service/ClaudeTokenService.java`
  - **Effort**: 2 hours
  - **Acceptance**:
    - Service class with `@Service` annotation
    - BASE_TOKENS map with estimates for each OperationType:
      - CREATE: 150 tokens
      - READ: 50 tokens
      - UPDATE: 100 tokens
      - DELETE: 50 tokens
      - LIST: 75 tokens
    - `estimateTokensForOperation(OperationType type)` returns token count
    - `estimateCostForTokens(Integer tokens)` calculates cost using Claude pricing:
      - Claude 3.5 Sonnet: $0.003 per 1K input tokens
      - Formula: (tokens / 1000) * 0.003 = cost
    - `generateCostReport()` aggregates logs and calculates totals
    - Returned cost is BigDecimal with scale 6
    - Comprehensive logging

- [ ] T068 [P] [US7] Create CostEstimationReport DTO for API responses
  - **File**: `src/main/java/com/example/customermgmt/dto/CostEstimationReportResponse.java`
  - **Effort**: 1 hour
  - **Acceptance**:
    - DTO with fields:
      - customerId
      - startDate, endDate
      - totalOperations
      - totalTokensConsumed
      - totalEstimatedCost
      - tokensByOperationType (Map<OperationType, Integer>)
      - costByOperationType (Map<OperationType, BigDecimal>)
      - reportGeneratedAt
    - Uses @Data and @Builder
    - Serializes to JSON correctly

- [ ] T069 [P] [US7] Create AnalyticsController with cost report endpoint
  - **File**: `src/main/java/com/example/customermgmt/controller/AnalyticsController.java`
  - **Effort**: 1.5 hours
  - **Acceptance**:
    - Controller mapped to `/analytics`
    - GET `/analytics/cost-report` endpoint implemented
    - Accepts query parameters: customerId, start (ISO datetime), end (ISO datetime)
    - Requires Bearer Token authentication
    - Returns HTTP 200 with CostEstimationReport
    - Calls ClaudeTokenService.generateCostReport()
    - OpenAPI annotations present
    - Can test: `curl -X GET "http://localhost:8080/analytics/cost-report?customerId={id}&start=2026-06-01T00:00:00Z&end=2026-06-30T23:59:59Z" -H "Authorization: Bearer token"`

---

### 7.2 Cost Estimation Configuration

- [ ] T070 [P] Configure Claude API settings in application.yml
  - **File**: `src/main/resources/application.yml`
  - **Effort**: 1 hour
  - **Acceptance**:
    - Claude configuration section added:
      ```yaml
      claude:
        api:
          key: ${CLAUDE_API_KEY}
          base-url: https://api.anthropic.com/v1
        model: claude-3-5-sonnet-20241022
        pricing:
          input-per-1k: 0.003
          output-per-1k: 0.015
      ```
    - Environment variable CLAUDE_API_KEY documented
    - All properties configurable via environment

- [ ] T071 [P] Document cost estimation feature in README and API_GUIDE
  - **File**: `README.md`, `API_GUIDE.md`
  - **Effort**: 1 hour
  - **Acceptance**:
    - Cost estimation feature explained
    - Endpoint documentation: `/analytics/cost-report`
    - Token estimation methodology documented
    - Pricing formula explained
    - Example cost report shown
    - How to interpret token consumption by operation type

---

### 7.3 Cost Estimation Testing

- [ ] T072 [P] Create ClaudeTokenServiceTest for token estimation
  - **File**: `src/test/java/com/example/customermgmt/service/ClaudeTokenServiceTest.java`
  - **Effort**: 1.5 hours
  - **Acceptance**:
    - Tests for `estimateTokensForOperation()` with each OperationType
    - Tests for `estimateCostForTokens()` with various token counts
    - Tests for `generateCostReport()` with mock data
    - Verifies token count accuracy
    - Verifies cost calculation correctness
    - All tests pass

- [ ] T073 [P] Create AnalyticsControllerTest for cost report endpoint
  - **File**: `src/test/java/com/example/customermgmt/controller/AnalyticsControllerTest.java`
  - **Effort**: 1.5 hours
  - **Acceptance**:
    - Tests for GET `/analytics/cost-report` endpoint
    - Tests with valid parameters
    - Tests with invalid date ranges
    - Tests with missing authentication
    - Verifies report structure in response
    - All tests pass

---

**Phase 7 Deliverables Checklist**:
- ✓ ClaudeTokenService for token estimation
- ✓ CostEstimationReport DTO for API responses
- ✓ AnalyticsController with cost report endpoint
- ✓ Configuration for Claude API settings
- ✓ Cost estimation methodology documented
- ✓ Unit and integration tests for cost estimation
- ✓ Endpoint working end-to-end

---

## Phase 8: Comprehensive Testing & Quality Assurance (5-7 days)

**Note**: Some testing started in earlier phases. This phase completes and enhances coverage.

### 8.1 Unit Test Coverage Enhancement

- [ ] T074 [P] Create comprehensive CustomerServiceTest with 80%+ coverage
  - **File**: `src/test/java/com/example/customermgmt/service/CustomerServiceTest.java`
  - **Effort**: 3 hours
  - **Acceptance**:
    - Extended with additional test cases:
      - `testCreateCustomerWithAllFieldsPopulated()`
      - `testCreateCustomerWithOnlyRequiredFields()`
      - `testCreateCustomerWithDuplicateEmailThrowsException()`
      - `testCreateCustomerWithDuplicatePhoneThrowsException()`
      - `testGetCustomerWithValidIdReturnsCustomer()`
      - `testGetCustomerWithInvalidIdThrowsException()`
      - `testUpdateCustomerPreservesImmutableFields()`
      - `testUpdateCustomerWithPartialDataUpdatesOnlyProvidedFields()`
      - `testUpdateCustomerUpdatesLastModifiedDate()`
      - `testDeleteCustomerWithValidIdSucceeds()`
      - `testDeleteCustomerWithInvalidIdThrowsException()`
      - `testListCustomersWithDefaultPaginationReturnsFirstPage()`
      - `testListCustomersWithInvalidPaginationThrowsException()`
      - `testListCustomersWithMaxSizeLimitEnforced()`
    - Coverage report shows 80%+ coverage on CustomerService
    - All tests pass: `mvn test -Dtest=CustomerServiceTest`
    - Mock repositories and services properly configured

- [ ] T075 [P] Create comprehensive CustomerControllerTest with MockMvc
  - **File**: `src/test/java/com/example/customermgmt/controller/CustomerControllerTest.java`
  - **Effort**: 3 hours
  - **Acceptance**:
    - Tests for each endpoint (POST, GET, PUT, DELETE, GET list)
    - For POST /customers:
      - `testCreateCustomerReturnsHttp201()` - valid request returns 201 with CustomerResponse
      - `testCreateCustomerWithMissingRequiredFieldsReturnsHttp400()`
      - `testCreateCustomerWithoutAuthorizationReturnsHttp401()`
    - For GET /customers/{id}:
      - `testGetCustomerWithValidIdReturnsHttp200()`
      - `testGetCustomerWithInvalidIdReturnsHttp404()`
      - `testGetCustomerWithoutAuthorizationReturnsHttp401()`
    - For PUT /customers/{id}:
      - `testUpdateCustomerReturnsHttp200()`
      - `testUpdateCustomerWithNonExistentIdReturnsHttp404()`
      - `testUpdateCustomerWithoutAuthorizationReturnsHttp401()`
    - For DELETE /customers/{id}:
      - `testDeleteCustomerReturnsHttp204()`
      - `testDeleteCustomerWithNonExistentIdReturnsHttp404()`
      - `testDeleteCustomerWithoutAuthorizationReturnsHttp401()`
    - For GET /customers (list):
      - `testListCustomersReturnsHttp200WithPageMetadata()`
      - `testListCustomersWithInvalidPaginationReturnsHttp400()`
      - `testListCustomersWithoutAuthorizationReturnsHttp401()`
    - All tests use @MockBean for services
    - All tests pass: `mvn test -Dtest=CustomerControllerTest`

- [ ] T076 [P] Create GlobalExceptionHandlerTest for error handling
  - **File**: `src/test/java/com/example/customermgmt/exception/GlobalExceptionHandlerTest.java`
  - **Effort**: 1.5 hours
  - **Acceptance**:
    - Tests for each exception type:
      - `testEntityNotFoundExceptionReturnsHttp404()`
      - `testValidationExceptionReturnsHttp400WithFieldErrors()`
      - `testDataIntegrityViolationReturnsHttp409()`
      - `testGenericExceptionReturnsHttp500()`
    - Verifies error response format
    - Verifies status codes
    - All tests pass

---

### 8.2 Integration Tests

- [ ] T077 Create CustomerServiceIntegrationTest with embedded database
  - **File**: `src/test/java/com/example/customermgmt/service/CustomerServiceIntegrationTest.java`
  - **Effort**: 2.5 hours
  - **Acceptance**:
    - Uses `@SpringBootTest` with embedded H2 or TestContainers PostgreSQL
    - Tests full service layer with real repositories
    - Tests for:
      - Creating customer and verifying database persistence
      - Retrieving customer from database
      - Updating customer and verifying database changes
      - Deleting customer and verifying removal
      - Pagination with real data
    - Database state verified after each operation
    - All tests pass: `mvn test -Dtest=CustomerServiceIntegrationTest`

- [ ] T078 Create CustomerControllerIntegrationTest with MockMvc and test database
  - **File**: `src/test/java/com/example/customermgmt/controller/CustomerControllerIntegrationTest.java`
  - **Effort**: 3 hours
  - **Acceptance**:
    - Uses `@SpringBootTest` and MockMvc
    - Tests full request/response cycle through controller
    - For each endpoint (POST, GET, PUT, DELETE, GET list):
      - Test with valid request → verifies database changes and response
      - Test with invalid request → verifies error response
      - Test without authentication → verifies 401
    - Verifies exact HTTP status codes and response bodies
    - Verifies database persistence
    - All tests pass: `mvn test -Dtest=CustomerControllerIntegrationTest`

- [ ] T079 Create OpenAPIIntegrationTest for documentation accessibility
  - **File**: `src/test/java/com/example/customermgmt/controller/OpenAPIIntegrationTest.java`
  - **Effort**: 1.5 hours
  - **Acceptance**:
    - Tests that GET /v3/api-docs returns OpenAPI 3.0 spec
    - Tests that GET /swagger-ui.html returns Swagger UI
    - Validates OpenAPI schema structure (info, paths, components, etc.)
    - Verifies all 5 endpoints documented in spec
    - Verifies security schemes documented
    - Verifies request/response schemas complete
    - All tests pass: `mvn test -Dtest=OpenAPIIntegrationTest`

---

### 8.3 Test Fixtures & Data Builders

- [ ] T080 Create CustomerTestFactory for test data generation
  - **File**: `src/test/java/com/example/customermgmt/utils/CustomerTestFactory.java`
  - **Effort**: 1.5 hours
  - **Acceptance**:
    - Static factory methods for common test data:
      - `buildValidCustomer()` - complete valid Customer entity
      - `buildValidCustomerCreateRequest()` - POST request DTO
      - `buildValidCustomerUpdateRequest()` - PUT request DTO
      - `buildCustomerWithEmail(String email)` - custom email
      - `buildCustomerWithPhone(String phone)` - custom phone
      - `buildInactiveCustomer()` - status=INACTIVE
      - List of 10 valid customers for pagination tests
    - All builders use `@Builder` pattern
    - Can be reused across multiple test classes
    - Makes tests more readable and maintainable

- [ ] T081 Create APIOperationLogTestFactory for operation log test data
  - **File**: `src/test/java/com/example/customermgmt/utils/APIOperationLogTestFactory.java`
  - **Effort**: 1 hour
  - **Acceptance**:
    - Factory methods for APIOperationLog entities:
      - `buildCreateOperationLog()`
      - `buildReadOperationLog()`
      - `buildUpdateOperationLog()`
      - `buildDeleteOperationLog()`
      - `buildListOperationLog()`
      - `buildOperationLogWithCost(BigDecimal cost)`
    - All builders return properly configured entities

---

### 8.4 Mutation Testing (PIT)

- [ ] T082 Configure PIT Mutation Testing Maven Plugin
  - **File**: `pom.xml`
  - **Effort**: 1 hour
  - **Acceptance**:
    - PIT Maven plugin configured in pom.xml
    - Target classes: `com.example.customermgmt.service.*`
    - Target tests: `com.example.customermgmt.service.*Test`
    - Mutators configured: STRONGER set for comprehensive mutation
    - Execution: `mvn org.pitest:pitest-maven:mutationCoverage`
    - Generates mutation test report in `target/pit-reports/`

- [ ] T083 Run mutation tests and achieve 70%+ mutation score
  - **File**: Mutation test reports
  - **Effort**: 2 hours
  - **Acceptance**:
    - Run `mvn org.pitest:pitest-maven:mutationCoverage`
    - Analyze mutation test report for CustomerService
    - Achieve 70%+ mutation score (mutations killed / total mutations)
    - Identify weak test cases (tests that don't catch mutations)
    - Strengthen assertions in tests to kill more mutations
    - Document mutation testing results
    - Mutation score reported: `mvn pitest:report`

- [ ] T084 Create mutation test analysis and strengthen weak tests
  - **File**: Test files and documentation
  - **Effort**: 2 hours
  - **Acceptance**:
    - Review mutation test report
    - Identify tests that fail to catch mutations
    - Add additional assertions to catch edge cases
    - Test improvements made based on PIT feedback
    - Re-run mutations to verify improved score
    - Document findings and improvements

---

### 8.5 Code Coverage Analysis (JaCoCo)

- [ ] T085 Configure JaCoCo for code coverage reporting
  - **File**: `pom.xml`
  - **Effort**: 1 hour
  - **Acceptance**:
    - JaCoCo Maven plugin configured
    - Execution goal: `prepare-agent` during test phase
    - Execution goal: `report` during test phase
    - Report generated: `mvn test` (automatically runs JaCoCo)
    - Report location: `target/site/jacoco/index.html`
    - Coverage instructions show line-by-line coverage

- [ ] T086 Achieve 80%+ code coverage on service and controller layers
  - **File**: Coverage reports
  - **Effort**: 3 hours
  - **Acceptance**:
    - Run `mvn test`
    - Generate JaCoCo report: `mvn jacoco:report`
    - Service layer coverage: 80%+
    - Controller layer coverage: 80%+
    - Exception handler coverage: 80%+
    - Overall project coverage: 75%+ (including utility classes)
    - Identify uncovered lines and add tests as needed
    - Coverage report documented

- [ ] T087 Generate and analyze code coverage report
  - **File**: Coverage reports and documentation
  - **Effort**: 1 hour
  - **Acceptance**:
    - HTML coverage report generated at `target/site/jacoco/index.html`
    - Report shows line coverage, branch coverage, complexity
    - Identify coverage gaps and weak areas
    - Document coverage by package and class
    - Coverage summary in README or CI/CD pipeline

---

### 8.6 Test Execution & Reporting

- [ ] T088 Ensure all unit tests passing (mvn test)
  - **File**: Test execution
  - **Effort**: 30 minutes
  - **Acceptance**:
    - `mvn test` executes all JUnit 5 tests
    - All 50+ tests pass without failures
    - No skipped tests
    - Test output shows execution time
    - No false positives

- [ ] T089 Ensure all integration tests passing (mvn verify)
  - **File**: Test execution
  - **Effort**: 1 hour
  - **Acceptance**:
    - `mvn verify` executes all tests (unit + integration)
    - Integration tests use test database (H2 or TestContainers)
    - All tests pass without failures
    - Build succeeds (no compilation errors)
    - JAR packaged successfully

- [ ] T090 Create test execution report and CI/CD integration documentation
  - **File**: Documentation
  - **Effort**: 1.5 hours
  - **Acceptance**:
    - Document how to run tests locally:
      - `mvn test` for unit tests
      - `mvn verify` for integration tests
      - `mvn test jacoco:report` for coverage report
      - `mvn org.pitest:pitest-maven:mutationCoverage` for mutation tests
    - Provide CI/CD pipeline configuration (if applicable)
    - Document test database setup
    - Document expected test outcomes and performance

---

### 8.7 Security Testing

- [ ] T091 Create security scanning and validation tests
  - **File**: `src/test/java/com/example/customermgmt/security/`
  - **Effort**: 1.5 hours
  - **Acceptance**:
    - Tests for OWASP Top 10 vulnerabilities:
      - SQL Injection: Parameterized queries tested
      - Authentication bypass: Bearer token required verified
      - Sensitive data exposure: Passwords not logged verified
      - Cross-Site Scripting (XSS): Input validation tested
      - Broken Access Control: Endpoints require auth verified
    - Dependency check for known vulnerabilities
    - All security tests pass

---

**Phase 8 Deliverables Checklist**:
- ✓ 50+ unit tests with 80%+ coverage on service and controller
- ✓ 15+ integration tests with real database
- ✓ Test data factories for easy test creation
- ✓ Mutation testing configured with 70%+ mutation score achieved
- ✓ JaCoCo coverage report showing 80%+ coverage
- ✓ All test execution methods documented (mvn test, mvn verify, etc.)
- ✓ Security tests for OWASP Top 10
- ✓ All tests passing, build successful
- ✓ Test reports generated and documented

---

## Final Phase: Polish & Deployment Readiness (3-5 days)

### 9.1 Code Quality & Standards

- [ ] T092 [P] Code formatting and style validation
  - **File**: Source code
  - **Effort**: 1 hour
  - **Acceptance**:
    - Code follows Java conventions (camelCase, naming standards)
    - Consistent indentation (4 spaces or tabs, no mixing)
    - No Checkstyle violations
    - IDE formatting applied uniformly

- [ ] T093 [P] Logging and monitoring setup
  - **File**: `src/main/resources/application.yml`
  - **Effort**: 1.5 hours
  - **Acceptance**:
    - Logging levels configured (INFO for main app, DEBUG for troubleshooting)
    - Logback configuration in place
    - Structured logging implemented
    - No sensitive data in logs
    - Monitoring endpoints ready

---

### 9.2 Deployment Configuration

- [ ] T094 Create Docker configuration for containerization
  - **File**: `Dockerfile`, `.dockerignore`
  - **Effort**: 1.5 hours
  - **Acceptance**:
    - Dockerfile uses OpenJDK 17 base image
    - Multi-stage build for smaller image size
    - Application JAR copied and run
    - Port 8080 exposed
    - Health check configured
    - Image builds: `docker build -t customer-mgmt:1.0 .`

- [ ] T095 Create docker-compose.yml for local development
  - **File**: `docker-compose.yml`
  - **Effort**: 1 hour
  - **Acceptance**:
    - Services: Spring Boot app, PostgreSQL
    - Environment variables configured
    - Database initialization scripted
    - Volumes for data persistence
    - Network connectivity configured
    - Runs successfully: `docker-compose up`

- [ ] T096 Create deployment guide and runbook
  - **File**: `DEPLOYMENT.md`
  - **Effort**: 1.5 hours
  - **Acceptance**:
    - Prerequisites documented (Java 17, Maven, Docker, PostgreSQL)
    - Build instructions (mvn clean package)
    - Local run instructions (mvn spring-boot:run)
    - Docker deployment instructions
    - Cloud deployment options (AWS, Azure, GCP, Heroku)
    - Environment variable setup
    - Database migration on deployment
    - Health check and monitoring
    - Troubleshooting guide

---

### 9.3 Documentation Finalization

- [ ] T097 Create DEVELOPMENT.md for developer setup
  - **File**: `DEVELOPMENT.md`
  - **Effort**: 1 hour
  - **Acceptance**:
    - IDE setup instructions (IntelliJ, VS Code, Eclipse)
    - Git workflow and branching strategy
    - Code style and formatting configuration
    - Running application locally
    - Running tests locally
    - Debugging setup
    - Common issues and solutions

- [ ] T098 Create CONTRIBUTING.md for contribution guidelines
  - **File**: `CONTRIBUTING.md`
  - **Effort**: 1 hour
  - **Acceptance**:
    - Code standards and conventions
    - Test requirements (80%+ coverage)
    - Pull request process
    - Commit message format
    - Code review expectations
    - Reporting issues and bugs

- [ ] T099 Update README.md with latest information
  - **File**: `README.md` (finalize)
  - **Effort**: 1 hour
  - **Acceptance**:
    - All sections completed and accurate
    - Quick start instructions working
    - Links to other documentation valid
    - Examples tested and working
    - Badges for build status, coverage, version

---

### 9.4 Performance Testing & Optimization

- [ ] T100 [P] Create performance test for response time validation
  - **File**: `src/test/java/com/example/customermgmt/performance/PerformanceTest.java`
  - **Effort**: 2 hours
  - **Acceptance**:
    - Tests for each endpoint response time:
      - POST /customers: < 500ms (p95)
      - GET /customers/{id}: < 200ms (p95)
      - GET /customers (paginated): < 500ms (p95)
      - PUT /customers/{id}: < 500ms (p95)
      - DELETE /customers/{id}: < 200ms (p95)
    - Load test with 100 concurrent requests
    - Sustained throughput measured
    - Bottlenecks identified and documented
    - Performance acceptable

- [ ] T101 [P] Database query optimization and index verification
  - **File**: Database configuration
  - **Effort**: 1.5 hours
  - **Acceptance**:
    - Indexes on frequently queried columns verified (email, status)
    - Query execution plans reviewed (EXPLAIN in PostgreSQL)
    - Connection pooling optimized (HikariCP)
    - No N+1 queries detected
    - Pagination efficient for large datasets
    - Database performance meets success criteria

---

### 9.5 Pre-Release Checklist

- [ ] T102 Final code review and quality verification
  - **File**: Source code review
  - **Effort**: 2 hours
  - **Acceptance**:
    - All code reviewed by second developer
    - No security issues identified
    - No performance issues identified
    - All best practices followed
    - Code is production-ready

- [ ] T103 Create release notes and changelog
  - **File**: `CHANGELOG.md`, `RELEASE_NOTES.md`
  - **Effort**: 1 hour
  - **Acceptance**:
    - Version number: 1.0.0
    - Features completed:
      - Customer CRUD operations
      - Pagination and filtering
      - Bearer Token authentication
      - OpenAPI/Swagger documentation
      - Cost estimation and tracking
    - Bug fixes (if any)
    - Known issues (if any)
    - Breaking changes (if any)
    - Upgrade instructions

- [ ] T104 Final build and artifact generation
  - **File**: Build artifacts
  - **Effort**: 1 hour
  - **Acceptance**:
    - `mvn clean package` succeeds
    - JAR file generated: `customer-mgmt-service-1.0.0.jar`
    - No compiler warnings
    - No test failures
    - All security checks pass
    - Artifact ready for deployment

---

## Dependency Graph & Task Ordering

```
Phase 1 (Setup)
  ├─ T001-T006: Spring Boot initialization
  ├─ T007-T012: Database setup [parallel]
  └─ T013-T019: OpenAPI & Security [parallel]
        ↓
Phase 2 (Entities)
  ├─ T020-T026: Customer entity [parallel]
  ├─ T027-T030: APIOperationLog entity [parallel]
  ├─ T031-T033: Repositories [parallel]
  └─ T034: ModelMapper
        ↓
Phase 3 (Endpoints)
  ├─ T035-T039: Controller endpoints
  ├─ T040-T042: Exception handling [parallel]
  └─ T043: Controller tests
        ↓
Phase 4 (Services)
  ├─ T044-T048: CustomerService
  ├─ T050-T051: APIOperationLogService [parallel]
  └─ T052-T053: Service tests [parallel]
        ↓
Phase 5 (Security)
  ├─ T054-T056: Bearer token implementation
  └─ T057-T058: Security tests
        ↓
Phases 6 & 7 (Parallel)
  ├─ Phase 6:
  │  ├─ T059-T063: OpenAPI annotations [parallel]
  │  ├─ T064-T066: Documentation files
  │
  └─ Phase 7:
     ├─ T067-T069: Cost estimation service [parallel]
     ├─ T070-T071: Configuration [parallel]
     └─ T072-T073: Cost tests [parallel]
        ↓
Phase 8 (Testing)
  ├─ T074-T076: Unit test coverage [parallel]
  ├─ T077-T079: Integration tests [parallel]
  ├─ T080-T081: Test factories [parallel]
  ├─ T082-T084: Mutation testing
  ├─ T085-T087: Coverage analysis
  ├─ T088-T090: Test reporting
  └─ T091: Security testing
        ↓
Phase 9 (Polish)
  ├─ T092-T093: Code quality [parallel]
  ├─ T094-T096: Deployment [parallel]
  ├─ T097-T099: Documentation [parallel]
  ├─ T100-T101: Performance [parallel]
  └─ T102-T104: Release prep
```

---

## Parallel Execution Opportunities

### Parallel Batch 1 (After Phase 1):
- T020-T026: Customer entity creation (independent)
- T027-T030: APIOperationLog entities (independent)
- T031-T033: Repositories (independent)

### Parallel Batch 2 (During Phase 4):
- T052-T053: Service tests (independent, after services)

### Parallel Batch 3 (During Phase 6):
- T059-T063: OpenAPI annotations (independent endpoint documentation)

### Parallel Batch 4 (During Phase 7):
- T067-T069: Cost estimation service (independent from documentation)
- T070-T071: Configuration (independent)
- T072-T073: Cost tests (independent)

### Parallel Batch 5 (During Phase 8):
- T074-T076: Unit tests (independent)
- T077-T079: Integration tests (independent)
- T080-T081: Test factories (independent)

### Parallel Batch 6 (During Phase 9):
- T092-T093: Code quality (independent)
- T094-T096: Deployment (independent)
- T097-T099: Documentation (independent)
- T100-T101: Performance testing (independent)

**Recommended Team Assignment**:
- **Developer 1**: Phases 1, 2, 3, 4 (Controller/Service/Core) + Phase 8 coverage
- **Developer 2**: Phases 5, 6, 7 (Security/Docs/Cost) + Phase 8 tests
- Both developers work together on Phase 9

---

## Success Criteria - Final Checklist

- [ ] All 104 tasks completed and verified
- [ ] 50+ unit tests passing with 80%+ coverage
- [ ] 15+ integration tests passing
- [ ] 70%+ mutation score on critical services
- [ ] All 5 REST endpoints functional and documented
- [ ] Bearer Token authentication working on all endpoints
- [ ] OpenAPI/Swagger UI fully functional and accurate
- [ ] PostgreSQL database with 3 tables and migrations
- [ ] Cost estimation feature working with token tracking
- [ ] Performance: P95 response time < 500ms for all endpoints
- [ ] Documentation complete (README, API_GUIDE, AUTHENTICATION, DEPLOYMENT)
- [ ] Docker configuration ready for deployment
- [ ] Build succeeds: `mvn clean package`
- [ ] All security tests passing
- [ ] Code review completed
- [ ] Release notes and changelog created

---

## Timeline Summary

| Phase | Duration | Key Deliverables |
|-------|----------|------------------|
| **Phase 1** | 3-4 days | Spring Boot project, Database, OpenAPI config |
| **Phase 2** | 2-3 days | Entities, Repositories, DTOs |
| **Phase 3** | 3-4 days | 5 REST endpoints, Global error handling |
| **Phase 4** | 3-4 days | Service layer, Business logic, API logging |
| **Phase 5** | 2-3 days | Bearer token authentication, Security tests |
| **Phase 6** | 2-3 days | OpenAPI annotations, API documentation |
| **Phase 7** | 2-3 days | Cost estimation, Claude integration |
| **Phase 8** | 5-7 days | Comprehensive testing, Coverage & quality |
| **Phase 9** | 3-5 days | Polish, Deployment, Release |
| **TOTAL** | 4-6 weeks | Production-ready microservice |

---

## Notes

- Tasks marked `[P]` can be executed in parallel
- Tasks marked `[USN]` map to User Story N (from spec.md)
- Effort estimates assume 1 experienced developer; adjust for team experience
- Database setup can begin immediately (T007-T012 are parallelizable)
- Security and Documentation can run in parallel with core development after Phase 4
- Testing should be continuous throughout all phases, not just Phase 8
- Daily standups recommended to track progress against timeline
- Code reviews should happen before merging to main branch

---

## Getting Started

1. Create repository branch: `git checkout -b 001-customer-mgmt-microservice`
2. Start with Phase 1, Task T001
3. Follow dependency graph for task ordering
4. Track completion status and update this document
5. Conduct code reviews after each phase
6. Run tests continuously: `mvn test` after each task
7. Generate coverage reports weekly: `mvn jacoco:report`
8. Hold retrospectives at end of each phase

**Ready to begin development!** 🚀
