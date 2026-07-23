# Blackfy — REST API BDD Automation Framework

[![Static Validation](https://github.com/DiegoPatcheco/blackfy-api-automation/actions/workflows/static-validation.yml/badge.svg?branch=main)](https://github.com/DiegoPatcheco/blackfy-api-automation/actions/workflows/static-validation.yml)
[![API Regression](https://github.com/DiegoPatcheco/blackfy-api-automation/actions/workflows/api-regression.yml/badge.svg)](https://github.com/DiegoPatcheco/blackfy-api-automation/actions/workflows/api-regression.yml)

Blackfy is a personal REST API automation framework built with Java 17, REST Assured, Cucumber/Gherkin and JUnit 5. I created it to explore maintainable BDD design, authenticated API testing and trustworthy build-result propagation beyond status-code-only checks.

The suite exercises the public [DummyJSON](https://dummyjson.com/) API and currently covers authentication plus Posts, Products and Users resources.

## What this project demonstrates

- BDD scenarios for positive, negative and unauthenticated API behavior
- Authenticated CRUD, search, filter and sort operations
- Request/response contract assertions and JSON Schema validation
- Response isolation through `ThreadLocal` scenario state
- Redaction of passwords, tokens, authorization headers and cookies from diagnostic logs
- Maven Failsafe as the authoritative integration-test build gate
- Cucumber HTML and Failsafe XML reports preserved after failures
- Fast static validation and controlled API regression workflows in GitHub Actions

## Technology stack

| Area | Technologies |
| --- | --- |
| Language | Java 17 |
| API automation | REST Assured 5 |
| BDD | Cucumber 7, Gherkin |
| Test platform | JUnit 5, JUnit Platform Suite |
| Build and reporting | Maven Wrapper, Maven Failsafe, Cucumber Reporting |
| Data and contracts | Jackson, JavaFaker, JSON Schema |
| Logging | Log4j 2 with sensitive-data redaction |
| CI | GitHub Actions |

## Test coverage

The current regression suite contains 66 scenarios across 11 feature files:

- Valid and invalid authentication
- Authenticated and unauthenticated Posts operations
- Authenticated and unauthenticated Products operations
- Authenticated and unauthenticated Users operations
- GET collections and individual resources
- POST, PUT, PATCH and DELETE response contracts
- Search, filter and numeric sort behavior
- Pagination metadata and page-size behavior
- `400`, `401` and `404` error behavior
- JSON Schema validation for authentication, errors, individual resources and collection envelopes

DummyJSON simulates write operations rather than persisting them. Blackfy validates the returned mutation contracts, including echoed request data and deletion metadata, without claiming database persistence.

## Architecture

```text
src/test/java
├── hooks/          Cucumber lifecycle and scenario cleanup
├── main/           JUnit Platform Cucumber runner
├── models/         Request and response records
├── requests/       Resource-specific REST operations
├── steps/          Thin BDD step definitions and assertions
└── utilities/      Configuration, request state, response state, logging and filtering

src/test/resources
├── features/       Auth, Posts, Products and Users specifications
├── schemas/        JSON response contracts
└── junit-platform.properties

.github/workflows
├── static-validation.yml
└── api-regression.yml
```

Each scenario receives a fresh REST Assured request specification. Requests and responses are stored per thread and cleared in the Cucumber `@After` hook, preventing state leakage between scenarios.

## Prerequisites

- JDK 17
- Git
- Valid DummyJSON authentication credentials

A separate Maven installation is not required; the repository includes the Maven Wrapper.

## Configuration

Blackfy reads credentials from environment variables. Copy `.env.example` only as a reference—this project does not automatically load `.env` files.

Required:

```text
DUMMYJSON_USERNAME
DUMMYJSON_PASSWORD
```

Optional:

```text
API_BASE_URL
```

`API_BASE_URL` defaults to `https://dummyjson.com/auth`.

PowerShell example:

```powershell
$env:DUMMYJSON_USERNAME = "your-username"
$env:DUMMYJSON_PASSWORD = "your-password"
```

Bash example:

```bash
export DUMMYJSON_USERNAME="your-username"
export DUMMYJSON_PASSWORD="your-password"
```

Never commit credentials or place real values in `.env.example`.

## Installation

```bash
git clone https://github.com/DiegoPatcheco/blackfy-api-automation.git
cd blackfy-api-automation
```

On Linux or macOS, make the wrapper and helper scripts executable:

```bash
chmod +x mvnw runSuite.sh openReport.sh
```

## Running the tests

Full integration suite:

```bash
./mvnw --batch-mode --no-transfer-progress clean verify
```

Windows:

```powershell
.\mvnw.cmd --batch-mode --no-transfer-progress clean verify
```

Regression tag:

```bash
./mvnw --batch-mode --no-transfer-progress clean verify \
  -Dcucumber.filter.tags="@regression"
```

Compile production and test sources without calling the API:

```bash
./mvnw --batch-mode --no-transfer-progress clean test-compile
```

Convenience wrappers use the same regression command and preserve Maven's exit code:

```bash
./runSuite.sh
```

```powershell
.\runSuite.cmd
```

## Build and reporting lifecycle

Blackfy treats the API suite as integration tests:

1. Failsafe executes Cucumber during `integration-test`.
2. Cucumber Reporting generates HTML during `post-integration-test`.
3. Failsafe evaluates the recorded result during `verify`.

This order preserves diagnostic reports while still returning a non-zero Maven exit code for assertion failures, step errors and hook/setup errors.

Generated output:

```text
target/failsafe-reports/
target/cucumber/report.json
target/cucumber-html-reports/overview-features.html
target/logs/
```

Open the latest HTML report on Linux or macOS with:

```bash
./openReport.sh
```

Windows PowerShell:

```powershell
.\openReport.ps1
```

Both helpers fail clearly when the report has not been generated. You can also open `target/cucumber-html-reports/overview-features.html` directly.

## GitHub Actions

### Static Validation

`.github/workflows/static-validation.yml` compiles production and test sources without credentials or API execution. It is configured for pull requests to `main`, pushes to `main` and manual execution.

### API Regression

`.github/workflows/api-regression.yml` executes the `@regression` suite using repository Secrets:

```text
DUMMYJSON_USERNAME
DUMMYJSON_PASSWORD
```

It is manually triggered during normal use. It also runs when its own workflow file changes in a pull request so that CI maintenance can be validated before merge.

Failsafe XML, Cucumber JSON/HTML and sanitized logs are uploaded with `if: always()` and retained for seven days.

## Security notes

- Credentials are read only from environment variables or GitHub Secrets.
- Authentication bodies and sensitive headers are redacted before diagnostic logging.
- Generated logs, reports, IDE metadata and local environment files are ignored by Git.
- `.env.example` contains variable names only.

## Current limitations

- The suite depends on the availability and behavior of the public DummyJSON service.
- Write endpoints are simulated by DummyJSON and do not persist data.
- Response-time thresholds are intentionally excluded from the functional suite; performance testing requires a controlled environment and explicit service-level objectives.
- GitHub-hosted regression execution requires the repository Secrets to be configured.

## Roadmap

- Add boundary coverage for empty and out-of-range pagination
- Add focused smoke and scheduled regression strategies
- Add reusable request specifications for additional resource domains
- Continue improving CI evidence and portfolio documentation

## Author

Developed by [Diego Pacheco](https://github.com/DiegoPatcheco).
