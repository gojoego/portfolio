# ADR 0006 — Dependency management principles

## Status

Accepted

## Context

Each library adds compatibility and maintenance work. The Spring Boot parent
already manages versions for much of the application stack.

## Decision

Use the [Maven parent](../../pom.xml) and Spring Boot’s managed versions
where available. Check the JDK, Spring APIs and existing dependencies first.
Before adding a library, identify the concrete requirement, compare the
simplest viable approach and explain the maintenance cost.

Choose the narrowest suitable scope. Keep test tools in test scope and
evaluate compatibility before overriding a managed version.

## Alternatives considered

Pinning every transitive version independently increases upgrade work.
Adding a second framework or service for an existing capability duplicates
configuration and operational responsibilities.

## Consequences

The dependency graph stays smaller and upgrades generally follow Spring
Boot. Review version overrides when upgrading the parent. For example,
the current header filter meets the response-header requirement without
introducing an authentication framework.
