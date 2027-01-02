# Portfolio architecture

The gojoego LLC portfolio is a server-rendered Spring Boot application. Its modular
monolith design keeps the web and persistence code in one Maven project and one
executable JAR. Packages provide boundaries within the application. There are no
separately deployed modules.

## Runtime and build

The [POM](../pom.xml) targets Java 21 and uses Spring Boot 4.2.1 to manage
dependencies. [Maven Wrapper 3.4.0](../.mvn/wrapper/maven-wrapper.properties)
selects Maven 3.10.3. The current build includes Spring MVC 7.1.1, Thymeleaf
3.1.7.RELEASE, Spring Boot Validation, Spring Data JPA, Hibernate 7.4.18.Final,
Flyway 12.11.0 with PostgreSQL support, and PostgreSQL JDBC 42.7.15.

## Request lifecycle

[PortfolioApplication](../src/main/java/com/gojoego/portfolio/PortfolioApplication.java)
starts Spring Boot. Spring MVC routes requests to
[HomeController](../src/main/java/com/gojoego/portfolio/controller/HomeController.java)
and [ProjectController](../src/main/java/com/gojoego/portfolio/controller/ProjectController.java).

```mermaid
flowchart LR
    Client --> MVC[Spring MVC]
    MVC --> Home[HomeController]
    Home -->|GET /| View[Thymeleaf]
    MVC --> Project[ProjectController]
    Project -->|GET /projects/moriah| View
    View --> HTML[HTML response]
    Home -->|GET /health| Text[Plain text UP]
```

- `GET /` returns the view name `home`. Thymeleaf renders
  [home.html](../src/main/resources/templates/home.html) with an introduction and two
  featured projects using the [shared layout](../src/main/resources/templates/layout.html).
  Tailwind CSS 4.3.5 compiles `/css/app.css`. Spring MVC rewrites the shared
  Thymeleaf link to `/css/app-<content-hash>.css`, including on error pages.
  Browsers can cache this version for a year (`public, immutable`). The original
  URL requires revalidation (`no-cache`). Development and production use the same
  policy. Spring recomputes the fingerprint so local watch builds take effect
  on refresh when running with `-Dspring-boot.run.addResources=true`. Packaged
  deployments need a rebuilt JAR to include changed CSS.
- `GET /projects/moriah` renders the [Moriah case study](../src/main/resources/templates/projects/moriah.html)
  with the same shared layout. The content lives in the template.
- `GET /health` uses `@ResponseBody` to write `UP` directly. This checks HTTP
  responsiveness only. No route queries a database.

## Configuration and persistence

[application.yml](../src/main/resources/application.yml) names the application
`portfolio`. Without the `db` profile, Spring Boot skips data source
auto-configuration. The application can start without PostgreSQL.

With `db` active, the data source reads `DB_URL`, `DB_USERNAME` and `DB_PASSWORD`
from the environment. Flyway owns schema migrations. Hibernate provides JPA
mapping with schema generation disabled (`ddl-auto: none`). There are no entity
classes, migration scripts or database-backed features yet.

## Package boundaries and future work

Under `com.gojoego.portfolio`, controllers handle routes and the `config` package
contains `SecurityHeadersFilter`. The filter sets CSP, MIME sniffing protection, referrer and
permissions policies before serving pages and static resources. CSP allows
same-origin resources and prevents framing. Configure HSTS at the production
HTTPS boundary once hosting is established. Local development uses HTTP.

| Package | Intended responsibility |
| --- | --- |
| `config` | Application configuration and HTTP security headers |
| `service` | Business rules and transaction boundaries |
| `repository` | Spring Data persistence operations |
| `model` | Entities and application data structures |
| `exception` | Application exceptions and shared error handling |

Persistent data is future work.
The current CI workflow runs tests and packages the JAR without deploying it.

See the [development workflow](development-workflow.md) and
[decision record guide](decisions/README.md).
