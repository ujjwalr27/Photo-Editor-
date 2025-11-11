# Deployment Guide - PhotoEditor

Complete guide for deploying PhotoEditor to production environments.

## Table of Contents
1. [Pre-Deployment Checklist](#pre-deployment-checklist)
2. [Environment Configuration](#environment-configuration)
3. [Database Setup](#database-setup)
4. [Storage Setup](#storage-setup)
5. [Docker Deployment](#docker-deployment)
6. [Kubernetes Deployment](#kubernetes-deployment)
7. [Cloud Platforms](#cloud-platforms)
8. [Monitoring & Logging](#monitoring--logging)
9. [Backup & Recovery](#backup--recovery)
10. [Security Hardening](#security-hardening)

## Pre-Deployment Checklist

### Configuration
- [ ] Change JWT secret to a strong 256-bit key
- [ ] Update CORS allowed origins to production domain
- [ ] Configure production database credentials
- [ ] Set up S3/MinIO production credentials
- [ ] Configure Redis with password
- [ ] Set appropriate file size limits
- [ ] Review and adjust connection pool sizes

### Security
- [ ] Enable HTTPS/TLS
- [ ] Configure firewall rules
- [ ] Set up rate limiting
- [ ] Enable audit logging
- [ ] Configure security headers
- [ ] Review file upload restrictions
- [ ] Set up secrets management (Vault/AWS Secrets Manager)

### Infrastructure
- [ ] Provision database (managed service recommended)
- [ ] Set up object storage (S3 or equivalent)
- [ ] Configure Redis cluster
- [ ] Set up load balancer
- [ ] Configure CDN for static assets
- [ ] Set up backup system
- [ ] Configure monitoring and alerting

## Environment Configuration

### Backend Environment Variables

```bash
# Database
DB_HOST=production-db.example.com
DB_PORT=5432
DB_NAME=photoeditor_prod
DB_USER=photoeditor_user
DB_PASSWORD=<strong-password>

# MinIO/S3
MINIO_ENDPOINT=https://s3.amazonaws.com
MINIO_ACCESS_KEY=<aws-access-key>
MINIO_SECRET_KEY=<aws-secret-key>
MINIO_BUCKET=photoeditor-prod

# Redis
REDIS_HOST=production-redis.example.com
REDIS_PORT=6379
REDIS_PASSWORD=<redis-password>

# JWT
JWT_SECRET=<256-bit-secret-key>
JWT_EXPIRATION=86400000  # 24 hours

# Application
SPRING_PROFILES_ACTIVE=production
SERVER_PORT=8080
LOGGING_LEVEL_ROOT=INFO
LOGGING_LEVEL_COM_PHOTOEDITOR=INFO
```

### Frontend Environment Variables

```bash
VITE_API_URL=https://api.photoeditor.example.com
VITE_ENV=production
```

### ML Service Environment Variables

```bash
MODEL_CACHE_DIR=/app/models
MAX_WORKERS=4
TIMEOUT=300
```

## Database Setup

### Managed PostgreSQL (Recommended)

#### AWS RDS
```bash
# Create RDS instance
aws rds create-db-instance \
  --db-instance-identifier photoeditor-prod \
  --db-instance-class db.t3.medium \
  --engine postgres \
  --engine-version 16.1 \
  --master-username photoeditor \
  --master-user-password <password> \
  --allocated-storage 100 \
  --storage-type gp3 \
  --backup-retention-period 7 \
  --multi-az
```

#### Google Cloud SQL
```bash
gcloud sql instances create photoeditor-prod \
  --database-version=POSTGRES_16 \
  --tier=db-n1-standard-2 \
  --region=us-central1 \
  --backup-start-time=03:00
```

### Connection Pooling

Update `application.yml`:
```yaml
spring:
  datasource:
    hikari:
      maximum-pool-size: 20
      minimum-idle: 5
      connection-timeout: 30000
      idle-timeout: 600000
      max-lifetime: 1800000
```

## Storage Setup

### AWS S3

```bash
# Create S3 bucket
aws s3 mb s3://photoeditor-prod

# Configure CORS
aws s3api put-bucket-cors \
  --bucket photoeditor-prod \
  --cors-configuration file://cors.json

# Enable versioning
aws s3api put-bucket-versioning \
  --bucket photoeditor-prod \
  --versioning-configuration Status=Enabled

# Configure lifecycle rules
aws s3api put-bucket-lifecycle-configuration \
  --bucket photoeditor-prod \
  --lifecycle-configuration file://lifecycle.json
```

**cors.json:**
```json
{
  "CORSRules": [
    {
      "AllowedOrigins": ["https://photoeditor.example.com"],
      "AllowedMethods": ["GET", "PUT", "POST", "DELETE"],
      "AllowedHeaders": ["*"],
      "MaxAgeSeconds": 3000
    }
  ]
}
```

**lifecycle.json:**
```json
{
  "Rules": [
    {
      "Id": "DeleteTempFiles",
      "Filter": {
        "Prefix": "temp/"
      },
      "Status": "Enabled",
      "Expiration": {
        "Days": 7
      }
    }
  ]
}
```

### CloudFront CDN

```bash
# Create CloudFront distribution
aws cloudfront create-distribution \
  --origin-domain-name photoeditor-prod.s3.amazonaws.com \
  --default-root-object index.html
```

## Docker Deployment

### Production Docker Compose

**docker-compose.prod.yml:**
```yaml
version: '3.8'

services:
  backend:
    image: photoeditor-backend:${VERSION}
    restart: always
    environment:
      - DB_HOST=${DB_HOST}
      - DB_USER=${DB_USER}
      - DB_PASSWORD=${DB_PASSWORD}
      - MINIO_ENDPOINT=${MINIO_ENDPOINT}
      - MINIO_ACCESS_KEY=${AWS_ACCESS_KEY}
      - MINIO_SECRET_KEY=${AWS_SECRET_KEY}
      - REDIS_HOST=${REDIS_HOST}
      - REDIS_PASSWORD=${REDIS_PASSWORD}
      - JWT_SECRET=${JWT_SECRET}
      - SPRING_PROFILES_ACTIVE=production
    ports:
      - "8080:8080"
    healthcheck:
      test: ["CMD", "curl", "-f", "http://localhost:8080/actuator/health"]
      interval: 30s
      timeout: 10s
      retries: 3
    deploy:
      resources:
        limits:
          cpus: '2'
          memory: 2G
        reservations:
          cpus: '1'
          memory: 1G
    logging:
      driver: "json-file"
      options:
        max-size: "10m"
        max-file: "3"

  frontend:
    image: photoeditor-frontend:${VERSION}
    restart: always
    ports:
      - "80:80"
      - "443:443"
    volumes:
      - ./ssl:/etc/nginx/ssl:ro
    depends_on:
      - backend
    deploy:
      resources:
        limits:
          cpus: '1'
          memory: 512M

  ml-service:
    image: photoeditor-ml:${VERSION}
    restart: always
    ports:
      - "8000:8000"
    deploy:
      resources:
        limits:
          cpus: '4'
          memory: 4G
        reservations:
          cpus: '2'
          memory: 2G
```

### Build & Deploy

```bash
# Build images
docker build -t photoeditor-backend:v1.0.0 ./backend
docker build -t photoeditor-frontend:v1.0.0 ./frontend
docker build -t photoeditor-ml:v1.0.0 ./ml-service

# Tag for registry
docker tag photoeditor-backend:v1.0.0 registry.example.com/photoeditor-backend:v1.0.0
docker tag photoeditor-frontend:v1.0.0 registry.example.com/photoeditor-frontend:v1.0.0
docker tag photoeditor-ml:v1.0.0 registry.example.com/photoeditor-ml:v1.0.0

# Push to registry
docker push registry.example.com/photoeditor-backend:v1.0.0
docker push registry.example.com/photoeditor-frontend:v1.0.0
docker push registry.example.com/photoeditor-ml:v1.0.0

# Deploy
VERSION=v1.0.0 docker-compose -f docker-compose.prod.yml up -d
```

## Kubernetes Deployment

### Backend Deployment

**k8s/backend-deployment.yaml:**
```yaml
apiVersion: apps/v1
kind: Deployment
metadata:
  name: photoeditor-backend
  labels:
    app: photoeditor
    component: backend
spec:
  replicas: 3
  selector:
    matchLabels:
      app: photoeditor
      component: backend
  template:
    metadata:
      labels:
        app: photoeditor
        component: backend
    spec:
      containers:
      - name: backend
        image: registry.example.com/photoeditor-backend:v1.0.0
        ports:
        - containerPort: 8080
        env:
        - name: DB_HOST
          valueFrom:
            secretKeyRef:
              name: photoeditor-secrets
              key: db-host
        - name: DB_PASSWORD
          valueFrom:
            secretKeyRef:
              name: photoeditor-secrets
              key: db-password
        - name: JWT_SECRET
          valueFrom:
            secretKeyRef:
              name: photoeditor-secrets
              key: jwt-secret
        resources:
          requests:
            memory: "1Gi"
            cpu: "500m"
          limits:
            memory: "2Gi"
            cpu: "2"
        livenessProbe:
          httpGet:
            path: /actuator/health
            port: 8080
          initialDelaySeconds: 30
          periodSeconds: 10
        readinessProbe:
          httpGet:
            path: /actuator/health
            port: 8080
          initialDelaySeconds: 20
          periodSeconds: 5
---
apiVersion: v1
kind: Service
metadata:
  name: photoeditor-backend
spec:
  selector:
    app: photoeditor
    component: backend
  ports:
  - port: 8080
    targetPort: 8080
  type: ClusterIP
---
apiVersion: autoscaling/v2
kind: HorizontalPodAutoscaler
metadata:
  name: photoeditor-backend-hpa
spec:
  scaleTargetRef:
    apiVersion: apps/v1
    kind: Deployment
    name: photoeditor-backend
  minReplicas: 3
  maxReplicas: 10
  metrics:
  - type: Resource
    resource:
      name: cpu
      target:
        type: Utilization
        averageUtilization: 70
```

### Ingress Configuration

**k8s/ingress.yaml:**
```yaml
apiVersion: networking.k8s.io/v1
kind: Ingress
metadata:
  name: photoeditor-ingress
  annotations:
    cert-manager.io/cluster-issuer: letsencrypt-prod
    nginx.ingress.kubernetes.io/ssl-redirect: "true"
    nginx.ingress.kubernetes.io/proxy-body-size: "50m"
spec:
  ingressClassName: nginx
  tls:
  - hosts:
    - photoeditor.example.com
    - api.photoeditor.example.com
    secretName: photoeditor-tls
  rules:
  - host: photoeditor.example.com
    http:
      paths:
      - path: /
        pathType: Prefix
        backend:
          service:
            name: photoeditor-frontend
            port:
              number: 80
  - host: api.photoeditor.example.com
    http:
      paths:
      - path: /
        pathType: Prefix
        backend:
          service:
            name: photoeditor-backend
            port:
              number: 8080
```

### Deploy to Kubernetes

```bash
# Create namespace
kubectl create namespace photoeditor

# Create secrets
kubectl create secret generic photoeditor-secrets \
  --from-literal=db-host=<db-host> \
  --from-literal=db-password=<db-password> \
  --from-literal=jwt-secret=<jwt-secret> \
  -n photoeditor

# Apply configurations
kubectl apply -f k8s/ -n photoeditor

# Check status
kubectl get pods -n photoeditor
kubectl get services -n photoeditor
kubectl get ingress -n photoeditor
```

## Cloud Platforms

### AWS Elastic Beanstalk

```bash
# Initialize EB
eb init -p docker photoeditor

# Create environment
eb create photoeditor-prod \
  --instance-type t3.medium \
  --envvars \
    DB_HOST=<rds-endpoint>,\
    JWT_SECRET=<secret>

# Deploy
eb deploy
```

### Google Cloud Run

```bash
# Deploy backend
gcloud run deploy photoeditor-backend \
  --image gcr.io/project-id/photoeditor-backend \
  --platform managed \
  --region us-central1 \
  --allow-unauthenticated \
  --memory 2Gi \
  --cpu 2 \
  --set-env-vars="DB_HOST=<db-host>,JWT_SECRET=<secret>"

# Deploy frontend
gcloud run deploy photoeditor-frontend \
  --image gcr.io/project-id/photoeditor-frontend \
  --platform managed \
  --region us-central1 \
  --allow-unauthenticated
```

### Azure Container Apps

```bash
# Create container app
az containerapp create \
  --name photoeditor-backend \
  --resource-group photoeditor-rg \
  --environment photoeditor-env \
  --image registry.example.com/photoeditor-backend:v1.0.0 \
  --target-port 8080 \
  --ingress external \
  --min-replicas 2 \
  --max-replicas 10 \
  --cpu 2 \
  --memory 4Gi \
  --env-vars \
    DB_HOST=<db-host> \
    JWT_SECRET=secretref:jwt-secret
```

## Monitoring & Logging

### Prometheus + Grafana

**prometheus.yml:**
```yaml
global:
  scrape_interval: 15s

scrape_configs:
  - job_name: 'photoeditor-backend'
    metrics_path: '/actuator/prometheus'
    static_configs:
      - targets: ['backend:8080']
```

**grafana-dashboard.json:** (Import existing Spring Boot dashboards)

### ELK Stack

**logstash.conf:**
```conf
input {
  tcp {
    port => 5000
    codec => json
  }
}

filter {
  if [application] == "photoeditor" {
    mutate {
      add_field => { "[@metadata][index]" => "photoeditor-%{+YYYY.MM.dd}" }
    }
  }
}

output {
  elasticsearch {
    hosts => ["elasticsearch:9200"]
    index => "%{[@metadata][index]}"
  }
}
```

### Application Logging

Update `application.yml`:
```yaml
logging:
  level:
    root: INFO
    com.photoeditor: INFO
  pattern:
    console: "%d{yyyy-MM-dd HH:mm:ss} - %logger{36} - %msg%n"
  file:
    name: /var/log/photoeditor/application.log
    max-size: 10MB
    max-history: 30
```

## Backup & Recovery

### Database Backups

```bash
# Automated daily backup
0 2 * * * pg_dump -h $DB_HOST -U $DB_USER photoeditor_prod | gzip > /backups/photoeditor_$(date +\%Y\%m\%d).sql.gz

# AWS RDS automated backups
aws rds modify-db-instance \
  --db-instance-identifier photoeditor-prod \
  --backup-retention-period 30 \
  --preferred-backup-window "03:00-04:00"
```

### S3 Backup

```bash
# Enable versioning
aws s3api put-bucket-versioning \
  --bucket photoeditor-prod \
  --versioning-configuration Status=Enabled

# Cross-region replication
aws s3api put-bucket-replication \
  --bucket photoeditor-prod \
  --replication-configuration file://replication.json
```

### Disaster Recovery Plan

1. **RPO (Recovery Point Objective)**: 24 hours
2. **RTO (Recovery Time Objective)**: 4 hours
3. **Backup Strategy**:
   - Daily database snapshots
   - Continuous S3 versioning
   - Weekly full system backup
4. **Recovery Procedures**: Document in runbook

## Security Hardening

### SSL/TLS Configuration

```nginx
server {
    listen 443 ssl http2;
    server_name photoeditor.example.com;
    
    ssl_certificate /etc/nginx/ssl/cert.pem;
    ssl_certificate_key /etc/nginx/ssl/key.pem;
    
    ssl_protocols TLSv1.2 TLSv1.3;
    ssl_ciphers HIGH:!aNULL:!MD5;
    ssl_prefer_server_ciphers on;
    
    # Security headers
    add_header Strict-Transport-Security "max-age=31536000; includeSubDomains" always;
    add_header X-Frame-Options "SAMEORIGIN" always;
    add_header X-Content-Type-Options "nosniff" always;
    add_header X-XSS-Protection "1; mode=block" always;
}
```

### Rate Limiting

```java
@Configuration
public class RateLimitConfig {
    @Bean
    public RateLimiter apiRateLimiter() {
        return RateLimiter.of("api", RateLimiterConfig.custom()
                .limitForPeriod(100)
                .limitRefreshPeriod(Duration.ofMinutes(1))
                .timeoutDuration(Duration.ofSeconds(5))
                .build());
    }
}
```

### Firewall Rules

```bash
# Allow only necessary ports
ufw allow 80/tcp
ufw allow 443/tcp
ufw allow 22/tcp
ufw enable

# Database access only from backend
ufw allow from 10.0.1.0/24 to any port 5432
```

---

## Post-Deployment Checklist

- [ ] Verify all services are running
- [ ] Test image upload and editing
- [ ] Check database connectivity
- [ ] Verify S3/MinIO access
- [ ] Test authentication flow
- [ ] Monitor logs for errors
- [ ] Check SSL certificate
- [ ] Test CDN caching
- [ ] Verify backup jobs
- [ ] Set up monitoring alerts
- [ ] Document any custom configurations

## Support

For deployment issues:
- Check service logs
- Review configuration
- Verify network connectivity
- Contact DevOps team

---

**Your PhotoEditor application is production-ready!** 🚀

