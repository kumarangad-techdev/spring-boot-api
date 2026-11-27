.PHONY: demo down backend-build frontend-build build

demo:
	docker compose up --build

down:
	docker compose down

backend-build:
	cd backend && mvn -DskipTests package

frontend-build:
	cd frontend && npm ci && npm run build

build: backend-build frontend-build
