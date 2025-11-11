# Architecture Overview - PhotoEditor

## System Architecture

```
┌─────────────────────────────────────────────────────────────────┐
│                         Browser Client                          │
│                    React + TypeScript + Vite                    │
│                  Fabric.js Canvas | Zustand State               │
└───────────────────────┬─────────────────────────────────────────┘
                        │ HTTP/REST + JWT
                        │
┌───────────────────────▼─────────────────────────────────────────┐
│                     Spring Boot Backend                         │
│                         (Port 8080)                             │
├─────────────────────────────────────────────────────────────────┤
│  Controllers  │  Services  │  Repositories  │  Security (JWT)  │
├─────────────────────────────────────────────────────────────────┤
│           Image Processing │ Transform Pipeline                 │
│           Thumbnailator    │ Java ImageIO                       │
└─────┬──────────────┬──────────────┬────────────────┬───────────┘
      │              │              │                │
      │              │              │                │
┌─────▼─────┐  ┌────▼────┐  ┌─────▼──────┐  ┌─────▼──────────┐
│PostgreSQL │  │  MinIO  │  │   Redis    │  │  ML Service    │
│  Database │  │ Storage │  │ Cache/Queue│  │ (Python/FastAPI)│
│ Port 5432 │  │Port 9000│  │ Port 6379  │  │   Port 8000    │
└───────────┘  └─────────┘  └────────────┘  └────────────────┘
```

## Component Breakdown

### Frontend (React + TypeScript)

**Tech Stack:**
- React 18 with TypeScript
- Vite for build tooling
- Zustand for state management
- Fabric.js for canvas manipulation
- Tailwind CSS for styling
- Axios for HTTP requests

**Key Components:**
```
src/
├── components/
│   └── Navbar.tsx              # Navigation bar
├── pages/
│   ├── Login.tsx               # Authentication
│   ├── Register.tsx            # User registration
│   ├── Dashboard.tsx           # Image gallery & upload
│   └── Editor.tsx              # Canvas editor
├── store/
│   ├── authStore.ts            # Auth state (JWT, user)
│   └── editorStore.ts          # Editor state (canvas, history)
└── lib/
    └── api.ts                  # API client wrapper
```

**State Management:**
- **authStore**: JWT token, user info, login/logout
- **editorStore**: Canvas instance, undo/redo history, transform pipeline

### Backend (Spring Boot)

**Tech Stack:**
- Spring Boot 3.2 (Java 17)
- Spring Security + JWT
- Spring Data JPA + PostgreSQL
- MinIO Java SDK
- Thumbnailator for image processing
- Redis for caching/queuing
- Flyway for migrations

**Architecture Layers:**

```
Controllers (REST API)
    ↓
Services (Business Logic)
    ↓
Repositories (Data Access)
    ↓
Entities (JPA Models)
```

**Key Services:**

1. **AuthService**
   - User registration/login
   - JWT token generation
   - Password encryption (BCrypt)

2. **ImageService**
   - Upload handling with validation
   - Metadata persistence
   - Image retrieval and deletion
   - Checksum calculation (SHA-256)

3. **StorageService**
   - MinIO integration
   - Bucket management
   - Presigned URL generation
   - File upload/download

4. **ImageProcessingService**
   - Thumbnail generation (200x200)
   - Image transformations (crop, resize, rotate, flip)
   - Filter application (sepia, grayscale)
   - Brightness/contrast adjustments

5. **TransformService**
   - Pipeline execution
   - Operation chaining
   - Output format conversion

6. **JobService**
   - Background job creation
   - Status tracking
   - Result persistence

### Database Schema (PostgreSQL)

**Users**
```sql
id: UUID (PK)
email: VARCHAR (unique)
password_hash: VARCHAR
enabled: BOOLEAN
created_at: TIMESTAMP
updated_at: TIMESTAMP
```

**Images**
```sql
id: UUID (PK)
user_id: UUID (FK -> Users)
storage_path: VARCHAR
thumbnail_path: VARCHAR
width: INTEGER
height: INTEGER
mime_type: VARCHAR
size: BIGINT
checksum: VARCHAR(64)
original_filename: VARCHAR
created_at: TIMESTAMP
```

**Projects** (for future layer support)
```sql
id: UUID (PK)
user_id: UUID (FK -> Users)
name: VARCHAR
project_json: TEXT (layers + transforms)
thumbnail_path: VARCHAR
created_at: TIMESTAMP
updated_at: TIMESTAMP
```

**Jobs** (async operations)
```sql
id: UUID (PK)
user_id: UUID (FK -> Users)
type: VARCHAR (BACKGROUND_REMOVAL, SUPER_RES, etc.)
status: VARCHAR (PENDING, PROCESSING, COMPLETED, FAILED)
input_image_id: UUID (FK -> Images)
output_path: VARCHAR
parameters: TEXT (JSON)
logs: TEXT
error_message: TEXT
progress: INTEGER
created_at: TIMESTAMP
updated_at: TIMESTAMP
completed_at: TIMESTAMP
```

### Storage Layer (MinIO)

**Bucket Structure:**
```
photoeditor/
├── {userId}/
│   ├── {uuid}.jpg              # Original images
│   ├── {uuid}_thumb.jpg        # Thumbnails
│   └── {uuid}_transformed.png  # Processed images
```

**Key Features:**
- S3-compatible API
- Presigned URLs (60min expiry)
- Automatic bucket creation
- Content-type preservation

### ML Service (Optional Python FastAPI)

**Tech Stack:**
- FastAPI for REST API
- U-2-Net (via rembg) for background removal
- OpenCV for image processing
- Pillow for image I/O

**Endpoints:**
- `POST /remove-background` - Remove image background
- `POST /super-resolution` - Upscale image (2x or 4x)
- `POST /enhance` - Auto-enhance with CLAHE

**Model Details:**
- U-2-Net: 176MB model (downloads on first run)
- CPU inference: ~5-10s per image
- GPU inference: ~1-2s per image

## Data Flow Examples

### Image Upload Flow
```
1. User drags image to Dashboard
2. React dropzone captures file
3. POST /api/v1/images (multipart/form-data)
4. Backend:
   a. Validates file (type, size)
   b. Reads image dimensions
   c. Calculates SHA-256 checksum
   d. Uploads to MinIO
   e. Generates thumbnail (200x200)
   f. Uploads thumbnail to MinIO
   g. Saves metadata to PostgreSQL
   h. Returns presigned URLs
5. Frontend displays thumbnail in grid
```

### Image Edit Flow (Client-side)
```
1. User clicks "Edit" on image
2. Navigate to /editor/{imageId}
3. Fetch image metadata
4. Load image into Fabric.js canvas
5. User applies transformations:
   - Each change updates canvas
   - State saved to history stack
   - Transform operations queued
6. User clicks "Download":
   - Canvas exported to PNG
   - Browser downloads file
7. User clicks "Save to Server":
   - Transform pipeline sent to backend
   - Backend applies operations
   - Result saved to MinIO
```

### Transform Pipeline Flow (Server-side)
```
1. Frontend sends pipeline JSON:
   {
     "pipeline": [
       {"op": "crop", "x": 10, "y": 10, "w": 400, "h": 300},
       {"op": "rotate", "angle": 90},
       {"op": "filter", "name": "sepia"}
     ],
     "outputFormat": "png",
     "quality": 90
   }
2. Backend:
   a. Validates pipeline structure
   b. Downloads original image from MinIO
   c. Applies each operation in sequence:
      - Crop -> Rotate -> Filter
   d. Converts to output format
   e. Uploads result to MinIO
   f. Returns presigned URL
```

### Background Job Flow (Async)
```
1. User requests background removal
2. POST /api/v1/jobs
   {
     "imageId": "uuid",
     "type": "BACKGROUND_REMOVAL"
   }
3. Backend:
   a. Creates Job record (status: PENDING)
   b. Adds job to Redis queue
   c. Returns job ID immediately
4. Worker (separate process):
   a. Polls Redis for pending jobs
   b. Downloads image from MinIO
   c. Calls ML service:
      POST http://ml-service:8000/remove-background
   d. Uploads result to MinIO
   e. Updates job status: COMPLETED
5. Frontend polls GET /api/v1/jobs/{id}
   - When status = COMPLETED, shows download link
```

## Security Architecture

### Authentication Flow
```
1. User submits login credentials
2. Backend validates against database
3. If valid:
   - Generate JWT token with claims:
     * sub: user email
     * exp: expiration (24h)
     * iat: issued at
   - Sign with HMAC-SHA256
   - Return token to client
4. Client stores token in localStorage
5. Subsequent requests include:
   Authorization: Bearer {token}
6. JwtAuthenticationFilter intercepts:
   - Validates signature
   - Checks expiration
   - Extracts user details
   - Sets SecurityContext
```

### Security Measures
- **Password Hashing**: BCrypt with 10 rounds
- **JWT Expiration**: 24 hours
- **CORS**: Whitelist localhost:5173, localhost:3000
- **CSRF**: Disabled (stateless JWT)
- **SQL Injection**: Prevented by JPA parameterized queries
- **File Upload**: MIME type validation, size limits (50MB)
- **Presigned URLs**: Temporary (60min), scoped access

## Scalability Considerations

### Current Architecture (Single Instance)
- Suitable for: 100-1000 users
- Storage: Limited by disk space
- Processing: Limited by CPU cores

### Horizontal Scaling Path

**Backend:**
```
Load Balancer (Nginx/HAProxy)
    ↓
Backend Instance 1
Backend Instance 2
Backend Instance 3
    ↓
Shared: PostgreSQL, MinIO/S3, Redis
```

**Database:**
- Use managed PostgreSQL (RDS, Cloud SQL)
- Read replicas for image metadata queries
- Connection pooling (HikariCP)

**Storage:**
- Migrate to AWS S3 or Google Cloud Storage
- Use CDN (CloudFront, CloudFlare) for images
- Implement image caching

**Queue:**
- Use RabbitMQ or AWS SQS for job queue
- Multiple worker processes
- Dead letter queue for failed jobs

**ML Service:**
- Deploy on GPU instances (AWS P3, GCP A100)
- Auto-scaling based on queue depth
- Model caching (Redis)

## Performance Optimizations

### Current Optimizations
1. **Thumbnail Generation**: 200x200 thumbnails for fast loading
2. **Presigned URLs**: Direct S3 access, bypass backend
3. **Database Indexing**: On user_id, created_at
4. **Connection Pooling**: HikariCP (default 10 connections)
5. **Client-side Canvas**: Real-time edits without server roundtrips

### Future Optimizations
1. **Image CDN**: CloudFront/CloudFlare
2. **Redis Caching**: Cache thumbnails, metadata
3. **Lazy Loading**: Infinite scroll with pagination
4. **WebP Format**: Smaller file sizes (~30% reduction)
5. **WebAssembly**: Client-side image processing with wasm
6. **WebSockets**: Real-time job status updates
7. **Database Sharding**: Shard by user_id
8. **Object Storage Lifecycle**: Auto-delete old temp files

## Monitoring & Observability

### Health Checks
- **Backend**: `/actuator/health`
- **ML Service**: `/health`
- **MinIO**: HTTP 200 on `/minio/health/live`

### Metrics (via Spring Actuator)
- Request rate, latency (p50, p95, p99)
- Image upload size distribution
- Transform operation types
- Job queue depth
- Database connection pool usage

### Logging
- **Backend**: Logback (JSON format)
- **Frontend**: Browser console (dev), Sentry (prod)
- **ML Service**: Uvicorn access logs + app logs

### Proposed Stack
- **Metrics**: Prometheus + Grafana
- **Logs**: ELK (Elasticsearch, Logstash, Kibana) or Loki
- **Tracing**: Jaeger or Zipkin
- **Alerting**: Prometheus Alertmanager
- **Exception Tracking**: Sentry

## Technology Choices Rationale

**Why Spring Boot?**
- Mature ecosystem for Java backend
- Excellent Spring Data JPA for database
- Built-in security, actuator, testing
- Easy integration with MinIO, Redis

**Why React + TypeScript?**
- Type safety prevents bugs
- Large ecosystem of libraries
- Fabric.js perfect for canvas manipulation
- Vite for fast dev experience

**Why MinIO?**
- S3-compatible (easy migration to AWS)
- Self-hosted, no vendor lock-in
- Docker-friendly for local dev

**Why PostgreSQL?**
- ACID compliance for metadata
- JSONB support for pipeline/project JSON
- Mature, battle-tested

**Why Fabric.js over Konva?**
- Simpler API for our use case
- Better object model (selection, grouping)
- Built-in serialization (toJSON)

**Why Zustand over Redux?**
- Less boilerplate
- Simpler API
- Built-in persistence
- Perfect for small-medium apps

---

This architecture provides a solid foundation for a production-ready photo editing platform with clear paths for scaling and enhancement.

