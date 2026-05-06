# InPost API Gateway

## Author

- **Name:** Arkadiusz Perko
- **Email:** perkoarkadiusz@gmail.com

## Overview

InPost API Gateway is a Spring Boot service that exposes a stable, paginated REST API for InPost points. It fetches real data from the public InPost points API, maps it to a smaller gateway-owned response model, and adds production-oriented concerns such as validation, caching, timeouts, circuit breaker protection and consistent error responses.

## Demo & Description

The application provides a single HTTP endpoint:

```http
GET /api/v1/points?page=1&perPage=25
```

Internally it calls the real upstream InPost API:

```text
https://api-global-points.easypack24.net/v1/points
```

The gateway accepts simple pagination parameters, validates them, forwards the request to InPost using the upstream parameter names, and returns a response model designed for this application. This keeps clients independent from the exact upstream JSON structure while still preserving the useful point data: name, type, status, coordinates, address and opening hours.

I structured the project as a small layered gateway:

- `api` contains the REST controller, response models, OpenAPI configuration and exception handling.
- `application` contains the use case orchestration.
- `infrastructure` contains the InPost HTTP integration, cache configuration and circuit breaker boundary.

The InPost integration is hidden behind the `LockerClient` interface. `HttpLockerClient` performs the real HTTP call, while `CachedLockerClient` decorates it with Caffeine-backed caching. This keeps cache behavior outside of the controller and makes the integration boundary easy to test.

Key runtime behavior:

- request parameters are validated before calling the upstream API,
- InPost responses are cached per pagination key,
- concurrent cache misses for the same key are synchronized,
- upstream 5xx/network failures are mapped to `502 Bad Gateway`,
- an open circuit breaker is mapped to `503 Service Unavailable`,
- upstream 4xx responses are treated as gateway/upstream request mismatches and are ignored by the circuit breaker,
- OpenAPI documentation is available locally through Swagger UI.

Local demo URLs after starting the application:

```text
http://localhost:8080/api/v1/points?page=1&perPage=25
http://localhost:8080/swagger-ui.html
http://localhost:8080/actuator/health
```

Demo evidence:

Swagger UI exposes the points endpoint and query parameters:

![Swagger points endpoint](assets/screenshots/swagger-points-endpoint.png)

Swagger UI documents the expected success and error responses:

![Swagger error responses](assets/screenshots/swagger-error-responses.png)

Swagger UI exposes the response schemas:

![Swagger response schemas](assets/screenshots/swagger-response-schemas.png)

The application fetches and returns real InPost API data:

![curl real InPost data](assets/screenshots/curl-real-inpost-data.png)

Invalid pagination is rejected with a structured `400 Bad Request` response:

![curl validation error](assets/screenshots/curl-validation-error.png)

The Actuator health endpoint confirms that the running application is healthy:

![curl actuator health](assets/screenshots/curl-actuator-health.png)

## Technologies

- **Java 21** - modern LTS Java baseline and virtual thread support.
- **Spring Boot 3** - fast setup for a production-style HTTP service.
- **Spring Web / RestClient** - REST controller and blocking HTTP client.
- **Spring Validation** - request and configuration validation.
- **Spring Actuator** - health and metrics endpoints.
- **Resilience4j** - circuit breaker around the InPost integration.
- **Caffeine Cache** - in-memory caching for paginated upstream responses.
- **Springdoc OpenAPI** - generated OpenAPI documentation and Swagger UI.
- **JUnit 5, Mockito, WireMock** - unit and integration tests without depending on the real upstream in CI.
- **Maven Wrapper** - reproducible build commands from a clean clone.
- **Docker** - packaging for Render deployment.
- **GitHub Actions** - CI running the Maven test suite.

## How to run

### Prerequisites

- JDK 21 or newer
- Git
- Internet access when running the application against the real InPost API

You do not need a locally installed Maven. The repository includes Maven Wrapper scripts.

### Build & run

From a clean clone:

```bash
git clone https://github.com/aro110/InPost-api-gateway.git
cd InPost-api-gateway
./mvnw test
./mvnw spring-boot:run
```

Call the API:

```bash
curl "http://localhost:8080/api/v1/points?page=1&perPage=25"
```

Try validation:

```bash
curl -i "http://localhost:8080/api/v1/points?page=0&perPage=25"
```

OpenAPI JSON:

```text
http://localhost:8080/v3/api-docs
```

Swagger UI:

```text
http://localhost:8080/swagger-ui.html
```

Optional Docker run:

```bash
docker build -t inpost-api-gateway .
docker run --rm -p 8080:8080 inpost-api-gateway
```

### Configuration

The main configuration file is:

```text
src/main/resources/application.yml
```

Default InPost API settings:

```yaml
inpost:
  points-api:
    base-url: https://api-global-points.easypack24.net
    path: /v1/points
    connect-timeout: 2s
    read-timeout: 3s
    cache-ttl: 5m
```

Default circuit breaker settings:

```yaml
resilience4j:
  circuitbreaker:
    instances:
      inpostPoints:
        sliding-window-type: COUNT_BASED
        sliding-window-size: 10
        minimum-number-of-calls: 5
        failure-rate-threshold: 50
        wait-duration-in-open-state: 30s
        permitted-number-of-calls-in-half-open-state: 2
        record-exceptions:
          - pl.inpost.gateway.infrastructure.inpost.UpstreamServiceException
        ignore-exceptions:
          - pl.inpost.gateway.infrastructure.inpost.InvalidUpstreamRequestException
```

## What I would do with more time

1. Add a lightweight smoke test profile that starts the application and verifies `/actuator/health` and the OpenAPI endpoint.
2. Add structured request logging with correlation IDs so upstream failures can be traced more easily in production.
3. Expose and document cache/circuit breaker metrics more explicitly, for example with a short operational section in the README.
4. Add a small `docker-compose.yml` if the project grew to include more services.
5. Add optional filtering/search parameters if the use case required more than plain pagination.

## AI usage

I used AI assistance while building and reviewing the project. It helped with code review, identifying quality gaps, suggesting resilience improvements, drafting tests for edge cases such as circuit breaker behavior, upstream 4xx handling, timeout handling and cache stampede protection, and preparing the repository for deployment.

I did not treat generated suggestions as final output. Each change was adapted to the project structure, checked against the existing architecture, and verified with automated tests. The final test suite uses WireMock for upstream behavior, Mockito at dependency boundaries, and Spring Boot tests for configuration and API behavior.

## Anything else?

The project intentionally does not call the real InPost API during automated tests. Tests use WireMock instead, so CI remains deterministic and does not depend on upstream availability or network conditions.

The `Dockerfile` is included mainly to package the application for Render deployment. Local development can still use Maven directly.

The application itself does call the real InPost API by default when run locally. That means the simplest manual verification is to start the app and call:

```bash
curl "http://localhost:8080/api/v1/points?page=1&perPage=25"
```

The current scope is deliberately small: one polished gateway endpoint, with attention given to clean boundaries, operational behavior and testability rather than adding many features superficially.
