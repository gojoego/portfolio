# Portfolio Application

A full-stack portfolio application built with Java and Spring Boot, using server-side rendering to deliver a responsive, accessible, and maintainable web experience.

## Technology Stack

| Category | Technology |
|---|---|
| Language | Java 21 |
| Framework | Spring Boot |
| Web | Spring MVC |
| Templating | Thymeleaf |
| Styling | Bootstrap 5.3.9 and Bootstrap Icons 1.13.2 |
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
   +-- Service layer (planned)
   |
   +-- Spring Data JPA (db profile)
            |
            v
      PostgreSQL
```

### Architectural Principles

- Server-side rendering with Thymeleaf.
- Separation of controllers, services, and repositories.
- Database-backed content management is planned.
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
- Node.js 24 and npm 11 for building local frontend assets

On macOS, check that Maven uses the Java 21 JDK. If needed, set `JAVA_HOME` for the current shell.

```bash
export JAVA_HOME="$(/usr/libexec/java_home -v 21)"
./mvnw -version
```

## Local Development

Clone the repository:

```bash
git clone https://github.com/gojoego/portfolio.git
cd portfolio
```

Install the locked frontend dependencies and build the local Bootstrap assets:

```bash
npm ci
npm run build:assets
```

The asset build replaces Tailwind with Bootstrap CSS, the local JavaScript bundle
and an SVG icon sprite. Maven packages these resources without running npm. Build assets before
starting or packaging the app. For live CSS edits, run `npm run watch:assets`
in a second terminal and follow the [development workflow](docs/development-workflow.md).

Run the application:

```bash
./mvnw spring-boot:run
```

Run tests:

```bash
./mvnw test
```

Build and verify with Docker running for the PostgreSQL integration tests:

```bash
./mvnw clean verify
```

Application availability:

```text
http://localhost:8080
```

The homepage introduces Joe Gallego, highlights his engineering skills and features three projects. `GET /health` returns `UP` when the application responds. It does not check database connectivity.

## Configuration

### Optional local PostgreSQL

The default profile serves the public pages without PostgreSQL. To exercise
persistence, provision a local PostgreSQL database named `portfolio` and a
dedicated login with permission to create objects in its schema. In zsh:

```zsh
export DB_URL=jdbc:postgresql://localhost:5432/portfolio
IFS= read -r "DB_USERNAME?Database user: "
IFS= read -r -s "DB_PASSWORD?Database password: "
echo

export DB_USERNAME DB_PASSWORD
SPRING_PROFILES_ACTIVE=db ./mvnw spring-boot:run
unset DB_USERNAME DB_PASSWORD DB_URL
```

The [environment example](.env.example) lists the settings. Spring Boot reads
exported variables. Keep passwords out of JDBC URLs and source control.
For production, supply a separate database URL with TLS and inject credentials
from Google Secret Manager. See the [database workflow](docs/development-workflow.md)
for migrations and disposable test databases.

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

The foundation includes a server-rendered homepage and a health endpoint. The Moriah Project has a [case study](src/main/resources/templates/projects/moriah.html) at `/projects/moriah`. The optional database profile initializes Flyway and JPA. Domain entities and migrations are pending.

## License

See [LICENSE](LICENSE) for licensing terms.