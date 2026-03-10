# API Documentation and Examples

## Base URL
```
http://localhost:8080/api/v1
```

## Authentication Header
All protected endpoints require the JWT token in the Authorization header:
```
Authorization: Bearer {token}
```

---

## Complete API Flow Examples

### Example 1: Complete User Registration and Login Flow

#### Step 1: Register a New Doctor
```bash
curl -X POST http://localhost:8080/api/v1/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "dr_smith",
    "email": "smith@hospital.com",
    "passwordHash": "SecurePassword123!",
    "firstName": "John",
    "lastName": "Smith",
    "licenseNumber": "MD-123456",
    "specialty": "Cardiology",
    "organization": "City Hospital",
    "role": "DOCTOR"
  }'
```

#### Step 2: Login
```bash
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "dr_smith",
    "password": "SecurePassword123!"
  }'
```

Response:
```json
{
  "statusCode": 200,
  "message": "Login successful",
  "data": {
    "token": "eyJhbGciOiJIUzUxMiJ9...",
    "type": "Bearer",
    "username": "dr_smith",
    "role": "DOCTOR",
    "organization": "City Hospital"
  }
}
```

#### Step 3: Verify Token
```bash
curl -X GET http://localhost:8080/api/v1/auth/verify-token \
  -H "Authorization: Bearer eyJhbGciOiJIUzUxMiJ9..."
```

---

### Example 2: Create and Manage Patient Records

#### Step 1: Create Patient Record
```bash
curl -X POST http://localhost:8080/api/v1/patients \
  -H "Authorization: Bearer {token}" \
  -H "Content-Type: application/json" \
  -d '{
    "patientId": "P-00001",
    "firstName": "Alice",
    "lastName": "Johnson",
    "email": "alice.johnson@email.com",
    "phoneNumber": "+1-555-0123",
    "dateOfBirth": "1985-03-20",
    "gender": "Female",
    "bloodType": "A+",
    "address": "456 Oak Avenue, Springfield, IL 62701",
    "medicalHistory": "Type 2 Diabetes Mellitus, Hypertension",
    "allergies": "Penicillin, Sulfonamides"
  }'
```

#### Step 2: Retrieve Patient Record
```bash
curl -X GET http://localhost:8080/api/v1/patients/P-00001 \
  -H "Authorization: Bearer {token}"
```

#### Step 3: Update Patient Record
```bash
curl -X PUT http://localhost:8080/api/v1/patients/{recordId} \
  -H "Authorization: Bearer {token}" \
  -H "Content-Type: application/json" \
  -d '{
    "firstName": "Alice",
    "lastName": "Johnson",
    "phoneNumber": "+1-555-0124",
    "address": "456 Oak Avenue, Springfield, IL 62701",
    "medicalHistory": "Type 2 Diabetes Mellitus, Hypertension, Asthma",
    "allergies": "Penicillin, Sulfonamides, Ibuprofen"
  }'
```

#### Step 4: Search Patient Records
```bash
curl -X GET "http://localhost:8080/api/v1/patients/search?term=johnson" \
  -H "Authorization: Bearer {token}"
```

#### Step 5: Get All Active Patients (Admin Only)
```bash
curl -X GET http://localhost:8080/api/v1/patients/active/all \
  -H "Authorization: Bearer {token}"
```

---

### Example 3: Data Export and Interoperability

#### Step 1: Export in FHIR Format
```bash
curl -X GET "http://localhost:8080/api/v1/interoperability/export/{recordId}?format=FHIR" \
  -H "Authorization: Bearer {token}"
```

Response:
```json
{
  "statusCode": 200,
  "message": "Patient record exported successfully in FHIR format",
  "data": "{\"resourceType\": \"Patient\", \"id\": \"uuid-123\", \"identifier\": [{\"system\": \"http://healthcare.provider/patientId\", \"value\": \"P-00001\"}], ...}"
}
```

#### Step 2: Export in HL7 Format
```bash
curl -X GET "http://localhost:8080/api/v1/interoperability/export/{recordId}?format=HL7" \
  -H "Authorization: Bearer {token}"
```

#### Step 3: Share Patient Record with Another Provider
```bash
curl -X POST http://localhost:8080/api/v1/interoperability/share/{recordId} \
  -H "Authorization: Bearer {token}" \
  -H "Content-Type: application/json" \
  -d '{
    "providerId": "PROV-002",
    "providerName": "Regional Medical Center"
  }'
```

#### Step 4: Get Diagnoses in Standard Format
```bash
curl -X GET http://localhost:8080/api/v1/interoperability/diagnoses/{recordId} \
  -H "Authorization: Bearer {token}"
```

#### Step 5: Get Medications in Standard Format
```bash
curl -X GET http://localhost:8080/api/v1/interoperability/medications/{recordId} \
  -H "Authorization: Bearer {token}"
```

---

### Example 4: Audit and Compliance

#### Step 1: Get Patient Audit Logs
```bash
curl -X GET http://localhost:8080/api/v1/audit/patient/{recordId} \
  -H "Authorization: Bearer {token}"
```

#### Step 2: Get User Audit Logs (Admin Only)
```bash
curl -X GET http://localhost:8080/api/v1/audit/user/{userId} \
  -H "Authorization: Bearer {token}"
```

#### Step 3: Get Audit Logs by Date Range (Admin Only)
```bash
curl -X GET "http://localhost:8080/api/v1/audit/date-range?startDate=2024-12-01&endDate=2024-12-31" \
  -H "Authorization: Bearer {token}"
```

#### Step 4: Generate Compliance Report (Admin Only)
```bash
curl -X GET "http://localhost:8080/api/v1/audit/compliance-report?startDate=2024-12-01&endDate=2024-12-31" \
  -H "Authorization: Bearer {token}"
```

#### Step 5: Get Access Count for Patient Record
```bash
curl -X GET http://localhost:8080/api/v1/audit/patient/{recordId}/access-count \
  -H "Authorization: Bearer {token}"
```

---

## Role-Based Access Matrix

| Endpoint | Doctor | Nurse | Pharmacist | Lab Technician | Admin | Healthcare Provider |
|----------|--------|-------|------------|-----------------|-------|---------------------|
| Create Patient | ✓ | ✓ | ✗ | ✗ | ✓ | ✗ |
| Read Patient | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ |
| Update Patient | ✓ | ✓ | ✗ | ✗ | ✓ | ✗ |
| Delete Patient | ✗ | ✗ | ✗ | ✗ | ✓ | ✗ |
| Export Data | ✓ | ✗ | ✗ | ✗ | ✓ | ✓ |
| Share Records | ✓ | ✗ | ✗ | ✗ | ✓ | ✓ |
| View Audit Logs | ✓* | ✗ | ✗ | ✗ | ✓ | ✗ |
| Generate Reports | ✗ | ✗ | ✗ | ✗ | ✓ | ✗ |

*Doctor can only view audit logs for records they accessed

---

## Error Response Examples

### Unauthorized (401)
```json
{
  "statusCode": 401,
  "message": "Authentication Failed",
  "errorDetails": "Invalid username or password",
  "timestamp": "2024-12-03T10:30:00"
}
```

### Forbidden (403)
```json
{
  "statusCode": 403,
  "message": "Access Denied",
  "errorDetails": "You don't have permission to access this record",
  "timestamp": "2024-12-03T10:30:00"
}
```

### Not Found (404)
```json
{
  "statusCode": 404,
  "message": "Patient Not Found",
  "errorDetails": "No patient record found for ID: P-00001",
  "timestamp": "2024-12-03T10:30:00"
}
```

### Internal Server Error (500)
```json
{
  "statusCode": 500,
  "message": "Internal Server Error",
  "errorDetails": "Error message here",
  "timestamp": "2024-12-03T10:30:00"
}
```

---

## Testing with Postman

### Import Collection
1. Open Postman
2. Import the `EHR-API.postman_collection.json` file
3. Configure environment variables:
   - `base_url`: http://localhost:8080/api/v1
   - `token`: (will be populated after login)

### Run Authentication Flow
1. Execute "Register User" request
2. Execute "Login User" request
3. Token automatically populated in environment
4. Execute other requests with authenticated token

---

## Rate Limiting (Future Implementation)

Recommended rate limits:
- Authentication endpoints: 5 requests per minute
- Read operations: 100 requests per minute
- Write operations: 20 requests per minute
- Export operations: 10 requests per hour

---

## Security Best Practices

1. **Always use HTTPS** in production
2. **Rotate JWT secret key** regularly
3. **Update passwords** periodically
4. **Monitor audit logs** for suspicious activity
5. **Use strong passwords** (12+ characters, mixed case, numbers, symbols)
6. **Implement rate limiting** to prevent brute force attacks
7. **Regular security audits** and penetration testing
8. **Keep dependencies updated** for security patches
9. **Use environment variables** for sensitive configuration
10. **Enable CORS** only for trusted origins

---

## Performance Tips

1. Use pagination for large result sets
2. Filter by date range in audit queries
3. Implement caching for frequently accessed records
4. Use database connection pooling
5. Monitor query performance with indexes
6. Implement asynchronous processing for bulk operations
7. Use compression for API responses

---

## Support and Troubleshooting

For issues or questions:
- Check the application logs: `logs/ehr-microservice.log`
- Review the README.md for configuration details
- Contact support team for additional assistance

