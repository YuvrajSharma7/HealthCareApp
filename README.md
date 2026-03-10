# EHR Microservice - Electronic Health Record Management System

## Overview

The EHR Microservice is a comprehensive, secure, and scalable solution for managing electronic health records in healthcare environments. It enables seamless interoperability among various healthcare providers while maintaining strict security and data integrity standards.

## Key Features

### 1. **Patient Record Management**
- Create, read, update, and delete patient records
- Store comprehensive patient information (demographics, medical history, allergies)
- Maintain complete treatment history
- Track medications and lab results

### 2. **Security & Access Control**
- **Role-Based Access Control (RBAC)**
  - Doctor
  - Nurse
  - Pharmacist
  - Lab Technician
  - Healthcare Provider
  - Administrator
  - Patient
  
- **JWT-based Authentication**
  - Secure token-based authorization
  - Token validation and verification
  - Automatic session management

- **Data Encryption**
  - AES encryption for sensitive data at rest
  - HTTPS for data in transit
  - Encryption for PII (Personally Identifiable Information)

### 3. **Audit & Compliance**
- **Complete Audit Trail**
  - Log all access to patient records
  - Track modifications with user information
  - Timestamp all actions
  - IP address tracking
  
- **Compliance Reports**
  - HIPAA-compliant logging
  - Audit trail generation
  - Access statistics
  - User activity tracking

### 4. **Interoperability**
- **FHIR (Fast Healthcare Interoperability Resources) Support**
  - Convert patient records to FHIR JSON format
  - Standard-compliant data representation
  
- **HL7 Support**
  - Convert patient records to HL7 v2.5 format
  - Healthcare data exchange standard
  
- **Data Export & Sharing**
  - Secure data export in multiple formats
  - Provider-to-provider data sharing
  - Controlled access to external systems

### 5. **Performance & Scalability**
- Horizontal scaling capability
- Database indexing for fast queries
- Connection pooling
- Stateless architecture for load balancing

## Architecture

### Technology Stack

- **Framework**: Spring Boot 3.1.5
- **Database**: PostgreSQL (Production) / H2 (Development)
- **Security**: Spring Security + JWT
- **ORM**: Hibernate JPA
- **API**: RESTful Web Services
- **Encryption**: AES + Bouncy Castle
- **Authentication**: JWT (JSON Web Tokens)
- **Testing**: JUnit + Spring Test

### Project Structure

```
ehr-microservice/
├── domain/
│   └── model/
│       ├── PatientRecord.java
│       ├── Treatment.java
│       ├── Medication.java
│       ├── LabResult.java
│       ├── Diagnosis.java
│       ├── AuditLog.java
│       └── User.java
├── repository/
│   ├── PatientRecordRepository.java
│   ├── AuditLogRepository.java
│   └── UserRepository.java
├── service/
│   ├── PatientRecordManager.java
│   ├── InteroperabilityHandler.java
│   ├── AccessControlService.java
│   └── AuditTrailService.java
├── controller/
│   ├── PatientRecordController.java
│   ├── AuthenticationController.java
│   ├── InteroperabilityController.java
│   └── AuditLogController.java
├── security/
│   ├── JwtTokenProvider.java
│   ├── EncryptionService.java
│   ├── JwtAuthenticationFilter.java
│   └── CustomUserDetailsService.java
├── config/
│   ├── SecurityConfig.java
│   └── ApplicationConfig.java
└── exception/
    └── GlobalExceptionHandler.java
```

## API Endpoints

### Authentication Endpoints

#### 1. **User Login**
```
POST /api/v1/auth/login
Content-Type: application/json

{
  "username": "doctor@hospital.com",
  "password": "securePassword"
}

Response:
{
  "statusCode": 200,
  "message": "Login successful",
  "data": {
    "token": "eyJhbGc...",
    "type": "Bearer",
    "username": "doctor@hospital.com",
    "role": "DOCTOR",
    "organization": "City Hospital"
  }
}
```

#### 2. **User Registration**
```
POST /api/v1/auth/register
Content-Type: application/json

{
  "username": "newdoctor",
  "email": "newdoctor@hospital.com",
  "passwordHash": "securePassword",
  "firstName": "John",
  "lastName": "Doe",
  "licenseNumber": "MD123456",
  "specialty": "Cardiology",
  "organization": "City Hospital",
  "role": "DOCTOR"
}

Response:
{
  "statusCode": 201,
  "message": "User registered successfully",
  "data": {
    "userId": "uuid-123",
    "username": "newdoctor",
    "email": "newdoctor@hospital.com",
    "role": "DOCTOR",
    "organization": "City Hospital"
  }
}
```

#### 3. **Verify Token**
```
GET /api/v1/auth/verify-token
Authorization: Bearer eyJhbGc...

Response:
{
  "statusCode": 200,
  "message": "Token is valid",
  "data": {
    "valid": true
  }
}
```

### Patient Record Endpoints

#### 1. **Get Patient Record**
```
GET /api/v1/patients/{patientId}
Authorization: Bearer {token}

Response:
{
  "statusCode": 200,
  "message": "Patient record retrieved successfully",
  "data": {
    "id": "uuid-123",
    "patientId": "P-12345",
    "firstName": "Jane",
    "lastName": "Smith",
    "email": "jane@example.com",
    "dateOfBirth": "1990-05-15",
    "gender": "Female",
    "bloodType": "O+",
    "allergies": "Penicillin",
    "treatments": [...],
    "medications": [...],
    "labResults": [...],
    "diagnoses": [...]
  }
}
```

#### 2. **Create Patient Record**
```
POST /api/v1/patients
Authorization: Bearer {token}
Content-Type: application/json

{
  "patientId": "P-12345",
  "firstName": "Jane",
  "lastName": "Smith",
  "email": "jane@example.com",
  "phoneNumber": "+1-555-0123",
  "dateOfBirth": "1990-05-15",
  "gender": "Female",
  "bloodType": "O+",
  "address": "123 Main St, City, State",
  "medicalHistory": "Type 2 Diabetes",
  "allergies": "Penicillin"
}

Response:
{
  "statusCode": 201,
  "message": "Patient record created successfully",
  "data": {...}
}
```

#### 3. **Update Patient Record**
```
PUT /api/v1/patients/{recordId}
Authorization: Bearer {token}
Content-Type: application/json

{
  "firstName": "Jane",
  "lastName": "Smith",
  "phoneNumber": "+1-555-0124",
  "medicalHistory": "Type 2 Diabetes, Hypertension",
  "allergies": "Penicillin, Aspirin"
}

Response:
{
  "statusCode": 200,
  "message": "Patient record updated successfully",
  "data": {...}
}
```

#### 4. **Delete Patient Record**
```
DELETE /api/v1/patients/{recordId}
Authorization: Bearer {token}

Response:
{
  "statusCode": 200,
  "message": "Patient record deleted successfully",
  "data": "Record ID: uuid-123"
}
```

#### 5. **Search Patients**
```
GET /api/v1/patients/search?term=smith
Authorization: Bearer {token}

Response:
{
  "statusCode": 200,
  "message": "Search completed successfully",
  "data": [
    {...patient records matching search term...}
  ]
}
```

### Interoperability Endpoints

#### 1. **Export Patient Record (FHIR)**
```
GET /api/v1/interoperability/export/{recordId}?format=FHIR
Authorization: Bearer {token}

Response:
{
  "statusCode": 200,
  "message": "Patient record exported successfully in FHIR format",
  "data": "{\"resourceType\": \"Patient\", ...}"
}
```

#### 2. **Export Patient Record (HL7)**
```
GET /api/v1/interoperability/export/{recordId}?format=HL7
Authorization: Bearer {token}

Response:
{
  "statusCode": 200,
  "message": "Patient record exported successfully in HL7 format",
  "data": "MSH|^~\\&|EHRSystem|..."
}
```

#### 3. **Share Patient Record**
```
POST /api/v1/interoperability/share/{recordId}
Authorization: Bearer {token}
Content-Type: application/json

{
  "providerId": "PROV-456",
  "providerName": "Regional Medical Center"
}

Response:
{
  "statusCode": 200,
  "message": "Patient record shared successfully with provider: Regional Medical Center",
  "data": "Shared with: Regional Medical Center"
}
```

#### 4. **Get Diagnoses in Standard Format**
```
GET /api/v1/interoperability/diagnoses/{recordId}
Authorization: Bearer {token}

Response:
{
  "statusCode": 200,
  "message": "Diagnoses retrieved in standard format",
  "data": [
    {
      "id": "uuid-1",
      "diagnosisCode": "E11",
      "diagnosisName": "Type 2 Diabetes Mellitus",
      "diagnosisDate": "2023-01-15",
      "status": "CONFIRMED"
    }
  ]
}
```

### Audit & Compliance Endpoints

#### 1. **Get Patient Audit Logs**
```
GET /api/v1/audit/patient/{recordId}
Authorization: Bearer {token}

Response:
{
  "statusCode": 200,
  "message": "Audit logs retrieved successfully",
  "data": [
    {
      "id": "uuid-1",
      "action": "VIEW",
      "userId": "user-123",
      "userName": "Dr. Smith",
      "actionDate": "2024-12-03T10:30:00",
      "description": "Patient record accessed",
      "ipAddress": "192.168.1.1"
    }
  ]
}
```

#### 2. **Get User Audit Logs**
```
GET /api/v1/audit/user/{userId}
Authorization: Bearer {token}

Response:
{
  "statusCode": 200,
  "message": "User audit logs retrieved successfully",
  "data": [...]
}
```

#### 3. **Get Audit Logs by Date Range**
```
GET /api/v1/audit/date-range?startDate=2024-12-01&endDate=2024-12-31
Authorization: Bearer {token}

Response:
{
  "statusCode": 200,
  "message": "Audit logs retrieved for date range successfully",
  "data": [...]
}
```

#### 4. **Generate Compliance Report**
```
GET /api/v1/audit/compliance-report?startDate=2024-12-01&endDate=2024-12-31
Authorization: Bearer {token}

Response:
{
  "statusCode": 200,
  "message": "Compliance report generated successfully",
  "data": "COMPLIANCE REPORT\n==================\n..."
}
```

## Security Measures

### 1. **Authentication**
- JWT-based token authentication
- Secure password hashing with BCrypt (12 rounds)
- Token expiration (24 hours configurable)
- Token validation on every request

### 2. **Authorization**
- Role-Based Access Control (RBAC)
- Method-level security annotations
- Fine-grained permission control
- Resource-level authorization checks

### 3. **Data Protection**
- AES-256 encryption for sensitive data
- HTTPS for all communications
- Encrypted storage of passwords
- PII encryption at rest

### 4. **Audit & Logging**
- All access logged with user information
- Action timestamps and IP addresses
- Modification tracking
- Access statistics

### 5. **CORS Configuration**
- Controlled CORS policies
- Allowed origins configuration
- Credential handling
- Preflight request support

## Database Configuration

### PostgreSQL Configuration (Production)

Update `application.properties`:
```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/ehr_db
spring.datasource.username=postgres
spring.datasource.password=your_password
```

### H2 Configuration (Development/Testing)

Update `application.properties`:
```properties
spring.datasource.url=jdbc:h2:mem:testdb
spring.datasource.driverClassName=org.h2.Driver
spring.datasource.username=sa
spring.datasource.password=
```

## Getting Started

### Prerequisites
- Java 17 or higher
- Maven 3.6.0 or higher
- PostgreSQL 12 or higher (for production)
- IDE (IntelliJ IDEA, VS Code, etc.)

### Installation

1. **Clone the repository**
```bash
git clone https://github.com/yourusername/ehr-microservice.git
cd ehr-microservice
```

2. **Build the project**
```bash
mvn clean install
```

3. **Configure database**
- Update `application.properties` with your database credentials

4. **Run the application**
```bash
mvn spring-boot:run
```

5. **Access the application**
- API: http://localhost:8080/api/v1
- Health check: http://localhost:8080/actuator/health

## Testing

Run the test suite:
```bash
mvn test
```

## Deployment

### Docker Deployment

Build Docker image:
```bash
docker build -t ehr-microservice:latest .
```

Run container:
```bash
docker run -p 8080:8080 \
  -e SPRING_DATASOURCE_URL=jdbc:postgresql://db:5432/ehr_db \
  -e SPRING_DATASOURCE_USERNAME=postgres \
  -e SPRING_DATASOURCE_PASSWORD=password \
  ehr-microservice:latest
```

### Kubernetes Deployment

Apply Kubernetes manifests:
```bash
kubectl apply -f k8s/
```

## Performance Optimization

- Database connection pooling
- Query optimization with indexes
- Caching strategies (where applicable)
- Asynchronous processing for heavy operations
- Stateless architecture for horizontal scaling

## Monitoring & Metrics

- Spring Boot Actuator endpoints
- Health checks at `/actuator/health`
- Metrics at `/actuator/metrics`
- Custom logging with SLF4J

## Compliance & Standards

- **HIPAA** compliant audit logging
- **FHIR** (HL7 FHIR R4) standard support
- **HL7** v2.5 standard support
- **GDPR** data protection measures
- **SOC 2** security controls

## Error Handling

Global exception handling with meaningful error messages:
- 400: Bad Request (Invalid input)
- 401: Unauthorized (Authentication failed)
- 403: Forbidden (Access denied)
- 404: Not Found (Resource not found)
- 500: Internal Server Error

## Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Submit a pull request

## License

MIT License - See LICENSE file for details

## Support

For support and questions:
- Email: support@healthcareapp.com
- Issues: GitHub Issues
- Documentation: /docs folder

## Roadmap

- [ ] Mobile app integration
- [ ] Advanced analytics dashboard
- [ ] AI-based diagnosis support
- [ ] Telemedicine integration
- [ ] Real-time notifications
- [ ] Multi-language support

---

**Version**: 1.0.0  
**Last Updated**: December 2024

