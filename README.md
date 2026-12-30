# Portfolio Application

A full-stack portfolio application built with Java and Spring Boot, using server-side rendering to deliver a responsive, accessible, and maintainable web experience.

## Technology Stack

| Category | Technology |
|---|---|
| Language | Java 21 |
| Framework | Spring Boot |
| Web | Spring MVC |
| Templating | Thymeleaf |
| Styling | Tailwind CSS |
| Data Access | Spring Data JPA |
| ORM | Hibernate |
| Database | PostgreSQL |
| Database Migrations | Flyway |
| Build Tool | Maven |
| Testing | JUnit |
| Integration Testing | Testcontainers |
| Containerization | Docker |
| CI/CD | GitHub Actions |
| Hosting | Google Cloud Run |
| Infrastructure as Code | Terraform |

## Architecture

The application follows a modular monolithic architecture with server-side rendering.

```text
Browser
   |
   v
Spring Boot Application
   |
   +-- Spring MVC (Controllers)
   |
   +-- Thymeleaf (Views)
   |
   +-- Service Layer
   |
   +-- Spring Data JPA
            |
            v
      PostgreSQL
```

### Architectural Principles

- Server-side rendering with Thymeleaf.
- Separation of controllers, services, and repositories.
- Database-backed content management.
- Schema versioning through Flyway.
- Environment-based configuration.
- Minimal dependencies and infrastructure.
- Secure configuration and least-privilege database access.

## Project Structure

```text
portfolio/
├── .github/
│   └── workflows/
├── docs/
│   └── decisions/
├── src/
│   ├── main/
│   │   ├── java/
│   │   └── resources/
│   │       ├── static/
│   │       ├── templates/
│   │       └── db/
│   │           └── migration/
│   └── test/
├── .gitignore
├── AGENTS.md
├── LICENSE
├── mvnw
├── mvnw.cmd
├── pom.xml
└── README.md
```

## Prerequisites

- Java 21 JDK
- Git
- Docker (for containerized development and integration testing)

Maven is managed through the included Maven Wrapper.

## Local Development

Clone the repository:

```bash
git clone https://github.com/gojoego/portfolio.git
cd portfolio
```

Run the application:

```bash
./mvnw spring-boot:run
```

Run tests:

```bash
./mvnw test
```

Build and verify:

```bash
./mvnw clean verify
```

Application availability:

```text
http://localhost:8080
```

Database configuration and environment variables will be documented as the database integration is implemented.

## Configuration

Application configuration is managed through Spring Boot configuration files and environment variables.

Sensitive values must never be committed to source control.

## Testing

- JUnit for unit testing.
- Spring Boot Test for application integration testing.
- Testcontainers for database integration testing.
- GitHub Actions for automated build and test verification.

## Deployment

The planned production infrastructure includes:

- Google Cloud Run for application hosting.
- Google Artifact Registry for container images.
- Google Secret Manager for sensitive configuration.
- Neon PostgreSQL for managed database hosting.
- GitHub Actions for CI/CD.
- Terraform for infrastructure as code.

## Development Status

The application is currently in its initial repository setup phase.

Implementation details and setup instructions will be updated as development progresses.

## License

See [LICENSE](LICENSE) for licensing terms.