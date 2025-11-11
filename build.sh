#!/bin/bash

echo "🚀 Building PhotoEditor..."
echo ""

echo "📦 Building backend..."
cd backend
./mvnw clean package -DskipTests
if [ $? -ne 0 ]; then
    echo "❌ Backend build failed!"
    exit 1
fi
echo "✅ Backend build successful!"
cd ..

echo ""
echo "📦 Building frontend..."
cd frontend
npm install
npm run build
if [ $? -ne 0 ]; then
    echo "❌ Frontend build failed!"
    exit 1
fi
echo "✅ Frontend build successful!"
cd ..

echo ""
echo "🎉 All builds completed successfully!"
echo "Run 'docker compose up --build' to start the application"

