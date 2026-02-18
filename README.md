# Messages API

A Spring Boot demo application that implements an asynchronous messaging pipeline. Messages are received via a REST API, published to Apache Kafka, consumed by a listener, and persisted to a MySQL database. All API endpoints are secured with OAuth2/JWT using Keycloak as the identity provider.

## Tech Stack

| Technology | Version | Purpose |
|---|---|---|
| Java | 21 | Runtime |
| Spring Boot | 4.0.2 | Application framework |
| Spring Web MVC | - | REST API |
| Spring Data JPA / Hibernate | - | Database ORM |
| Spring Kafka | - | Message producer and consumer |
| Spring Security OAuth2 Resource Server | - | JWT authentication |
| Apache Kafka | 7.4.0 (Confluent) | Message broker |
| MySQL | 8.0 | Relational database |
| Flyway | - | Database migrations |
| Keycloak | 26.3 | OAuth2 / OpenID Connect server |
| SpringDoc OpenAPI | 3.0.1 | Swagger UI and API documentation |
| Lombok | - | Boilerplate code reduction |
| Docker Compose | - | Container orchestration |

## Architecture

```
                                    +-----------+
                                    |  Keycloak |
                                    |  (OAuth2) |
                                    +-----+-----+
                                          |
                                     JWT validation
                                          |
  Client ──── POST /api/messages ──▶ [Controller] ──▶ [ProducerService] ──▶ Kafka topic "cnj-msg"
                                                                                    |
                                                                              [Consumer]
                                                                                    |
  Client ──── GET  /api/messages ──▶ [Controller] ◀── [Repository] ◀──────── MySQL DB
```

**Flow:**

1. A client sends a `POST /api/messages` request with a valid JWT Bearer token.
2. The controller delegates to `MessageProducerService`, which publishes the message to the Kafka topic `cnj-msg`.
3. The endpoint immediately returns `202 Accepted` (asynchronous processing).
4. `MessageConsumer` picks up the message from Kafka, assigns a UUID and timestamp, and saves it to MySQL.
5. A client can retrieve all persisted messages via `GET /api/messages` (also requires a JWT).

## Project Structure

```
src/main/java/com/conejosys/messages/
├── MessagesApplication.java            # Spring Boot entry point
├── config/
│   ├── KafkaConfig.java                # Kafka topic declaration ("cnj-msg")
│   ├── OpenApiConfig.java              # Swagger UI + Bearer JWT scheme
│   └── SecurityConfig.java             # OAuth2 Resource Server filter chain
├── controller/
│   └── MessageController.java          # REST endpoints (GET, POST /api/messages)
├── dto/
│   └── MessageRequest.java             # Request body DTO
├── entity/
│   └── MessageEntity.java             # JPA entity (id, message, dtReceived)
├── service/
│   └── MessageProducerService.java     # Publishes to Kafka
├── consumer/
│   └── MessageConsumer.java            # Listens from Kafka, saves to DB
└── repository/
    └── MessageRepository.java          # Spring Data JPA repository

src/main/resources/
├── application.properties              # MySQL, Kafka, JWT config
└── db/migration/
    └── V1__create_messages_table.sql   # Flyway migration

keycloak/
└── messages-realm.json                 # Pre-configured realm, client, and test user
```

## Prerequisites

- **Java 21** (for local development and tests)
- **Docker** and **Docker Compose** (for running the full stack)
- **Maven** is included via the Maven Wrapper (`mvnw` / `mvnw.cmd`)

## Getting Started

### 1. Run the full stack with Docker Compose

```bash
docker compose up -d
```

This starts all services:

| Service | Container | Port | Description |
|---|---|---|---|
| MySQL | messages-mysql | 3306 | Database |
| Zookeeper | zookeeper | 2181 | Kafka coordinator |
| Kafka | kafka | 9092 | Message broker |
| Kafka UI | kafka-ui | 8089 | Kafka web monitor |
| Kafdrop | kafdrop | 9000 | Alternative Kafka monitor |
| Keycloak | messages-keycloak | 8180 | OAuth2 / Identity provider |
| App | messages-app | 8090 | Spring Boot application |

The `app` service waits for MySQL, Kafka, and Keycloak to be healthy before starting. First startup takes a few minutes while Docker pulls images and builds the application.

### 2. Verify everything is running

```bash
docker ps --format "table {{.Names}}\t{{.Status}}"
```

All containers should show `Up` status, and `messages-keycloak` should show `(healthy)`.

### 3. Rebuild the app after code changes

```bash
docker compose up -d --build app
```

## Authentication

All API endpoints require a valid JWT Bearer token issued by Keycloak. Swagger UI and OpenAPI docs are accessible without authentication.

### Keycloak Configuration

The realm is automatically imported on first startup from `keycloak/messages-realm.json`:

| Setting | Value |
|---|---|
| Realm | `messages` |
| Client ID | `messages-api` |
| Client type | Public (no client secret) |
| Grant types | Authorization Code, Direct Access (Resource Owner Password) |
| Test user | `testuser` / `testpass` |
| Admin console | `http://localhost:8180` (admin / admin) |

### Obtain an Access Token

Use the **Resource Owner Password** grant for quick testing:

```bash
curl -s -X POST "http://localhost:8180/realms/messages/protocol/openid-connect/token" \
  -d "grant_type=password" \
  -d "client_id=messages-api" \
  -d "username=testuser" \
  -d "password=testpass"
```
For PowerShell:
```bash
Invoke-RestMethod -Uri "http://localhost:8180/realms/messages/protocol/openid-connect/token" `
-Method POST `
-Body @{
grant_type="password"
client_id="messages-api"
username="testuser"
password="testpass"
} `
-ContentType "application/x-www-form-urlencoded"
```

The response contains an `access_token` field (valid for 5 minutes):

```json
{
  "access_token": "eyJhbGciOiJSUzI1NiIs...",
  "expires_in": 300,
  "token_type": "Bearer"
}
```

**Tip:** Extract the token into a variable for convenience:

```bash
# Linux / macOS / Git Bash
TOKEN=$(curl -s -X POST "http://localhost:8180/realms/messages/protocol/openid-connect/token" \
  -d "grant_type=password&client_id=messages-api&username=testuser&password=testpass" \
  | jq -r '.access_token')

# PowerShell
$response = Invoke-RestMethod -Method Post -Uri "http://localhost:8180/realms/messages/protocol/openid-connect/token" `
  -Body @{ grant_type="password"; client_id="messages-api"; username="testuser"; password="testpass" }
$TOKEN = $response.access_token
```

### Use the Token

Pass the token in the `Authorization` header:

```bash
# This returns 401 Unauthorized (no token)
curl http://localhost:8090/api/messages

# This returns 200 OK (with token)
curl -H "Authorization: Bearer $TOKEN" http://localhost:8090/api/messages
```

### Swagger UI (Browser)

1. Open `http://localhost:8090/swagger-ui.html`
2. Click the **Authorize** button (lock icon)
3. Paste the `access_token` value (without the "Bearer " prefix)
4. Click **Authorize**, then close the dialog
5. All "Try it out" requests will now include the token

## API Endpoints

### `POST /api/messages`

Publishes a message to Kafka for asynchronous processing.

**Request:**
```bash
curl -X POST http://localhost:8090/api/messages \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"message": "Hello, World!"}'
```

**Response:** `202 Accepted` (empty body)

The message is processed asynchronously: Kafka consumer picks it up, assigns a UUID and timestamp, and stores it in MySQL.

### `GET /api/messages`

Retrieves all persisted messages from the database.

**Request:**
```bash
curl -H "Authorization: Bearer $TOKEN" http://localhost:8090/api/messages
```

**Response:** `200 OK`
```json
[
  {
    "id": "2c6e7b9b-d943-4a6e-960a-a60c1f5ece46",
    "message": "Hello, World!",
    "dtReceived": "2026-02-17T14:56:11.691799"
  }
]
```

## Running Tests

Tests use an in-memory H2 database, embedded Kafka, and mock JWT tokens, so no external services are required.

```bash
# Run all tests
./mvnw test

# Run only unit tests for the controller
./mvnw test -Dtest=MessageControllerTest

# Run only the integration test
./mvnw test -Dtest=MessageFlowIntegrationTest
```

### Test Suite

| Test Class | Type | What it tests |
|---|---|---|
| `MessageControllerTest` | Unit (WebMvcTest) | REST endpoints, JSON responses, 401 for unauthenticated requests |
| `MessageProducerServiceTest` | Unit | Kafka message publishing |
| `MessageConsumerTest` | Unit | Kafka consumption and database persistence |
| `MessageFlowIntegrationTest` | Integration | Full flow: POST to Kafka to DB to GET |
| `MessagesApplicationTests` | Smoke | Application context loads successfully |

## Local Development (without Docker)

To run the application locally without Docker, you need MySQL and Kafka running on the default ports. Then:

```bash
# Compile
./mvnw clean compile

# Run
./mvnw spring-boot:run
```

The application will start on `http://localhost:8080` and expects:

- MySQL at `localhost:3306` (database: `messages_db`, user: `root`, password: `root`)
- Kafka at `localhost:9092`
- Keycloak JWK endpoint at `http://localhost:8180/realms/messages/protocol/openid-connect/certs`

Alternatively, start only the infrastructure via Docker and run the app locally:

```bash
# Start only infrastructure (MySQL, Kafka, Zookeeper, Keycloak)
docker compose up -d mysql zookeeper kafka keycloak

# Run the app locally
./mvnw spring-boot:run
```

When running locally, the app listens on port **8080** (not 8090 which is the Docker port mapping).

## Monitoring Tools

| Tool | URL | Purpose |
|---|---|---|
| Swagger UI | http://localhost:8090/swagger-ui.html | API documentation and testing |
| Kafka UI | http://localhost:8089 | Kafka topics, messages, consumer groups |
| Kafdrop | http://localhost:9000 | Alternative Kafka browser |
| Keycloak Admin | http://localhost:8180 | User management, realm config (admin/admin) |

## Database

### Schema

Flyway manages the database schema. The single migration (`V1__create_messages_table.sql`) creates:

```sql
CREATE TABLE messages (
    id          CHAR(36)     NOT NULL PRIMARY KEY,
    message     TEXT         NOT NULL,
    dt_received DATETIME(6)  NOT NULL
);
```

### Direct Access

```bash
# Connect to MySQL in the running container
docker exec -it messages-mysql mysql -uroot -proot messages_db

# Query messages
SELECT * FROM messages ORDER BY dt_received DESC;
```

## Kafka

- **Topic:** `cnj-msg` (1 partition, replication factor 1)
- **Consumer group:** `messages-group`
- **Serialization:** JSON (using Spring's `JsonSerializer` / `JsonDeserializer`)

The topic is auto-created by `KafkaConfig.java` when the application starts.

## Configuration Reference

### Environment Variables (Docker)

The `app` service accepts Spring Boot properties as environment variables:

| Variable | Default | Description |
|---|---|---|
| `SPRING_DATASOURCE_URL` | `jdbc:mysql://mysql:3306/messages_db` | MySQL JDBC URL |
| `SPRING_DATASOURCE_USERNAME` | `root` | Database user |
| `SPRING_DATASOURCE_PASSWORD` | `root` | Database password |
| `SPRING_KAFKA_BOOTSTRAP_SERVERS` | `kafka:29092` | Kafka broker address |
| `SPRING_SECURITY_OAUTH2_RESOURCESERVER_JWT_JWK_SET_URI` | `http://keycloak:8080/realms/messages/...` | Keycloak JWK endpoint |

### JWT Validation Note

The app uses `jwk-set-uri` (not `issuer-uri`) to avoid issuer hostname mismatches. Inside Docker, the app reaches Keycloak at `http://keycloak:8080`, but tokens are issued with `iss: http://localhost:8180/realms/messages`. Using `jwk-set-uri` validates only the token signature without checking the issuer claim.

## Troubleshooting

**Keycloak "Account is not fully set up" error when requesting a token**
Keycloak 26 enables User Profile validation by default. The test user must have `firstName`, `lastName`, `email`, and `emailVerified: true` in the realm import. These are already set in `keycloak/messages-realm.json`.

**App returns 401 even with a token**
Tokens expire after 5 minutes. Request a fresh token. Also verify the token was issued by the correct realm (`messages`) and client (`messages-api`).

**Keycloak healthcheck fails on startup**
Keycloak takes 15-30 seconds to start. The healthcheck has a 30-second `start_period` and 15 retries. If it still fails, check `docker logs messages-keycloak` for errors.

**Tests fail with "Failed to load ApplicationContext"**
Ensure `spring-security-test` is in `pom.xml` (test scope). The `@WebMvcTest` slice requires `@Import(SecurityConfig.class)` and a `@MockitoBean JwtDecoder` to provide the security infrastructure.

**Port conflicts**
Default ports used: 3306 (MySQL), 2181 (Zookeeper), 9092 (Kafka), 8089 (Kafka UI), 9000 (Kafdrop), 8180 (Keycloak), 8090 (App). Change the left side of any port mapping in `docker-compose.yml` if a port is already in use.
