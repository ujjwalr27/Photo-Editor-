# PhotoEditor - Professional Photo Editing Platform

A full-stack photo editing application built with **React**, **TypeScript**, **Spring Boot**, and **Docker**. Features include image upload, real-time editing with canvas manipulation, server-side transform pipelines, async job processing, and secure JWT authentication.

## 🚀 Features

### Core Functionality
- ✅ **Image Upload & Management** - Upload, view, and delete images
- ✅ **Real-time Editing** - Browser-based photo editing with Fabric.js
- ✅ **Transform Pipeline** - Server-side reproducible image transformations
- ✅ **Undo/Redo** - Full editing history with state management
- ✅ **Filters & Adjustments** - Grayscale, Sepia, Brightness, Rotation, Flip
- ✅ **JWT Authentication** - Secure user authentication and authorization
- ✅ **Thumbnail Generation** - Automatic thumbnail creation on upload
- ✅ **Job System** - Async background job processing with Redis

### Technical Highlights
- **Frontend**: React 18 + TypeScript + Vite + Tailwind CSS + Fabric.js
- **Backend**: Spring Boot 3.2 + Java 17 + PostgreSQL + MinIO (S3)
- **State Management**: Zustand for lightweight, performant state
- **Storage**: MinIO for object storage, PostgreSQL for metadata
- **Queue**: Redis for job queue and caching
- **Containerization**: Full Docker Compose setup for local development
- **API Documentation**: OpenAPI/Swagger at `/swagger-ui.html`

## 📋 Prerequisites

- **Docker** and **Docker Compose** (recommended)
- **Java 17+** (for local backend development)
- **Node.js 20+** (for local frontend development)
- **Maven 3.9+** (for building backend)

## 🏃 Quick Start

### Option 1: Docker Compose (Recommended)

1. **Clone the repository**
```bash
git clone <repository-url>
cd phoEditor
```

2. **Start all services**
```bash
docker compose up --build
```

This will start:
- **Frontend** at http://localhost:5173
- **Backend** at http://localhost:8080
- **PostgreSQL** at localhost:5432
- **MinIO** at http://localhost:9000 (Console: http://localhost:9001)
- **Redis** at localhost:6379

3. **Access the application**
- Open http://localhost:5173
- Create an account and start editing!

### Option 2: Local Development

#### Backend Setup

1. **Start dependencies**
```bash
# Start PostgreSQL, MinIO, and Redis
docker compose up postgres minio redis -d
```

2. **Run the backend**
```bash
cd backend
./mvnw spring-boot:run
```

Backend will be available at http://localhost:8080

#### Frontend Setup

1. **Install dependencies**
```bash
cd frontend
npm install
```

2. **Start development server**
```bash
npm run dev
```

Frontend will be available at http://localhost:5173

## 📁 Project Structure

```
phoEditor/
├── backend/                    # Spring Boot backend
│   ├── src/main/java/
│   │   └── com/photoeditor/
│   │       ├── config/        # Configuration (Security, MinIO, OpenAPI)
│   │       ├── controller/    # REST controllers
│   │       ├── dto/           # Data transfer objects
│   │       ├── entity/        # JPA entities
│   │       ├── enums/         # Enums (JobType, JobStatus)
│   │       ├── exception/     # Exception handlers
│   │       ├── repository/    # JPA repositories
│   │       ├── security/      # JWT & security implementations
│   │       └── service/       # Business logic
│   ├── src/main/resources/
│   │   ├── db/migration/      # Flyway migrations
│   │   └── application.yml    # Application configuration
│   └── pom.xml
│
├── frontend/                   # React frontend
│   ├── src/
│   │   ├── components/        # Reusable components
│   │   ├── lib/               # API client & utilities
│   │   ├── pages/             # Page components
│   │   ├── store/             # Zustand state management
│   │   ├── App.tsx            # Main app component
│   │   └── main.tsx           # Entry point
│   ├── package.json
│   └── vite.config.ts
│
└── docker-compose.yml          # Docker orchestration
```

## 🔧 Configuration

### Environment Variables

#### Backend
```yaml
DB_HOST=postgres
DB_PORT=5432
DB_NAME=photoeditor
DB_USER=postgres
DB_PASSWORD=postgres
MINIO_ENDPOINT=http://minio:9000
MINIO_ACCESS_KEY=minioadmin
MINIO_SECRET_KEY=minioadmin
REDIS_HOST=redis
JWT_SECRET=your-secret-key-here
```

#### Frontend
```bash
VITE_API_URL=http://localhost:8080
```

## 📚 API Documentation

Once the backend is running, access the interactive API documentation:

- **Swagger UI**: http://localhost:8080/swagger-ui.html
- **OpenAPI Spec**: http://localhost:8080/v3/api-docs

### Key Endpoints

#### Authentication
- `POST /api/v1/auth/register` - Register new user
- `POST /api/v1/auth/login` - Login user

#### Images
- `POST /api/v1/images` - Upload image
- `GET /api/v1/images` - Get all user images
- `GET /api/v1/images/{id}` - Get image metadata
- `DELETE /api/v1/images/{id}` - Delete image
- `POST /api/v1/images/{id}/transform` - Apply transform pipeline

#### Jobs
- `POST /api/v1/jobs` - Create background job
- `GET /api/v1/jobs/{id}` - Get job status
- `GET /api/v1/jobs` - Get all user jobs

## 🎨 Editor Features

### Transform Operations
- **Rotate** - Rotate image by 90° increments
- **Flip** - Horizontal and vertical flipping
- **Brightness** - Adjust image brightness
- **Filters** - Grayscale, Sepia, Invert

### Canvas Features
- **Pan & Zoom** - Navigate large images
- **Undo/Redo** - Full editing history
- **Real-time Preview** - See changes instantly
- **Export** - Download edited images

## 🧪 Testing

### Backend Tests
```bash
cd backend
./mvnw test
```

### Frontend Tests (when configured)
```bash
cd frontend
npm test
```

## 🔒 Security Features

- **JWT Authentication** - Secure token-based auth
- **Password Hashing** - BCrypt password encryption
- **CORS Configuration** - Controlled cross-origin requests
- **Input Validation** - Request validation with Bean Validation
- **Presigned URLs** - Secure temporary access to S3 objects
- **Role-based Access** - User role management

## 📊 Database Schema

### Users
- `id` (UUID), `email`, `password_hash`, `roles`, `enabled`, timestamps

### Images
- `id` (UUID), `user_id`, `storage_path`, `thumbnail_path`, `width`, `height`, `mime_type`, `size`, `checksum`, timestamps

### Projects
- `id` (UUID), `user_id`, `name`, `project_json`, `thumbnail_path`, timestamps

### Jobs
- `id` (UUID), `user_id`, `type`, `status`, `input_image_id`, `output_path`, `parameters`, `logs`, timestamps

## 🚢 Deployment

### Building for Production

#### Backend
```bash
cd backend
./mvnw clean package -DskipTests
docker build -t photoeditor-backend .
```

#### Frontend
```bash
cd frontend
npm run build
docker build -t photoeditor-frontend .
```

### Production Considerations

1. **Change JWT Secret** - Use a strong, unique secret in production
2. **Database Backups** - Configure automated PostgreSQL backups
3. **MinIO/S3** - Use AWS S3 in production for scalability
4. **HTTPS** - Enable SSL/TLS for secure communication
5. **Resource Limits** - Set appropriate memory/CPU limits
6. **Monitoring** - Use Actuator endpoints with Prometheus/Grafana
7. **Logging** - Configure centralized logging (ELK stack)

## 🔮 Future Enhancements

### Planned Features
- [ ] **ML Background Removal** - Python FastAPI service with U-2-Net
- [ ] **Super Resolution** - AI-powered image upscaling
- [ ] **Batch Processing** - Process multiple images
- [ ] **Collaborative Editing** - WebSocket-based real-time collaboration
- [ ] **Image Versioning** - Track edit history server-side
- [ ] **Advanced Filters** - More professional filters
- [ ] **Layer System** - Multiple layers support
- [ ] **Text Overlays** - Add and customize text
- [ ] **Export Formats** - Support more output formats

## 🤝 Contributing

Contributions are welcome! Please follow these steps:

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/amazing-feature`)
3. Commit your changes (`git commit -m 'Add amazing feature'`)
4. Push to the branch (`git push origin feature/amazing-feature`)
5. Open a Pull Request

## 📝 License

This project is licensed under the MIT License.

## 🙏 Acknowledgments

- **Spring Boot** - Backend framework
- **React** - Frontend library
- **Fabric.js** - Canvas manipulation
- **MinIO** - S3-compatible object storage
- **Thumbnailator** - Image processing library
- **Zustand** - State management

## 📞 Support

For issues and questions:
- Open an issue on GitHub
- Check the API documentation
- Review the code comments

---

**Built with ❤️ using modern web technologies**

