# CLAUDE.md

Rules for AI assistants working in this project.

## Rules

1. **Never commit or push anything.** Do not run `git commit`, `git push` or any other command that creates commits or changes a remote repository. The product owner, a human, does all commits and pushes. Your job is only to carry out the tasks you are given.
2. **Always follow DRY, KISS, SOLID and onion architecture.** See the section below.

## Architecture principles

- **DRY (Don't Repeat Yourself):** no duplicated logic. Shared code goes in one place and is reused.
- **KISS (Keep It Simple, Stupid):** pick the simplest solution that works. No speculative abstractions.
- **SOLID:**
  - **S**ingle responsibility: each class or module has one reason to change.
  - **O**pen/closed: open for extension, closed for modification.
  - **L**iskov substitution: a subtype can always replace its base type.
  - **I**nterface segregation: small, focused interfaces.
  - **D**ependency inversion: depend on abstractions, not concrete implementations.
- **Onion architecture.** Dependencies point inward only, and inner layers never import outer layers.
  1. **Domain** (core): entities, value objects and domain logic. No framework or database dependencies.
  2. **Application:** use cases and services. Defines ports (interfaces) such as repositories.
  3. **Infrastructure:** Spring Data/JPA repositories, PostgreSQL and external integrations. Implements the ports.
  4. **Presentation / API:** REST controllers, DTOs and mappers. The frontend talks only to this layer.
- **Frontend (React):** keep UI components, state/hooks and the API client separate. Components never call `fetch` directly; they always go through the API layer.

## Project context

See [README.md](README.md) for the product overview and tech stack:

- Frontend: React (JavaScript)
- Backend: Java, Spring Boot
- Database: PostgreSQL
