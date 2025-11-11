# Quick Start Guide - PhotoEditor

Get PhotoEditor up and running in 5 minutes!

## Prerequisites

- Docker Desktop (or Docker + Docker Compose)
- 4GB+ RAM available
- 2GB+ disk space

## Step 1: Clone & Navigate

```bash
git clone <repository-url>
cd phoEditor
```

## Step 2: Start Services

```bash
# Build and start all services
docker compose up --build

# Or use the Makefile
make build
make up
```

This starts:
- ✅ PostgreSQL (database)
- ✅ MinIO (object storage)
- ✅ Redis (cache/queue)
- ✅ Backend (Spring Boot API)
- ✅ Frontend (React app)

**Wait 2-3 minutes** for all services to be ready.

## Step 3: Access Application

Open your browser:
- **Frontend**: http://localhost:5173
- **Backend API**: http://localhost:8080
- **API Docs**: http://localhost:8080/swagger-ui.html
- **MinIO Console**: http://localhost:9001 (minioadmin/minioadmin)

## Step 4: Create Account & Upload

1. Click **"Sign up"** on the login page
2. Enter your email and password (min 6 chars)
3. You'll be automatically logged in
4. **Drag & drop** an image onto the upload area
5. Click **"Edit"** to open the editor

## Step 5: Edit Your Image

In the editor, you can:
- 🔄 **Rotate** - Click rotate button or use slider
- ↔️ **Flip** - Horizontal or vertical flip
- ☀️ **Brightness** - Adjust brightness slider
- 🎨 **Filters** - Apply Grayscale, Sepia, Invert
- ↩️ **Undo/Redo** - Full history support
- 💾 **Save** - Save to server or download

## Stopping Services

```bash
# Stop all services
docker compose down

# Or use Makefile
make down
```

## Troubleshooting

### Services won't start
```bash
# Check if ports are in use
docker ps
netstat -an | grep 5173
netstat -an | grep 8080

# Clean restart
docker compose down -v
docker compose up --build
```

### Backend shows database errors
```bash
# Check PostgreSQL logs
docker compose logs postgres

# Restart backend
docker compose restart backend
```

### Frontend can't connect to backend
1. Check backend is running: http://localhost:8080/actuator/health
2. Verify CORS settings in `SecurityConfig.java`
3. Check browser console for errors

### Image upload fails
1. Check MinIO is running: http://localhost:9001
2. Login: minioadmin / minioadmin
3. Verify `photoeditor` bucket exists
4. Check backend logs: `docker compose logs backend`

## Advanced: Add ML Service

To enable background removal and super-resolution:

1. **Build ML service**
```bash
cd ml-service
docker build -t photoeditor-ml .
```

2. **Add to docker-compose.yml**
```yaml
ml-service:
  image: photoeditor-ml
  ports:
    - "8000:8000"
  networks:
    - photoeditor-network
```

3. **Restart services**
```bash
docker compose up -d ml-service
```

4. **Test ML service**
```bash
curl http://localhost:8000/health
```

## What's Next?

- 📖 Read the full [README.md](README.md)
- 🔧 Check [POSTMAN_COLLECTION.json](POSTMAN_COLLECTION.json) for API examples
- 🧪 Run tests: `make backend-test`
- 📚 Explore API docs: http://localhost:8080/swagger-ui.html

## Common Commands

```bash
# View logs
docker compose logs -f

# View specific service
docker compose logs -f backend

# Restart service
docker compose restart backend

# Rebuild service
docker compose up -d --build backend

# Check status
docker compose ps

# Clean everything
docker compose down -v --rmi all
```

## Need Help?

- Check logs: `docker compose logs`
- Verify all containers are running: `docker compose ps`
- Open an issue on GitHub
- Review the comprehensive [README.md](README.md)

---

**Happy Editing! 📸✨**

