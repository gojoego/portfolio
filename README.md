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

## Planned Project Structure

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
├── pom.xml
└── README.md
```

## Prerequisites

- Java 21 JDK
- Git
- Maven (the Maven Wrapper is a separate setup task)

On macOS, check that Maven uses the Java 21 JDK. If needed, set `JAVA_HOME` for the current shell.

```bash
export JAVA_HOME="$(/usr/libexec/java_home -v 21)"
mvn -version
```

## Local Development

Clone the repository:

```bash
git clone https://github.com/gojoego/portfolio.git
cd portfolio
```

Run the application:

```bash
mvn spring-boot:run
```

Run tests:

```bash
mvn test
```

Build and verify:

```bash
mvn clean verify
```

Application availability:

```text
http://localhost:8080
```

The homepage is a placeholder. `GET /health` returns `UP` when the application responds. It does not check database connectivity.

## Configuration

By default the application starts without a database. To enable PostgreSQL, set
`SPRING_PROFILES_ACTIVE=db` and supply `DB_URL` (a PostgreSQL JDBC URL),
`DB_USERNAME`, and `DB_PASSWORD` through the environment before starting the app.
See `src/main/resources/application.yml`. Flyway manages schema changes and Hibernate
schema generation is disabled.

Sensitive values must never be committed to source control.

## Testing Strategy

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

The foundation includes a server-rendered homepage and a health endpoint. Portfolio content, entities, and database migrations are pending.

## License

See [LICENSE](LICENSE) for licensing terms.