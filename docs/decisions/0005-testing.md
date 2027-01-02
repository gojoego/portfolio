# ADR 0005 — Testing strategy

## Status

Accepted

## Context

The existing JUnit suite uses Spring Boot Test with MockMvc and an embedded
server. These tests cover HTTP behavior. They do not exercise PostgreSQL.

## Decision

Choose the smallest test that exercises the behavior at risk.

- **Unit** — Test service rules and validation with JUnit. Use Mockito for
  collaborators when a real dependency would make isolation difficult.
- **MVC** — Use MockMvc to verify routes, binding, validation errors, views,
  response headers and status codes.
- **Repository** — When persistence arrives, run Flyway against a disposable
  PostgreSQL instance with Testcontainers. Check mappings and custom queries.
- **Integration** — Use Spring Boot Test across layers. Start an embedded
  server when servlet behavior matters, as in the 404 and 500 dispatch tests.

## Alternatives considered

Starting a server for every rule slows feedback. Mocking persistence alone
cannot verify PostgreSQL constraints or migration compatibility.

## Consequences

Mockito is available through the test starter. Testcontainers is a future
test dependency. Adding it will require a container runtime locally and in CI
for the database suite. Current tests require neither Docker nor PostgreSQL.
