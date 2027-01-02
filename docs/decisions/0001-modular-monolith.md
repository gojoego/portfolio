# ADR 0001 — Modular monolith

## Status

Accepted

## Context

The portfolio serves a small set of pages with one release cycle. No feature
currently needs independent scaling or deployment.

## Decision

Build and deploy one executable Spring Boot JAR from one Maven project.
Keep each feature’s rules and data access together. Call another feature
through its public service methods and keep its repositories internal.

Within a feature, controllers call services and services call repositories.
Persistence code stays independent of HTTP and Thymeleaf. A controller that
only selects a view can do so directly.

## Alternatives considered

Microservices would add network failures, deployment coordination and
monitoring costs without a current operational benefit.

## Consequences

One process simplifies local development and transactions. Features release
together, so review cross-feature dependencies for cycles. Revisit separation
if a feature develops a measurable need to scale or release independently.
