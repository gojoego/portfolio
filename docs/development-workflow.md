# Development workflow

## Local setup

Install Git, a Java 21 JDK, Node.js 24 and npm 11. The [wrapper](../.mvn/wrapper/maven-wrapper.properties)
downloads Maven 3.10.3 on first use. Allow network access for Maven and its
dependencies. The default application and `./mvnw test` need neither Docker nor PostgreSQL.

```bash
git clone https://github.com/gojoego/portfolio.git
cd portfolio
```

On macOS, select Java 21 for the current shell. Check that the wrapper reports
Java 21 even if the global Maven installation uses another JDK.

```bash
export JAVA_HOME="$(/usr/libexec/java_home -v 21)"
./mvnw -version
```

## Build frontend assets

From the root, install dependencies from the lockfile and build the local CSS, JavaScript and icons.

```bash
npm ci
npm run build:assets
```

The [asset build](../scripts/build-assets.mjs) appends the theme to the
official Bootstrap CSS in `src/main/resources/static/css/app.css`. Edit
[app.css](../src/main/css/app.css) for palette tokens, Bootstrap variables,
component overrides and shared layout rules. The bundle and SVGs go under
`src/main/resources/static/vendor/bootstrap/`. Git ignores both outputs.
Maven packages existing resources, so rebuild after theme or dependency edits.

For local edits, run `npm run watch:assets` in one terminal and start Spring Boot
in another with `./mvnw spring-boot:run -Dspring-boot.run.addResources=true`.
Refresh the browser after each rebuild. Stop the watcher before a production build.

## Run and verify

From the repository root, start the application with the default profile.

```bash
./mvnw spring-boot:run
```

Open <http://localhost:8080/> for the homepage or <http://localhost:8080/health>
for `UP`. Stop the server with Ctrl+C. Run the tests alone or use the full CI
command to clean, compile, test, package and verify.

```bash
./mvnw test
./mvnw --batch-mode --no-transfer-progress clean verify
```

The [MockMvc tests](../src/test/java/com/gojoego/portfolio/PortfolioApplicationTests.java)
cover public routes, headers and stylesheet versioning. The
[error page tests](../src/test/java/com/gojoego/portfolio/ErrorPageTests.java)
start an embedded server on a random port to check error dispatch. Both use
the `test` profile.

### Database integration tests

Start Docker before running `./mvnw clean verify`. Maven Failsafe runs
[PostgreSqlIT](../src/test/java/com/gojoego/portfolio/PostgreSqlIT.java)
with the `db` profile. Testcontainers supplies a disposable `postgres:17`
database and connection settings, then removes the container. No local database
credentials are needed. Allow image downloads on the first run. An unavailable
Docker daemon fails verification.

The test-only `V0__verify_flyway.sql` runs a query through Flyway. The suite
checks migration history, connectivity and rollback of a table creation through
JPA. The packaged JAR excludes test resources.

### Optional PostgreSQL profile

For database work, supply these variables privately in the application environment
before running the same startup command. Keep credentials out of Git and logs.

| Variable | Value |
| --- | --- |
| `SPRING_PROFILES_ACTIVE` | `db` |
| `DB_URL` | PostgreSQL JDBC URL for the development database |
| `DB_USERNAME` | Database user |
| `DB_PASSWORD` | Database password |

See the [local setup](../README.md) for a shell example. Add domain migrations
to [db/migration](../src/main/resources/db/migration/README.md) starting with
`V1__description.sql`. Use the next version for each change. If Flyway fails,
inspect the reported migration and database state before restarting. Never
edit applied migrations. See [architecture](architecture.md) for schema validation.

## From task to pull request

1. Start from current `main`. Use one branch and one PR per task. Use
   `type/short-description` for branches and `type: short description` for
   Conventional Commits. Choose `feat`, `fix`, `docs`, `test`, `refactor`, `build`,
   `ci` or `chore`. For example, pair `docs/engineering-documentation` with
   `docs: add engineering documentation`.
2. When using Codex, have it read [AGENTS.md](../AGENTS.md), inspect the branch,
   working tree and relevant code, then limit changes to the task. Review the
   diff and actual verification results. Explicitly authorize Git operations
   such as committing or pushing. Record significant choices in an
   [ADR](decisions/README.md).
3. Use the [PR template](../.github/pull_request_template.md) to explain the
   change, tests and limitations. Link related issues and include screenshots
   for UI changes. Check scope, security, accessibility and documentation.
4. Review CodeRabbit feedback against the code. Fix confirmed issues, explain
   declined suggestions and resolve review threads. CodeRabbit feedback is
   advisory under the current rules.

## CI and protected main

[CI](../.github/workflows/ci.yml) runs on PRs targeting `main` and pushes to
`main`. The **Build and test** job selects Temurin 21 on Ubuntu, sets up Node.js 24,
caches npm and Maven downloads, runs `npm ci` and `npm run build:assets`, then runs the full wrapper command above. A failed command fails
the job. It has read-only repository access and a 15-minute timeout.

GitHub's active rules require a PR, resolved review threads and a passing
**Build and test** check with the branch up to date. No approving review is
currently required. Keep history linear and preserve individual commits using
rebase and merge. Force pushes and deletion of `main` are blocked.
