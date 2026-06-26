# Deployment Guide - Customer Management Microservice

## Table of Contents
1. [Local Development](#local-development)
2. [Docker Deployment](#docker-deployment)
3. [Cloud Platforms](#cloud-platforms)
4. [Production Configuration](#production-configuration)
5. [Monitoring & Logging](#monitoring--logging)
6. [Scaling](#scaling)

---

## Local Development

### Prerequisites
- Java 17 JDK
- Maven 3.8+
- PostgreSQL 12+ (or H2 for quick start)
- Git

### Setup Steps

#### Option 1: Using Free PostgreSQL (Recommended for Demo)

Database is pre-configured in `application.properties`:
```properties
spring.datasource.url=jdbc:postgresql://sql.freedb.tech:5432/freedb_customerpods
spring.datasource.username=freedb_customerpods
spring.datasource.password=Change@123
```

No additional setup needed - just build and run!

#### Option 2: Local PostgreSQL

```bash
# Start PostgreSQL (macOS with Homebrew)
brew services start postgresql

# Or with Docker
docker run -d \
  --name postgres-local \
  -e POSTGRES_PASSWORD=password \
  -e POSTGRES_DB=customer_db \
  -p 5432:5432 \
  postgres:15

# Update application.properties
spring.datasource.url=jdbc:postgresql://localhost:5432/customer_db
spring.datasource.username=postgres
spring.datasource.password=password
```

#### Option 3: H2 In-Memory (Quick Start)

Uncomment in `application.properties`:
```properties
# spring.datasource.url=jdbc:h2:mem:testdb
# spring.h2.console.enabled=true
```

### Running Locally

```bash
# Clone repository
git clone <repo-url>
cd customer-microservice

# Build
mvn clean package

# Run
mvn spring-boot:run

# Access
API:      http://localhost:8080/api/v1
Swagger:  http://localhost:8080/swagger-ui.html
H2 Console (if enabled): http://localhost:8080/h2-console
```

---

## Docker Deployment

### Build Docker Image

```bash
# From project root
docker build -t customer-microservice:1.0.0 .

# Verify image
docker images | grep customer-microservice
```

### Run with Docker

#### Using Environment Variables

```bash
docker run -d \
  --name customer-service \
  -p 8080:8080 \
  -e SPRING_DATASOURCE_URL=jdbc:postgresql://sql.freedb.tech:5432/freedb_customerpods \
  -e SPRING_DATASOURCE_USERNAME=freedb_customerpods \
  -e SPRING_DATASOURCE_PASSWORD=Change@123 \
  -e APP_SECURITY_BEARER_TOKEN=your-secret-token \
  -e LOGGING_LEVEL_ROOT=INFO \
  customer-microservice:1.0.0
```

#### Using Docker Compose

```bash
# Start all services (app + PostgreSQL)
docker-compose up -d

# View logs
docker-compose logs -f app

# Stop services
docker-compose down

# Remove volumes (to reset database)
docker-compose down -v
```

#### Verify Deployment

```bash
# Check container status
docker ps | grep customer

# Check logs
docker logs customer-service

# Test health check
curl http://localhost:8080/api/v1/customers/health

# Test API
curl -X GET http://localhost:8080/api/v1/customers \
  -H "Authorization: Bearer secret-token-key"
```

---

## Cloud Platforms

### AWS Deployment

#### Option 1: Elastic Container Service (ECS)

1. **Create ECR Repository**
```bash
aws ecr create-repository --repository-name customer-microservice
aws ecr get-login-password | docker login --username AWS --password-stdin <account-id>.dkr.ecr.<region>.amazonaws.com
docker tag customer-microservice:1.0.0 <account-id>.dkr.ecr.<region>.amazonaws.com/customer-microservice:1.0.0
docker push <account-id>.dkr.ecr.<region>.amazonaws.com/customer-microservice:1.0.0
```

2. **Create RDS Database**
```bash
aws rds create-db-instance \
  --db-instance-identifier customer-db \
  --db-instance-class db.t3.micro \
  --engine postgres \
  --master-username postgres \
  --master-user-password <password> \
  --allocated-storage 20
```

3. **Create ECS Task Definition**
Create `task-definition.json`:
```json
{
  "family": "customer-microservice",
  "containerDefinitions": [{
    "name": "customer-microservice",
    "image": "<account-id>.dkr.ecr.<region>.amazonaws.com/customer-microservice:1.0.0",
    "memory": 512,
    "cpu": 256,
    "essential": true,
    "portMappings": [{
      "containerPort": 8080,
      "hostPort": 8080,
      "protocol": "tcp"
    }],
    "environment": [
      {
        "name": "SPRING_DATASOURCE_URL",
        "value": "jdbc:postgresql://<rds-endpoint>:5432/customer_db"
      },
      {
        "name": "SPRING_DATASOURCE_USERNAME",
        "value": "postgres"
      },
      {
        "name": "SPRING_DATASOURCE_PASSWORD",
        "value": "<password>"
      }
    ]
  }]
}
```

Register and run:
```bash
aws ecs register-task-definition --cli-input-json file://task-definition.json
aws ecs create-service --cluster default --service-name customer-service --task-definition customer-microservice:1 --desired-count 1
```

#### Option 2: AWS Lambda + API Gateway

```bash
# Build fat JAR
mvn clean package

# Create Lambda function
aws lambda create-function \
  --function-name customer-microservice \
  --runtime java17 \
  --role <lambda-role-arn> \
  --handler com.amazonaws.serverless.proxy.spring.SpringBootLambdaContainerHandler::handleRequest \
  --zip-file fileb://target/customer-microservice-1.0.0.jar
```

### Google Cloud (Cloud Run)

```bash
# Build and push to Artifact Registry
gcloud builds submit --tag gcr.io/<project-id>/customer-microservice:1.0.0

# Deploy to Cloud Run
gcloud run deploy customer-microservice \
  --image gcr.io/<project-id>/customer-microservice:1.0.0 \
  --platform managed \
  --region us-central1 \
  --memory 512Mi \
  --cpu 1 \
  --set-env-vars SPRING_DATASOURCE_URL=jdbc:postgresql://<cloudsql-ip>:5432/customer_db

# Get service URL
gcloud run services describe customer-microservice --platform managed --region us-central1
```

### Azure Deployment

```bash
# Create container registry
az acr create --resource-group <group> --name <registry-name> --sku Basic

# Build and push
az acr build --registry <registry-name> --image customer-microservice:1.0.0 .

# Create App Service Plan
az appservice plan create --name <plan-name> --resource-group <group> --sku B1 --is-linux

# Deploy container
az webapp create --resource-group <group> --plan <plan-name> --name <app-name> \
  --deployment-container-image-name <registry-name>.azurecr.io/customer-microservice:1.0.0
```

### Heroku Deployment

```bash
# Login to Heroku
heroku login

# Create app
heroku create customer-microservice

# Add PostgreSQL add-on
heroku addons:create heroku-postgresql:hobby-dev -a customer-microservice

# Deploy
git push heroku main

# View logs
heroku logs --tail

# Open app
heroku open
```

---

## Production Configuration

### Environment Variables (Recommended Setup)

```bash
# Database
SPRING_DATASOURCE_URL=jdbc:postgresql://prod-db.example.com:5432/customer_prod
SPRING_DATASOURCE_USERNAME=prod_user
SPRING_DATASOURCE_PASSWORD=<secure-password>
SPRING_DATASOURCE_HIKARI_MAXIMUM_POOL_SIZE=20

# Security
APP_SECURITY_BEARER_TOKEN=<use-jwt-instead>
# Or better: use JWT with environment variable for secret key
JWT_SECRET_KEY=<your-jwt-secret>

# Server
SERVER_PORT=8080
SERVER_SERVLET_CONTEXT_PATH=/api/v1

# Logging
LOGGING_LEVEL_ROOT=WARN
LOGGING_LEVEL_COM_CUSTOMERSERVICE=INFO

# Performance
SERVER_TOMCAT_THREADS_MAX=200
SERVER_TOMCAT_ACCEPT_COUNT=100

# Cost Estimation
APP_COST_ESTIMATION_ENABLE=true

# JPA/Hibernate
SPRING_JPA_HIBERNATE_DDL_AUTO=validate
SPRING_JPA_SHOW_SQL=false
```

### application-prod.properties

```properties
# Production profile
spring.profiles.active=prod

# Database (production)
spring.datasource.url=jdbc:postgresql://prod-db.example.com:5432/customer_prod
spring.datasource.username=${DB_USER}
spring.datasource.password=${DB_PASSWORD}
spring.jpa.hibernate.ddl-auto=validate

# Security
app.security.bearer-token=${JWT_SECRET_KEY}

# Performance
server.tomcat.threads.max=200
server.tomcat.accept-count=100
spring.jpa.properties.hibernate.jdbc.batch_size=50

# Logging
logging.level.root=WARN
logging.level.com.customerservice=INFO
logging.file.name=/var/log/customer-service/application.log
logging.file.max-size=10MB
logging.file.max-history=30

# Metrics
management.endpoints.web.exposure.include=health,metrics,prometheus
management.endpoint.health.show-details=when-authorized
```

### SSL/TLS Configuration

```properties
# HTTPS
server.ssl.key-store=${SSL_KEYSTORE_PATH}
server.ssl.key-store-password=${SSL_KEYSTORE_PASSWORD}
server.ssl.key-store-type=PKCS12
server.ssl.key-alias=tomcat
```

### Database Connection Pool (Production)

```properties
# HikariCP Configuration
spring.datasource.hikari.maximum-pool-size=20
spring.datasource.hikari.minimum-idle=5
spring.datasource.hikari.idle-timeout=300000
spring.datasource.hikari.max-lifetime=1200000
spring.datasource.hikari.connection-timeout=20000
spring.datasource.hikari.auto-commit=true
```

---

## Monitoring & Logging

### Application Metrics

Enable Spring Boot Actuator:

```properties
management.endpoints.web.exposure.include=health,metrics,prometheus
management.endpoint.health.show-details=when-authorized
management.metrics.export.prometheus.enabled=true
```

Access metrics:
```
http://localhost:8080/actuator/health
http://localhost:8080/actuator/metrics
http://localhost:8080/actuator/prometheus
```

### Logging Configuration

#### Structured Logging (JSON)

Add to `application.properties`:
```properties
logging.pattern.console=%d{yyyy-MM-dd HH:mm:ss} - %msg%n
logging.file.name=logs/application.log
logging.file.max-size=10MB
logging.file.max-history=30d
```

Create `logback-spring.xml`:
```xml
<?xml version="1.0" encoding="UTF-8"?>
<configuration>
  <springProperty name="LOG_FILE" source="logging.file.name" defaultValue="logs/app.log"/>
  
  <appender name="FILE" class="ch.qos.logback.core.rolling.RollingFileAppender">
    <file>${LOG_FILE}</file>
    <encoder class="net.logstash.logback.encoder.LogstashEncoder" />
    <rollingPolicy class="ch.qos.logback.core.rolling.SizeAndTimeBasedRollingPolicy">
      <fileNamePattern>${LOG_FILE}.%d{yyyy-MM-dd}.%i.gz</fileNamePattern>
      <maxFileSize>10MB</maxFileSize>
      <maxHistory>30</maxHistory>
    </rollingPolicy>
  </appender>

  <root level="INFO">
    <appender-ref ref="FILE" />
  </root>
</configuration>
```

### Health Checks

Kubernetes/Orchestrator compatible:
```
GET /api/v1/customers/health
```

Response:
```json
{"status": "UP"}
```

### APM Integration

#### New Relic
```bash
# Add to startup
java -javaagent:/path/to/newrelic.jar \
  -Dnewrelic.config.file=/path/to/newrelic.yml \
  -jar application.jar
```

#### DataDog
```properties
# Add to application.properties
spring.application.name=customer-microservice
spring.jpa.properties.hibernate.generate_statistics=true
```

#### CloudWatch (AWS)
```bash
# Logs to CloudWatch automatically with proper IAM role
```

---

## Scaling

### Horizontal Scaling

#### Kubernetes Deployment

Create `k8s-deployment.yaml`:
```yaml
apiVersion: apps/v1
kind: Deployment
metadata:
  name: customer-microservice
spec:
  replicas: 3
  selector:
    matchLabels:
      app: customer-microservice
  template:
    metadata:
      labels:
        app: customer-microservice
    spec:
      containers:
      - name: customer-microservice
        image: customer-microservice:1.0.0
        ports:
        - containerPort: 8080
        env:
        - name: SPRING_DATASOURCE_URL
          valueFrom:
            configMapKeyRef:
              name: app-config
              key: db-url
        resources:
          requests:
            memory: "256Mi"
            cpu: "250m"
          limits:
            memory: "512Mi"
            cpu: "500m"
        livenessProbe:
          httpGet:
            path: /api/v1/customers/health
            port: 8080
          initialDelaySeconds: 30
          periodSeconds: 10
        readinessProbe:
          httpGet:
            path: /api/v1/customers/health
            port: 8080
          initialDelaySeconds: 5
          periodSeconds: 5
---
apiVersion: v1
kind: Service
metadata:
  name: customer-microservice
spec:
  selector:
    app: customer-microservice
  ports:
  - protocol: TCP
    port: 80
    targetPort: 8080
  type: LoadBalancer
```

Deploy:
```bash
kubectl apply -f k8s-deployment.yaml

# Scale
kubectl scale deployment customer-microservice --replicas=5
```

#### Docker Swarm

```bash
# Initialize swarm
docker swarm init

# Create service
docker service create \
  --name customer-microservice \
  --replicas 3 \
  -p 8080:8080 \
  --env SPRING_DATASOURCE_URL=jdbc:postgresql://prod-db:5432/customer_db \
  customer-microservice:1.0.0

# Scale
docker service scale customer-microservice=5
```

### Vertical Scaling

Increase container resources:
```yaml
resources:
  requests:
    memory: "1Gi"
    cpu: "1000m"
  limits:
    memory: "2Gi"
    cpu: "2000m"
```

### Caching Layer (Optional)

Add Redis for improved performance:
```properties
spring.redis.host=redis-server
spring.redis.port=6379
```

### Database Optimization

```sql
-- Create indexes
CREATE INDEX idx_customers_email ON customers(email);
CREATE INDEX idx_customers_status ON customers(status);
CREATE INDEX idx_operation_logs_customer_id ON api_operation_logs(customer_id);

-- Analyze query plans
EXPLAIN ANALYZE
SELECT * FROM customers WHERE status = 'ACTIVE';
```

---

## Troubleshooting Deployment

### Container Won't Start

```bash
# Check logs
docker logs <container-id>

# Common issues:
# 1. Database not reachable - verify DATABASE_URL
# 2. Port already in use - change port mapping
# 3. Memory insufficient - increase container memory
# 4. Permission errors - check file permissions
```

### Connection Timeout

```bash
# Test database connectivity
telnet <db-host> <db-port>

# Or with Docker
docker exec -it <container> telnet <db-host> <db-port>
```

### Memory Leaks

```bash
# Increase heap size
JAVA_OPTS="-Xmx1G -Xms512M"

# Enable GC logging
JAVA_OPTS="$JAVA_OPTS -Xlog:gc:file=gc.log"
```

### Performance Issues

```properties
# Increase thread pool
server.tomcat.threads.max=300

# Enable query caching
spring.jpa.properties.hibernate.query.in_clause_parameter_padding=true

# Connection pool optimization
spring.datasource.hikari.maximum-pool-size=30
```

---

## Disaster Recovery

### Database Backup

```bash
# PostgreSQL backup
pg_dump -h <host> -U <user> -W customer_db > backup.sql

# Restore
psql -h <host> -U <user> customer_db < backup.sql
```

### Blue-Green Deployment

```bash
# Deploy new version to different URL/port
docker run -d -p 8081:8080 customer-microservice:2.0.0

# Test new version
curl http://localhost:8081/api/v1/customers/health

# Switch traffic via load balancer
# Update load balancer routing
```

### Rollback

```bash
# If issues detected
docker run -d -p 8080:8080 customer-microservice:1.0.0

# Verify rollback
curl http://localhost:8080/api/v1/customers/health
```

---

## Checklist for Production Deployment

✅ **Pre-Deployment**
- [ ] Build and test locally
- [ ] Run full test suite (mvn clean test)
- [ ] Generate code coverage report
- [ ] Update version number
- [ ] Create release notes

✅ **Configuration**
- [ ] Set up production database
- [ ] Configure environment variables
- [ ] Enable HTTPS/TLS
- [ ] Set up monitoring
- [ ] Configure logging

✅ **Deployment**
- [ ] Build Docker image
- [ ] Push to registry
- [ ] Deploy to production
- [ ] Verify health checks
- [ ] Test critical endpoints

✅ **Post-Deployment**
- [ ] Monitor application logs
- [ ] Check database connections
- [ ] Verify cost tracking working
- [ ] Test backup/restore
- [ ] Document deployment

---

## Support & Rollback Plan

**If issues occur:**
1. Check application logs: `docker logs`
2. Verify database connectivity
3. Check resource usage (memory, CPU, disk)
4. Review recent configuration changes
5. Rollback to previous version if needed

**Rollback command:**
```bash
docker service update --image customer-microservice:1.0.0 customer-microservice
```

---

**Deployment Guide Version:** 1.0  
**Last Updated:** June 25, 2024  
**Production Ready:** ✅ Yes
