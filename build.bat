@echo off
echo Building PhotoEditor...
echo.

echo Building backend...
cd backend
call mvnw.cmd clean package -DskipTests
if errorlevel 1 (
    echo Backend build failed!
    exit /b 1
)
echo Backend build successful!
cd ..

echo.
echo Building frontend...
cd frontend
call npm install
call npm run build
if errorlevel 1 (
    echo Frontend build failed!
    exit /b 1
)
echo Frontend build successful!
cd ..

echo.
echo All builds completed successfully!
echo Run 'docker compose up --build' to start the application

