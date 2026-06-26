# Customer Management Microservice - Workflow Documentation

## Service Architecture Overview

This is a **Spring Boot REST microservice** for managing customer data with built-in security, cost tracking, and API documentation.

---

## Workflow Layers

### 1. Request Entry Point (Controller Layer)

**File**: `src/main/java/com/customerservice/controller/CustomerController.java`

The controller receives HTTP requests at `/api/v1/customers`:

- **POST** `/api/v1/customers` - Create a new customer
- **GET** `/api/v1/customers/{id}` - Retrieve a specific customer
- **GET** `/api/v1/customers` - List all customers with pagination
- **PUT** `/api/v1/customers/{id}` - Update an existing customer
- **DELETE** `/api/v1/customers/{id}` - Remove a customer

All endpoints require **Bearer Token authentication** (JWT).

---

### 2. Security Layer

**File**: `src/main/java/com/customerservice/config/SecurityConfig.java`

Security configuration handles:

- **Bearer Token Validation**: Custom filter validates JWT tokens before request reaches the controller
- **CORS Configuration**: Allows cross-origin requests from all origins
- **Session Management**: Stateless (no sessions stored server-side) using `SessionCreationPolicy.STATELESS`
- **Public Endpoints**: Swagger docs, API documentation, and health checks bypass authentication
- **Authentication Filter**: `BearerTokenAuthenticationFilter` intercepts requests and validates tokens via `BearerTokenValidator`

---

### 3. Business Logic Layer (Services)

#### **CustomerService** - Core CRUD Operations

**File**: `src/main/java/com/customerservice/service/CustomerService.java`

Core service methods:

1. **`createCustomer(CustomerRequest request)`**
   - Validates email/phone uniqueness against database
   - Throws `DuplicateResourceException` if email or phone already exists
   - Builds `Customer` entity from request payload
   - Saves to database via `CustomerRepository`
   - Calls `CostEstimationService.logOperation("CREATE", ...)`
   - Returns `CustomerResponse` with generated ID and metadata

2. **`getCustomer(Long id)`**
   - Fetches customer by ID
   - Throws `ResourceNotFoundException` if not found
   - Logs operation for cost tracking
   - Returns `CustomerResponse`

3. **`updateCustomer(Long id, CustomerRequest request)`**
   - Retrieves existing customer or throws `ResourceNotFoundException`
   - Validates email/phone uniqueness for new values
   - Selectively updates all provided fields
   - Preserves immutable fields (ID, registration date)
   - Automatically updates `lastModifiedDate`
   - Saves and logs operation

4. **`deleteCustomer(Long id)`**
   - Performs soft delete (marks status as `DELETED`)
   - Data remains in database for audit/compliance
   - Logs operation

5. **`getCustomers(Pageable pageable)`**
   - Retrieves paginated list of ACTIVE customers only
   - Supports page number and page size parameters
   - Returns `Page<CustomerResponse>`

#### **CostEstimationService** - AI Token Tracking

**File**: `src/main/java/com/customerservice/service/CostEstimationService.java`

Cost estimation and logging:

1. **`logOperation(String operationType, Long customerId, CustomerRequest request)`**
   - Called after each customer operation
   - Estimates tokens consumed for the operation
   - Calculates estimated cost in USD
   - Saves `APIOperationLog` entry to database
   - Errors in logging are non-critical (don't propagate)

2. **`estimateCostForOperation(String operationType, CustomerRequest request)`**
   - Returns `CostEstimationResponse` with:
     - Operation type
     - Estimated tokens consumed
     - Estimated cost in USD
     - Cost per 1M tokens
     - Operation-specific details

3. **`estimateTokensForOperation(String operationType, CustomerRequest request)`**
   - Token estimation by operation type:
     - `CREATE`: ~450 tokens (request + response + overhead)
     - `READ`: ~300 tokens
     - `UPDATE`: ~450 tokens
     - `DELETE`: ~200 tokens
     - `LIST`: ~600 tokens (bulk response)
   - Based on Claude 3.5 Sonnet pricing: $3 per 1M input tokens

---

### 4. Data Layer (Repository & Database)

**Files**:
- `src/main/java/com/customerservice/entity/Customer.java`
- `src/main/java/com/customerservice/repository/CustomerRepository.java`
- `src/main/java/com/customerservice/entity/APIOperationLog.java`
- `src/main/java/com/customerservice/repository/APIOperationLogRepository.java`

Database entities:

- **Customer**: Stores customer data (name, email, phone, address, account type, loyalty points, etc.)
  - Auto-generated ID
  - Status: ACTIVE, INACTIVE, DELETED
  - Account Types: STANDARD, PREMIUM, ENTERPRISE
  - Timestamps: registrationDate, lastModifiedDate

- **APIOperationLog**: Tracks each operation for cost analysis
  - operationType (CREATE, READ, UPDATE, DELETE, LIST)
  - customerId
  - tokensConsumed
  - estimatedCost (USD)
  - responseTimeMs
  - additionalMetadata

---

## Request Flow Diagram

```
Client Request (with Bearer Token)
         ↓
SecurityConfig (Validates Token)
         ↓
BearerTokenAuthenticationFilter
         ↓
CustomerController (HTTP Endpoint Mapping)
         ↓
CustomerService (Business Logic)
  ├─ Validate Constraints
  ├─ Database Operations
  └─ Call CostEstimationService
         ↓
CostEstimationService (Cost Tracking)
  ├─ Estimate Tokens
  ├─ Calculate Cost
  └─ Log to Database
         ↓
Return Response to Client
```

---

## Detailed Operation Flows

### Flow 1: Create Customer

```
POST /api/v1/customers + Bearer Token
  ↓
CustomerController.createCustomer()
  ↓
CustomerService.createCustomer(request)
  ├─ Check: Email not duplicate
  ├─ Check: Phone not duplicate
  ├─ Create Customer entity
  ├─ Save to database
  ├─ Log operation (CREATE)
  └─ Map to CustomerResponse
  ↓
Return 201 CREATED + CustomerResponse
```

### Flow 2: Retrieve Customer

```
GET /api/v1/customers/{id} + Bearer Token
  ↓
CustomerController.getCustomer(id)
  ↓
CustomerService.getCustomer(id)
  ├─ Query database by ID
  ├─ Throw 404 if not found
  ├─ Log operation (READ)
  └─ Map to CustomerResponse
  ↓
Return 200 OK + CustomerResponse
```

### Flow 3: Update Customer

```
PUT /api/v1/customers/{id} + Bearer Token + Request Body
  ↓
CustomerController.updateCustomer(id, request)
  ↓
CustomerService.updateCustomer(id, request)
  ├─ Fetch customer or throw 404
  ├─ Check: New email not duplicate
  ├─ Check: New phone not duplicate
  ├─ Update all provided fields
  ├─ Update lastModifiedDate
  ├─ Save to database
  ├─ Log operation (UPDATE)
  └─ Map to CustomerResponse
  ↓
Return 200 OK + Updated CustomerResponse
```

### Flow 4: Delete Customer

```
DELETE /api/v1/customers/{id} + Bearer Token
  ↓
CustomerController.deleteCustomer(id)
  ↓
CustomerService.deleteCustomer(id)
  ├─ Fetch customer or throw 404
  ├─ Set status = DELETED (soft delete)
  ├─ Save to database
  ├─ Log operation (DELETE)
  └─ Return success
  ↓
Return 204 NO CONTENT
```

### Flow 5: List Customers with Pagination

```
GET /api/v1/customers?page=0&size=20 + Bearer Token
  ↓
CustomerController.listCustomers(pageable)
  ↓
CustomerService.getCustomers(pageable)
  ├─ Query database with pagination
  ├─ Filter: Status = ACTIVE only
  └─ Map to Page<CustomerResponse>
  ↓
Return 200 OK + Paginated Response
  {
    "content": [...],
    "totalElements": N,
    "totalPages": M,
    "currentPage": 0,
    "pageSize": 20
  }
```

---

## Key Features

✅ **RESTful CRUD Operations** - Full customer lifecycle management  
✅ **JWT Bearer Authentication** - Secure token-based access  
✅ **Data Validation** - Required fields, email/phone uniqueness  
✅ **Pagination Support** - Efficient bulk operations  
✅ **Cost Tracking** - AI token usage & estimated cost per operation  
✅ **Soft Deletes** - Keeps data history intact for audits  
✅ **Swagger/OpenAPI** - Auto-generated API documentation  
✅ **Transaction Management** - Atomic operations with `@Transactional`  
✅ **Error Handling** - Custom exceptions (DuplicateResourceException, ResourceNotFoundException)  
✅ **Logging** - Detailed operation tracking via SLF4J  
✅ **CORS Support** - Cross-origin requests enabled  

---

## Error Handling

### HTTP Status Codes

| Code | Scenario | Example |
|------|----------|---------|
| 201 | Customer created successfully | POST /customers |
| 200 | Successful retrieval/update | GET /customers/{id}, PUT /customers/{id} |
| 204 | Successful deletion | DELETE /customers/{id} |
| 400 | Validation error (missing fields, invalid format) | POST with invalid data |
| 401 | Missing or invalid Bearer token | Missing Authorization header |
| 404 | Customer not found | GET /customers/999 |
| 409 | Duplicate email or phone | POST with existing email |

### Custom Exceptions

- **`DuplicateResourceException`**: Thrown when email/phone already exists
- **`ResourceNotFoundException`**: Thrown when customer ID not found

---

## Security & Performance Considerations

1. **Stateless Architecture**: No session state = better scalability
2. **Bearer Tokens**: JWT validation on each request
3. **Soft Deletes**: Maintains data audit trail
4. **Transactional Operations**: Ensures data consistency
5. **Pagination**: Prevents loading entire dataset into memory
6. **Read-Only Transactions**: Optimizes retrieval operations
7. **Cost Tracking**: Monitors AI-related operations for billing/analytics

---

## Technology Stack

- **Framework**: Spring Boot 3.x
- **Database**: H2 (default), configurable to any JPA-supported DB
- **Authentication**: Custom Bearer Token validation
- **API Documentation**: Springdoc OpenAPI (Swagger 3.0)
- **Validation**: Jakarta Bean Validation
- **Logging**: SLF4J + Logback
- **ORM**: Spring Data JPA
- **Build**: Maven
- **Containerization**: Docker

---

## Configuration

**Application Properties** (`src/main/resources/application.properties`):

```properties
# Server
server.port=8080

# Database
spring.datasource.url=jdbc:h2:mem:testdb
spring.jpa.hibernate.ddl-auto=create-drop

# Logging
logging.level.com.customerservice=INFO

# Cost Estimation
app.cost-estimation.enable=true
```

---

## API Endpoints Summary

| Method | Endpoint | Purpose | Auth | Returns |
|--------|----------|---------|------|---------|
| POST | `/api/v1/customers` | Create customer | JWT | 201 + CustomerResponse |
| GET | `/api/v1/customers/{id}` | Get customer | JWT | 200 + CustomerResponse |
| GET | `/api/v1/customers` | List customers | JWT | 200 + Page<CustomerResponse> |
| PUT | `/api/v1/customers/{id}` | Update customer | JWT | 200 + CustomerResponse |
| DELETE | `/api/v1/customers/{id}` | Delete customer | JWT | 204 |
| GET | `/swagger-ui.html` | API docs | None | Swagger UI |

---

## Testing

Unit tests verify:
- Customer creation with validation
- Duplicate email/phone detection
- Customer retrieval and updates
- Bearer token validation
- Cost estimation accuracy
- Operation logging

Run tests: `mvn test`

---

## Deployment

See [DEPLOYMENT_GUIDE.md](./DEPLOYMENT_GUIDE.md) for containerization and deployment instructions.
