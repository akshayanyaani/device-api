# Device API

A RESTful API for managing device resources.

---
## Features

- **Create**, **fully/partially update**, **fetch**, and **delete** devices
- Filter devices by **brand** and **state** (`AVAILABLE`, `IN_USE`, `INACTIVE`)
- **Domain validations**:
    - Creation time cannot be updated
    - Name and brand cannot be updated if device is `IN_USE`
    - `IN_USE` devices cannot be deleted
- **OpenAPI documentation** (Swagger UI)
- **Persistence** using PostgreSQL (via Docker)
- **Liquibase** migrations for DB schema
- **Containerized** via Docker & Docker Compose
- **Unit & integration tests**
- Production-ready structure with best practices

---

## Getting Started

### Prerequisites

- **Java 21+**
- **Maven 3.9+**
- **Docker & Docker Compose**

---

### Build & Run Locally

1. **Build JAR**
    ```bash
    mvn clean install
    ```
2. **Run app (requires PostgreSQL running at localhost:5432)**
    ```bash
    java -jar target/device-api-1.0.0.jar
    ```

---

### Run with Docker Compose

```bash
docker-compose up --build
```
- This will start both the app and a PostgreSQL database.
- The API will be available at [http://localhost:8080](http://localhost:8080)

---

## API Documentation

- Once running, visit [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)
- OpenAPI schema: [http://localhost:8080/api-docs](http://localhost:8080/api-docs)

---

## API Endpoints

- `POST   /api/devices`              — Create new device
- `GET    /api/devices`              — Get all devices
- `GET    /api/devices/{id}`         — Get device by ID
- `GET    /api/devices/brand/{brand}`— Get devices by brand
- `GET    /api/devices/state/{state}`— Get devices by state (`AVAILABLE`, `IN_USE`, `INACTIVE`)
- `PUT    /api/devices/{id}`         — Fully update device
- `PATCH  /api/devices/{id}`         — Partially update device
- `DELETE /api/devices/{id}`         — Delete device

---

## Device States

- **AVAILABLE:** Device is ready and can be assigned/used.
- **IN_USE:** Device is currently assigned—cannot update name/brand or delete.
- **INACTIVE:** Device is retired, broken, or unavailable—can be updated or deleted.

---

## Domain Validations

- **Creation time:** Cannot be updated.
- **Name/Brand:** Cannot be updated if device is `IN_USE`.
- **Delete:** Devices in `IN_USE` state cannot be deleted.

---

## Database

- Uses **PostgreSQL** (see `docker-compose.yml` for credentials)
- **Liquibase** handles schema migrations (`src/main/resources/db/changelog/db.changelog-master.xml`)

---

## Testing

```bash
mvn test
```
- Includes unit tests for service layer (see `src/test/java/com.device.api/DeviceServiceTest.java`)
- Covers creation, update, deletion, and business rules for all device states.

---

## Containerization

- **Dockerfile** builds the app image
- **docker-compose.yml** orchestrates app and DB
- Environment variables are set for DB connection

---