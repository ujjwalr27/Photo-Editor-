# Troubleshooting Guide - PhotoEditor

Common issues and their solutions.

## Build Issues

### Frontend TypeScript Compilation Errors

**Error:**
```
error TS2339: Property 'env' does not exist on type 'ImportMeta'.
error TS7016: Could not find a declaration file for module 'fabric'
```

**Solution:**
These errors have been fixed in the latest version. The fixes include:

1. Added `vite-env.d.ts` for Vite environment type definitions
2. Added `fabric.d.ts` for Fabric.js type declarations
3. Updated `tsconfig.json` with proper types

**To rebuild:**
```bash
docker compose build --no-cache frontend
# or
make rebuild
```

### Backend Build Takes Too Long

**Issue:** Maven downloads many dependencies on first build.

**Solution:**
This is normal for the first build. Subsequent builds will be faster due to Docker layer caching.

To speed up:
```bash
# Build backend locally first (downloads deps once)
cd backend
./mvnw clean package -DskipTests

# Then build Docker
docker compose build backend
```

### Docker Build Fails with "process did not complete successfully"

**Common Causes:**

1. **TypeScript errors** - Check the error message for specific TS errors
2. **Out of memory** - Increase Docker memory limit (Docker Desktop -> Settings -> Resources)
3. **Incomplete files** - Ensure all files are properly saved

**Solution:**
```bash
# Clean everything and rebuild
docker compose down -v
docker system prune -a
docker compose up --build
```

## Runtime Issues

### Backend Can't Connect to Database

**Error:** Connection refused or timeout

**Check:**
```bash
# Verify PostgreSQL is running
docker compose ps postgres

# Check logs
docker compose logs postgres

# Verify connection
docker compose exec postgres psql -U postgres -d photoeditor -c "\dt"
```

**Solution:**
```bash
# Restart PostgreSQL
docker compose restart postgres

# Wait for health check
docker compose ps
```

### Frontend Can't Connect to Backend

**Error:** Network error or CORS error in browser console

**Check:**
1. Backend is running: http://localhost:8080/actuator/health
2. CORS settings in `SecurityConfig.java`
3. API URL in frontend `.env` file

**Solution:**
```bash
# Check backend logs
docker compose logs backend

# Verify backend is healthy
curl http://localhost:8080/actuator/health

# Check CORS configuration
# Should allow http://localhost:5173
```

### MinIO Connection Issues

**Error:** MinIO client cannot connect

**Check:**
```bash
# Verify MinIO is running
docker compose ps minio

# Access MinIO console
# http://localhost:9001
# Login: minioadmin / minioadmin
```

**Solution:**
1. Verify bucket `photoeditor` exists
2. Check access credentials in `application.yml`
3. Restart MinIO: `docker compose restart minio`

### Image Upload Fails

**Possible Issues:**

1. **File too large** - Max 50MB
   - Solution: Reduce image size or increase limit in `application.yml`

2. **Invalid file type** - Only JPEG, PNG, WebP, GIF supported
   - Solution: Convert image to supported format

3. **MinIO not accessible**
   - Solution: Check MinIO logs: `docker compose logs minio`

4. **Disk space full**
   - Solution: Free up disk space or clean Docker volumes

### Canvas Editor Not Loading

**Error:** Black screen or "Failed to load image"

**Check:**
1. Image exists in database
2. Presigned URL is valid (60 min expiry)
3. Browser console for errors

**Solution:**
```bash
# Regenerate presigned URL by reloading page
# Or check backend logs
docker compose logs backend
```

### Undo/Redo Not Working

**Issue:** History not being saved

**Solution:**
- Refresh the page
- Check browser localStorage (may be full)
- Clear browser cache: `Ctrl + Shift + Delete`

## Port Conflicts

### Port Already in Use

**Error:** "Port 8080 is already allocated"

**Check which process is using the port:**

**Linux/Mac:**
```bash
lsof -i :8080
```

**Windows:**
```bash
netstat -ano | findstr :8080
```

**Solution:**
1. Stop the conflicting process
2. Or change ports in `docker-compose.yml`

### Common Port Conflicts

| Port | Service | Alternative |
|------|---------|-------------|
| 5173 | Frontend | 3000 |
| 8080 | Backend | 8081 |
| 5432 | PostgreSQL | 5433 |
| 9000 | MinIO | 9002 |
| 6379 | Redis | 6380 |

## Performance Issues

### Slow Image Processing

**Causes:**
- Large images (>10MB)
- CPU-intensive operations
- Limited Docker resources

**Solutions:**
1. Increase Docker CPU/Memory limits
2. Use smaller images for testing
3. Enable GPU for ML service (if available)

### High Memory Usage

**Solution:**
```bash
# Check container resource usage
docker stats

# Restart heavy containers
docker compose restart backend ml-service

# Clean up unused resources
docker system prune -a
```

## Database Issues

### Database Migration Errors

**Error:** Flyway migration failed

**Solution:**
```bash
# Check migration logs
docker compose logs backend | grep -i flyway

# Reset database (⚠️ deletes all data)
docker compose down -v
docker compose up -d postgres
docker compose up -d backend
```

### Can't Access PostgreSQL

**Solution:**
```bash
# Access PostgreSQL CLI
docker compose exec postgres psql -U postgres -d photoeditor

# Common commands:
# \dt          - List tables
# \d users     - Describe users table
# SELECT * FROM images LIMIT 10;
```

## Docker Issues

### Docker Daemon Not Running

**Error:** Cannot connect to Docker daemon

**Solution:**
- Start Docker Desktop
- Or start Docker service: `sudo systemctl start docker`

### Out of Disk Space

**Error:** No space left on device

**Solution:**
```bash
# Check disk usage
docker system df

# Clean up
docker system prune -a --volumes

# Remove old images
docker image prune -a
```

### Container Keeps Restarting

**Check:**
```bash
# View restart count
docker compose ps

# Check logs
docker compose logs --tail=100 backend
```

**Common Causes:**
1. Application crashes on startup
2. Database not ready
3. Configuration error
4. Port conflict

## Authentication Issues

### JWT Token Invalid

**Error:** 401 Unauthorized

**Solutions:**
1. Login again (token may have expired)
2. Clear localStorage: `localStorage.clear()`
3. Check JWT secret in `application.yml`

### Can't Register/Login

**Check:**
1. Backend is running
2. Database is accessible
3. Network tab in browser DevTools

**Solution:**
```bash
# Check backend logs
docker compose logs backend | tail -50

# Verify database
docker compose exec postgres psql -U postgres -d photoeditor -c "SELECT * FROM users;"
```

## Common Error Messages

### "Failed to ensure bucket exists"

**Cause:** MinIO is not ready or accessible

**Solution:**
```bash
docker compose restart minio
docker compose restart backend
```

### "Connection pool exhausted"

**Cause:** Too many database connections

**Solution:**
Increase connection pool size in `application.yml`:
```yaml
spring:
  datasource:
    hikari:
      maximum-pool-size: 20
```

### "Presigned URL expired"

**Cause:** URL valid for 60 minutes only

**Solution:**
Refresh the page to generate new URL

## Browser Issues

### CORS Errors in Console

**Error:** "Access to fetch... has been blocked by CORS policy"

**Check:** `SecurityConfig.java` allows your origin

**Solution:**
```java
// In SecurityConfig.java
configuration.setAllowedOrigins(List.of(
    "http://localhost:5173",
    "http://localhost:3000",
    "https://your-domain.com"  // Add your domain
));
```

### Browser Cache Issues

**Symptoms:**
- Old code still running
- Changes not appearing
- 404 errors for existing files

**Solution:**
1. Hard refresh: `Ctrl + Shift + R` (Windows/Linux) or `Cmd + Shift + R` (Mac)
2. Clear browser cache
3. Try incognito/private mode

## Development Issues

### Hot Reload Not Working

**Frontend:**
```bash
# Verify Vite is running in development mode
cd frontend
npm run dev
```

**Backend:**
```bash
# Use Spring Boot DevTools (already included)
cd backend
./mvnw spring-boot:run
```

### TypeScript Errors in IDE

**Solution:**
```bash
cd frontend
npm install
# Restart TypeScript server in your IDE
```

## Still Having Issues?

1. **Check logs first:**
   ```bash
   docker compose logs -f
   ```

2. **Verify all services are healthy:**
   ```bash
   docker compose ps
   ```

3. **Try a clean restart:**
   ```bash
   docker compose down -v
   docker compose up --build
   ```

4. **Check the documentation:**
   - [README.md](README.md)
   - [QUICKSTART.md](QUICKSTART.md)
   - [ARCHITECTURE.md](ARCHITECTURE.md)

5. **Open an issue on GitHub** with:
   - Error message
   - Docker logs
   - Steps to reproduce
   - Your OS and Docker version

## Quick Diagnostic Commands

```bash
# Check all service status
docker compose ps

# View all logs
docker compose logs

# Check specific service
docker compose logs backend

# Check resource usage
docker stats

# Test backend health
curl http://localhost:8080/actuator/health

# Test database connection
docker compose exec postgres psql -U postgres -d photoeditor -c "SELECT 1;"

# Test MinIO connection
curl http://localhost:9000/minio/health/live

# Check network connectivity
docker compose exec backend ping -c 3 postgres
```

## Useful Docker Commands

```bash
# Restart specific service
docker compose restart backend

# Rebuild specific service
docker compose up -d --build backend

# View real-time logs
docker compose logs -f backend

# Execute command in container
docker compose exec backend bash

# Check container internals
docker compose exec backend env

# Remove everything and start fresh
docker compose down -v --rmi all
docker compose up --build
```

---

**Pro Tip:** Always check the logs first! Most issues can be diagnosed from error messages in the logs.

```bash
# This is your best friend:
docker compose logs -f
```

