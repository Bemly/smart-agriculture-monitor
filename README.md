# Smart Agriculture Monitor

[简体中文](README.zh.md)

A full-stack smart agriculture monitoring platform with a Vue 2 frontend, Java 8 / Spring Boot services, MySQL, Redis, RabbitMQ, MQTT, Flyway, and Docker Compose.

The digital twin uses a procedural Three.js greenhouse scene and reads live telemetry from the existing device pipeline. It does not depend on private ThingJS cloud scenes or embedded third-party credentials.

> Product, device, model, region, and industry administration are not yet exposed as completed modules. Their navigation entries stay hidden until the corresponding APIs and pages are available.

## Highlights

- Responsive monitoring dashboard with permission-aware navigation
- Interactive Three.js greenhouse with selectable sensor nodes
- Authorized device on/off commands and telemetry-driven roof animation
- Tenant registration, review, approval/rejection, and tenant directory
- User, role, menu, and permission management
- Sanitized NodeMCU / ESP8266 Lua firmware examples
- MQTT topic and JSON protocol documentation
- JWT authentication, Redis rate limiting, RabbitMQ, and EMQX connectivity
- Versioned MySQL migrations with synthetic demo data
- Docker Compose deployment and GitHub Actions checks

## Screenshots

<table>
  <tr>
    <td width="50%"><img src="docs/images/dashboard.webp" alt="Dashboard"><br><sub><b>Dashboard</b> — monitoring overview and account workspace</sub></td>
    <td width="50%"><img src="docs/images/digital-twin.webp" alt="Digital twin"><br><sub><b>Digital twin</b> — interactive greenhouse and roof control</sub></td>
  </tr>
  <tr>
    <td width="50%"><img src="docs/images/tenant-audit.webp" alt="Tenant audit"><br><sub><b>Tenant audit</b> — pending tenants and review actions</sub></td>
    <td width="50%"><img src="docs/images/menu-management.webp" alt="Menu management"><br><sub><b>Menu management</b> — navigation and permission values</sub></td>
  </tr>
  <tr>
    <td colspan="2"><img src="docs/images/user-management.webp" alt="User management"><br><sub><b>User management</b> — account search, status, and edit/delete actions</sub></td>
  </tr>
</table>

## Project layout

| Path | Description |
|---|---|
| `backend/iot-commons-parent/iot-commons` | Shared entities, DTOs, constants, and utilities |
| `backend/iot-commons-parent/service-base` | Redis, messaging, persistence, and exception support |
| `backend/iot-commons-parent/spring-security` | JWT filters and Spring Security configuration |
| `backend/iot-service-parent/iot-web-server` | Authentication, ACL, tenant, digital-twin, and web APIs |
| `backend/iot-service-parent/message-center-server` | RabbitMQ and MQTT message processing |
| `backend/iot-service-parent/greenhouse-system` | Greenhouse service |
| `db/migration` | Flyway schema, constraints, demo data, and menu alignment |
| `deploy` | Docker Compose, Nginx, and environment example |
| `firmware/nodemcu` | Sanitized NodeMCU Lua sources and MQTT protocol |
| `frontend` | Vue 2 application and unit tests |
| `.github/workflows` | Backend, database, and frontend CI |

## Technology stack

| Layer | Technologies |
| --- | --- |
| Frontend | Vue 2.7, Vue Router 3, Vuex 3, Element UI 2, Three.js, Axios, Vue CLI 5, Webpack 5 |
| Backend | Java 8, Spring Boot 2.7, Spring Security, MyBatis-Plus 3.5 |
| Data and messaging | MySQL 8, Redis 7, RabbitMQ 3, EMQX 5 |
| Delivery | Flyway 10, Docker Compose, Nginx, GitHub Actions |

## Quick start with Docker

Requirements: Docker Engine and Docker Compose.

```bash
make up
```

This packages the backend, builds the frontend, applies Flyway migrations, and starts all services.

| Service | Address |
|---|---|
| Frontend | http://localhost:8081 |
| Alternate frontend port | http://localhost:8080 |
| Backend health | http://localhost:9999/actuator/health |
| RabbitMQ management | http://localhost:15672 |
| EMQX dashboard | http://localhost:18083 |

The bundled environment is intended for local evaluation. Initial administrator credentials are stored in `deploy/.env.example`. Change every password and `JWT_SIGN` before exposing the stack beyond a local machine.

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

- Backend unit tests cover menu-tree cycle protection, tenant audit rules, digital-twin authorization, and device control.
- Frontend checks include lint, formatting, unit tests, and production builds.
- A menu contract test verifies every published database menu resolves to a real frontend route.
- GitHub Actions validates MySQL migrations, backend tests, and frontend delivery.

## NodeMCU firmware

See [firmware/nodemcu/README.md](firmware/nodemcu/README.md) for flashing instructions and [firmware/nodemcu/MQTT_PROTOCOL.md](firmware/nodemcu/MQTT_PROTOCOL.md) for topics and JSON payloads.

The firmware directory contains sanitized Lua examples only. Firmware binaries, PDFs, EXE tools, JDK packages, and EMQX installation archives are not included.

## Security notes

- Frontend permissions control navigation and interactions only; backend endpoints remain responsible for authorization.
- Tenant list responses exclude password hashes and access credentials.
- Tenant approval and rejection are administrator-only and cannot be repeated after review.
- Device commands are restricted to internal operations roles or the owning tenant.
- Do not commit real credentials, tokens, personal data, or production configuration.

## License

The repository is distributed under CERN-OHL-P-2.0. See [LICENSE](LICENSE) and [NOTICE](NOTICE) for the frontend template attribution and third-party license information.

Contribution and delivery rules are documented in [AGENTS.md](AGENTS.md).
