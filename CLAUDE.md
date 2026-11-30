# CLAUDE.md

Rules for AI assistants working in this project.

## Rules

1. **Never commit or push anything.** Do not run `git commit`, `git push` or any other command that creates commits or changes a remote repository. The product owner, a human, does all commits and pushes. Your job is only to carry out the tasks you are given.
2. **Always follow DRY, KISS, SOLID and the controller-service-repository architecture.** See the section below.
3. **Every backend endpoint is covered by unit tests and integration tests.** An endpoint is not done until both exist and pass:
   - **Unit tests** check the controller, the facade, the processors and the services it calls in isolation, with dependencies mocked.
   - **Integration tests** call the endpoint over HTTP against the running application and real infrastructure started with **Testcontainers** (PostgreSQL, S3 via MinIO; see `TestcontainersConfiguration`). They never use the local dev database or storage.
4. **Data access on the backend uses JPA (Spring Data JPA).** Entities live in `model/entity`, repositories in `repository`. The schema is changed only through Flyway migrations.
5. **No comments in code.** If code needs a comment, it is badly written. Make it clear through names and small methods instead.

## Architecture principles

- **DRY (Don't Repeat Yourself):** no duplicated logic. Shared code goes in one place and is reused.
- **KISS (Keep It Simple, Stupid):** pick the simplest solution that works. No speculative abstractions.
- **SOLID:**
  - **S**ingle responsibility: each class or module has one reason to change.
  - **O**pen/closed: open for extension, closed for modification.
  - **L**iskov substitution: a subtype can always replace its base type.
  - **I**nterface segregation: small, focused interfaces.
  - **D**ependency inversion: depend on abstractions, not concrete implementations.
- **Controller-service-repository architecture.** A request flows `controller → facade → processor (optional) → service → repository`. A layer calls only the layers below it, never a layer above or a sibling in its own layer.
  - `controller`: REST endpoints. Validates the incoming DTO and delegates to a facade. No business logic.
  - `facade`: an interface plus its implementation in `facade/implementation`. The only layer that knows DTOs: it maps DTOs to plain values and entities to DTOs with mappers. Calls a processor when an operation spans several services, otherwise calls the service directly.
  - `processor`: combines several services into one operation, for example "check that a category has no services, then delete it and its photo". Processors never call other processors.
  - `service`: business logic for exactly one core entity, for example `CategoryService → CategoryEntity`. A service uses only its own repository, takes and returns its own entity or plain values, and never calls another service or knows about DTOs. Integrations such as S3 are services too and know no entities.
  - `repository`: Spring Data JPA repositories.
  - `model`: `dto` (API contract), `entity` (JPA entities), `enums`.
  - `mapper`: MapStruct mappers between entities and DTOs.
  - `exception`: `CustomException` and `GlobalExceptionHandler`. Error texts live in `util/ErrorMessageSource`.
  - `configuration`: Spring configuration and properties, grouped by integration.
- **Frontend (React):** keep UI components, state/hooks and the API client separate. Components never call `fetch` directly; they always go through the API layer.
  - `api/`: the only code that talks to the backend. `httpClient.js` is the only place that calls `fetch`.
  - `hooks/`: state and data loading for components.
  - `pages/`: one component per route; pages compose components.
  - `components/`: grouped by feature (`catalog`, `category`, `offering`, `auth`), with shared pieces in `common` and page frames in `layout`.
  - `utils/`: pure helpers without React.

## Project context

See [README.md](README.md) for the product overview and tech stack:

- Frontend: React (JavaScript)
- Backend: Java, Spring Boot
- Database: PostgreSQL
