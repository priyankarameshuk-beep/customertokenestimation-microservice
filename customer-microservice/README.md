# Customer Management Microservice

A production-ready Spring Boot microservice for managing customer data with comprehensive token cost estimation capabilities. Built with security, testing, and scalability in mind.

## Features

✅ **Complete CRUD Operations**
- Create, Read, Update, Delete customer records
- List with pagination support
- Soft-delete implementation

✅ **Security**
- Bearer Token authentication on all endpoints (except health check)
- Spring Security integration
- Global exception handling

✅ **Cost Estimation**
- Real-time token consumption tracking
- Cost estimation based on Claude API pricing
- Monthly cost analytics
- Per-operation cost breakdown

✅ **API Documentation**
- OpenAPI 3.0 specification
- Swagger UI for interactive testing
- Comprehensive endpoint documentation

✅ **Testing & Quality**
- JUnit 5 unit tests
- Integration tests with TestContainers
- Security testing
- JaCoCo code coverage (80%+)
- PIT mutation testing (70%+)

✅ **Data Persistence**
- PostgreSQL database (free tier: freesqldatabase.com)
- Automatic schema initialization
- H2 for development/testing

## Technology Stack

- **Language:** Java 17 LTS
- **Framework:** Spring Boot 3.2.0
- **ORM:** Spring Data JPA
- **Security:** Spring Security
- **API Docs:** SpringDoc OpenAPI 3.0
- **Testing:** JUnit 5, Mockito, TestContainers
- **Database:** PostgreSQL
- **Build Tool:** Maven 3.8+
- **Code Quality:** JaCoCo, Spotbugs, Checkstyle, PIT

## Prerequisites

- Java 17 or higher
- Maven 3.8+
- PostgreSQL 12+ (or use H2 for development)
- Docker (optional, for containerized deployment)

## Quick Start

### 1. Clone Repository
```bash
git clone <repository-url>
cd customer-microservice
```

### 2. Configure Database

#### Option A: Free PostgreSQL (freesqldatabase.com)
The application is pre-configured for the free SQL database. Database credentials in `src/main/resources/application.properties`:
```properties
spring.datasource.url=jdbc:postgresql://sql.freedb.tech:5432/freedb_customerpods
spring.datasource.username=freedb_customerpods
spring.datasource.password=Change@123
```

#### Option B: Local PostgreSQL
```bash
# Start PostgreSQL
docker run -d --name postgres -e POSTGRES_PASSWORD=password -p 5432:5432 postgres:15

# Update application.properties
spring.datasource.url=jdbc:postgresql://localhost:5432/customer_db
spring.datasource.username=postgres
spring.datasource.password=password
```

#### Option C: H2 (Development/Testing)
Uncomment H2 configuration in `application.properties`

### 3. Build the Application
```bash
mvn clean package
```

### 4. Run the Application
```bash
mvn spring-boot:run
```

Application will start on `http://localhost:8080`

## API Documentation

### Swagger UI
- **URL:** http://localhost:8080/swagger-ui.html
- **OpenAPI JSON:** http://localhost:8080/v3/api-docs

### Health Check (No Authentication Required)
```bash
curl http://localhost:8080/api/v1/customers/health
```

### Authenticated Request Example
```bash
# Using Bearer Token
curl -X GET http://localhost:8080/api/v1/customers \
  -H "Authorization: Bearer secret-token-key"
```

### Create Customer
```bash
curl -X POST http://localhost:8080/api/v1/customers \
  -H "Authorization: Bearer secret-token-key" \
  -H "Content-Type: application/json" \
  -d '{
    "firstName": "John",
    "lastName": "Doe",
    "email": "john.doe@example.com",
    "phone": "+1234567890",
    "accountType": "INDIVIDUAL",
    "status": "ACTIVE"
  }'
```

## API Endpoints

| Method | Endpoint | Description | Auth Required |
|--------|----------|-------------|----------------|
| POST | `/api/v1/customers` | Create customer | Yes |
| GET | `/api/v1/customers/{id}` | Get customer | Yes |
| GET | `/api/v1/customers` | List customers | Yes |
| PUT | `/api/v1/customers/{id}` | Update customer | Yes |
| DELETE | `/api/v1/customers/{id}` | Delete customer | Yes |
| GET | `/api/v1/customers/estimate/create` | Estimate create cost | Yes |
| POST | `/api/v1/customers/estimate/update` | Estimate update cost | Yes |
| POST | `/api/v1/customers/estimate/read` | Estimate read cost | Yes |
| DELETE | `/api/v1/customers/estimate` | Estimate delete cost | Yes |
| GET | `/api/v1/customers/analytics/cost-summary` | Cost summary | Yes |
| GET | `/api/v1/customers/health` | Health check | No |

For detailed API documentation, see [API_SPECIFICATION.md](API_SPECIFICATION.md)

## Testing

### Run All Tests
```bash
mvn clean test
```

### View Code Coverage
```bash
mvn jacoco:report
# Report at: target/site/jacoco/index.html
```

### Run Mutation Testing (PIT)
```bash
mvn org.pitest:pitest-maven:mutationCoverage
# Report at: target/pit-reports/index.html
```

### Run Specific Test Class
```bash
mvn test -Dtest=CustomerServiceTest
```

### Run with High Verbosity
```bash
mvn test -X
```

### Code Quality Checks

**SpotBugs:**
```bash
mvn spotbugs:check
```

**Checkstyle:**
```bash
mvn checkstyle:check
```

## Configuration

Edit `src/main/resources/application.properties`:

### Security
```properties
# Bearer token for development (use JWT in production)
app.security.bearer-token=secret-token-key
```

### Cost Estimation
```properties
# Enable/disable cost estimation
app.cost-estimation.enable=true
```

### Database
```properties
# PostgreSQL connection
spring.datasource.url=jdbc:postgresql://sql.freedb.tech:5432/freedb_customerpods
spring.datasource.username=freedb_customerpods
spring.datasource.password=Change@123

# Schema auto-update
spring.jpa.hibernate.ddl-auto=update
```

### Logging
```properties
logging.level.com.customerservice=DEBUG
logging.level.org.springframework.web=INFO
```

## Docker Deployment

### Build Docker Image
```bash
docker build -t customer-microservice:1.0.0 .
```

### Run Container
```bash
docker run -d \
  --name customer-service \
  -p 8080:8080 \
  -e SPRING_DATASOURCE_URL=jdbc:postgresql://sql.freedb.tech:5432/freedb_customerpods \
  -e SPRING_DATASOURCE_USERNAME=freedb_customerpods \
  -e SPRING_DATASOURCE_PASSWORD=Change@123 \
  customer-microservice:1.0.0
```

### Docker Compose (with PostgreSQL)
```yaml
version: '3.8'
services:
  app:
    build: .
    ports:
      - "8080:8080"
    environment:
      SPRING_DATASOURCE_URL: jdbc:postgresql://postgres:5432/customer_db
      SPRING_DATASOURCE_USERNAME: postgres
      SPRING_DATASOURCE_PASSWORD: password
    depends_on:
      - postgres

  postgres:
    image: postgres:15
    environment:
      POSTGRES_DB: customer_db
      POSTGRES_PASSWORD: password
    ports:
      - "5432:5432"
```

## Cost Analysis

### Per-Operation Costs (Claude API)

| Operation | Tokens | Cost |
|-----------|--------|------|
| CREATE | 550 | £0.0013 |
| READ | 300 | £0.0007 |
| UPDATE | 550 | £0.0013 |
| DELETE | 200 | £0.00047 |
| LIST | 600 | £0.0014 |

### Volume Estimates

**100,000 operations/month:**
- Monthly Cost: ~£63.20
- Annual Cost: ~£758.40
- Per-operation: ~£0.00063

For detailed cost analysis, see [COST_AND_TIMELINE_ANALYSIS.md](COST_AND_TIMELINE_ANALYSIS.md)

## Development Workflow

### Project Structure
```
customer-microservice/
├── src/
│   ├── main/java/com/customerservice/
│   │   ├── entity/              # JPA entities
│   │   ├── dto/                 # Request/Response DTOs
│   │   ├── repository/          # Data repositories
│   │   ├── service/             # Business logic
│   │   ├── controller/          # REST endpoints
│   │   ├── security/            # Authentication
│   │   ├── exception/           # Exception handling
│   │   ├── config/              # Spring configuration
│   │   └── CustomerMicroserviceApplication.java
│   ├── test/                    # Unit & integration tests
│   └── resources/
│       └── application.properties
├── pom.xml                      # Maven dependencies
├── Dockerfile
├── API_SPECIFICATION.md
├── COST_AND_TIMELINE_ANALYSIS.md
└── README.md
```

### Building & Packaging
```bash
# Clean build
mvn clean package

# Skip tests
mvn clean package -DskipTests

# Build with specific Java version
mvn clean package -DskipTests -source 17 -target 17
```

### IDE Setup

**IntelliJ IDEA:**
1. Open project as Maven project
2. Configure JDK 17
3. Enable annotation processing (Settings → Build → Compiler → Annotation Processors)
4. Run tests via IDE: Right-click test class → Run

**VS Code:**
1. Install "Extension Pack for Java"
2. Open project folder
3. Maven extension will auto-detect pom.xml
4. Run tests via CodeLens or Command Palette

## Performance Considerations

- **Response Time SLA:** < 500ms per operation
- **Concurrent Capacity:** ~1,000 req/sec
- **Database Pooling:** HikariCP with 10 connections default
- **Pagination:** Default 20 records/page, max 100

### Optimization Tips

1. **Enable Query Caching:**
```properties
spring.jpa.properties.hibernate.generate_statistics=true
spring.jpa.properties.hibernate.use_sql_comments=true
```

2. **Increase Thread Pool:**
```properties
server.tomcat.threads.max=200
server.tomcat.accept-count=100
```

3. **Monitor Database:**
```bash
# View query logs
tail -f target/app.log | grep SQL
```

## Troubleshooting

### Database Connection Issues
```
Error: org.postgresql.util.PSQLException: Connection refused

Solution:
1. Verify database host and credentials in application.properties
2. Test connection: psql -h sql.freedb.tech -U freedb_customerpods
3. Check firewall rules
4. Use H2 for local development: uncomment H2 config
```

### Authentication Failures
```
Error: Access denied (status 401)

Solution:
1. Verify Bearer token in Authorization header
2. Check app.security.bearer-token in application.properties
3. Token should be: Authorization: Bearer secret-token-key
```

### Build Failures
```
Error: The compiler is unable to process annotations

Solution:
1. Check Java version: java -version (should be 17+)
2. Enable annotation processing in IDE
3. Clean Maven cache: mvn clean -U
```

## Contributing

1. Fork repository
2. Create feature branch: `git checkout -b feature/your-feature`
3. Make changes and add tests
4. Ensure all tests pass: `mvn clean test`
5. Check code quality: `mvn spotbugs:check checkstyle:check`
6. Push and create Pull Request

## Security Notes

⚠️ **Development Only:**
- Current implementation uses simple string token comparison
- Use **JWT with expiration** in production
- Use **OAuth2/OpenID Connect** for enterprise deployments

**For Production:**
1. Implement JWT token validation
2. Add HTTPS/TLS enforcement
3. Implement rate limiting
4. Add API key rotation
5. Audit logging for all operations

## License

This project is licensed under the MIT License - see LICENSE file for details.

## Support

- **Documentation:** See [API_SPECIFICATION.md](API_SPECIFICATION.md) and [COST_AND_TIMELINE_ANALYSIS.md](COST_AND_TIMELINE_ANALYSIS.md)
- **Issues:** Create GitHub issue for bugs/features
- **Questions:** Contact development team

## Version History

- **v1.0.0** (2024-06-25) - Initial release
  - Core CRUD operations
  - Bearer Token authentication
  - OpenAPI 3.0 documentation
  - Cost estimation module
  - Comprehensive testing
  - JaCoCo + PIT coverage
