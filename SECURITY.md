# Security Documentation - EHR Microservice

## Table of Contents
1. [Security Overview](#security-overview)
2. [Authentication & Authorization](#authentication--authorization)
3. [Data Protection](#data-protection)
4. [Audit & Compliance](#audit--compliance)
5. [Vulnerability Management](#vulnerability-management)
6. [Security Best Practices](#security-best-practices)
7. [Incident Response](#incident-response)

---

## Security Overview

### Security Goals
1. **Confidentiality**: Protect patient data from unauthorized access
2. **Integrity**: Ensure data accuracy and completeness
3. **Availability**: Maintain service availability for healthcare providers
4. **Accountability**: Maintain complete audit trails of all actions

### Compliance Standards
- **HIPAA** (Health Insurance Portability and Accountability Act)
- **GDPR** (General Data Protection Regulation)
- **FHIR** (Fast Healthcare Interoperability Resources)
- **HL7** (Health Level 7)
- **SOC 2** Type II

---

## Authentication & Authorization

### JWT (JSON Web Token) Authentication

**Token Structure**
```
Header: {
  "alg": "HS512",
  "typ": "JWT"
}

Payload: {
  "sub": "username",
  "iat": 1701609000,
  "exp": 1701695400
}

Signature: HMACSHA512(base64(header) + "." + base64(payload), secret)
```

**Token Configuration**
```properties
jwt.secret=your_super_secret_key_change_in_production_with_at_least_256_bits
jwt.expiration=86400000  # 24 hours in milliseconds
```

### Password Security

**Password Requirements**
- Minimum 12 characters
- Mix of uppercase and lowercase letters
- Numbers and special characters
- No dictionary words or common patterns

**Password Hashing**
```java
BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder(12);
String hashedPassword = passwordEncoder.encode(plainPassword);
```

### Role-Based Access Control (RBAC)

**User Roles**
1. **DOCTOR** - Can create, read, update records; export and share data
2. **NURSE** - Can create, read, update records; view medications
3. **PHARMACIST** - Can read records; manage medications
4. **LAB_TECHNICIAN** - Can create and manage lab results
5. **HEALTHCARE_PROVIDER** - Can read records; export and share data
6. **ADMINISTRATOR** - Full access; user management; audit logs
7. **PATIENT** - Can read their own records only

**Permission Matrix**
```
Action              DOCTOR  NURSE  PHARMACIST  LAB_TECH  ADMIN  PROVIDER  PATIENT
Create Record         ✓       ✓        ✗          ✗        ✓       ✗        ✗
Read Record           ✓       ✓        ✓          ✓        ✓       ✓        ✓*
Update Record         ✓       ✓        ✗          ✗        ✓       ✗        ✗
Delete Record         ✗       ✗        ✗          ✗        ✓       ✗        ✗
Export Data           ✓       ✗        ✗          ✗        ✓       ✓        ✗
Share Data            ✓       ✗        ✗          ✗        ✓       ✓        ✗
View Audit Logs       ✓*      ✗        ✗          ✗        ✓       ✗        ✗
Manage Users          ✗       ✗        ✗          ✗        ✓       ✗        ✗

* Limited to own records
```

---

## Data Protection

### Encryption at Rest

**AES-256 Encryption**
```java
// Encrypt sensitive fields
String encryptedEmail = encryptionService.encrypt(email);
String encryptedPhone = encryptionService.encrypt(phoneNumber);
String encryptedAddress = encryptionService.encrypt(address);

// Decrypt when needed
String decryptedEmail = encryptionService.decrypt(encryptedEmail);
```

**Encrypted Fields**
- Email addresses
- Phone numbers
- Physical addresses
- Social Security Numbers (if stored)
- Medical record details (configurable)

### Encryption in Transit

**HTTPS/TLS Configuration**
```properties
# Enable HTTPS
server.ssl.enabled=true
server.ssl.key-store=classpath:keystore.jks
server.ssl.key-store-password=${SSL_KEYSTORE_PASSWORD}
server.ssl.key-store-type=JKS
server.ssl.key-alias=ehr-microservice

# Enforce HTTPS
server.http2.enabled=true
```

**SSL Certificate**
- Use valid certificate from trusted CA
- Implement certificate rotation
- Monitor certificate expiration

### Database Security

**PostgreSQL Configuration**
```sql
-- Create user with limited privileges
CREATE ROLE ehr_app WITH LOGIN PASSWORD 'strong_password';

-- Grant table privileges
GRANT SELECT, INSERT, UPDATE, DELETE ON patient_records TO ehr_app;
GRANT SELECT ON audit_logs TO ehr_app;

-- Revoke dangerous privileges
REVOKE SUPERUSER ON ehr_app;

-- SSL connection
ssl = on
```

**Connection Security**
```properties
spring.datasource.hikari.maximum-pool-size=20
spring.datasource.hikari.minimum-idle=5
spring.jpa.properties.hibernate.jdbc.batch_size=20
```

### Data Masking

**Production Data Access**
```java
// Mask sensitive data in logs and exports
private String maskEmail(String email) {
    return email.replaceAll("(?<=.{2}).(?=[^@]*@)", "*");
}

private String maskPhone(String phone) {
    return phone.replaceAll("\\d(?=\\d{4})", "*");
}
```

---

## Audit & Compliance

### Audit Trail

**Logged Actions**
- CREATE: New record creation
- READ: Record access
- UPDATE: Record modification
- DELETE: Record deletion
- EXPORT: Data export
- SHARE: Data sharing with external providers
- LOGIN: User authentication
- LOGOUT: User logout

**Audit Log Details**
```json
{
  "id": "uuid-123",
  "patientRecordId": "uuid-456",
  "userId": "user-789",
  "userName": "Dr. Smith",
  "action": "UPDATE",
  "description": "Patient medications updated",
  "changedFields": "medications",
  "oldValue": "[Aspirin]",
  "newValue": "[Aspirin, Metformin]",
  "userRole": "DOCTOR",
  "ipAddress": "192.168.1.100",
  "actionDate": "2024-12-03T10:30:00",
  "status": "SUCCESS"
}
```

### HIPAA Compliance

**Administrative Controls**
- Access controls based on role
- Workforce security policies
- Information access management
- User authentication and authorization

**Physical Controls**
- Facility access controls
- Workstation security
- Workstation use policies
- Device and media controls

**Technical Safeguards**
- Access controls (unique IDs, authentication)
- Encryption and decryption
- Audit controls (comprehensive logging)
- Integrity controls (checksums)
- Transmission security (TLS)

**Organizational Standards**
- Privacy policies and procedures
- Workforce security awareness training
- Incident response procedures
- Business associate agreements

### Compliance Reporting

**Generate Compliance Report**
```bash
curl -X GET "http://localhost:8080/api/v1/audit/compliance-report?startDate=2024-12-01&endDate=2024-12-31" \
  -H "Authorization: Bearer {token}"
```

**Report Contents**
- Total activities by date range
- Activities by action type
- Activities by user
- Activities by patient record
- Failed access attempts
- Export and share activities

---

## Vulnerability Management

### OWASP Top 10 Protection

**1. Injection (SQL, NoSPA, OS)**
- Use parameterized queries
- ORM with prepared statements
- Input validation

**2. Broken Authentication**
- JWT-based authentication
- Password strength requirements
- Session timeout management
- Multi-factor authentication (future)

**3. Sensitive Data Exposure**
- AES-256 encryption at rest
- TLS/HTTPS in transit
- No sensitive data in logs
- Data masking

**4. XML External Entities (XXE)**
- Disable external entity processing
- Use secure XML parsers

**5. Broken Access Control**
- RBAC implementation
- Method-level security
- Resource authorization checks
- Regular access reviews

**6. Security Misconfiguration**
- Principle of least privilege
- Security headers
- Secure defaults
- Regular security audits

**7. Cross-Site Scripting (XSS)**
- Input sanitization
- Output encoding
- Content Security Policy headers

**8. Insecure Deserialization**
- Avoid dangerous deserialization
- Use whitelist approach
- Validate serialized objects

**9. Using Components with Known Vulnerabilities**
- Regular dependency updates
- Vulnerability scanning
- Software composition analysis

**10. Insufficient Logging & Monitoring**
- Comprehensive audit trails
- Real-time alerting
- Log retention
- Security information and event management (SIEM)

### Dependency Vulnerability Scanning

```bash
# Check for vulnerabilities
mvn dependency-check:check

# Update dependencies
mvn dependency-update-report:report

# Generate security report
mvn security:check
```

### Security Headers

```java
@Configuration
public class SecurityHeadersConfig {
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http.headers()
            .contentSecurityPolicy("default-src 'self'")
            .and()
            .xssProtection()
            .and()
            .frameOptions().deny()
            .and()
            .httpStrictTransportSecurity()
            .maxAgeInSeconds(31536000)
            .includeSubDomains(true);
        return http.build();
    }
}
```

---

## Security Best Practices

### Code Security

**1. Input Validation**
```java
@PostMapping
public ResponseEntity<?> createPatient(@Valid @RequestBody PatientRecord patient) {
    // Validation annotations ensure data integrity
}
```

**2. Output Encoding**
```java
// Always encode output to prevent XSS
String encoded = HtmlUtils.htmlEscape(input);
```

**3. Error Handling**
```java
// Don't expose internal details in errors
try {
    // code
} catch (Exception e) {
    log.error("Internal error", e);
    return ResponseDTO.error(500, "Internal Server Error", "An error occurred");
}
```

### Operational Security

**1. Environment Variables**
```bash
# Never commit secrets
export SPRING_DATASOURCE_PASSWORD='secure_password'
export JWT_SECRET='your_jwt_secret'
export SSL_KEYSTORE_PASSWORD='keystore_password'
```

**2. Credentials Management**
- Use secrets management systems
- Rotate credentials regularly
- Audit credential access
- Never hardcode credentials

**3. Logging Security**
```properties
# Don't log sensitive data
logging.level.org.springframework.security=INFO
# Implement log filtering for credentials
```

---

## Incident Response

### Incident Classification

**Severity 1 (Critical)**
- Data breach confirmed
- Service completely unavailable
- Regulatory violation
- Response time: Immediate

**Severity 2 (High)**
- Partial service degradation
- Potential data exposure
- Suspicious activity detected
- Response time: 1 hour

**Severity 3 (Medium)**
- Performance issues
- Failed authentication attempts
- Configuration errors
- Response time: 4 hours

**Severity 4 (Low)**
- Non-critical functionality impaired
- Documentation needs updates
- Response time: 1 business day

### Incident Response Procedure

1. **Detection**
   - Automated alerts
   - Security monitoring
   - User reports

2. **Analysis**
   - Gather evidence
   - Determine scope
   - Assess impact
   - Classify severity

3. **Containment**
   - Isolate affected systems
   - Disable compromised accounts
   - Block suspicious traffic
   - Preserve logs

4. **Eradication**
   - Patch vulnerabilities
   - Remove malware
   - Reset credentials
   - Update configurations

5. **Recovery**
   - Restore from backups
   - Verify integrity
   - Monitor closely
   - Document changes

6. **Post-Incident**
   - Root cause analysis
   - Identify lessons learned
   - Implement preventive measures
   - Update security policies
   - Communicate findings

### Security Incident Contacts

- Security Team Lead: security@healthcareapp.com
- Incident Commander: incident-commander@healthcareapp.com
- Legal/Compliance: compliance@healthcareapp.com
- Executive Escalation: ciso@healthcareapp.com

### Data Breach Notification

- Notify affected individuals within 72 hours
- Report to regulatory bodies if required
- Document all notifications
- Implement credit monitoring (if applicable)

---

## Regular Security Activities

### Weekly
- [ ] Review suspicious access patterns
- [ ] Check for failed login attempts
- [ ] Monitor system resources
- [ ] Review new alerts

### Monthly
- [ ] Conduct security training
- [ ] Review and update security policies
- [ ] Audit user access permissions
- [ ] Generate compliance reports

### Quarterly
- [ ] Penetration testing
- [ ] Vulnerability assessment
- [ ] Security architecture review
- [ ] Disaster recovery testing

### Annually
- [ ] Comprehensive security audit
- [ ] Compliance certification renewal
- [ ] Security policy updates
- [ ] Employee security training

---

## Security Contacts and Resources

**Internal**
- Security Team: security@healthcareapp.com
- Legal/Privacy: privacy@healthcareapp.com
- Compliance: compliance@healthcareapp.com

**External Resources**
- OWASP: https://owasp.org
- NIST: https://www.nist.gov/
- HIPAA: https://www.hhs.gov/hipaa
- GDPR: https://gdpr-info.eu

---

**Document Version**: 1.0  
**Last Updated**: December 2024  
**Next Review**: June 2025

