# ADR 0002 — Java-first application architecture

## Status

Accepted

## Context

The public pages need accessible HTML and consistent styling. The team can
deliver them using the existing Java application and one CSS build step.

## Decision

Use Java 21 for application logic. Spring Boot configures the application
and Spring MVC handles HTTP requests. Render HTML on the server with
Thymeleaf and style it with Bootstrap 5. Prefer native HTML interactions.
Add small JavaScript enhancements only for specific usability needs.

Use Maven for Java dependencies, tests and packaging. Limit Node.js and npm
to frontend build tooling. Build the local Bootstrap assets before Maven
packages the JAR.

## Alternatives considered

A separate browser application would require another build and an API
contract for pages that Spring MVC can already render directly.

## Consequences

Production needs no Node.js runtime. Developers and CI must build assets
explicitly because Maven copies the generated stylesheet as a resource.
