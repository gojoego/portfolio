# ADR 0003 — Package by feature

## Status

Accepted

## Context

The current packages group classes by technical layer. As features gain
business rules, that layout can scatter one change across unrelated packages.

## Decision

Group new functionality under `com.gojoego.portfolio.<feature>`. For example,
a future database-backed `project` feature could use these subpackages.

| Package | Responsibility |
| --- | --- |
| `controller` | Bind and validate HTTP input, delegate work and select the response. |
| `dto` | Define request and view data independently of persistence entities. |
| `service` | Apply business rules, coordinate repositories and own transactions. |
| `model` | Represent domain data and mapped entities with their invariants. |
| `repository` | Load and store entities using Spring Data JPA. |

Inject dependencies through constructors. Keep shared web configuration in
`config`. Create a package only when it has code to own.

## Alternatives considered

Top-level layer packages are easy to navigate for a few controllers.
Feature packages make ownership clearer as related classes accumulate.

## Consequences

Existing controllers can stay in place until feature work warrants moving
them. Avoid empty packages, pass-through services and speculative interfaces.
