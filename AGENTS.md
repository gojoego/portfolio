# AGENTS.md

# Project Engineering Guidelines

## 1. Project Overview

This repository contains a full-stack portfolio application built with Java and Spring Boot.

The application is designed as a server-rendered web application using Thymeleaf and Bootstrap 5.

Primary objectives:

- Deliver a polished, responsive, and accessible portfolio website.
- Maintain a clean and maintainable application architecture.
- Demonstrate production-quality software engineering practices.
- Keep infrastructure and operational costs minimal.
- Provide a reproducible development and deployment workflow.
- Apply sound engineering principles throughout development.

The application follows a modular monolithic architecture. Do not introduce microservices or a separate frontend application without explicit approval.

## 2. Technology Stack

| Category | Technology |
|---|---|
| Language | Java 21 LTS |
| Framework | Spring Boot |
| Web | Spring MVC |
| Templates | Thymeleaf |
| Styling | Bootstrap 5 |
| Data Access | Spring Data JPA |
| ORM | Hibernate |
| Database | PostgreSQL |
| Database Migrations | Flyway |
| Build Tool | Maven |
| Unit Testing | JUnit |
| Integration Testing | Spring Boot Test / Testcontainers |
| Containerization | Docker |
| CI/CD | GitHub Actions |
| Hosting | Google Cloud Run |
| Infrastructure as Code | Terraform |

Use versions defined in the project configuration. Do not independently upgrade dependencies without evaluating compatibility.

## 3. Architecture and Package Organization

Use a modular monolithic architecture with clear separation of responsibilities.

Expected package structure:

```text
com.gojoego.portfolio
├── config/
├── controller/
├── model/
├── repository/
├── service/
└── exception/
```

Additional packages may be introduced when justified by actual application requirements.

### Layer Responsibilities

**Controllers**
- Handle HTTP requests and responses.
- Validate incoming request data.
- Delegate business logic to services.
- Avoid direct database access.

**Services**
- Implement business logic.
- Coordinate repository operations.
- Handle transactional boundaries where appropriate.
- Remain independent of presentation concerns where practical.

**Repositories**
- Handle database persistence.
- Use Spring Data JPA.
- Avoid embedding business logic.

**Models**
- Represent persistence entities and application data structures.
- Use appropriate validation and constraints.
- Avoid exposing database entities directly when dedicated DTOs are more appropriate.

**Configuration**
- Centralize application configuration.
- Avoid hardcoding environment-specific values.

## 4. Code Quality and Engineering Philosophy

Follow established Clean Code principles and the engineering philosophy described in *The Pragmatic Programmer* by David Thomas and Andrew Hunt.

### Clean Code

- Write code for readability and maintainability.
- Use meaningful, descriptive names.
- Keep methods and classes focused on a single responsibility.
- Prefer small, cohesive methods over large, complicated implementations.
- Avoid duplication (DRY: Don't Repeat Yourself).
- Avoid unnecessary abstractions and premature generalization.
- Keep dependencies explicit and minimize coupling.
- Separate business logic from presentation and infrastructure concerns.
- Prefer straightforward implementations over clever or unnecessarily complex solutions.
- Remove dead code, unused imports, and obsolete comments.
- Write comments that explain intent or non-obvious decisions rather than restating the code.
- Handle errors explicitly and consistently.
- Avoid deeply nested conditionals and excessive complexity.

### The Pragmatic Programmer

Apply these principles where appropriate:

- **DRY:** Maintain a single authoritative representation of knowledge.
- **Orthogonality:** Minimize coupling so changes in one component have limited impact elsewhere.
- **Tracer Bullets:** Build small, working implementations to validate architecture and assumptions early.
- **Reversibility:** Avoid decisions that unnecessarily prevent future alternatives.
- **Design by Contract:** Define clear expectations, inputs, outputs, and failure conditions.
- **Fail Fast:** Detect invalid states and errors as early as practical.
- **Automation:** Automate repetitive development, testing, and deployment tasks.
- **Knowledge Portfolio:** Continuously develop technical understanding and avoid relying on tools without understanding their output.
- **Good Enough Software:** Deliver solutions that satisfy requirements without unnecessary complexity or perfectionism.

### Practical Application

These principles should guide implementation decisions, not become rigid rules.

- Do not introduce abstractions simply to satisfy a design pattern.
- Do not create generic frameworks for functionality used in only one place.
- Do not sacrifice readability for fewer lines of code.
- Do not overengineer simple requirements.
- Prefer established Spring Boot conventions over custom infrastructure.
- Refactor when there is a demonstrated improvement in clarity or maintainability.
- Consider performance, security, and scalability proportionate to the application's actual needs.

When reviewing code, evaluate correctness, readability, maintainability, complexity, and whether the implementation is appropriately scoped.

Before introducing a new abstraction, dependency, design pattern, or architectural component, explain why it is necessary and whether a simpler implementation would suffice.

## 5. Java Coding Standards

- Follow standard Java naming conventions.
- Use PascalCase for classes and interfaces.
- Use camelCase for methods and variables.
- Use UPPER_SNAKE_CASE for constants.
- Prefer descriptive names over abbreviations.
- Keep classes and methods focused.
- Prefer composition over unnecessary inheritance.
- Use appropriate Java collections and generics.
- Use Optional for return values where appropriate.
- Use immutable objects when practical.
- Avoid unnecessary static state.
- Use try-with-resources for managed resources.

Use modern Java 21 language features where they improve readability and maintainability.

Avoid introducing complex abstractions without a demonstrated need.

## 6. Spring Boot Standards

- Prefer constructor-based dependency injection.
- Use appropriate Spring stereotypes and annotations.
- Keep controllers thin.
- Place business logic in services.
- Use @Transactional where appropriate.
- Use application.yml for configuration.
- Separate development and production configuration where necessary.
- Use Spring Boot configuration properties for structured configuration.
- Avoid field injection.
- Avoid unnecessary application context complexity.

## 7. Database Standards

- PostgreSQL is the primary relational database.
- Use Spring Data JPA for persistence.
- Use Flyway for all schema migrations.
- Never modify an already-applied migration.
- Create a new migration for subsequent schema changes.
- Use explicit database constraints and indexes where appropriate.
- Avoid unnecessary database queries.
- Consider lazy loading and N+1 query problems.
- Use transactions for operations that require consistency.
- Never expose database credentials.

Database migrations should follow:

```text
V1__description.sql
V2__description.sql
```

Use environment variables for database configuration.

## 8. Frontend Standards

- Use Thymeleaf for server-side HTML rendering.
- Edit theme tokens and component overrides in `src/main/css/app.css`. Use Bootstrap classes in Thymeleaf templates.
- Run `npm ci` on setup and `npm run build:assets` before packaging. Keep generated CSS, scripts and SVGs out of Git.
- Follow semantic HTML practices.
- Prioritize responsive layouts.
- Maintain keyboard accessibility.
- Provide appropriate labels and alternative text.
- Maintain sufficient color contrast.
- Avoid unnecessary JavaScript.
- Keep presentation logic out of controllers.
- Reuse common Thymeleaf fragments for navigation and footer elements.

### Design Direction

The portfolio should follow a dark, minimalist, editorial aesthetic.

- Dark navy backgrounds.
- Rounded navy and charcoal surfaces with subtle borders.
- Off-white and lavender typography.
- Purple and indigo accents.
- Compact responsive layouts and clear visual hierarchy.
- Subtle animations and transitions.
- Avoid unnecessary decorative graphics and stock imagery.

The homepage should focus on the portfolio introduction and featured projects.

The About page should be separate from the homepage.

Individual project pages should provide detailed case studies, screenshots, technical explanations, and video demonstrations where available.

## 9. Testing Standards

New functionality should include appropriate tests.

Use:

- JUnit for unit tests.
- Mockito where mocking is appropriate.
- Spring Boot Test for integration tests.
- MockMvc for HTTP controller testing.
- Testcontainers for database integration testing.

### Testing Expectations

- Test important business logic.
- Test validation and error handling.
- Test public HTTP endpoints.
- Test database interactions where appropriate.
- Avoid tests that merely duplicate implementation details.

Run:

```bash
./mvnw test
```

For full verification:

```bash
./mvnw clean verify
```

Do not claim tests passed unless they were actually executed successfully.

## 10. Security Standards

- Never commit passwords, API keys, tokens, or private certificates.
- Use environment variables for local configuration.
- Use Google Secret Manager for production secrets.
- Follow least-privilege access principles.
- Validate and sanitize incoming data.
- Avoid exposing internal exceptions or stack traces to visitors.
- Use secure HTTP headers.
- Keep dependencies updated.
- Review authorization requirements before exposing administrative functionality.

The initial portfolio MVP is public-facing and does not require user registration or authentication.

## 11. Configuration and Environment Management

- Use application.yml for shared configuration.
- Use application-local.yml for local-specific configuration when needed.
- Use environment variables for sensitive or environment-specific values.
- Provide .env.example when local environment variables are required.
- Never commit actual .env files.
- Document new configuration requirements.

## 12. Git and Commit Conventions

Use feature branches for all application and documentation changes after the initial repository bootstrap.

### Branch Naming

- feat/feature-name
- fix/bug-name
- docs/documentation-name
- test/testing-change
- refactor/refactoring-change
- build/build-change
- ci/ci-change
- chore/maintenance-task

### Conventional Commits

Use the following commit prefixes:

- feat: New functionality.
- fix: Bug fixes.
- docs: Documentation changes.
- test: Testing changes.
- refactor: Code restructuring.
- build: Build configuration changes.
- ci: Continuous integration changes.
- chore: Maintenance tasks.

### Git Workflow

- Each independently scoped task should have its own feature branch, commit, and pull request.
- Keep pull requests focused and reasonably small.
- Do not combine unrelated changes into one commit.
- Do not commit directly to main after initial repository setup.
- Do not force-push or rewrite shared Git history.
- Do not squash merge pull requests when preserving individual commits is required.
- Keep main in a deployable state.
- Ensure required CI checks pass before merging.

Preserve individual commits when merging pull requests so that the Git history remains meaningful and individual contributions are retained.

## 13. Pull Request Standards

Every pull request should include:

- Purpose and summary.
- Changes implemented.
- Relevant testing performed.
- Screenshots for meaningful UI changes.
- Known limitations or outstanding issues.

Before completing a task:

1. Review the Git diff.
2. Run relevant tests.
3. Check for unintended modifications.
4. Ensure documentation is updated where necessary.
5. Verify no secrets were introduced.

## 14. Documentation Standards

Maintain documentation in the docs/ directory.

Document:

- Architectural decisions.
- Development setup.
- Database migrations.
- Infrastructure configuration.
- Deployment procedures.
- Significant technical tradeoffs.

Keep documentation consistent with the actual implementation.

Do not describe planned features as completed functionality.

## 15. Coding Agent Workflow

Before implementing a task:

1. Inspect the repository structure.
2. Read this AGENTS.md file.
3. Review relevant documentation.
4. Inspect existing implementations.
5. Understand the requested scope.
6. Identify potential side effects.

During implementation:

- Work only within the requested scope.
- Prefer minimal changes.
- Preserve existing functionality.
- Avoid unnecessary dependencies.
- Do not overwrite unrelated user changes.
- Ask for clarification when requirements are ambiguous.

Before introducing a new abstraction, dependency, design pattern, or architectural component, explain why it is necessary and whether a simpler implementation would suffice.

### Learning and Knowledge Transfer

The project is also an opportunity to strengthen Java and Spring Boot knowledge.

- Explain significant Java and Spring Boot concepts when introducing them.
- Identify important architectural decisions.
- Explain unfamiliar dependencies and frameworks.
- Prefer established conventions and explain why they are appropriate.
- Do not generate unnecessarily complicated code that obscures the underlying concepts.
- Encourage understanding of generated code rather than blind acceptance.

### Completion Requirements

After implementation:

1. Review modified files.
2. Run relevant tests and builds.
3. Inspect the final Git diff.
4. Report all files changed.
5. Report test results accurately.
6. Identify outstanding work.
7. Summarize important implementation decisions.

Do not commit, push, merge, or deploy unless explicitly instructed.

## 16. Engineering Principles

- Ship working functionality before adding complexity.
- Prefer maintainability over cleverness.
- Avoid premature optimization.
- Avoid unnecessary microservices.
- Avoid unnecessary dependencies.
- Use secure defaults.
- Keep infrastructure costs low.
- Automate repetitive verification.
- Understand and document significant engineering decisions.
- Preserve a clean and meaningful Git history.
- Favor incremental, verifiable progress over large unreviewed changes.

When multiple implementation approaches are viable, explain the tradeoffs and recommend the simplest maintainable option.