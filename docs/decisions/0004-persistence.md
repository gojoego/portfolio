# ADR 0004 — Persistence and database strategy

## Status

Accepted

## Context

The public content lives in templates. The [database profile](../../src/main/resources/application.yml)
and dependencies exist, but there are no entities, repositories or migrations.

## Decision

Keep database-free startup for pages that need no persistence. Enable the
`db` profile for PostgreSQL workloads and supply credentials through the
environment. Features that require storage must have a configured database.

Use Spring Data JPA repositories with Hibernate. Bind external input to DTOs
and map validated fields to entities in the service. Place `@Transactional`
on service methods whose operations must commit or roll back together.

Use Flyway for schema changes. Add versioned SQL under
`src/main/resources/db/migration`, starting with `V1__description.sql`.
Leave applied migrations intact and add a new version for each change.

## Alternatives considered

Hibernate schema updates would make changes harder to review and reproduce.
Keep automatic schema generation disabled with `ddl-auto: none`.

## Consequences

The first persistent feature needs migration and repository tests against
PostgreSQL. Use [Testcontainers](0005-testing.md) to check constraints,
queries and rollback behavior before relying on them in production.
