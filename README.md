# Smart Agriculture Monitor

[English](README.md) | [简体中文](README.zh.md)

A full-stack smart agriculture monitoring platform with a Vue 2 frontend, Java 8 / Spring Boot services, MySQL, Redis, RabbitMQ, MQTT, Flyway, and Docker Compose.

The digital twin uses a procedural Three.js greenhouse scene and reads live telemetry from the existing device pipeline. It does not depend on private ThingJS cloud scenes or embedded third-party credentials.

## Implemented features

- Responsive monitoring dashboard and authentication flow
- Three.js digital twin with interactive greenhouse and sensor markers
- Authorized device on/off commands with telemetry-driven roof animations
- Sanitized NodeMCU / ESP8266 Lua firmware examples with MQTT and JSON protocol documentation
- User, role, menu, and permission management
- Tenant registration, review, approval/rejection, and tenant directory
- JWT authentication with server-side role and permission checks
- Redis-backed rate limiting and atomic menu/permission operations
- RabbitMQ message delivery and MQTT device connectivity
- Versioned MySQL schema and synthetic demo data
- Containerized local deployment and GitHub Actions checks

Product, device, model, region, and industry administration are not yet exposed as completed modules. Their navigation entries are disabled by the database migration until the corresponding APIs and pages are available.

## Runtime screenshots

| Module | Runtime screenshot |
| --- | --- |
| **Dashboard** — monitoring overview, account status, and permission-aware shortcuts | <img src="docs/images/dashboard.webp" width="560" alt="Dashboard" /> |
| **Digital twin** — interactive Three.js greenhouse, sensor selection, and roof control | <img src="docs/images/digital-twin.webp" width="560" alt="Digital twin" /> |
| **Tenant audit** — pending tenants, audit status, and approve/reject actions | <img src="docs/images/tenant-audit.webp" width="560" alt="Tenant audit" /> |
| **Menu management** — published navigation, route indexes, and permission values | <img src="docs/images/menu-management.webp" width="560" alt="Menu management" /> |
| **User management** — account list, search, status, and edit/delete actions | <img src="docs/images/user-management.webp" width="560" alt="User management" /> |

## Architecture

```text
smart-agriculture-monitor/
├── backend/
│   ├── iot-commons-parent/
│   │   ├── iot-commons/          Shared entities, DTOs, constants, and utilities
│   │   ├── service-base/         Redis, messaging, persistence, and exception support
│   │   └── spring-security/      JWT filters and Spring Security configuration
│   └── iot-service-parent/
│       ├── iot-web-server/       Authentication, ACL, tenant, and web APIs
│       ├── message-center-server/ RabbitMQ and MQTT message processing
│       └── greenhouse-system/    Greenhouse service
├── db/migration/                 Flyway schema, constraints, demo data, and menu alignment
├── deploy/                       Docker Compose, Nginx, and environment example
├── firmware/nodemcu/             Sanitized NodeMCU Lua sources and MQTT protocol
├── frontend/                     Vue 2 application and unit tests
└── .github/workflows/            Backend, database, and frontend CI
```

## Technology stack

| Layer | Technologies |
| --- | --- |
| Frontend | Vue 2.7, Vue Router 3, Vuex 3, Element UI 2, Three.js, Axios, Vue CLI 5, Webpack 5 |
| Backend | Java 8, Spring Boot 2.7, Spring Security, MyBatis-Plus 3.5 |
| Data and messaging | MySQL 8, Redis 7, RabbitMQ 3, EMQX 5 |
| Delivery | Flyway 10, Docker Compose, Nginx, GitHub Actions |

## Quick start with Docker

Requirements: Docker Engine and Docker Compose.

The bundled environment is intended for local evaluation:

```bash
make up
```

This packages the backend, builds the frontend, applies Flyway migrations, and starts all services.

Open:

- Frontend: http://localhost:8081
- Alternate frontend port: http://localhost:8080
- Backend health: http://localhost:9999/actuator/health
- RabbitMQ management: http://localhost:15672
- EMQX dashboard: http://localhost:18083

The initial administrator credentials are stored in `deploy/.env.example`. Change every password and `JWT_SIGN` before exposing the stack beyond a local machine.

For a custom environment:

```bash
cp deploy/.env.example deploy/.env
# Edit deploy/.env before starting the stack.
docker compose -f deploy/compose.yml --env-file deploy/.env up --build -d
```

Stop the stack with:

```bash
docker compose -f deploy/compose.yml --env-file deploy/.env down
```

## Local development

### Backend

Requirements: JDK 8 and a running MySQL instance. Redis is required by the web service.

```bash
backend/mvnw -f backend/pom.xml test
backend/mvnw -f backend/pom.xml package -DskipTests
```

Run `IotWebApplication`, `MessageCenterApplication`, or `GreenHouseApplication` from your IDE, or run the packaged Spring Boot jars. Configure database, Redis, RabbitMQ, MQTT, and JWT settings through environment variables.

### Frontend

Requirements: Node.js 24 and npm.

```bash
cd frontend
npm ci
npm run serve
npm run lint
npm run test
npm run build
```

The development server proxies `/api` to `http://localhost:9999` by default. Override `VUE_APP_DEV_PROXY_TARGET` when the backend runs elsewhere.

## Database migrations

Flyway migrations are executed automatically by the Compose `migrate` service. To run them manually against a local MySQL database:

```bash
make migrate
```

The migration sequence creates the schema, constraints, synthetic demo records, and the published menu set. Existing Flyway-managed migrations should not be edited after they have been applied.

## Tests and CI

```bash
make test
```

The checks include:

- Backend service unit tests, including menu-tree cycle protection, tenant audit rules, and digital-twin authorization
- Frontend linting, formatting checks, unit tests, and production builds
- A menu contract test that verifies every published database menu resolves to a real frontend route
- MySQL migration validation in GitHub Actions

## Security notes

- Frontend permissions control navigation and interactions only; backend endpoints remain responsible for authorization.
- Tenant list responses exclude password hashes and access credentials.
- Tenant approval and rejection are administrator-only and cannot be repeated after review.
- Do not commit real credentials, tokens, personal data, or production configuration.

## License

The repository is distributed under CERN-OHL-P-2.0. See [LICENSE](LICENSE) and [NOTICE](NOTICE) for the frontend template attribution and third-party license information.

Contribution and delivery rules are documented in [AGENTS.md](AGENTS.md). NodeMCU setup and MQTT payloads are documented in [firmware/nodemcu/README.md](firmware/nodemcu/README.md) and [firmware/nodemcu/MQTT_PROTOCOL.md](firmware/nodemcu/MQTT_PROTOCOL.md).
