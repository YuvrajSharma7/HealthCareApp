# Quick Start Guide - EHR Microservice

## 5-Minute Quick Start

### Prerequisites
- Java 17+
- Maven 3.6+
- Docker & Docker Compose

### Option 1: Docker Compose (Recommended for Quick Start)

```bash
# Navigate to project directory
cd ehr-microservice

# Start services with one command
docker-compose up -d

# Verify services are running
docker-compose ps

# Check application health
curl http://localhost:8080/api/v1/auth/login

# View logs
docker-compose logs -f ehr-service
```

**Access the application:**
- API Base URL: `http://localhost:8080/api/v1`
- PostgreSQL: `localhost:5432` (user: postgres, password: password)

### Option 2: Local Development

```bash
# Clone repository
git clone https://github.com/yourusername/ehr-microservice.git
cd ehr-microservice

# Build project
mvn clean package

# Create database (PostgreSQL)
psql -U postgres -c "CREATE DATABASE ehr_db;"

# Update application.properties with database credentials

# Run application
mvn spring-boot:run

# Application will start on http://localhost:8080
```

---

## First API Calls

### 1. Register a New Doctor

```bash
curl -X POST http://localhost:8080/api/v1/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "dr_smith",
    "email": "smith@hospital.com",
    "passwordHash": "Password123!Secure",
    "firstName": "John",
    "lastName": "Smith",
    "licenseNumber": "MD-123456",
    "specialty": "Cardiology",
    "organization": "City Hospital",
    "role": "DOCTOR"
  }'
```

**Response:**
```json
{
  "statusCode": 201,
  "message": "User registered successfully",
  "data": {
    "userId": "uuid-123",
    "username": "dr_smith",
    "email": "smith@hospital.com",
    "role": "DOCTOR",
    "organization": "City Hospital"
  }
}
```

### 2. Login

```bash
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "dr_smith",
    "password": "Password123!Secure"
  }'
```

**Response (save the token):**
```json
{
  "statusCode": 200,
  "message": "Login successful",
  "data": {
    "token": "eyJhbGciOiJIUzUxMiJ9.eyJzdWIiOiJkcl9zbWl0aCIsImlhdCI6MTcwMTYwOTAwMCwiZXhwIjoxNzAxNjk1NDAwfQ.xxxxx",
    "type": "Bearer",
    "username": "dr_smith",
    "role": "DOCTOR",
    "organization": "City Hospital"
  }
}
```

### 3. Create a Patient Record

```bash
# Save token from login response
TOKEN="eyJhbGciOiJIUzUxMiJ9..."

curl -X POST http://localhost:8080/api/v1/patients \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "patientId": "P-00001",
    "firstName": "Jane",
    "lastName": "Doe",
    "email": "jane.doe@email.com",
    "phoneNumber": "+1-555-0123",
    "dateOfBirth": "1990-05-15",
    "gender": "Female",
    "bloodType": "O+",
    "address": "123 Main St, City, State 12345",
    "medicalHistory": "Type 2 Diabetes",
    "allergies": "Penicillin"
  }'
```

### 4. Retrieve Patient Record

```bash
curl -X GET http://localhost:8080/api/v1/patients/P-00001 \
  -H "Authorization: Bearer $TOKEN"
```

### 5. Export Patient Record (FHIR Format)

```bash
curl -X GET "http://localhost:8080/api/v1/interoperability/export/{recordId}?format=FHIR" \
  -H "Authorization: Bearer $TOKEN"
```

### 6. View Audit Logs

```bash
curl -X GET http://localhost:8080/api/v1/audit/patient/{recordId} \
  -H "Authorization: Bearer $TOKEN"
```

---

## Common Commands

### Docker Commands

```bash
# Start services
docker-compose up -d

# Stop services
docker-compose down

# View service logs
docker-compose logs -f ehr-service

# View database logs
docker-compose logs -f postgres

# Execute command in container
docker-compose exec ehr-service bash

# Rebuild images
docker-compose build --no-cache

# Remove all containers and volumes
docker-compose down -v
```

### Database Commands

```bash
# Connect to database
psql -h localhost -U postgres ehr_db

# View tables
\dt

# Query patient records
SELECT * FROM patient_records;

# Query audit logs
SELECT * FROM audit_logs ORDER BY action_date DESC LIMIT 10;

# Count active patients
SELECT COUNT(*) FROM patient_records WHERE status = 'ACTIVE';
```

### Useful API Endpoints

```bash
# Health check
curl http://localhost:8080/actuator/health

# Application metrics
curl http://localhost:8080/actuator/metrics

# Database metrics
curl http://localhost:8080/actuator/metrics/db.connection.active
```

---

## Troubleshooting

### Problem: Port 8080 already in use

```bash
# Find process using port
lsof -i :8080

# Kill process (or change port in docker-compose.yml)
kill -9 <PID>
```

### Problem: Database connection failed

```bash
# Check if PostgreSQL is running
docker-compose ps

# Restart PostgreSQL
docker-compose restart postgres

# Check PostgreSQL logs
docker-compose logs postgres
```

### Problem: Authentication token expired

```bash
# Get new token by logging in again
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username": "dr_smith", "password": "Password123!Secure"}'
```

### Problem: Build fails with Maven

```bash
# Clear Maven cache
mvn clean

# Update dependencies
mvn dependency-update-report:report

# Rebuild
mvn clean package
```

---

## Environment Configuration

### Default Configuration (Docker Compose)

```properties
Database:
- Host: postgres:5432
- Database: ehr_db
- User: postgres
- Password: password

JWT:
- Secret: your_jwt_secret_key_change_this_in_production_with_at_least_256_bits
- Expiration: 86400000 (24 hours)

Server:
- Port: 8080
- Context Path: /api/v1
```

### Customization

Edit `docker-compose.yml` or `application.properties`:

```properties
# Change database credentials
spring.datasource.username=custom_user
spring.datasource.password=custom_password

# Change JWT expiration (in milliseconds)
jwt.expiration=172800000  # 48 hours

# Change logging level
logging.level.com.healthcare.ehr=DEBUG
```

---

## Next Steps

1. **Read Full Documentation**
   - README.md - Complete feature overview
   - API_DOCUMENTATION.md - Detailed API reference
   - DEPLOYMENT_GUIDE.md - Production deployment
   - SECURITY.md - Security implementation

2. **Explore the API**
   - Try all CRUD operations on patient records
   - Test different user roles and permissions
   - Export data in FHIR/HL7 formats
   - Review audit trails and compliance reports

3. **Customize for Your Needs**
   - Update patient fields as needed
   - Add custom business logic
   - Integrate with your systems
   - Configure user roles and permissions

4. **Deploy to Production**
   - Follow deployment guide
   - Configure production database
   - Set up monitoring and alerts
   - Implement backup strategy

---

## Default Test Credentials

After running `docker-compose up -d`, you can create users with:

```bash
# Admin user
Username: admin
Email: admin@hospital.com
Password: AdminPassword123!
Role: ADMINISTRATOR

# Doctor user
Username: dr_johnson
Email: johnson@hospital.com
Password: DoctorPassword123!
Role: DOCTOR

# Nurse user
Username: nurse_smith
Email: smith@hospital.com
Password: NursePassword123!
Role: NURSE
```

---

## Performance Tips

- Keep JWT tokens cached to reduce database hits
- Use date range filters for audit queries
- Index frequently queried fields
- Monitor database connection pool
- Use pagination for large result sets
- Enable query caching where applicable

---

## Support

- **Documentation**: Check README.md and related guides
- **Issues**: Create GitHub issue with details
- **Questions**: Contact support@healthcareapp.com
- **Emergency**: Call incident response team

---

## Next: API Testing

Once everything is running:

1. Open Postman or Insomnia
2. Import the provided collection
3. Configure environment variables
4. Run sample requests
5. Explore all endpoints

**Enjoy using EHR Microservice! 🏥**

---

*For detailed information, refer to the complete documentation in this repository.*

