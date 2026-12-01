# CLAUDE.md

Guidance for Claude Code when working in this repository.

## Project

Service Desk system built as microservices (portfolio project).

| Service | Purpose | Stack | Port |
|---|---|---|---|
| `ticket-service` | Tickets and customers | Spring Boot 3, Spring Data JPA, PostgreSQL, Flyway | 8081 |
| `notification-service` (planned) | Notification and event history | Spring Boot 3, MongoDB | 8082 |

Services communicate over REST.

## Repository layout

```
service-desk/
├── pom.xml                  # aggregator only (no shared parent)
├── docker-compose.yml       # PostgreSQL on host port 5433
├── CLAUDE.md
├── .github/workflows/ci.yml # mvn verify on every push
└── ticket-service/
    ├── pom.xml
    ├── http/                # .http request samples
    └── src/
        ├── main/java/com/servicedesk/ticket/
        │   ├── config/      # Spring configuration (OpenAPI metadata)
        │   ├── controller/  # REST controllers, no business logic
        │   ├── service/     # business logic, transactions
        │   ├── repository/  # Spring Data interfaces
        │   ├── domain/      # JPA entities and enums
        │   ├── dto/         # request/response records
        │   └── exception/   # domain exceptions
        ├── main/resources/
        │   ├── application.yml
        │   └── db/migration/   # Flyway scripts V{n}__description.sql
        └── test/java/...       # mirrors main packages
```

## Commands

```bash
docker compose up -d postgres          # start the database
mvn -pl ticket-service spring-boot:run # run ticket-service
mvn test                               # unit + web-layer tests (no DB needed)
mvn verify                             # full build, same as CI
```

Swagger UI: http://localhost:8081/swagger-ui.html

## Code conventions

- Java 21, Spring Boot 3, Maven.
- Layering: Controller -> Service -> Repository. Controllers never use repositories directly.
- Never expose entities from controllers. Use DTOs as Java `record`s with a static `from(Entity)` mapper.
- Constructor injection only. No field `@Autowired`. No Lombok.
- Services: `@Transactional(readOnly = true)` at class level, `@Transactional` on write methods.
- Validation with Bean Validation annotations on request DTOs, `@Valid` in the controller.
- Schema changes only through a new Flyway migration. Never edit an applied migration. `ddl-auto` stays `validate`.
- Enums are stored as strings (`@Enumerated(EnumType.STRING)`) with a matching CHECK constraint.
- REST: plural nouns under `/api`, `201 Created` with `Location` header on create.
- Document endpoints with `@Tag` on the controller and `@Operation` / `@ApiResponse` on each method.

## Testing conventions

- Every new service method gets a unit test; every new endpoint gets a `@WebMvcTest` test.
- Service tests: `@ExtendWith(MockitoExtension.class)`, `@Mock` repositories, `@InjectMocks` the service. No Spring context.
- Controller tests: `@WebMvcTest(XController.class)` + `MockMvc`, service replaced with `@MockitoBean` (not the deprecated `@MockBean`).
- Cover the happy path, validation failure (400) and not found (404) for each endpoint.
- Assertions with AssertJ (`assertThat`), JSON with `jsonPath`. Group related cases with `@Nested` and name them with `@DisplayName`.
- `mvn verify` must pass before proposing a commit.

## Workflow

- Work in small steps. After each step: run the tests, summarize the change, propose a Conventional Commits message.
- Never commit or push without explicit approval.
