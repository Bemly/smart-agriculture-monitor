JAVA_HOME ?= $(shell for h in "$$HOME"/.local/jdks/*/Contents/Home; do [ -x "$$h/bin/javac" ] && echo "$$h" && break; done; /usr/libexec/java_home -v 1.8 2>/dev/null)
export JAVA_HOME

.PHONY: help build runtime test lint migrate up down clean

help:
	@echo "make build   - build backend and frontend"
	@echo "make runtime - package backend runtime jars"
	@echo "make test    - run backend and frontend checks"
	@echo "make lint    - run frontend lint"
	@echo "make migrate - run Flyway migrations with Docker"
	@echo "make up      - start local infrastructure and applications"
	@echo "make down    - stop local infrastructure and applications"

runtime:
	backend/mvnw -f backend/pom.xml package -DskipTests

build:
	backend/mvnw -f backend/pom.xml clean package -DskipTests
	cd frontend && npm ci && npm run build

test:
	backend/mvnw -f backend/pom.xml clean verify
	cd frontend && npm ci && npm run lint && npm run test && npm run build

lint:
	cd frontend && npm ci && npm run lint

migrate:
	docker run --rm --network host -v "$(CURDIR)/db/migration:/flyway/sql:ro" flyway/flyway:10-alpine -url=jdbc:mysql://127.0.0.1:3306/iot_demo?useSSL=false\&allowPublicKeyRetrieval=true -user=root -password=change-me-root migrate

up: runtime
	docker compose -f deploy/compose.yml --env-file deploy/.env.example up --build -d

down:
	docker compose -f deploy/compose.yml --env-file deploy/.env.example down

clean:
	backend/mvnw -f backend/pom.xml clean
	rm -rf frontend/node_modules frontend/dist
