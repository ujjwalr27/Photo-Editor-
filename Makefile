.PHONY: help build up down logs clean test backend-test frontend-test rebuild

help:
	@echo "PhotoEditor - Available commands:"
	@echo "  make build          - Build all Docker images"
	@echo "  make rebuild        - Clean build all Docker images"
	@echo "  make up             - Start all services"
	@echo "  make down           - Stop all services"
	@echo "  make logs           - View logs from all services"
	@echo "  make clean          - Remove all containers, volumes, and images"
	@echo "  make test           - Run all tests"
	@echo "  make backend-test   - Run backend tests"
	@echo "  make frontend-test  - Run frontend tests"

build:
	docker compose build

rebuild:
	docker compose build --no-cache

up:
	docker compose up -d

down:
	docker compose down

logs:
	docker compose logs -f

clean:
	docker compose down -v --rmi all

test: backend-test

backend-test:
	cd backend && ./mvnw test

frontend-test:
	cd frontend && npm test

restart:
	docker compose restart

ps:
	docker compose ps

