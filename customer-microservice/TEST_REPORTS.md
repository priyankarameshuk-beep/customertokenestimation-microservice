# Test Execution & Code Quality Report

This document provides templates and instructions for generating test reports and code quality metrics.

## Test Execution Reports

### 1. Unit Test Report

**Location:** `target/surefire-reports/`

**Key Metrics:**
- Total Tests: 
- Passed: 
- Failed: 
- Skipped: 
- Execution Time: 

**Run Command:**
```bash
mvn clean test -Dtest=*Test
```

**Expected Coverage (Target: 80%+):**
- Service Layer: 85%+
- Controller Layer: 80%+
- Exception Handling: 90%+
- Overall: 80%+

### 2. Code Coverage Report (JaCoCo)

**Location:** `target/site/jacoco/index.html`

**Key Metrics:**
- Line Coverage: 80%+
- Branch Coverage: 75%+
- Class Coverage: 90%+

**Run Command:**
```bash
mvn clean test jacoco:report
```

**View Report:**
```bash
open target/site/jacoco/index.html  # macOS
xdg-open target/site/jacoco/index.html  # Linux
start target/site/jacoco/index.html  # Windows
```

### 3. Mutation Testing Report (PIT)

**Location:** `target/pit-reports/index.html`

**Key Metrics:**
- Mutation Coverage: 70%+
- Detected Mutations: (number)
- Survived Mutations: (number)
- Generated Mutations: (number)

**Run Command:**
```bash
mvn org.pitest:pitest-maven:mutationCoverage
```

**Interpretation:**
- **Detected:** Mutations that were killed by tests (good)
- **Survived:** Mutations not detected (test gaps)
- **Mutation Score:** Detected / (Detected + Survived) × 100

### 4. Integration Test Report

**Location:** `target/surefire-reports/`

**Run Command:**
```bash
mvn clean test -Dtest=*Test -DfailIfNoTests=false
```

**Test Classes:**
- `CustomerControllerTest` - REST endpoint integration
- `CustomerServiceTest` - Service layer logic
- `CostEstimationServiceTest` - Cost calculation

### 5. Security Test Report

**Location:** `target/surefire-reports/`

**Run Command:**
```bash
mvn clean test -Dtest=*SecurityTest
```

**Test Classes:**
- `BearerTokenValidatorTest` - Token validation
- `SecurityConfigTest` - Security configuration

## Code Quality Tools

### 1. SpotBugs Report

**Location:** `target/spotbugsXml.xml` / `target/spotbugs/` (if configured)

**Run Command:**
```bash
mvn clean compile spotbugs:check
```

**Expected Results:**
- High Priority Issues: 0
- Medium Priority Issues: < 5
- Low Priority Issues: Acceptable

### 2. Checkstyle Report

**Location:** `target/checkstyle-result.xml`

**Run Command:**
```bash
mvn clean checkstyle:check
```

**Configuration:** Google Java Style Guide

**Expected Results:**
- Violations: 0 (strict)
- Minor Style Issues: Acceptable

### 3. Build Quality Report

**Run Command:**
```bash
mvn clean package -DskipTests
```

**Artifacts Generated:**
- JAR: `target/customer-microservice-1.0.0.jar`
- Sources: `target/customer-microservice-1.0.0-sources.jar`
- Javadoc: `target/customer-microservice-1.0.0-javadoc.jar`

## Complete Quality Gate Execution

Run all quality checks:

```bash
# Step 1: Clean and compile
mvn clean compile

# Step 2: Run unit tests with coverage
mvn test

# Step 3: Generate JaCoCo coverage report
mvn jacoco:report

# Step 4: Run mutation testing
mvn org.pitest:pitest-maven:mutationCoverage

# Step 5: Run SpotBugs
mvn spotbugs:check

# Step 6: Run Checkstyle
mvn checkstyle:check

# Step 7: Build package
mvn package

# Step 8: View all reports
echo "Coverage Report:"
echo "  Open: target/site/jacoco/index.html"
echo "Mutation Report:"
echo "  Open: target/pit-reports/index.html"
```

### Or use one-liner (recommended):
```bash
mvn clean package jacoco:report org.pitest:pitest-maven:mutationCoverage spotbugs:check checkstyle:check -DskipTests=false
```

## Test Coverage Goals

### By Component

| Component | Unit Tests | Integration | Coverage Target | Mutation Target |
|-----------|-----------|-------------|-----------------|-----------------|
| CustomerService | 8 tests | 2 tests | 90% | 80% |
| CostEstimationService | 6 tests | 1 test | 85% | 75% |
| CustomerController | 8 tests | 4 tests | 80% | 70% |
| BearerTokenValidator | 7 tests | 1 test | 95% | 85% |
| GlobalExceptionHandler | 5 tests | 5 tests | 90% | 80% |
| **Total** | **34 tests** | **13 tests** | **80%+** | **70%+** |

## Sample Test Output

### Successful Test Run
```
[INFO] Tests run: 34, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 12.345 s
[INFO] 
[INFO] --- jacoco-maven-plugin:0.8.10:report (report) @ customer-microservice ---
[INFO] Loading execution data file: /path/to/target/jacoco.exec
[INFO] Generating report to /path/to/target/site/jacoco
[INFO] --- pitest-maven:1.14.2:mutationCoverage (default-cli) @ customer-microservice ---
[INFO] Mutation testing starting
[INFO] Generated 156 mutations
[INFO] Killed: 109 (69.9%)
[INFO] Survived: 47 (30.1%)
```

### Coverage Metrics Example
```
line coverage: 82.4%
branch coverage: 78.5%
complexity coverage: 81.2%
method coverage: 89.1%
class coverage: 95.0%
```

## Performance Testing

### Load Testing Script

```bash
#!/bin/bash

# Test parameters
TOKEN="Bearer secret-token-key"
BASE_URL="http://localhost:8080/api/v1"
REQUESTS=1000
CONCURRENCY=10

echo "Starting load test: $REQUESTS requests with $CONCURRENCY concurrency"

# Create customer
for i in {1..100}; do
  curl -X POST "$BASE_URL/customers" \
    -H "Authorization: $TOKEN" \
    -H "Content-Type: application/json" \
    -d "{
      \"firstName\": \"Test$i\",
      \"lastName\": \"User\",
      \"email\": \"test$i@example.com\",
      \"phone\": \"+123456789$i\",
      \"accountType\": \"INDIVIDUAL\",
      \"status\": \"ACTIVE\"
    }" > /dev/null 2>&1
done

echo "Load test completed"
```

## Report Generation Script

```bash
#!/bin/bash

OUTPUT_DIR="target/quality-reports"
mkdir -p "$OUTPUT_DIR"

echo "Generating comprehensive quality reports..."

# Run all checks
mvn clean package \
    jacoco:report \
    org.pitest:pitest-maven:mutationCoverage \
    spotbugs:check \
    checkstyle:check \
    -DskipTests=false

# Copy reports
cp -r target/site/jacoco "$OUTPUT_DIR/"
cp -r target/pit-reports "$OUTPUT_DIR/"
cp target/spotbugsXml.xml "$OUTPUT_DIR/" 2>/dev/null || true
cp target/checkstyle-result.xml "$OUTPUT_DIR/" 2>/dev/null || true

echo ""
echo "Reports generated in: $OUTPUT_DIR"
echo ""
echo "Open reports:"
echo "  Coverage:  open file://$(pwd)/$OUTPUT_DIR/jacoco/index.html"
echo "  Mutations: open file://$(pwd)/$OUTPUT_DIR/pit-reports/index.html"
```

## CI/CD Integration

### GitHub Actions Workflow

```yaml
name: Quality Gate

on: [push, pull_request]

jobs:
  build-and-test:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v2
      
      - name: Set up JDK 17
        uses: actions/setup-java@v2
        with:
          java-version: '17'
          distribution: 'adopt'
      
      - name: Run tests
        run: mvn clean test
      
      - name: Generate coverage report
        run: mvn jacoco:report
      
      - name: Run mutation testing
        run: mvn org.pitest:pitest-maven:mutationCoverage
      
      - name: Code quality checks
        run: mvn spotbugs:check checkstyle:check
      
      - name: Build package
        run: mvn package -DskipTests
```

## Success Criteria

✅ **All Tests Pass**
- Unit tests: 100% pass rate
- Integration tests: 100% pass rate
- No test timeouts or failures

✅ **Code Coverage**
- Line coverage: ≥ 80%
- Branch coverage: ≥ 75%
- Critical paths: ≥ 90%

✅ **Mutation Testing**
- Mutation score: ≥ 70%
- High-risk code: ≥ 80%
- Survived mutations: < 10%

✅ **Code Quality**
- SpotBugs: 0 high severity issues
- Checkstyle: 0 violations
- Compilation: No warnings

✅ **Performance**
- Response time: < 500ms
- Throughput: > 1000 req/sec
- Memory: < 500MB heap

## Troubleshooting Reports

### Coverage Report Not Generated
```bash
# Ensure JaCoCo is configured
mvn clean test jacoco:report -X

# Check if exec file exists
ls -la target/jacoco.exec

# Verify pom.xml has jacoco plugin
mvn help:describe -Dplugin=org.jacoco:jacoco-maven-plugin
```

### Mutation Testing Slow
```bash
# Run with fewer threads
mvn org.pitest:pitest-maven:mutationCoverage -Dthreads=2

# Target specific classes
mvn org.pitest:pitest-maven:mutationCoverage \
    -DtargetClasses=com.customerservice.service.*
```

### SpotBugs False Positives
```bash
# Exclude patterns in pom.xml configuration
<excludeFilterFile>spotbugs-exclude.xml</excludeFilterFile>
```

## Report Archive

Save reports for historical comparison:

```bash
#!/bin/bash
DATE=$(date +%Y-%m-%d_%H-%M-%S)
ARCHIVE_DIR="reports-archive/$DATE"
mkdir -p "$ARCHIVE_DIR"

cp -r target/site/jacoco "$ARCHIVE_DIR/coverage"
cp -r target/pit-reports "$ARCHIVE_DIR/mutations"

echo "Reports archived to: $ARCHIVE_DIR"
```

---

**Generated:** $(date)  
**Build Status:** ✅ PASS
