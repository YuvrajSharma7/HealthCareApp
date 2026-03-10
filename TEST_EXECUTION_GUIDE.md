# Test Execution Guide - EHR Microservice

## Prerequisites

### System Requirements
- Java 17+
- Maven 3.8.1+
- RAM: 4GB minimum for tests

### Environment Setup

```bash
# Verify Java version
java -version

# Verify Maven version
mvn -version

# Set JAVA_HOME (if needed)
export JAVA_HOME=/path/to/java17
```

## Test Execution Steps

### Step 1: Clean Project
```bash
cd C:\Users\ysharm60\Documents\IntelliJ\HealthCareApp
mvn clean
```

### Step 2: Compile Source Code
```bash
mvn compile -q
```
Expected output: No errors, compilation successful

### Step 3: Compile Test Code
```bash
mvn test-compile -q
```
Expected output: No errors, all test classes compiled

### Step 4: Run All Tests
```bash
mvn test
```

#### Alternative: Run Tests with Detailed Output
```bash
mvn test -e
```

#### Alternative: Run Tests in Quiet Mode
```bash
mvn test -q
```

### Step 5: Run Specific Test Class
```bash
# Example: Run PatientRecordManagerTest
mvn test -Dtest=PatientRecordManagerTest

# Example: Run all tests in service package
mvn test -Dtest=com.healthcare.ehr.service.*

# Example: Run specific test method
mvn test -Dtest=PatientRecordManagerTest#testCreatePatientRecordSuccess
```

### Step 6: Run Tests with Code Coverage
```bash
mvn clean test jacoco:report
```

## Test Results

### Where to Find Test Reports

1. **Console Output**
   - Success: `[INFO] Tests run: X, Failures: 0, Errors: 0`
   - Failures: Will show error stack traces

2. **Surefire Reports**
   - Location: `target/surefire-reports/`
   - Files: `.txt` files with test results
   - Format: XML files for CI/CD integration

3. **JaCoCo Coverage Report** (if run)
   - Location: `target/site/jacoco/`
   - Open: `index.html` in browser

## Test Classes and Methods

### 1. PatientRecordManagerTest (8 tests)
```
✓ testCreatePatientRecordSuccess
✓ testCreatePatientRecordWithEncryption
✓ testGetPatientRecordByIdSuccess
✓ testGetPatientRecordByIdNotFound
✓ testGetPatientRecordByIdWithDecryption
✓ testDeletePatientRecordSuccess
✓ testCreatePatientRecordThrowsException
```

### 2. AuditTrailServiceTest (6 tests)
```
✓ testLogActionCreate
✓ testLogActionUpdate
✓ testLogActionDelete
✓ testGetAuditLogsByRecordId
✓ testAuditTrailDisabled
✓ testLogActionFailureStatus
```

### 3. EncryptionServiceTest (8 tests)
```
✓ testEncryptionEnabled
✓ testEncryptionDisabled
✓ testEncryptAndDecryptEmail
✓ testEncryptAndDecryptPhoneNumber
✓ testEncryptAndDecryptAddress
✓ testEncryptMultipleValuesProduceDifferentResults
✓ testDecryptInvalidDataThrowsException
✓ testEncryptNullValue & testDecryptNullValue
```

### 4. PatientRecordEventPublisherTest (10 tests)
```
✓ testPublishPatientRecordEventSuccess
✓ testPublishRecordCreatedEvent
✓ testPublishRecordUpdatedEvent
✓ testPublishRecordDeletedEvent
✓ testPublishRecordAccessedEvent
✓ testPublishDiagnosisAddedEvent
✓ testPublishMedicationAddedEvent
✓ testPublishLabResultAddedEvent
✓ testPublishTreatmentStartedEvent
✓ testPublishTreatmentCompletedEvent
✓ testEventIdGenerationWhenNull
✓ testEventTimestampIsSet
✓ testPublishEventFailure
✓ testPublishEventWithException
```

### 5. PatientRecordEventTest (7 tests)
```
✓ testEventCreation
✓ testEventWithParameters
✓ testEventTypeEnum
✓ testSettersAndGetters
✓ testEventTimestampIsAutoSet
✓ testEventToString
✓ testEventSerializability
```

### 6. PatientRecordControllerTest (6 tests)
```
✓ testGetPatientRecordSuccess
✓ testGetPatientRecordNotFound
✓ testCreatePatientRecordSuccess
✓ testUpdatePatientRecordSuccess
✓ testDeletePatientRecordSuccess
✓ testGetPatientRecordUnauthorized
```

### 7. EHRMicroserviceApplicationTest (3 tests)
```
✓ testApplicationContextLoads
✓ testCreateAndRetrievePatientRecord
✓ testApplicationContextBootstrap
```

## Troubleshooting

### Issue: "No tests found"
```bash
# Solution: Ensure test files are in correct location
# Expected: src/test/java/com/healthcare/ehr/**/*Test.java
mvn test-compile
```

### Issue: "Compilation Failed"
```bash
# Solution: Clean and rebuild
mvn clean compile -q
mvn test-compile -q
```

### Issue: "Test Timeout"
```bash
# Solution: Increase timeout
mvn test -Dsurefire.failIfNoSpecifiedTests=false
```

### Issue: "Mock Not Working"
```bash
# Check: Ensure @Mock and @InjectMocks are used correctly
# Check: Ensure @ExtendWith(MockitoExtension.class) is present
```

### Issue: "ClassNotFoundException"
```bash
# Solution: Rebuild dependencies
mvn clean dependency:resolve test-compile
```

## Performance Tips

### Run Tests Faster
```bash
# Skip checkstyle
mvn test -DskipCodeCheck=true

# Run in parallel
mvn test -DparallelTestClasses=true

# Use fewer threads
mvn test -T 1C
```

### Memory Optimization
```bash
# Set memory for Maven
export MAVEN_OPTS="-Xmx1024m -XX:MaxPermSize=256m"
mvn test
```

## Continuous Integration

### Jenkins/GitLab CI Configuration
```yaml
test:
  stage: test
  script:
    - mvn clean test
  artifacts:
    reports:
      junit: target/surefire-reports/*.xml
    paths:
      - target/site/jacoco/
  coverage: '/.*coverage=([0-9.]+)%.*/'
```

## Best Practices for Test Execution

1. **Always Clean Before Testing**
   ```bash
   mvn clean test
   ```

2. **Check Compilation First**
   ```bash
   mvn clean compile -q
   ```

3. **Review Test Output**
   - Look for any warnings
   - Check for skipped tests
   - Verify coverage metrics

4. **Keep Tests Isolated**
   - Each test should be independent
   - No test should depend on another
   - Use fresh mocks for each test

5. **Monitor Test Duration**
   - Watch for slow tests
   - Optimize heavy operations
   - Consider parameterized tests

## Success Criteria

✅ All 50+ tests pass
✅ No compilation errors
✅ No warning messages
✅ Code coverage > 70%
✅ Execution time < 30 seconds

## Next Steps

1. Run tests locally: `mvn clean test`
2. Review reports: `target/surefire-reports/`
3. Check coverage: `target/site/jacoco/index.html`
4. Fix any failures immediately
5. Commit working tests to repository

## Support & Issues

If tests fail:
1. Check error messages carefully
2. Verify all dependencies are installed
3. Ensure test properties file exists (application-test.properties)
4. Check mock setup is correct
5. Verify Spring context loads properly

---

**Last Updated**: March 3, 2026
**Test Framework**: JUnit 5 + Mockito + Spring Test
**Total Test Methods**: 50+
**Expected Pass Rate**: 100%

