# AI-integration

Spring Boot service that exposes a chat API backed by [OpenRouter](https://openrouter.ai/). Requests are routed with configurable personalities (coach, helper, nutritionist), optional session memory, and sensible handling of rate limits and timeouts.

## Prerequisites

- **JDK 25** (matches the project’s `java.version` in `pom.xml`)
- Optional: **Docker Desktop** is **not** required for normal runs (Docker Compose support is disabled in `application.yml`).

## Configuration

1. Copy the example environment file to `.env` in the **project root** (same folder as `pom.xml`):

   ```text
   copy .env.example .env
   ```

   On macOS or Linux:

   ```bash
   cp .env.example .env
   ```

2. Edit `.env` and set your values (see `.env.example` for the exact variable names):

   | Variable | Description |
   |----------|-------------|
   | `OPENROUTER_API_KEY` | Your OpenRouter API key (Bearer token). |
   | `OPENROUTER_MODEL` | Model id, e.g. `meta-llama/llama-3.3-70b-instruct:free` or another id from the OpenRouter model list. |

   Use **one variable per line**, `KEY=value` form, **no spaces** around `=`, and **no** YAML-style `key: "value"` unless you match quoting rules Docker also accepts (the project loads `.env` for Spring; Docker tooling may read the same file).

3. Spring loads `.env` via `spring.config.import` in `src/main/resources/application.yml`. If `.env` is missing, the app may still start but OpenRouter calls will fail until `OPENROUTER_API_KEY` and `OPENROUTER_MODEL` are set (environment or system properties work too).

## Run the application

From the repository root:

**Windows (PowerShell or CMD)**

```text
.\mvnw.cmd spring-boot:run
```

**macOS / Linux**

```text
./mvnw spring-boot:run
```

If you use a global Maven install:

```text
mvn spring-boot:run
```

The server listens on **port 8080** by default (`server.port` in `application.yml`).

## Verify it is running

| What | URL / command |
|------|----------------|
| **Health (liveness)** | [http://localhost:8080/api/v1/health](http://localhost:8080/api/v1/health) — does **not** call OpenRouter; confirms the web stack is up. |
| **OpenAPI / Swagger UI** | [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html) |
| **Chat API** | `POST` [http://localhost:8080/api/v1/chat](http://localhost:8080/api/v1/chat) with JSON body (see Swagger for schema). |

Example health check (PowerShell):

```powershell
Invoke-RestMethod -Uri "http://localhost:8080/api/v1/health" -Method Get
```

## Build and tests

```text
.\mvnw.cmd test
```

## Troubleshooting

- **HTTP 429** from `/api/v1/chat`: OpenRouter rate limit or quota; wait and retry, confirm model/credits on the OpenRouter dashboard.
- **HTTP 504**: Read timeout; free or busy models may need a higher `openrouter.timeout-ms` in `application.yml` or override via environment / properties.
- **Startup errors about `.env`**: Fix malformed lines (every `KEY=value` line must be complete; unclosed quotes break Docker and tooling that reads `.env`).

## Project layout (high level)

- `src/main/java/.../controller/ChatController.java` — REST chat + health.
- `src/main/java/.../client/OpenRouterClient.java` — OpenRouter HTTP client.
- `src/main/resources/application.yml` — ports, OpenRouter defaults, personalities, SpringDoc.
