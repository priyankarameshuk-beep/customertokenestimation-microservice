# Customer Management Microservice - API Specification

## Overview

The Customer Management Microservice provides RESTful APIs for managing customer data with token and cost estimation capabilities. The service is built with Spring Boot 3.x and secured using Bearer Token authentication.

## Base URL

```
http://localhost:8080/api/v1
```

## Authentication

All endpoints (except `/health` and Swagger UI) require Bearer Token authentication.

**Header:** `Authorization: Bearer {token}`

**Default Token:** `secret-token-key` (for development/testing)

## API Endpoints

### 1. Create Customer

**Endpoint:** `POST /api/v1/customers`

**Authentication:** Required

**Description:** Create a new customer record

**Request Body:**
```json
{
  "firstName": "John",
  "lastName": "Doe",
  "email": "john.doe@example.com",
  "phone": "+1234567890",
  "streetAddress": "123 Main St",
  "city": "New York",
  "state": "NY",
  "zipCode": "10001",
  "country": "USA",
  "dateOfBirth": "1990-01-15",
  "accountType": "INDIVIDUAL",
  "status": "ACTIVE",
  "loyaltyPoints": 100,
  "preferredLanguage": "en",
  "timezone": "America/New_York",
  "metadata": "{}"
}
```

**Response (201 Created):**
```json
{
  "id": 1,
  "firstName": "John",
  "lastName": "Doe",
  "email": "john.doe@example.com",
  "phone": "+1234567890",
  "streetAddress": "123 Main St",
  "city": "New York",
  "state": "NY",
  "zipCode": "10001",
  "country": "USA",
  "dateOfBirth": "1990-01-15",
  "accountType": "INDIVIDUAL",
  "status": "ACTIVE",
  "loyaltyPoints": 100,
  "preferredLanguage": "en",
  "timezone": "America/New_York",
  "metadata": "{}",
  "createdAt": "2024-06-25T10:30:00",
  "updatedAt": "2024-06-25T10:30:00"
}
```

**Error Responses:**
- `400 Bad Request` - Validation failed
- `401 Unauthorized` - Invalid or missing token
- `409 Conflict` - Email or phone already exists

**Cost Estimation:**
- **Estimated Tokens:** 500-600 tokens
- **Estimated Cost:** £0.0012-0.0014 GBP

---

### 2. Get Customer

**Endpoint:** `GET /api/v1/customers/{id}`

**Authentication:** Required

**Description:** Retrieve a specific customer by ID

**Path Parameters:**
- `id` (Long, required): Customer ID

**Response (200 OK):**
```json
{
  "id": 1,
  "firstName": "John",
  "lastName": "Doe",
  ...
}
```

**Error Responses:**
- `401 Unauthorized` - Invalid token
- `404 Not Found` - Customer not found

**Cost Estimation:**
- **Estimated Tokens:** 300 tokens
- **Estimated Cost:** £0.0007 GBP

---

### 3. List Customers

**Endpoint:** `GET /api/v1/customers`

**Authentication:** Required

**Description:** List all customers with pagination

**Query Parameters:**
- `page` (Integer, default: 0): Page number (zero-indexed)
- `size` (Integer, default: 20): Records per page
- `sort` (String): Sort criteria (e.g., `createdAt,desc`)

**Response (200 OK):**
```json
{
  "content": [
    {
      "id": 1,
      "firstName": "John",
      ...
    }
  ],
  "pageable": {
    "pageNumber": 0,
    "pageSize": 20,
    "totalElements": 100,
    "totalPages": 5
  }
}
```

**Cost Estimation:**
- **Estimated Tokens:** 600 tokens
- **Estimated Cost:** £0.0014 GBP

---

### 4. Update Customer

**Endpoint:** `PUT /api/v1/customers/{id}`

**Authentication:** Required

**Description:** Update an existing customer

**Path Parameters:**
- `id` (Long, required): Customer ID

**Request Body:** Same as Create Customer

**Response (200 OK):** Updated customer object

**Error Responses:**
- `400 Bad Request` - Validation failed
- `401 Unauthorized` - Invalid token
- `404 Not Found` - Customer not found
- `409 Conflict` - Email or phone already exists

**Cost Estimation:**
- **Estimated Tokens:** 500-600 tokens
- **Estimated Cost:** £0.0012-0.0014 GBP

---

### 5. Delete Customer

**Endpoint:** `DELETE /api/v1/customers/{id}`

**Authentication:** Required

**Description:** Delete a customer (soft delete - marks as DELETED)

**Path Parameters:**
- `id` (Long, required): Customer ID

**Response (204 No Content):** Empty body

**Error Responses:**
- `401 Unauthorized` - Invalid token
- `404 Not Found` - Customer not found

**Cost Estimation:**
- **Estimated Tokens:** 200 tokens
- **Estimated Cost:** £0.0005 GBP

---

### 6. Estimate Create Cost

**Endpoint:** `GET /api/v1/customers/estimate/create`

**Authentication:** Required

**Description:** Estimate cost for creating a customer

**Query Parameters:** Same as Create Customer request fields

**Response (200 OK):**
```json
{
  "operationType": "CREATE",
  "tokensConsumed": 550,
  "estimatedCostGBP": "0.00130",
  "costPer1MTokens": "£3.00",
  "details": "Estimated based on customer attributes"
}
```

---

### 7. Estimate Update Cost

**Endpoint:** `POST /api/v1/customers/estimate/update`

**Authentication:** Required

**Description:** Estimate cost for updating a customer

**Request Body:** Customer data for estimation

**Response (200 OK):** Cost estimation response

---

### 8. Estimate Read Cost

**Endpoint:** `POST /api/v1/customers/estimate/read`

**Authentication:** Required

**Description:** Estimate cost for reading a customer

**Response (200 OK):** Cost estimation response

---

### 9. Estimate Delete Cost

**Endpoint:** `DELETE /api/v1/customers/estimate`

**Authentication:** Required

**Description:** Estimate cost for deleting a customer

**Response (200 OK):** Cost estimation response

---

### 10. Cost Summary

**Endpoint:** `GET /api/v1/customers/analytics/cost-summary`

**Authentication:** Required

**Description:** Get aggregated cost summary for the last 30 days

**Response (200 OK):**
```json
{
  "period": "Last 30 days",
  "totalOperations": 1000,
  "totalTokensConsumed": 500000,
  "totalEstimatedCostGBP": "1.19",
  "operationBreakdown": {
    "CREATE": 250,
    "READ": 500,
    "UPDATE": 200,
    "DELETE": 50
  }
}
```

---

### 11. Health Check

**Endpoint:** `GET /api/v1/customers/health`

**Authentication:** Not required

**Description:** Service health check

**Response (200 OK):**
```json
{
  "status": "UP"
}
```

---

## Cost Estimation Summary

### Per-Operation Costs (Claude API)

Based on Claude 3.5 Sonnet pricing (£3 per 1M input tokens):

| Operation | Estimated Tokens | Est. Cost (GBP) | Use Case |
|-----------|-----------------|-----------------|----------|
| CREATE | 500-600 | £0.0012-0.0014 | New customer record creation |
| READ | 300 | £0.0007 | Single customer retrieval |
| UPDATE | 500-600 | £0.0012-0.0014 | Customer data modification |
| DELETE | 200 | £0.0005 | Customer deletion/soft-delete |
| LIST (10 records) | 600 | £0.0014 | Pagination query |

### Volume Estimates

**For 1,000 operations/month:**
- CREATE (250): 150,000 tokens × £0.000002 = **£0.36**
- READ (500): 150,000 tokens × £0.000002 = **£0.36**
- UPDATE (200): 120,000 tokens × £0.000002 = **£0.29**
- DELETE (50): 10,000 tokens × £0.000002 = **£0.02**
- **Total Monthly Cost: ~£1.02**

**For 100,000 operations/month (scale):**
- **Total Monthly Cost: ~£102**

**For 1,000,000 operations/month (large-scale):**
- **Total Monthly Cost: ~£1,020**

---

## Data Models

### Customer

| Field | Type | Required | Constraints |
|-------|------|----------|-------------|
| id | Long | Auto-generated | Primary Key |
| firstName | String | Yes | 1-100 chars |
| lastName | String | Yes | 1-100 chars |
| email | String | Yes | Valid email, unique |
| phone | String | Yes | Valid format, unique |
| streetAddress | String | No | Max 255 chars |
| city | String | No | Max 100 chars |
| state | String | No | Max 100 chars |
| zipCode | String | No | 5-10 digits |
| country | String | No | Max 100 chars |
| dateOfBirth | Date | No | Past/present only |
| accountType | Enum | Yes | INDIVIDUAL, BUSINESS, PREMIUM |
| status | Enum | Yes | ACTIVE, INACTIVE, SUSPENDED, DELETED |
| loyaltyPoints | Integer | No | Min: 0 |
| preferredLanguage | String | No | Max 50 chars |
| timezone | String | No | Max 50 chars |
| metadata | JSON | No | Custom data |
| createdAt | DateTime | Auto | Read-only |
| updatedAt | DateTime | Auto | Read-only |

---

## Error Handling

All error responses follow this structure:

```json
{
  "status": 400,
  "message": "Error description",
  "error": "ERROR_TYPE",
  "timestamp": 1719338400000,
  "path": "/api/v1/customers",
  "details": "Additional error details"
}
```

**Common Error Types:**
- `VALIDATION_ERROR` - Input validation failed
- `NOT_FOUND` - Resource not found
- `CONFLICT` - Duplicate resource
- `FORBIDDEN` - Access denied
- `INTERNAL_ERROR` - Server error

---

## Swagger UI

Interactive API documentation available at:
```
http://localhost:8080/swagger-ui.html
```

OpenAPI JSON schema:
```
http://localhost:8080/v3/api-docs
```

---

## Rate Limiting & Performance

- **Response Time SLA:** < 500ms
- **Concurrent Requests:** Supports ~1,000 req/sec
- **Pagination:** Max 100 records per page
- **Token Validity:** For production, implement JWT with expiration

---

## Testing

Run tests with coverage:
```bash
mvn clean test
```

Run with mutation testing:
```bash
mvn org.pitest:pitest-maven:mutationCoverage
```

View coverage report:
```
target/site/jacoco/index.html
```

View mutation report:
```
target/pit-reports/index.html
```

---

## Development

### Run Locally
```bash
mvn spring-boot:run
```

### Build
```bash
mvn clean package
```

### Docker Build
```bash
docker build -t customer-microservice:1.0.0 .
docker run -p 8080:8080 customer-microservice:1.0.0
```

---

## Database Configuration

### PostgreSQL (freesqldatabase.com)
- Host: `sql.freedb.tech`
- Port: `5432`
- Database: `freedb_customerpods`
- Auto-initialization: Yes (Hibernate DDL)

### For Development/Testing (H2)
Uncomment H2 configuration in `application.properties`

---

## Notes

- All timestamps are in UTC/ISO 8601 format
- Bearer token validation is simple string comparison (use JWT for production)
- Cost estimation is based on Claude 3.5 Sonnet pricing model
- Database operations are soft-deleted when possible
- All endpoints implement pagination with sensible defaults
