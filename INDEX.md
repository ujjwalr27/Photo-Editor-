# PhotoEditor - Documentation Index

Welcome to the PhotoEditor documentation! This index will help you find the information you need.

## 📚 Quick Navigation

### For New Users
1. **[README.md](README.md)** - Start here! Overview, features, and basic setup
2. **[QUICKSTART.md](QUICKSTART.md)** - Get running in 5 minutes
3. **[TROUBLESHOOTING.md](TROUBLESHOOTING.md)** - Fix common issues
4. **[POSTMAN_COLLECTION.json](POSTMAN_COLLECTION.json)** - Test the API

### For Developers
1. **[ARCHITECTURE.md](ARCHITECTURE.md)** - System design and technical details
2. **[Backend README](backend/)** - Spring Boot backend details
3. **[Frontend README](frontend/)** - React frontend details
4. **[ML Service README](ml-service/README.md)** - Python ML service
5. **[CHANGELOG.md](CHANGELOG.md)** - Version history and updates

### For DevOps
1. **[DEPLOYMENT.md](DEPLOYMENT.md)** - Production deployment guide
2. **[docker-compose.yml](docker-compose.yml)** - Local development setup
3. **[Makefile](Makefile)** - Helper commands

### Project Management
1. **[PROJECT_SUMMARY.md](PROJECT_SUMMARY.md)** - Complete project overview
2. **[plan.txt](plan.txt)** - Original implementation plan

## 📖 Documentation Overview

### README.md
**Purpose**: Main project documentation  
**Topics**: Features, prerequisites, quick start, project structure, API docs, security  
**Audience**: Everyone  
**Length**: ~400 lines

### QUICKSTART.md
**Purpose**: Get started in 5 minutes  
**Topics**: Installation, first run, troubleshooting  
**Audience**: New users  
**Length**: ~200 lines

### ARCHITECTURE.md
**Purpose**: Technical deep dive  
**Topics**: System design, data flow, tech choices, scalability  
**Audience**: Developers, architects  
**Length**: ~600 lines

### DEPLOYMENT.md
**Purpose**: Production deployment guide  
**Topics**: Environment setup, cloud platforms, monitoring, security  
**Audience**: DevOps, system administrators  
**Length**: ~500 lines

### PROJECT_SUMMARY.md
**Purpose**: Complete project overview  
**Topics**: Implementation stats, feature breakdown, tech stack  
**Audience**: Project managers, stakeholders  
**Length**: ~400 lines

### CHANGELOG.md
**Purpose**: Version history  
**Topics**: Releases, features, breaking changes  
**Audience**: All users  
**Length**: ~300 lines

## 🏗️ Architecture Components

### Backend (Spring Boot)
```
backend/
├── src/main/java/com/photoeditor/
│   ├── config/          # Configuration classes
│   ├── controller/      # REST endpoints
│   ├── dto/             # Data transfer objects
│   ├── entity/          # JPA entities
│   ├── enums/           # Enumerations
│   ├── exception/       # Error handling
│   ├── repository/      # Data access
│   ├── security/        # JWT & authentication
│   └── service/         # Business logic
└── src/test/            # Tests
```

**Key Files**:
- `PhotoEditorApplication.java` - Entry point
- `SecurityConfig.java` - Security configuration
- `application.yml` - Application settings
- `pom.xml` - Maven dependencies

### Frontend (React)
```
frontend/
├── src/
│   ├── components/      # Reusable components
│   ├── pages/           # Route pages
│   ├── store/           # State management
│   ├── lib/             # Utilities
│   ├── App.tsx          # Main app component
│   └── main.tsx         # Entry point
└── public/              # Static assets
```

**Key Files**:
- `App.tsx` - Routing and layout
- `api.ts` - API client
- `authStore.ts` - Authentication state
- `editorStore.ts` - Editor state
- `package.json` - Dependencies
- `vite.config.ts` - Build config

### ML Service (Python)
```
ml-service/
├── main.py              # FastAPI application
├── requirements.txt     # Python dependencies
└── Dockerfile           # Container image
```

## 🔧 Configuration Files

### Docker & Infrastructure
- `docker-compose.yml` - Orchestrate all services
- `backend/Dockerfile` - Backend container
- `frontend/Dockerfile` - Frontend container
- `ml-service/Dockerfile` - ML service container
- `.gitignore` - Git exclusions

### Build & Development
- `backend/pom.xml` - Maven build (Java)
- `frontend/package.json` - npm build (Node.js)
- `ml-service/requirements.txt` - pip install (Python)
- `Makefile` - Helper commands

### Configuration
- `backend/src/main/resources/application.yml` - Backend config
- `frontend/vite.config.ts` - Frontend build
- `frontend/tailwind.config.js` - Styling
- `frontend/tsconfig.json` - TypeScript

## 🚀 Getting Started Paths

### Path 1: Just Want to Try It (5 min)
1. Read [QUICKSTART.md](QUICKSTART.md)
2. Run `docker compose up --build`
3. Open http://localhost:5173
4. Create account and upload image

### Path 2: Understand the System (30 min)
1. Read [README.md](README.md)
2. Review [ARCHITECTURE.md](ARCHITECTURE.md)
3. Explore [POSTMAN_COLLECTION.json](POSTMAN_COLLECTION.json)
4. Check API docs at http://localhost:8080/swagger-ui.html

### Path 3: Deploy to Production (2-4 hours)
1. Read [DEPLOYMENT.md](DEPLOYMENT.md)
2. Set up infrastructure (database, storage, etc.)
3. Configure environment variables
4. Deploy using Docker or Kubernetes
5. Set up monitoring and backups

### Path 4: Contribute Code (ongoing)
1. Read [README.md](README.md) and [ARCHITECTURE.md](ARCHITECTURE.md)
2. Set up local development environment
3. Read relevant code in `backend/` or `frontend/`
4. Write tests for new features
5. Submit pull request

## 📊 API Documentation

### Interactive Docs
- **Swagger UI**: http://localhost:8080/swagger-ui.html
- **OpenAPI Spec**: http://localhost:8080/v3/api-docs

### Postman
- Import [POSTMAN_COLLECTION.json](POSTMAN_COLLECTION.json)
- Set variables: `token`, `imageId`, `jobId`

### Endpoints Quick Reference

**Authentication**:
- `POST /api/v1/auth/register` - Register
- `POST /api/v1/auth/login` - Login

**Images**:
- `POST /api/v1/images` - Upload
- `GET /api/v1/images` - List all
- `GET /api/v1/images/{id}` - Get one
- `DELETE /api/v1/images/{id}` - Delete
- `POST /api/v1/images/{id}/transform` - Transform

**Jobs**:
- `POST /api/v1/jobs` - Create
- `GET /api/v1/jobs/{id}` - Get status
- `GET /api/v1/jobs` - List all

## 🧪 Testing

### Backend Tests
```bash
cd backend
./mvnw test
```

**Test Files**:
- `ImageServiceTest.java` - Service layer tests
- `AuthControllerTest.java` - Controller tests

### Frontend Tests
```bash
cd frontend
npm test
```

## 📦 Dependencies

### Backend (Java)
- Spring Boot 3.2.0
- Spring Security
- Spring Data JPA
- PostgreSQL Driver
- MinIO SDK
- Redis Client
- JWT (JJWT)
- Thumbnailator
- Flyway
- JUnit 5
- Testcontainers

### Frontend (JavaScript/TypeScript)
- React 18
- TypeScript 5.2
- Vite 5
- Zustand 4.4
- Fabric.js 5.3
- Tailwind CSS 3.4
- Axios 1.6
- React Router 6
- React Dropzone
- Lucide React

### ML Service (Python)
- FastAPI 0.104
- rembg 2.0
- OpenCV
- Pillow
- NumPy

## 🔍 Finding Specific Information

### Security
- JWT implementation: `backend/src/main/java/com/photoeditor/security/`
- Authentication: [ARCHITECTURE.md](ARCHITECTURE.md#security-architecture)
- Production security: [DEPLOYMENT.md](DEPLOYMENT.md#security-hardening)

### Image Processing
- Client-side: `frontend/src/pages/Editor.tsx`
- Server-side: `backend/src/main/java/com/photoeditor/service/ImageProcessingService.java`
- Transform pipeline: `backend/src/main/java/com/photoeditor/service/TransformService.java`

### Database
- Schema: `backend/src/main/resources/db/migration/V1__Initial_schema.sql`
- Entities: `backend/src/main/java/com/photoeditor/entity/`
- Repositories: `backend/src/main/java/com/photoeditor/repository/`

### Storage
- MinIO integration: `backend/src/main/java/com/photoeditor/service/StorageService.java`
- Configuration: [README.md](README.md#configuration)

### State Management
- Auth state: `frontend/src/store/authStore.ts`
- Editor state: `frontend/src/store/editorStore.ts`

## 🛠️ Common Tasks

### Start Development Environment
```bash
docker compose up --build
```

### View Logs
```bash
docker compose logs -f backend
```

### Rebuild Single Service
```bash
docker compose up -d --build backend
```

### Run Backend Tests
```bash
cd backend && ./mvnw test
```

### Build for Production
```bash
# Backend
cd backend && ./mvnw clean package

# Frontend
cd frontend && npm run build
```

### Access Services
- Frontend: http://localhost:5173
- Backend: http://localhost:8080
- API Docs: http://localhost:8080/swagger-ui.html
- MinIO Console: http://localhost:9001
- ML Service: http://localhost:8000

## 🐛 Troubleshooting

### Services Won't Start
1. Check [QUICKSTART.md](QUICKSTART.md#troubleshooting)
2. View logs: `docker compose logs`
3. Verify ports: `docker compose ps`

### Backend Errors
1. Check `docker compose logs backend`
2. Verify database connection
3. Check MinIO is running

### Frontend Can't Connect
1. Verify backend is running
2. Check CORS settings
3. Verify API URL in `.env`

## 📞 Getting Help

1. **Documentation**: Start with [README.md](README.md)
2. **Quick Issues**: Check [QUICKSTART.md](QUICKSTART.md#troubleshooting)
3. **Technical Details**: See [ARCHITECTURE.md](ARCHITECTURE.md)
4. **Deployment**: Read [DEPLOYMENT.md](DEPLOYMENT.md)
5. **GitHub Issues**: Open an issue
6. **API Testing**: Use [POSTMAN_COLLECTION.json](POSTMAN_COLLECTION.json)

## 🎯 Next Steps

After getting familiar with the documentation:

1. **Try the application**: Follow [QUICKSTART.md](QUICKSTART.md)
2. **Understand the design**: Read [ARCHITECTURE.md](ARCHITECTURE.md)
3. **Explore the API**: Use Swagger UI or Postman
4. **Review the code**: Browse `backend/` and `frontend/`
5. **Contribute**: See [README.md](README.md#contributing)
6. **Deploy**: Follow [DEPLOYMENT.md](DEPLOYMENT.md)

## 📝 Documentation Standards

All documentation in this project follows:
- **Markdown format** for readability
- **Clear structure** with table of contents
- **Code examples** where applicable
- **Visual diagrams** in ARCHITECTURE.md
- **Step-by-step guides** for common tasks
- **Troubleshooting sections** for known issues

## 🔄 Keeping Documentation Updated

- **CHANGELOG.md**: Updated with each release
- **README.md**: Updated for major features
- **ARCHITECTURE.md**: Updated for design changes
- **DEPLOYMENT.md**: Updated for infrastructure changes

## 📚 External Resources

### Spring Boot
- [Official Docs](https://spring.io/projects/spring-boot)
- [Spring Security](https://spring.io/projects/spring-security)
- [Spring Data JPA](https://spring.io/projects/spring-data-jpa)

### React
- [Official Docs](https://react.dev/)
- [TypeScript](https://www.typescriptlang.org/)
- [Vite](https://vitejs.dev/)

### Libraries
- [Fabric.js](http://fabricjs.com/)
- [Zustand](https://github.com/pmndrs/zustand)
- [Tailwind CSS](https://tailwindcss.com/)

### Infrastructure
- [Docker](https://docs.docker.com/)
- [MinIO](https://min.io/docs/minio/linux/index.html)
- [PostgreSQL](https://www.postgresql.org/docs/)

---

## Quick Command Reference

```bash
# Start all services
docker compose up --build

# View logs
docker compose logs -f

# Stop services
docker compose down

# Rebuild single service
docker compose up -d --build backend

# Run tests
cd backend && ./mvnw test

# Build for production
make build

# Clean everything
make clean
```

---

**Happy coding with PhotoEditor!** 🎨✨

For the most up-to-date information, always refer to the main [README.md](README.md).

