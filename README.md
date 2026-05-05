# InPost API Gateway

InPost API Gateway is a Spring Boot service that exposes a stable, paginated REST API for InPost points. It wraps the public InPost points API and adds application-level concerns such as caching, timeout configuration, circuit breaker protection and consistent error handling.

Upstream API:

```text
https://api-global-points.easypack24.net/v1/points
```

## Tech Stack

- Java 21
- Spring Boot 3
- Maven
- Spring Web
- Spring Validation
- Spring Actuator
- Resilience4j
- Caffeine Cache
- Springdoc OpenAPI
- JUnit 5
- Mockito
- WireMock
- GitHub Actions

## Features

- Paginated proxy endpoint for InPost points
- Separate gateway response model
- Typed and validated application configuration
- Configurable upstream timeouts
- Caffeine-based response caching
- Resilience4j circuit breaker for upstream failures
- OpenAPI documentation and Swagger UI
- Unit and integration tests
- CI workflow running Maven tests

## API

### Get Points

```http
GET /api/v1/points?page=1&perPage=25
```

Query parameters:

| Name | Default | Description |
| --- | ---: | --- |
| `page` | `1` | Page number, starting from 1 |
| `perPage` | `25` | Number of points per page, from 1 to 100 |

Example:

```bash
curl "http://localhost:8080/api/v1/points?page=1&perPage=25"
```

## Project Structure

```text
src/main/java/pl/inpost/gateway
  api
    REST controllers, error handling, OpenAPI configuration
  application
    application services
  infrastructure
    cache configuration and InPost API integration
```

The InPost integration is hidden behind the `LockerClient` interface. The HTTP client and cache decorator implement the same interface, which keeps caching outside of the controller and application service.

## Configuration

Main configuration file:

```text
src/main/resources/application.yml
```

InPost API settings:

```yaml
inpost:
  points-api:
    base-url: https://api-global-points.easypack24.net
    path: /v1/points
    connect-timeout: 2s
    read-timeout: 3s
    cache-ttl: 5m
```

Circuit breaker settings:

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
```

## Running Locally

Requirements:

- JDK 21 or newer

Run tests:

```bash
./mvnw test
```

Start the application:

```bash
./mvnw spring-boot:run
```

The application starts on port `8080` by default.

## OpenAPI

OpenAPI JSON:

```text
http://localhost:8080/v3/api-docs
```

Swagger UI:

```text
http://localhost:8080/swagger-ui.html
```

## Actuator

Health endpoint:

```text
http://localhost:8080/actuator/health
```

Metrics endpoint:

```text
http://localhost:8080/actuator/metrics
```

## Testing

Run the full test suite:

```bash
./mvnw test
```

The tests cover:

- request validation,
- service orchestration,
- response mapping,
- InPost HTTP integration with WireMock,
- cache behavior,
- circuit breaker behavior,
- configuration validation,
- OpenAPI exposure.

## CI

The repository includes a GitHub Actions workflow in:

```text
.github/workflows/ci.yml
```

The workflow runs:

```bash
./mvnw test
```

on pushes to `main`, `feature/**` and pull requests targeting `main`.
