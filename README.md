Service Desk — Spring Boot Microservices

CI Show Image Show Image

A service desk system for managing customer support tickets, built as a set of Spring Boot microservices. The project demonstrates a layered REST API, relational persistence with versioned migrations, automated testing, API documentation, containerized infrastructure and a CI pipeline.

Architecture
notification-service :8082
ticket-service :8081
HTTP/JSON
REST: ticket events(planned)
REST client / React UI
Controller
Service
Repository
Controller
Service
Repository
PostgreSQL
MongoDB
Service	Responsibility	Storage	Status
ticket-service	Tickets (and customers): create, query, lifecycle	PostgreSQL, schema managed by Flyway	✅ Implemented
notification-service	History of notifications and ticket events	MongoDB	🗓️ Planned

Each service is an independent Maven project with its own spring-boot-starter-parent; the root pom.xml only aggregates them so the whole system builds with one command.

ticket-service layers
Layer	Package	Role
Controller	controller	HTTP mapping, request validation (@Valid), status codes
Service	service	Business rules and transaction boundaries (@Transactional)
Repository	repository	Data access via Spring Data JPA
Domain	domain	JPA entities and enums
DTO	dto	Immutable request/response records — entities are never exposed
Project structure
service-desk/
├── pom.xml                        # Maven aggregator (builds all services)
├── docker-compose.yml             # Local infrastructure (PostgreSQL)
├── CLAUDE.md                      # Project conventions for Claude Code
├── .github/workflows/ci.yml       # CI pipeline
├── docs/images/                   # README assets
└── ticket-service/
    ├── pom.xml
    ├── http/tickets.http          # Sample requests
    └── src/
        ├── main/java/com/servicedesk/ticket/
        │   ├── config/            # OpenAPI metadata
        │   ├── controller/        # REST endpoints
        │   ├── service/           # Business logic
        │   ├── repository/        # Spring Data JPA
        │   ├── domain/            # Entities and enums
        │   ├── dto/               # Request/response records
        │   └── exception/         # Domain exceptions
        ├── main/resources/
        │   ├── application.yml
        │   └── db/migration/      # Flyway SQL migrations
        └── test/java/...          # Unit and web-layer tests
Tech stack
Java 21, Spring Boot 3.5, Maven
Spring Web (REST), Spring Data JPA / Hibernate, Bean Validation
PostgreSQL 16 with Flyway migrations (ddl-auto: validate)
springdoc-openapi (OpenAPI 3 + Swagger UI)
JUnit 5, Mockito, AssertJ, Spring MockMvc
Docker Compose for local infrastructure
GitHub Actions CI
Planned: MongoDB (notification-service), Testcontainers integration tests, React client
API
Method	Path	Description	Responses
POST	/api/tickets	Create a ticket (starts as OPEN)	201 + Location, 400
GET	/api/tickets/{id}	Get a ticket by id	200, 404
GET	/api/tickets	List all tickets	200

Interactive documentation: http://localhost:8081/swagger-ui.html (raw OpenAPI spec: /v3/api-docs).

Swagger UI

Running locally

Prerequisites: JDK 21, Maven 3.9+, Docker.

bash
# 1. Start PostgreSQL (exposed on host port 5433 to avoid clashing with a local PostgreSQL)
docker compose up -d postgres

# 2. Run ticket-service — Flyway creates the schema on startup
mvn -pl ticket-service spring-boot:run

# 3. Open the API docs
#    http://localhost:8081/swagger-ui.html

Sample requests are in ticket-service/http/tickets.http (runnable from IntelliJ IDEA or the VS Code REST Client extension).

Connection settings can be overridden with environment variables: DB_URL, DB_USERNAME, DB_PASSWORD.

Testing
bash
mvn test      # unit + web-layer tests
mvn verify    # full build, as run in CI
Test	Type	What it covers
TicketServiceTest (4 tests)	Unit (JUnit 5 + Mockito)	Business logic in isolation: creation with default status, lookup, not-found handling
TicketControllerTest (6 tests)	Web slice (@WebMvcTest + MockMvc)	HTTP contract: status codes, Location header, JSON shape, validation errors (400), not found (404)

The test suite needs no database, so it runs fast and the CI pipeline has no external dependencies.

Continuous integration

.github/workflows/ci.yml runs mvn verify on JDK 21 for every push and for pull requests to main, with Maven dependency caching.

Development workflow
Branching: GitHub Flow — main is always green; each feature is developed on a feature/* branch and merged through a pull request after CI passes.
Commits: Conventional Commits (feat:, test:, ci:, docs:, chore:), one focused change per commit.
Consistency: line endings are normalized with .gitattributes, so builds behave the same on Windows, macOS and the Linux CI runner.
AI-assisted development with Claude Code

This project is developed with an AI pair programmer (Anthropic's Claude / Claude Code). AI is used to speed up implementation; design decisions, review and acceptance stay with the developer.

How the repository is set up for it

CLAUDE.md is the project memory Claude Code reads at the start of every session: the architecture, folder layout, build/test commands and the coding conventions (layering rules, DTO records, constructor injection, Flyway-only schema changes, test style). This keeps generated code consistent with the existing codebase instead of generic.
Work is done in small, reviewable steps, each ending in a focused commit.

Quality control on generated code

Every change is reviewed as a diff before it is committed — nothing is accepted unread.
Conventions are explicit in CLAUDE.md, so deviations are easy to spot in review.
Tests are part of every feature — unit tests for business logic and web-layer tests for the HTTP contract.
CI is the gate: code that does not compile or breaks a test cannot reach main unnoticed.
Versions and APIs are verified against official documentation rather than trusted from the AI's suggestions.
Roadmap

Phase 1 — foundation ✅

[x] ticket-service: layered REST API, PostgreSQL, Flyway
[x] Unit and web-layer tests, Swagger UI, GitHub Actions CI

Phase 2 — next

[ ] Customers, ticket status updates, centralized error handling (ProblemDetail)
[ ] Filtering and pagination (Pageable)
[ ] Integration tests with Testcontainers
[ ] notification-service with MongoDB, REST communication between services
[ ] Dockerfiles and full docker compose up for all services
[ ] Custom Claude Code commands in .claude/ (new endpoint scaffolding, code review checklist)
[ ] React client
