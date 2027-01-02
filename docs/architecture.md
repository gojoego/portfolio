# Portfolio architecture

The portfolio runs as one server-rendered Spring Boot application. The
decisions below guide future work. The runtime sections describe what ships today.

## Accepted direction

| Decision | How it guides development |
| --- | --- |
| [Modular monolith](decisions/0001-modular-monolith.md) | Deploy one JAR and keep feature boundaries inside the application. |
| [Java-first architecture](decisions/0002-java-first.md) | Use Java 21 and Spring MVC with Thymeleaf and Bootstrap. |
| [Package by feature](decisions/0003-package-by-feature.md) | Group related code as features grow. Inject dependencies through constructors. |
| [Persistence](decisions/0004-persistence.md) | Use PostgreSQL, JPA and Flyway when features need durable data. |
| [Testing](decisions/0005-testing.md) | Match test scope to the behavior being verified. |
| [Dependency management](decisions/0006-dependency-management.md) | Prefer existing capabilities and Spring Boot’s managed versions. |

For a data-backed request, a thin controller validates a request DTO and
calls a service. The service applies business rules and coordinates repository
operations within a transaction when needed. Keep entities out of web contracts.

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
    Home -->|Home and About| View[Thymeleaf]
    MVC --> Project[ProjectController]
    Project -->|Both case studies| View
    View --> HTML[HTML response]
    Home -->|GET /health| Text[Plain text UP]
```

- `GET /` returns the view name `home`. Thymeleaf renders
  [home.html](../src/main/resources/templates/home.html) with an introduction, technology
  highlights and three project cards using the [shared layout](../src/main/resources/templates/layout.html).
  Moriah and Painting Gallery link to case studies and live sites. Automated Bill Pay
  has a description and technology badges only.
  Spring MVC rewrites the shared
  Thymeleaf link to `/css/app-<content-hash>.css`, including on error pages.
  Browsers can cache this version for a year (`public, immutable`). The original
  URL requires revalidation (`no-cache`). Development and production use the same
  policy. Spring recomputes the fingerprint so local watch builds take effect
  on refresh when running with `-Dspring-boot.run.addResources=true`. Packaged
  deployments need a rebuilt JAR to include changed CSS.
- `GET /about`, `GET /projects/moriah` and `GET /projects/painting-gallery`
  render content from their own templates using the same layout. Spring Boot
  also resolves custom HTML templates for 404 and 500 errors.
- `GET /health` uses `@ResponseBody` to write `UP` directly. This checks HTTP
  responsiveness only. No route queries a database.

## Shared layout and navigation

Each page passes its title, description, active destination and content fragment
to `layout :: page`. The layout owns the document head, primary navigation,
skip link, main landmark and footer. Only Home and About currently have
top-level destinations. Case studies and errors pass `null` so no link claims
to be the current page. Add Projects, Résumé and Contact when their routes exist.

Bootstrap Collapse handles the menu below 768px. The shared footer uses the
current year and the same social profiles as About. A flexible main container
keeps the footer at the bottom of short pages without covering longer content.

For an interior page, use `header.page-intro` with one `h1`. Optional elements
include a labeled breadcrumb navigation with Bootstrap's `.breadcrumb` list,
an `.eyebrow`, a `.lead` description and links grouped in `.intro-actions`.
Use `.headline-accent` on a short span for gradient emphasis. The homepage
keeps its own introduction.

## Local frontend assets

The [asset build](../scripts/build-assets.mjs) combines Bootstrap 5.3.9 CSS
with the [portfolio theme](../src/main/css/app.css). It extracts embedded
SVGs into same-origin files under `/vendor/bootstrap/` to preserve the CSP.
This path also serves the deferred Bootstrap bundle and Bootstrap Icons 1.13.2
SVG sprite. Error pages use the same stylesheet and local navbar script.
Only fingerprinted application CSS gets the one-year immutable policy.

## Configuration and persistence

[application.yml](../src/main/resources/application.yml) names the application
`portfolio`. Without the `db` profile, Spring Boot skips data source
auto-configuration. The application can start without PostgreSQL.

With `db` active, [DatabaseConfig](../src/main/java/com/gojoego/portfolio/config/DatabaseConfig.java)
checks that `DB_URL`, `DB_USERNAME` and `DB_PASSWORD` are present and nonblank
before connecting. Spring Boot configures a shared HikariCP data source with
default pooling and timeouts. Hibernate detects PostgreSQL from JDBC metadata.

Flyway initializes schema history and applies migrations before JPA starts.
Migration failures stop startup. Hibernate validates mappings (`ddl-auto: validate`)
without changing the schema. Open Session in View is disabled. Spring’s JPA
transaction manager supports future service-level transactions.

There are no domain migrations, mapped entities or repository interfaces yet.
The [PostgreSQL integration test](../src/test/java/com/gojoego/portfolio/PostgreSqlIT.java)
exercises Flyway and transactional SQL through JPA on a disposable database.
Public pages and `/health` remain independent of database queries.

## Current packages and deployment

Under `com.gojoego.portfolio`, controllers handle routes and the `config` package
contains `StylesheetConfig` and `SecurityHeadersFilter`. The filter sets CSP,
prevents MIME sniffing and sets referrer and permissions policies for pages
and static resources. CSP allows same-origin resources and prevents framing.
Configure HSTS at the production
HTTPS boundary once hosting is established. Local development uses HTTP.

The top-level `service`, `repository`, `model` and `exception` packages
contain only package declarations. Feature packaging is a target for new
work. Authentication, administrative tools and email notifications remain
possible future capabilities.

The current CI workflow runs tests and packages the JAR without deploying it.

See the [development workflow](development-workflow.md) and
[decision record guide](decisions/README.md).
