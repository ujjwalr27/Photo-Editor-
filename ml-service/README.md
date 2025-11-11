# ML Service - PhotoEditor

Python-based ML service for advanced image processing operations.

## Features

- **Background Removal** - Uses U-2-Net model via `rembg`
- **Super Resolution** - Image upscaling with Lanczos interpolation
- **Auto Enhancement** - CLAHE-based contrast and brightness adjustment

## Running Locally

### Install Dependencies
```bash
pip install -r requirements.txt
```

### Start Server
```bash
python main.py
```

Server will run at http://localhost:8000

### API Documentation
Interactive docs at http://localhost:8000/docs

## Docker

### Build
```bash
docker build -t photoeditor-ml .
```

### Run
```bash
docker run -p 8000:8000 photoeditor-ml
```

## Integration with Docker Compose

Add to `docker-compose.yml`:

```yaml
ml-service:
  build:
    context: ./ml-service
    dockerfile: Dockerfile
  container_name: photoeditor-ml
  ports:
    - "8000:8000"
  networks:
    - photoeditor-network
  restart: unless-stopped
```

## API Endpoints

### Remove Background
```bash
POST /remove-background
Content-Type: multipart/form-data

file: <image file>
```

### Super Resolution
```bash
POST /super-resolution?scale=2
Content-Type: multipart/form-data

file: <image file>
```

### Enhance Image
```bash
POST /enhance
Content-Type: multipart/form-data

file: <image file>
```

## Performance Notes

- First run will download U-2-Net model (~176MB)
- CPU-only mode is slower (5-10s per image)
- For production, use GPU-enabled Docker image
- Consider caching processed images

