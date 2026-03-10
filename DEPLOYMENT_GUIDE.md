# Deployment Guide - EHR Microservice

## Table of Contents
1. [Development Environment Setup](#development-environment-setup)
2. [Docker Deployment](#docker-deployment)
3. [Kubernetes Deployment](#kubernetes-deployment)
4. [Production Checklist](#production-checklist)
5. [Monitoring and Logging](#monitoring-and-logging)
6. [Backup and Recovery](#backup-and-recovery)

---

## Development Environment Setup

### Prerequisites
- Java 17 JDK
- Maven 3.6.0+
- PostgreSQL 12+
- Docker (optional)
- Git

### Local Setup

1. **Clone repository**
```bash
git clone https://github.com/yourusername/ehr-microservice.git
cd ehr-microservice
```

2. **Install dependencies**
```bash
mvn clean install
```

3. **Configure database**
- Create PostgreSQL database:
```sql
CREATE DATABASE ehr_db;
CREATE USER ehr_user WITH PASSWORD 'secure_password';
ALTER ROLE ehr_user SET client_encoding TO 'utf8';
ALTER ROLE ehr_user SET default_transaction_isolation TO 'read committed';
ALTER ROLE ehr_user SET default_transaction_deferrable TO on;
ALTER ROLE ehr_user SET default_transaction_read_only TO off;
GRANT ALL PRIVILEGES ON DATABASE ehr_db TO ehr_user;
```

4. **Update application.properties**
```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/ehr_db
spring.datasource.username=ehr_user
spring.datasource.password=secure_password
```

5. **Run application**
```bash
mvn spring-boot:run
```

6. **Verify startup**
- Check logs: `logs/ehr-microservice.log`
- Health endpoint: `http://localhost:8080/actuator/health`

---

## Docker Deployment

### Single Container

1. **Build application**
```bash
mvn clean package
```

2. **Build Docker image**
```bash
docker build -t ehr-microservice:1.0.0 .
```

3. **Run container**
```bash
docker run -d \
  -p 8080:8080 \
  -e SPRING_DATASOURCE_URL=jdbc:postgresql://host.docker.internal:5432/ehr_db \
  -e SPRING_DATASOURCE_USERNAME=ehr_user \
  -e SPRING_DATASOURCE_PASSWORD=secure_password \
  -e JWT_SECRET=your_secret_key_here \
  --name ehr-service \
  ehr-microservice:1.0.0
```

### Docker Compose (Multi-container)

1. **Start services**
```bash
docker-compose up -d
```

2. **Check services**
```bash
docker-compose ps
```

3. **View logs**
```bash
docker-compose logs -f ehr-service
```

4. **Stop services**
```bash
docker-compose down
```

### Docker Compose with Volumes

For persistent data:
```bash
docker-compose -f docker-compose.yml -f docker-compose.prod.yml up -d
```

---

## Kubernetes Deployment

### Prerequisites
- Kubernetes cluster (1.20+)
- kubectl configured
- Docker registry access

### Deployment Steps

1. **Create namespace**
```bash
kubectl create namespace ehr-system
```

2. **Create ConfigMap**
```bash
kubectl create configmap ehr-config \
  --from-literal=spring.jpa.hibernate.ddl-auto=update \
  --from-literal=server.port=8080 \
  -n ehr-system
```

3. **Create Secret**
```bash
kubectl create secret generic ehr-secrets \
  --from-literal=db-username=ehr_user \
  --from-literal=db-password=secure_password \
  --from-literal=jwt-secret=your_secret_key_here \
  -n ehr-system
```

4. **Deploy PostgreSQL**
```bash
kubectl apply -f k8s/postgres-deployment.yaml -n ehr-system
kubectl apply -f k8s/postgres-service.yaml -n ehr-system
```

5. **Deploy EHR Service**
```bash
kubectl apply -f k8s/ehr-deployment.yaml -n ehr-system
kubectl apply -f k8s/ehr-service.yaml -n ehr-system
```

6. **Verify deployment**
```bash
kubectl get deployments -n ehr-system
kubectl get pods -n ehr-system
kubectl get services -n ehr-system
```

7. **Access service**
```bash
kubectl port-forward -n ehr-system svc/ehr-service 8080:8080
```

### Kubernetes Files

**k8s/ehr-deployment.yaml**
```yaml
apiVersion: apps/v1
kind: Deployment
metadata:
  name: ehr-service
  namespace: ehr-system
spec:
  replicas: 3
  selector:
    matchLabels:
      app: ehr-service
  template:
    metadata:
      labels:
        app: ehr-service
    spec:
      containers:
      - name: ehr-service
        image: ehr-microservice:1.0.0
        imagePullPolicy: Always
        ports:
        - containerPort: 8080
          name: http
        env:
        - name: SPRING_DATASOURCE_URL
          value: jdbc:postgresql://postgres-service:5432/ehr_db
        - name: SPRING_DATASOURCE_USERNAME
          valueFrom:
            secretKeyRef:
              name: ehr-secrets
              key: db-username
        - name: SPRING_DATASOURCE_PASSWORD
          valueFrom:
            secretKeyRef:
              name: ehr-secrets
              key: db-password
        - name: JWT_SECRET
          valueFrom:
            secretKeyRef:
              name: ehr-secrets
              key: jwt-secret
        resources:
          requests:
            memory: "512Mi"
            cpu: "250m"
          limits:
            memory: "1Gi"
            cpu: "500m"
        livenessProbe:
          httpGet:
            path: /actuator/health
            port: 8080
          initialDelaySeconds: 30
          periodSeconds: 10
        readinessProbe:
          httpGet:
            path: /actuator/health/readiness
            port: 8080
          initialDelaySeconds: 5
          periodSeconds: 5
```

**k8s/ehr-service.yaml**
```yaml
apiVersion: v1
kind: Service
metadata:
  name: ehr-service
  namespace: ehr-system
spec:
  type: LoadBalancer
  ports:
  - port: 80
    targetPort: 8080
    protocol: TCP
    name: http
  selector:
    app: ehr-service
```

---

## Production Checklist

### Pre-Deployment
- [ ] Code review and testing completed
- [ ] Security scan passed
- [ ] Performance testing completed
- [ ] Database migration tested
- [ ] Backup strategy documented
- [ ] Disaster recovery plan documented
- [ ] Monitoring and alerting configured
- [ ] Load balancer configured
- [ ] SSL/TLS certificates ready
- [ ] DNS configured

### Infrastructure
- [ ] Production database provisioned
- [ ] Database backups scheduled
- [ ] Firewall rules configured
- [ ] VPN/Private network setup
- [ ] Load balancer health checks configured
- [ ] Auto-scaling policies defined
- [ ] Monitoring infrastructure ready
- [ ] Logging aggregation setup
- [ ] Alert routing configured
- [ ] On-call schedule published

### Application Configuration
- [ ] Environment variables set correctly
- [ ] JWT secret key rotated
- [ ] Database credentials secured
- [ ] CORS origins configured
- [ ] Rate limiting configured
- [ ] Logging level set appropriately
- [ ] Encryption keys secured
- [ ] SSL/TLS enabled
- [ ] Security headers configured
- [ ] API versioning strategy implemented

### Operational Readiness
- [ ] Documentation updated
- [ ] Runbooks created
- [ ] Team trained
- [ ] Incident response plan ready
- [ ] Escalation procedures documented
- [ ] Change management process followed
- [ ] Rollback procedure tested
- [ ] Zero-downtime deployment tested
- [ ] Performance baseline established
- [ ] SLAs defined and communicated

---

## Monitoring and Logging

### Application Metrics

```properties
# application.properties
management.endpoints.web.exposure.include=health,metrics,info
management.endpoint.health.show-details=when-authorized
management.metrics.export.prometheus.enabled=true
```

### Logging Configuration

```xml
<!-- logback-spring.xml -->
<configuration>
    <appender name="FILE" class="ch.qos.logback.core.rolling.RollingFileAppender">
        <file>logs/ehr-microservice.log</file>
        <rollingPolicy class="ch.qos.logback.core.rolling.SizeAndTimeBasedRollingPolicy">
            <fileNamePattern>logs/ehr-microservice.%d{yyyy-MM-dd}.%i.log</fileNamePattern>
            <maxFileSize>100MB</maxFileSize>
            <maxHistory>30</maxHistory>
        </rollingPolicy>
        <encoder>
            <pattern>%d{yyyy-MM-dd HH:mm:ss} - %msg%n</pattern>
        </encoder>
    </appender>
    
    <root level="INFO">
        <appender-ref ref="FILE"/>
    </root>
</configuration>
```

### Prometheus Metrics
- Application metrics: `/actuator/metrics`
- Health check: `/actuator/health`
- Database metrics: `/actuator/metrics/db.connection`

### Grafana Dashboard
- Create dashboard for application metrics
- Monitor response times
- Track error rates
- Monitor database performance
- Alert on SLA violations

---

## Backup and Recovery

### Database Backup

**Automated Daily Backup**
```bash
#!/bin/bash
BACKUP_DIR="/backups/ehr-db"
DATE=$(date +%Y%m%d_%H%M%S)

mkdir -p $BACKUP_DIR

pg_dump -h localhost -U ehr_user ehr_db | gzip > $BACKUP_DIR/ehr_db_$DATE.sql.gz

# Keep only last 30 days
find $BACKUP_DIR -name "*.sql.gz" -mtime +30 -delete
```

### Point-in-Time Recovery

```bash
# List available backups
ls -lh /backups/ehr-db/

# Restore from backup
gunzip -c /backups/ehr-db/ehr_db_backup.sql.gz | psql -U ehr_user ehr_db
```

### Backup Verification

```bash
# Test restore on separate database
createdb ehr_db_restore
gunzip -c backup.sql.gz | psql ehr_db_restore
# Verify data
psql ehr_db_restore -c "SELECT COUNT(*) FROM patient_records;"
```

---

## Scaling Strategy

### Horizontal Scaling

1. **Stateless Design**
   - No session state stored locally
   - Use external session store if needed
   - JWT for authentication across instances

2. **Load Balancing**
   - Round-robin distribution
   - Session affinity not required
   - Health checks for instance health

3. **Auto-Scaling Policy**
   - Scale up: CPU > 70% or Memory > 80%
   - Scale down: CPU < 30% for 10 minutes
   - Min instances: 2, Max instances: 10

### Vertical Scaling
- Increase container/VM resources
- Increase database memory/CPU
- Upgrade storage capacity

---

## Troubleshooting

### Common Issues

**Issue**: Database connection failures
```bash
# Check database connectivity
psql -h localhost -U ehr_user -d ehr_db -c "SELECT 1;"

# Check connection pool
curl http://localhost:8080/actuator/metrics/db.connection.active
```

**Issue**: High memory usage
```bash
# Adjust JVM heap size
JAVA_OPTS="-Xms512m -Xmx1024m"

# Monitor memory usage
curl http://localhost:8080/actuator/metrics/jvm.memory.used
```

**Issue**: API slowness
```bash
# Check query performance
psql ehr_db -c "EXPLAIN ANALYZE SELECT * FROM patient_records WHERE patient_id = 'P-00001';"

# Monitor request latency
curl http://localhost:8080/actuator/metrics/http.server.requests
```

---

## Contact and Support

- DevOps Team: devops@healthcareapp.com
- On-call: +1-555-ONCALL
- Documentation: /docs/deployment

---

**Last Updated**: December 2024  
**Version**: 1.0.0

