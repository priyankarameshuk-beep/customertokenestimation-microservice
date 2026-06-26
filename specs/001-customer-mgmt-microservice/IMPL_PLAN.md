# Implementation Plan: Spring Boot Customer Management Microservice

**Branch**: `001-customer-mgmt-microservice`
**Created**: 2026-06-25
**Target Environment**: Spring Boot 3.x, Maven, PostgreSQL (freesqldatabase.com), OpenAPI 3.0
**Estimated Duration**: 4-6 weeks
**Team Size**: 2-3 developers

---

## Executive Summary

This implementation plan provides a phased approach to building a Spring Boot 3.x Customer Management Microservice with REST APIs, Bearer Token authentication, PostgreSQL persistence, OpenAPI documentation, and AI-based cost estimation. The service will handle customer lifecycle management (CRUD operations), API usage tracking, and cost estimation for analytics and billing purposes.

**Success Criteria**:
- All 7 user stories with P1/P2 priorities fully implemented and tested
- 80%+ code coverage in unit tests
- 70%+ mutation score on critical business logic
- OpenAPI 3.0 specification with Swagger UI integration
- Cost estimation feature with Claude API integration
- Zero critical security vulnerabilities
- API response time < 500ms for all endpoints (p95)

---

## Phase 1: Project Setup & Infrastructure

### 1.1 Spring Boot Project Initialization

**Tasks**:
1. Create Maven-based Spring Boot 3.x project structure
   - Generate using Spring Boot CLI or start.spring.io
   - Java 17+ LTS
   - Maven 3.8.1+
   - Project name: `customer-mgmt-service`

2. Configure `pom.xml` with core dependencies:
   ```xml
   <!-- Spring Boot & Data -->
   <dependency>
       <groupId>org.springframework.boot</groupId>
       <artifactId>spring-boot-starter-web</artifactId>
   </dependency>
   <dependency>
       <groupId>org.springframework.boot</groupId>
       <artifactId>spring-boot-starter-data-jpa</artifactId>
   </dependency>
   <dependency>
       <groupId>org.springframework.boot</groupId>
       <artifactId>spring-boot-starter-security</artifactId>
   </dependency>
   
   <!-- PostgreSQL -->
   <dependency>
       <groupId>org.postgresql</groupId>
       <artifactId>postgresql</artifactId>
       <version>42.7.1</version>
       <scope>runtime</scope>
   </dependency>
   
   <!-- OpenAPI & Swagger -->
   <dependency>
       <groupId>org.springdoc</groupId>
       <artifactId>springdoc-openapi-starter-webmvc-ui</artifactId>
       <version>2.0.4</version>
   </dependency>
   
   <!-- Validation -->
   <dependency>
       <groupId>org.springframework.boot</groupId>
       <artifactId>spring-boot-starter-validation</artifactId>
   </dependency>
   
   <!-- Lombok (optional, for reducing boilerplate) -->
   <dependency>
       <groupId>org.projectlombok</groupId>
       <artifactId>lombok</artifactId>
       <optional>true</optional>
   </dependency>
   ```

3. Add test dependencies:
   ```xml
   <!-- Testing -->
   <dependency>
       <groupId>org.springframework.boot</groupId>
       <artifactId>spring-boot-starter-test</artifactId>
       <scope>test</scope>
   </dependency>
   <dependency>
       <groupId>org.springframework.security</groupId>
       <artifactId>spring-security-test</artifactId>
       <scope>test</scope>
   </dependency>
   
   <!-- Mutation Testing -->
   <dependency>
       <groupId>org.pitest</groupId>
       <artifactId>pitest-parent</artifactId>
       <version>1.14.2</version>
       <type>pom</type>
   </dependency>
   ```

4. Set up Maven plugins for testing and coverage:
   - Maven Surefire Plugin (unit tests)
   - JaCoCo Maven Plugin (code coverage reporting)
   - PIT Maven Plugin (mutation testing)

**Deliverable**: Buildable Maven project with all dependencies configured

---

### 1.2 PostgreSQL Database Configuration

**Tasks**:

1. Database Connection Setup:
   - Register with freesqldatabase.com
   - Create database named `customer_mgmt_db`
   - Document connection details (host, port, credentials)

2. Configure application properties (`application.yml` or `application.properties`):
   ```yaml
   spring:
     datasource:
       url: jdbc:postgresql://[HOST]:[PORT]/customer_mgmt_db
       username: ${DB_USERNAME}
       password: ${DB_PASSWORD}
       driver-class-name: org.postgresql.Driver
       hikari:
         maximum-pool-size: 10
         minimum-idle: 2
         connection-timeout: 20000
         idle-timeout: 300000
     
     jpa:
       hibernate:
         ddl-auto: validate  # Use liquibase/flyway for migrations
       properties:
         hibernate:
           dialect: org.hibernate.dialect.PostgreSQLDialect
           format_sql: true
       show-sql: false  # Set to true only for local debugging
   ```

3. Set up Liquibase or Flyway for database migrations:
   - Add dependency to pom.xml
   - Create migration directory structure: `src/main/resources/db/migration/`
   - Initial migration: V001__Create_customer_table.sql

4. Create initial database schema:
   ```sql
   CREATE TABLE customers (
       id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
       first_name VARCHAR(100) NOT NULL,
       last_name VARCHAR(100) NOT NULL,
       email VARCHAR(255) NOT NULL,
       phone VARCHAR(20) NOT NULL,
       address VARCHAR(255),
       city VARCHAR(100),
       state VARCHAR(50),
       zip VARCHAR(20),
       country VARCHAR(100),
       date_of_birth DATE,
       account_type VARCHAR(50) NOT NULL,
       registration_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
       last_login_date TIMESTAMP,
       last_modified_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
       status VARCHAR(50) NOT NULL DEFAULT 'ACTIVE',
       customer_tier VARCHAR(50) NOT NULL DEFAULT 'BASIC',
       loyalty_points INTEGER DEFAULT 0,
       preferred_language VARCHAR(10) DEFAULT 'EN',
       timezone VARCHAR(50) DEFAULT 'UTC',
       metadata JSONB,
       
       CONSTRAINT email_unique UNIQUE(email),
       CONSTRAINT phone_unique UNIQUE(phone)
   );
   
   CREATE INDEX idx_customer_email ON customers(email);
   CREATE INDEX idx_customer_status ON customers(status);
   ```

5. Create APIOperationLog table:
   ```sql
   CREATE TABLE api_operation_logs (
       id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
       customer_id UUID REFERENCES customers(id) ON DELETE CASCADE,
       operation_type VARCHAR(50) NOT NULL,
       token_consumed INTEGER,
       estimated_cost DECIMAL(10, 4),
       timestamp TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
       endpoint VARCHAR(255),
       http_status_code INTEGER
   );
   
   CREATE INDEX idx_api_log_customer_id ON api_operation_logs(customer_id);
   CREATE INDEX idx_api_log_timestamp ON api_operation_logs(timestamp);
   ```

**Deliverable**: PostgreSQL database fully configured with schema and migration setup

---

### 1.3 OpenAPI & Springdoc Configuration

**Tasks**:

1. Add OpenAPI configuration class:
   ```java
   @Configuration
   public class OpenApiConfig {
       
       @Bean
       public OpenAPI customOpenAPI() {
           return new OpenAPI()
               .info(new Info()
                   .title("Customer Management Microservice API")
                   .version("1.0.0")
                   .description("REST API for customer data management with authentication and cost estimation")
                   .contact(new Contact()
                       .name("Development Team")
                       .url("https://yourcompany.com")))
               .addSecurityItem(new SecurityRequirement().addList("Bearer Token"))
               .components(new Components()
                   .addSecuritySchemes("Bearer Token",
                       new SecurityScheme()
                           .type(SecurityScheme.Type.HTTP)
                           .scheme("bearer")
                           .bearerFormat("JWT")
                           .description("Enter JWT token")));
       }
   }
   ```

2. Configure Springdoc properties in `application.yml`:
   ```yaml
   springdoc:
     api-docs:
       path: /v3/api-docs
     swagger-ui:
       path: /swagger-ui.html
       enabled: true
       operationsSorter: method
       tagsSorter: alpha
     show-actuator: false
   ```

3. Add OpenAPI annotations to controllers (will be done in Phase 3)

**Deliverable**: OpenAPI configuration ready for endpoint documentation

---

### 1.4 Bearer Token Security Configuration

**Tasks**:

1. Create security properties configuration class:
   ```java
   @Configuration
   @EnableWebSecurity
   public class SecurityConfig {
       
       @Bean
       public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
           http
               .csrf().disable()
               .authorizeHttpRequests(auth -> auth
                   .requestMatchers("/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html").permitAll()
                   .requestMatchers("/actuator/health").permitAll()
                   .anyRequest().authenticated())
               .addFilterBefore(new BearerTokenAuthenticationFilter(), 
                   UsernamePasswordAuthenticationFilter.class)
               .exceptionHandling()
                   .authenticationEntryPoint((request, response, authException) -> {
                       response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                       response.setContentType("application/json");
                       response.getWriter().write("{\"error\": \"Unauthorized\", \"message\": \"" + authException.getMessage() + "\"}");
                   });
           
           return http.build();
       }
       
       @Bean
       public PasswordEncoder passwordEncoder() {
           return new BCryptPasswordEncoder();
       }
   }
   ```

2. Implement Bearer Token validation logic:
   - Create `BearerTokenValidator` class
   - Implement token extraction from Authorization header
   - Validate token format and content
   - Support token blacklisting/expiration (future enhancement)

3. Create authentication filter for bearer token extraction and validation

**Deliverable**: Security configuration with bearer token support

---

## Phase 2: Core Entity & Repository Layer

### 2.1 Customer Entity

**Tasks**:

1. Create `Customer` JPA entity:
   ```java
   @Entity
   @Table(name = "customers", indexes = {
       @Index(name = "idx_email", columnList = "email"),
       @Index(name = "idx_status", columnList = "status")
   })
   @Data
   @NoArgsConstructor
   @AllArgsConstructor
   @Builder
   public class Customer {
       
       @Id
       @GeneratedValue(strategy = GenerationType.UUID)
       private UUID id;
       
       @NotBlank(message = "First name is required")
       @Size(max = 100, message = "First name must not exceed 100 characters")
       @Column(nullable = false)
       private String firstName;
       
       @NotBlank(message = "Last name is required")
       @Size(max = 100, message = "Last name must not exceed 100 characters")
       @Column(nullable = false)
       private String lastName;
       
       @NotBlank(message = "Email is required")
       @Email(message = "Email should be valid")
       @Size(max = 255)
       @Column(nullable = false, unique = true)
       private String email;
       
       @NotBlank(message = "Phone is required")
       @Size(max = 20)
       @Column(nullable = false, unique = true)
       private String phone;
       
       @Size(max = 255)
       private String address;
       
       @Size(max = 100)
       private String city;
       
       @Size(max = 50)
       private String state;
       
       @Size(max = 20)
       private String zip;
       
       @Size(max = 100)
       private String country;
       
       @NotNull(message = "Date of birth is required")
       @Temporal(TemporalType.DATE)
       private Date dateOfBirth;
       
       @NotNull(message = "Account type is required")
       @Enumerated(EnumType.STRING)
       @Column(nullable = false)
       private AccountType accountType;
       
       @CreationTimestamp
       @Column(nullable = false, updatable = false)
       private LocalDateTime registrationDate;
       
       @Temporal(TemporalType.TIMESTAMP)
       private LocalDateTime lastLoginDate;
       
       @UpdateTimestamp
       @Column(nullable = false)
       private LocalDateTime lastModifiedDate;
       
       @Enumerated(EnumType.STRING)
       @Column(nullable = false)
       private CustomerStatus status = CustomerStatus.ACTIVE;
       
       @Enumerated(EnumType.STRING)
       @Column(nullable = false)
       private CustomerTier customerTier = CustomerTier.BASIC;
       
       @Column(nullable = false)
       private Integer loyaltyPoints = 0;
       
       @Size(max = 10)
       @Column(columnDefinition = "VARCHAR(10) DEFAULT 'EN'")
       private String preferredLanguage = "EN";
       
       @Size(max = 50)
       @Column(columnDefinition = "VARCHAR(50) DEFAULT 'UTC'")
       private String timezone = "UTC";
       
       @Type(JsonType.class)
       @Column(columnDefinition = "jsonb")
       private Map<String, Object> metadata;
       
       @PreUpdate
       protected void onUpdate() {
           this.lastModifiedDate = LocalDateTime.now(ZoneId.of("UTC"));
       }
   }
   ```

2. Create enums for entity fields:
   - `AccountType`: PERSONAL, BUSINESS, PREMIUM, ENTERPRISE
   - `CustomerStatus`: ACTIVE, INACTIVE, SUSPENDED, DELETED
   - `CustomerTier`: BASIC, SILVER, GOLD, PLATINUM

3. Create DTO classes for API requests/responses:
   ```java
   // CustomerCreateRequest.java
   @Data
   public class CustomerCreateRequest {
       @NotBlank private String firstName;
       @NotBlank private String lastName;
       @NotBlank @Email private String email;
       @NotBlank private String phone;
       private String address;
       private String city;
       private String state;
       private String zip;
       private String country;
       @NotNull private LocalDate dateOfBirth;
       @NotNull private AccountType accountType;
       private String preferredLanguage = "EN";
       private String timezone = "UTC";
       private Map<String, Object> metadata;
   }
   
   // CustomerUpdateRequest.java (all fields optional)
   @Data
   public class CustomerUpdateRequest {
       private String firstName;
       private String lastName;
       private String email;
       private String phone;
       private String address;
       private String city;
       private String state;
       private String zip;
       private String country;
       private AccountType accountType;
       private CustomerStatus status;
       private CustomerTier customerTier;
       private Integer loyaltyPoints;
       private String preferredLanguage;
       private String timezone;
       private Map<String, Object> metadata;
   }
   
   // CustomerResponse.java (for API responses)
   @Data
   @Builder
   public class CustomerResponse {
       private UUID id;
       private String firstName;
       private String lastName;
       private String email;
       private String phone;
       private String address;
       private String city;
       private String state;
       private String zip;
       private String country;
       private LocalDate dateOfBirth;
       private AccountType accountType;
       private LocalDateTime registrationDate;
       private LocalDateTime lastLoginDate;
       private LocalDateTime lastModifiedDate;
       private CustomerStatus status;
       private CustomerTier customerTier;
       private Integer loyaltyPoints;
       private String preferredLanguage;
       private String timezone;
       private Map<String, Object> metadata;
   }
   ```

**Deliverable**: Customer entity with all attributes, validations, and DTOs

---

### 2.2 APIOperationLog Entity

**Tasks**:

1. Create `APIOperationLog` JPA entity:
   ```java
   @Entity
   @Table(name = "api_operation_logs", indexes = {
       @Index(name = "idx_customer_id", columnList = "customer_id"),
       @Index(name = "idx_timestamp", columnList = "timestamp")
   })
   @Data
   @NoArgsConstructor
   @AllArgsConstructor
   @Builder
   public class APIOperationLog {
       
       @Id
       @GeneratedValue(strategy = GenerationType.UUID)
       private UUID id;
       
       @ManyToOne
       @JoinColumn(name = "customer_id")
       private Customer customer;
       
       @Enumerated(EnumType.STRING)
       @Column(nullable = false)
       private OperationType operationType;
       
       @Column
       private Integer tokenConsumed;
       
       @Column(precision = 10, scale = 4)
       private BigDecimal estimatedCost;
       
       @CreationTimestamp
       @Column(nullable = false, updatable = false)
       private LocalDateTime timestamp;
       
       @Column(length = 255)
       private String endpoint;
       
       @Column
       private Integer httpStatusCode;
   }
   ```

2. Create `OperationType` enum: CREATE, READ, UPDATE, DELETE, LIST

**Deliverable**: APIOperationLog entity for tracking API usage

---

### 2.3 Repository Layer

**Tasks**:

1. Create `CustomerRepository` extending `JpaRepository`:
   ```java
   @Repository
   public interface CustomerRepository extends JpaRepository<Customer, UUID> {
       
       Optional<Customer> findByEmail(String email);
       
       Optional<Customer> findByPhone(String phone);
       
       Page<Customer> findByStatus(CustomerStatus status, Pageable pageable);
       
       Page<Customer> findByCustomerTier(CustomerTier tier, Pageable pageable);
       
       List<Customer> findByStatusAndLastLoginDateBefore(
           CustomerStatus status, 
           LocalDateTime date);
   }
   ```

2. Create `APIOperationLogRepository` extending `JpaRepository`:
   ```java
   @Repository
   public interface APIOperationLogRepository extends JpaRepository<APIOperationLog, UUID> {
       
       List<APIOperationLog> findByCustomerId(UUID customerId);
       
       Page<APIOperationLog> findByCustomerId(UUID customerId, Pageable pageable);
       
       List<APIOperationLog> findByOperationTypeAndTimestampBetween(
           OperationType type, 
           LocalDateTime start, 
           LocalDateTime end);
       
       @Query("SELECT SUM(a.tokenConsumed) FROM APIOperationLog a WHERE a.customerId = ?1")
       Integer getTotalTokensConsumedByCustomer(UUID customerId);
   }
   ```

**Deliverable**: JPA repositories with custom query methods

---

## Phase 3: REST API Endpoints

### 3.1 Customer Controller Implementation

**Tasks**:

1. Create `CustomerController` with all CRUD endpoints:
   ```java
   @RestController
   @RequestMapping("/customers")
   @Validated
   @Tag(name = "Customer Management", description = "Customer CRUD operations")
   public class CustomerController {
       
       @PostMapping
       @Operation(summary = "Create a new customer", 
                  description = "Creates a new customer record with provided information")
       @ApiResponse(responseCode = "201", description = "Customer created successfully",
                   content = @Content(schema = @Schema(implementation = CustomerResponse.class)))
       @ApiResponse(responseCode = "400", description = "Invalid input")
       @ApiResponse(responseCode = "401", description = "Unauthorized")
       public ResponseEntity<CustomerResponse> createCustomer(
               @Valid @RequestBody CustomerCreateRequest request) {
           // Implementation in Phase 3
       }
       
       @GetMapping("/{id}")
       @Operation(summary = "Retrieve customer by ID")
       @ApiResponse(responseCode = "200", description = "Customer found",
                   content = @Content(schema = @Schema(implementation = CustomerResponse.class)))
       @ApiResponse(responseCode = "404", description = "Customer not found")
       @ApiResponse(responseCode = "401", description = "Unauthorized")
       public ResponseEntity<CustomerResponse> getCustomer(
               @PathVariable @NotNull UUID id) {
           // Implementation in Phase 3
       }
       
       @PutMapping("/{id}")
       @Operation(summary = "Update customer information")
       @ApiResponse(responseCode = "200", description = "Customer updated successfully")
       @ApiResponse(responseCode = "404", description = "Customer not found")
       @ApiResponse(responseCode = "400", description = "Invalid input")
       @ApiResponse(responseCode = "401", description = "Unauthorized")
       public ResponseEntity<CustomerResponse> updateCustomer(
               @PathVariable @NotNull UUID id,
               @Valid @RequestBody CustomerUpdateRequest request) {
           // Implementation in Phase 3
       }
       
       @DeleteMapping("/{id}")
       @Operation(summary = "Delete a customer")
       @ApiResponse(responseCode = "204", description = "Customer deleted successfully")
       @ApiResponse(responseCode = "404", description = "Customer not found")
       @ApiResponse(responseCode = "401", description = "Unauthorized")
       public ResponseEntity<Void> deleteCustomer(
               @PathVariable @NotNull UUID id) {
           // Implementation in Phase 3
       }
       
       @GetMapping
       @Operation(summary = "List customers with pagination")
       @ApiResponse(responseCode = "200", description = "Customers retrieved successfully")
       @ApiResponse(responseCode = "400", description = "Invalid pagination parameters")
       @ApiResponse(responseCode = "401", description = "Unauthorized")
       public ResponseEntity<Page<CustomerResponse>> listCustomers(
               @RequestParam(defaultValue = "0") int page,
               @RequestParam(defaultValue = "20") int size) {
           // Implementation in Phase 3
       }
   }
   ```

**Deliverable**: Controller stubs with OpenAPI annotations ready for implementation

---

### 3.2 Global Exception Handling

**Tasks**:

1. Create `GlobalExceptionHandler` for centralized error handling:
   ```java
   @RestControllerAdvice
   @Slf4j
   public class GlobalExceptionHandler {
       
       @ExceptionHandler(EntityNotFoundException.class)
       public ResponseEntity<ErrorResponse> handleEntityNotFound(
               EntityNotFoundException e, HttpServletRequest request) {
           ErrorResponse error = ErrorResponse.builder()
               .timestamp(LocalDateTime.now())
               .status(HttpStatus.NOT_FOUND.value())
               .error("NOT_FOUND")
               .message(e.getMessage())
               .path(request.getRequestURI())
               .build();
           return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
       }
       
       @ExceptionHandler(MethodArgumentNotValidException.class)
       public ResponseEntity<ErrorResponse> handleValidationException(
               MethodArgumentNotValidException e, HttpServletRequest request) {
           Map<String, String> errors = new HashMap<>();
           e.getBindingResult().getFieldErrors().forEach(error ->
               errors.put(error.getField(), error.getDefaultMessage())
           );
           
           ErrorResponse error = ErrorResponse.builder()
               .timestamp(LocalDateTime.now())
               .status(HttpStatus.BAD_REQUEST.value())
               .error("VALIDATION_ERROR")
               .message("Input validation failed")
               .validationErrors(errors)
               .path(request.getRequestURI())
               .build();
           return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
       }
       
       @ExceptionHandler(DataIntegrityViolationException.class)
       public ResponseEntity<ErrorResponse> handleDataIntegrityViolation(
               DataIntegrityViolationException e, HttpServletRequest request) {
           String message = "Data integrity constraint violation: " + e.getMostSpecificCause().getMessage();
           ErrorResponse error = ErrorResponse.builder()
               .timestamp(LocalDateTime.now())
               .status(HttpStatus.CONFLICT.value())
               .error("CONFLICT")
               .message(message)
               .path(request.getRequestURI())
               .build();
           return ResponseEntity.status(HttpStatus.CONFLICT).body(error);
       }
       
       @ExceptionHandler(Exception.class)
       public ResponseEntity<ErrorResponse> handleGenericException(
               Exception e, HttpServletRequest request) {
           log.error("Unexpected error", e);
           ErrorResponse error = ErrorResponse.builder()
               .timestamp(LocalDateTime.now())
               .status(HttpStatus.INTERNAL_SERVER_ERROR.value())
               .error("INTERNAL_SERVER_ERROR")
               .message("An unexpected error occurred")
               .path(request.getRequestURI())
               .build();
           return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
       }
   }
   ```

2. Create `ErrorResponse` DTO:
   ```java
   @Data
   @Builder
   public class ErrorResponse {
       private LocalDateTime timestamp;
       private int status;
       private String error;
       private String message;
       private String path;
       private Map<String, String> validationErrors;
   }
   ```

**Deliverable**: Global exception handling with structured error responses

---

## Phase 4: Service Layer & Business Logic

### 4.1 Customer Service

**Tasks**:

1. Create `CustomerService` with business logic:
   ```java
   @Service
   @Slf4j
   @Transactional
   public class CustomerService {
       
       private final CustomerRepository customerRepository;
       private final APIOperationLogService operationLogService;
       private final ModelMapper modelMapper;
       
       public CustomerService(CustomerRepository customerRepository, 
                             APIOperationLogService operationLogService,
                             ModelMapper modelMapper) {
           this.customerRepository = customerRepository;
           this.operationLogService = operationLogService;
           this.modelMapper = modelMapper;
       }
       
       public CustomerResponse createCustomer(CustomerCreateRequest request) {
           log.info("Creating new customer with email: {}", request.getEmail());
           
           // Validate uniqueness
           if (customerRepository.findByEmail(request.getEmail()).isPresent()) {
               throw new IllegalArgumentException("Email already exists");
           }
           
           if (customerRepository.findByPhone(request.getPhone()).isPresent()) {
               throw new IllegalArgumentException("Phone number already exists");
           }
           
           // Create and save customer
           Customer customer = Customer.builder()
               .firstName(request.getFirstName())
               .lastName(request.getLastName())
               .email(request.getEmail().toLowerCase())
               .phone(request.getPhone())
               .address(request.getAddress())
               .city(request.getCity())
               .state(request.getState())
               .zip(request.getZip())
               .country(request.getCountry())
               .dateOfBirth(request.getDateOfBirth())
               .accountType(request.getAccountType())
               .preferredLanguage(request.getPreferredLanguage())
               .timezone(request.getTimezone())
               .metadata(request.getMetadata())
               .status(CustomerStatus.ACTIVE)
               .customerTier(CustomerTier.BASIC)
               .loyaltyPoints(0)
               .build();
           
           Customer savedCustomer = customerRepository.save(customer);
           
           // Log operation
           operationLogService.logOperation(savedCustomer.getId(), OperationType.CREATE);
           
           log.info("Customer created successfully with ID: {}", savedCustomer.getId());
           return mapToResponse(savedCustomer);
       }
       
       @Transactional(readOnly = true)
       public CustomerResponse getCustomer(UUID id) {
           log.info("Retrieving customer with ID: {}", id);
           
           Customer customer = customerRepository.findById(id)
               .orElseThrow(() -> new EntityNotFoundException("Customer not found with id: " + id));
           
           operationLogService.logOperation(id, OperationType.READ);
           
           return mapToResponse(customer);
       }
       
       public CustomerResponse updateCustomer(UUID id, CustomerUpdateRequest request) {
           log.info("Updating customer with ID: {}", id);
           
           Customer customer = customerRepository.findById(id)
               .orElseThrow(() -> new EntityNotFoundException("Customer not found with id: " + id));
           
           // Update only provided fields
           if (request.getFirstName() != null) {
               customer.setFirstName(request.getFirstName());
           }
           if (request.getLastName() != null) {
               customer.setLastName(request.getLastName());
           }
           if (request.getEmail() != null) {
               customer.setEmail(request.getEmail().toLowerCase());
           }
           // ... continue for other fields
           
           Customer updated = customerRepository.save(customer);
           operationLogService.logOperation(id, OperationType.UPDATE);
           
           log.info("Customer updated successfully");
           return mapToResponse(updated);
       }
       
       public void deleteCustomer(UUID id) {
           log.info("Deleting customer with ID: {}", id);
           
           if (!customerRepository.existsById(id)) {
               throw new EntityNotFoundException("Customer not found with id: " + id);
           }
           
           customerRepository.deleteById(id);
           operationLogService.logOperation(id, OperationType.DELETE);
           
           log.info("Customer deleted successfully");
       }
       
       @Transactional(readOnly = true)
       public Page<CustomerResponse> listCustomers(int page, int size) {
           log.info("Listing customers with page: {}, size: {}", page, size);
           
           if (page < 0 || size < 1 || size > 1000) {
               throw new IllegalArgumentException(
                   "Invalid pagination parameters: page must be >= 0, size must be between 1 and 1000"
               );
           }
           
           Page<Customer> customers = customerRepository.findAll(
               PageRequest.of(page, size, Sort.by("registrationDate").descending())
           );
           
           operationLogService.logOperation(null, OperationType.LIST);
           
           return customers.map(this::mapToResponse);
       }
       
       private CustomerResponse mapToResponse(Customer customer) {
           return modelMapper.map(customer, CustomerResponse.class);
       }
   }
   ```

2. Configure ModelMapper bean in configuration class:
   ```java
   @Configuration
   public class MapperConfig {
       @Bean
       public ModelMapper modelMapper() {
           return new ModelMapper();
       }
   }
   ```

**Deliverable**: Service layer with all business logic and validation

---

### 4.2 API Operation Log Service

**Tasks**:

1. Create `APIOperationLogService`:
   ```java
   @Service
   @Slf4j
   public class APIOperationLogService {
       
       private final APIOperationLogRepository logRepository;
       private final ClaudeTokenService claudeTokenService;  // Phase 6
       
       public void logOperation(UUID customerId, OperationType operationType) {
           logOperation(customerId, operationType, null, null);
       }
       
       public void logOperation(UUID customerId, OperationType operationType, 
                               String endpoint, Integer httpStatusCode) {
           try {
               Integer tokensConsumed = claudeTokenService.estimateTokensForOperation(operationType);
               BigDecimal estimatedCost = claudeTokenService.estimateCostForTokens(tokensConsumed);
               
               APIOperationLog log = APIOperationLog.builder()
                   .customer(customerId != null ? new Customer() { { setId(customerId); } } : null)
                   .operationType(operationType)
                   .tokenConsumed(tokensConsumed)
                   .estimatedCost(estimatedCost)
                   .endpoint(endpoint)
                   .httpStatusCode(httpStatusCode)
                   .build();
               
               logRepository.save(log);
               log.info("Operation logged: {} with {} tokens", operationType, tokensConsumed);
               
           } catch (Exception e) {
               log.warn("Failed to log operation", e);
               // Don't fail the API call if logging fails
           }
       }
       
       @Transactional(readOnly = true)
       public List<APIOperationLog> getCustomerOperations(UUID customerId) {
           return logRepository.findByCustomerId(customerId);
       }
       
       @Transactional(readOnly = true)
       public Page<APIOperationLog> getCustomerOperationsPaged(UUID customerId, Pageable pageable) {
           return logRepository.findByCustomerId(customerId, pageable);
       }
   }
   ```

**Deliverable**: Operation logging service

---

## Phase 5: Authentication & Security

### 5.1 Bearer Token Filter Implementation

**Tasks**:

1. Implement `BearerTokenAuthenticationFilter`:
   ```java
   @Component
   @Slf4j
   public class BearerTokenAuthenticationFilter extends OncePerRequestFilter {
       
       private final BearerTokenValidator tokenValidator;
       
       public BearerTokenAuthenticationFilter(BearerTokenValidator tokenValidator) {
           this.tokenValidator = tokenValidator;
       }
       
       @Override
       protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                      FilterChain filterChain) throws ServletException, IOException {
           
           String authHeader = request.getHeader("Authorization");
           
           if (authHeader != null && authHeader.startsWith("Bearer ")) {
               String token = authHeader.substring(7);
               
               try {
                   if (tokenValidator.validateToken(token)) {
                       BearerTokenAuthentication auth = new BearerTokenAuthentication(token);
                       SecurityContextHolder.getContext().setAuthentication(auth);
                       log.debug("Bearer token validated successfully");
                   } else {
                       log.warn("Invalid bearer token");
                       sendUnauthorizedError(response, "Invalid token");
                       return;
                   }
               } catch (Exception e) {
                   log.error("Token validation error", e);
                   sendUnauthorizedError(response, "Token validation failed");
                   return;
               }
           }
           
           filterChain.doFilter(request, response);
       }
       
       private void sendUnauthorizedError(HttpServletResponse response, String message) 
               throws IOException {
           response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
           response.setContentType("application/json");
           response.getWriter().write("{\"error\": \"" + message + "\"}");
       }
       
       @Override
       protected boolean shouldNotFilter(HttpServletRequest request) throws ServletException {
           String path = request.getRequestURI();
           return path.startsWith("/v3/api-docs") || 
                  path.startsWith("/swagger-ui") ||
                  path.equals("/actuator/health");
       }
   }
   ```

2. Implement `BearerTokenValidator`:
   ```java
   @Component
   @Slf4j
   public class BearerTokenValidator {
       
       @Value("${security.bearer.token.secret:your-secret-key}")
       private String tokenSecret;
       
       @Value("${security.bearer.token.expiration:86400}") // 24 hours default
       private long tokenExpiration;
       
       public boolean validateToken(String token) {
           try {
               if (token == null || token.isEmpty()) {
                   return false;
               }
               
               // Validate token format (simple implementation)
               // In production, validate JWT signature and expiration
               if (isTokenExpired(token)) {
                   return false;
               }
               
               return true;
               
           } catch (Exception e) {
               log.error("Token validation failed", e);
               return false;
           }
       }
       
       private boolean isTokenExpired(String token) {
           // Implement JWT expiration check
           // Placeholder for now
           return false;
       }
   }
   ```

3. Create `BearerTokenAuthentication` class:
   ```java
   public class BearerTokenAuthentication extends AbstractAuthenticationToken {
       private final String token;
       
       public BearerTokenAuthentication(String token) {
           super(Collections.emptyList());
           this.token = token;
           setAuthenticated(true);
       }
       
       @Override
       public Object getCredentials() {
           return token;
       }
       
       @Override
       public Object getPrincipal() {
           return token;
       }
   }
   ```

**Deliverable**: Complete bearer token authentication filter

---

### 5.2 Security Testing

**Tasks**:
- Unit tests for token validation
- Integration tests verifying endpoints require authentication
- Tests for invalid/expired tokens
- Tests for missing authentication headers

**Deliverable**: Security-related test cases

---

## Phase 6: API Documentation

### 6.1 OpenAPI Annotations & Swagger UI

**Tasks**:

1. Add comprehensive OpenAPI annotations to controller endpoints (already partially done in Phase 3)

2. Create API documentation class with additional configurations:
   ```java
   @Configuration
   public class ApiDocumentationConfig {
       
       @Bean
       public OpenAPI customOpenAPI() {
           return new OpenAPI()
               .info(new Info()
                   .title("Customer Management Microservice")
                   .version("1.0.0")
                   .description("REST API for managing customer information with authentication")
                   .termsOfService("https://yourcompany.com/terms")
                   .contact(new Contact()
                       .name("API Support")
                       .url("https://yourcompany.com/support")
                       .email("api-support@yourcompany.com"))
                   .license(new License()
                       .name("Apache 2.0")
                       .url("https://www.apache.org/licenses/LICENSE-2.0.html")))
               .addServersItem(new Server()
                   .url("https://api.yourcompany.com")
                   .description("Production Server"))
               .addServersItem(new Server()
                   .url("http://localhost:8080")
                   .description("Development Server"))
               .addSecurityItem(new SecurityRequirement().addList("Bearer Token"))
               .components(new Components()
                   .addSecuritySchemes("Bearer Token",
                       new SecurityScheme()
                           .type(SecurityScheme.Type.HTTP)
                           .scheme("bearer")
                           .bearerFormat("JWT")
                           .description("Enter your JWT token")));
       }
   }
   ```

3. Configure Swagger UI properties for better visualization:
   ```yaml
   springdoc:
     api-docs:
       path: /v3/api-docs
       groups:
         enabled: true
     swagger-ui:
       path: /swagger-ui.html
       enabled: true
       operations-sorter: method
       tags-sorter: alpha
       try-it-out-enabled: true
       display-operation-id: true
       persist-authorization: true
   ```

4. Generate OpenAPI YAML/JSON export capability:
   - Endpoint to download OpenAPI spec
   - Integration with documentation generation tools

**Deliverable**: Full OpenAPI 3.0 documentation with Swagger UI

---

### 6.2 API Documentation Guide

**Tasks**:

1. Create `README.md` with:
   - Service overview and architecture
   - Quick start guide
   - Authentication setup
   - Example API calls (cURL, Postman)
   - Error code reference
   - Rate limiting (if applicable)

2. Create `API_GUIDE.md` with:
   - Detailed endpoint documentation
   - Request/response examples
   - Pagination examples
   - Error handling guide
   - Authentication examples

**Deliverable**: Comprehensive API documentation

---

## Phase 7: Token & Cost Estimation

### 7.1 Claude API Integration

**Tasks**:

1. Create `ClaudeTokenService` for token counting and cost estimation:
   ```java
   @Service
   @Slf4j
   public class ClaudeTokenService {
       
       @Value("${claude.api.key}")
       private String claudeApiKey;
       
       @Value("${claude.model:claude-3-5-sonnet-20241022}")
       private String modelId;
       
       private static final Map<OperationType, Integer> BASE_TOKENS = Map.of(
           OperationType.CREATE, 150,
           OperationType.READ, 50,
           OperationType.UPDATE, 100,
           OperationType.DELETE, 50,
           OperationType.LIST, 75
       );
       
       private static final Map<String, Double> PRICING = Map.of(
           "input", 0.003,   // per 1K tokens
           "output", 0.015   // per 1K tokens
       );
       
       public Integer estimateTokensForOperation(OperationType operationType) {
           return BASE_TOKENS.getOrDefault(operationType, 50);
       }
       
       public BigDecimal estimateCostForTokens(Integer tokens) {
           if (tokens == null || tokens == 0) return BigDecimal.ZERO;
           
           // Estimate cost based on input tokens
           // Claude pricing: $3 per 1M input tokens = $0.003 per 1K tokens
           double costPerToken = 0.000003; // $3 per million tokens
           BigDecimal cost = BigDecimal.valueOf(tokens * costPerToken);
           
           return cost.setScale(6, RoundingMode.HALF_UP);
       }
       
       @Transactional(readOnly = true)
       public CostEstimationReport generateCostReport(UUID customerId, LocalDateTime start, 
                                                      LocalDateTime end) {
           log.info("Generating cost report for customer: {} from {} to {}", 
               customerId, start, end);
           
           APIOperationLogRepository logRepository = null; // Inject this
           List<APIOperationLog> logs = logRepository.findByOperationTypeAndTimestampBetween(
               null, start, end
           );
           
           Map<OperationType, Integer> tokensByType = new HashMap<>();
           Map<OperationType, BigDecimal> costByType = new HashMap<>();
           Integer totalTokens = 0;
           BigDecimal totalCost = BigDecimal.ZERO;
           
           for (APIOperationLog log : logs) {
               OperationType type = log.getOperationType();
               Integer tokens = log.getTokenConsumed();
               BigDecimal cost = log.getEstimatedCost();
               
               tokensByType.put(type, tokensByType.getOrDefault(type, 0) + tokens);
               costByType.put(type, costByType.getOrDefault(type, BigDecimal.ZERO).add(cost));
               totalTokens += tokens;
               totalCost = totalCost.add(cost);
           }
           
           return CostEstimationReport.builder()
               .customerId(customerId)
               .startDate(start)
               .endDate(end)
               .totalOperations(logs.size())
               .totalTokensConsumed(totalTokens)
               .totalEstimatedCost(totalCost)
               .tokensByOperationType(tokensByType)
               .costByOperationType(costByType)
               .reportGeneratedAt(LocalDateTime.now())
               .build();
       }
   }
   ```

2. Create `CostEstimationReport` DTO:
   ```java
   @Data
   @Builder
   public class CostEstimationReport {
       private UUID customerId;
       private LocalDateTime startDate;
       private LocalDateTime endDate;
       private Integer totalOperations;
       private Integer totalTokensConsumed;
       private BigDecimal totalEstimatedCost;
       private Map<OperationType, Integer> tokensByOperationType;
       private Map<OperationType, BigDecimal> costByOperationType;
       private LocalDateTime reportGeneratedAt;
   }
   ```

3. Create analytics controller endpoint:
   ```java
   @RestController
   @RequestMapping("/analytics")
   public class AnalyticsController {
       
       @GetMapping("/cost-report")
       @Operation(summary = "Get cost estimation report")
       public ResponseEntity<CostEstimationReport> getCostReport(
               @RequestParam UUID customerId,
               @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime start,
               @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime end) {
           
           CostEstimationReport report = claudeTokenService.generateCostReport(
               customerId, start, end
           );
           
           return ResponseEntity.ok(report);
       }
   }
   ```

**Deliverable**: Claude API integration with token counting and cost estimation

---

### 7.2 Cost Estimation Configuration

**Tasks**:

1. Add Claude API configuration to `application.yml`:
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

2. Environment variable setup documentation:
   - Document how to set `CLAUDE_API_KEY`
   - Document API rate limits and quotas

**Deliverable**: Cost estimation configuration and setup

---

## Phase 8: Comprehensive Testing

### 8.1 Unit Tests

**Tasks**:

1. Create `CustomerServiceTest`:
   - Test customer creation with valid data
   - Test creation with missing required fields
   - Test creation with duplicate email/phone
   - Test customer retrieval by ID
   - Test customer update with partial data
   - Test immutable fields preservation
   - Test customer deletion
   - Test list pagination with various parameters

2. Create `BearerTokenValidatorTest`:
   - Test token validation with valid token
   - Test validation with expired token
   - Test validation with invalid format
   - Test validation with null/empty token

3. Create `APIOperationLogServiceTest`:
   - Test operation logging
   - Test token estimation
   - Test cost calculation
   - Test report generation

**Target Coverage**: 80%+ on service layer

---

### 8.2 Integration Tests

**Tasks**:

1. Create `CustomerControllerIntegrationTest` using `@SpringBootTest`:
   - POST /customers with valid data → HTTP 201
   - POST /customers without auth → HTTP 401
   - GET /customers/{id} → HTTP 200 with full data
   - GET /customers/{id} non-existent → HTTP 404
   - PUT /customers/{id} → HTTP 200 with updated data
   - PUT /customers/{id} non-existent → HTTP 404
   - DELETE /customers/{id} → HTTP 204
   - DELETE /customers/{id} non-existent → HTTP 404
   - GET /customers with pagination → HTTP 200 with page metadata
   - GET /customers with invalid pagination → HTTP 400

2. Create `SecurityIntegrationTest`:
   - Endpoints blocked without Bearer Token
   - Endpoints accessible with valid Bearer Token
   - Error responses for missing/invalid tokens

3. Create `OpenAPIIntegrationTest`:
   - Verify OpenAPI spec is accessible
   - Verify Swagger UI is accessible
   - Validate OpenAPI schema completeness

**Test Database**: Use embedded H2 or testcontainers for PostgreSQL

---

### 8.3 Test Fixtures & Data Factory

**Tasks**:

1. Create `CustomerTestFactory`:
   ```java
   public class CustomerTestFactory {
       
       public static Customer buildValidCustomer() {
           return Customer.builder()
               .firstName("John")
               .lastName("Doe")
               .email("john.doe@example.com")
               .phone("1234567890")
               .accountType(AccountType.PERSONAL)
               // ... other fields
               .build();
       }
       
       public static CustomerCreateRequest buildValidCreateRequest() {
           return new CustomerCreateRequest();
           // ... populate with test data
       }
   }
   ```

2. Create `@DataBuilder` annotation for fluent test data creation:
   ```java
   @Target(ElementType.TYPE)
   @Retention(RetentionPolicy.RUNTIME)
   public @interface TestDataBuilder {
       // Annotation for builder methods
   }
   ```

**Deliverable**: Test fixtures and data factories

---

### 8.4 PIT Mutation Testing

**Tasks**:

1. Configure PIT Maven plugin in `pom.xml`:
   ```xml
   <plugin>
       <groupId>org.pitest</groupId>
       <artifactId>pitest-maven</artifactId>
       <version>1.14.2</version>
       <configuration>
           <targetClasses>
               <param>com.example.service.*</param>
           </targetClasses>
           <targetTests>
               <param>com.example.service.*Test</param>
           </targetTests>
           <mutators>
               <mutator>STRONGER</mutator>
           </mutators>
       </configuration>
   </plugin>
   ```

2. Run mutation tests and aim for 70%+ mutation score on critical business logic

3. Create mutation test report generation

**Deliverable**: PIT configuration with mutation testing

---

### 8.5 Test Report Generation

**Tasks**:

1. Configure JaCoCo Maven plugin for coverage reports:
   ```xml
   <plugin>
       <groupId>org.jacoco</groupId>
       <artifactId>jacoco-maven-plugin</artifactId>
       <version>0.8.11</version>
       <executions>
           <execution>
               <goals>
                   <goal>prepare-agent</goal>
               </goals>
           </execution>
           <execution>
               <id>report</id>
               <phase>test</phase>
               <goals>
                   <goal>report</goal>
               </goals>
           </execution>
       </executions>
   </plugin>
   ```

2. Generate and publish test coverage reports:
   - JaCoCo HTML reports
   - PIT mutation test reports
   - Surefire test execution reports

3. Add CI/CD integration for automated report generation

**Deliverable**: Automated test report generation

---

## Implementation Execution Guide

### Build & Run Commands

```bash
# Clean build
mvn clean install

# Run tests
mvn test

# Run integration tests
mvn verify

# Generate coverage report
mvn jacoco:report

# Generate mutation tests
mvn org.pitest:pitest-maven:mutationCoverage

# Run application
mvn spring-boot:run

# Package for deployment
mvn clean package -DskipTests
```

### Development Environment Setup

1. **Local Database**:
   ```bash
   # Use Docker for PostgreSQL
   docker run --name customer-mgmt-postgres \
     -e POSTGRES_DB=customer_mgmt_db \
     -e POSTGRES_USER=dev \
     -e POSTGRES_PASSWORD=dev_password \
     -p 5432:5432 \
     postgres:15
   ```

2. **Environment Variables** (.env or IDE configuration):
   ```
   DB_USERNAME=dev
   DB_PASSWORD=dev_password
   CLAUDE_API_KEY=your_claude_api_key
   BEARER_TOKEN_SECRET=your_secret_key
   ```

3. **IDE Configuration**:
   - Configure Spring Boot run configuration
   - Set up debugging
   - Configure code style and formatting

---

## Risk Mitigation & Contingencies

| Risk | Impact | Mitigation |
|------|--------|-----------|
| Database connection issues | High | Implement connection pooling, retry logic, health checks |
| Bearer token validation complexity | Medium | Start with simple token format, add JWT later |
| Claude API rate limits | Medium | Implement token estimation without API calls, batch operations |
| Test coverage gaps | Medium | Pair programming for critical paths, code review before merge |
| Performance degradation | Medium | Database indexing on email/status, pagination limits, caching |
| Security vulnerabilities | High | Security code review, OWASP Top 10 validation, dependency scanning |

---

## Success Metrics & Acceptance Criteria

1. **Functionality**: All 7 user stories pass acceptance scenarios
2. **Code Quality**: 80%+ code coverage, 70%+ mutation score
3. **Security**: No vulnerabilities in OWASP Top 10, all endpoints require authentication
4. **Performance**: P95 response time < 500ms for all operations
5. **Documentation**: Complete OpenAPI 3.0 spec, developer guide, deployment guide
6. **Testing**: All integration and unit tests passing, test reports generated

---

## Timeline Estimate

- **Phase 1** (Project Setup): 2-3 days
- **Phase 2** (Entity & Repository): 2-3 days
- **Phase 3** (REST API): 3-4 days
- **Phase 4** (Service Logic): 3-4 days
- **Phase 5** (Authentication): 2-3 days
- **Phase 6** (Documentation): 2-3 days
- **Phase 7** (Token/Cost): 2-3 days
- **Phase 8** (Testing): 5-7 days
- **Buffer & Refinement**: 3-5 days

**Total**: 4-6 weeks with 2-3 developers

---

## Dependencies & Prerequisites

- Java 17 LTS or later
- Maven 3.8.1+
- PostgreSQL 13+
- Docker (optional, for containerization)
- Spring Boot 3.x
- Claude API account with valid credentials
- Bearer token generation/validation mechanism (internal or third-party)

---

## Next Steps

1. Create project repository and branch
2. Set up development environment
3. Begin Phase 1 implementation
4. Establish daily standups and code review process
5. Configure CI/CD pipeline for automated testing
6. Document any deviations from this plan
7. Track progress and adjust timeline as needed

