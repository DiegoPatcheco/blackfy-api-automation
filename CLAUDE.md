# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project overview

Blackfy is a REST API BDD automation framework (Java 17, REST Assured 5, Cucumber 7/Gherkin, JUnit 5) that exercises the public [DummyJSON](https://dummyjson.com/) API. It covers authentication plus Posts, Products and Users resources: 66 scenarios across 11 feature files, including positive/negative/unauthenticated flows, CRUD contracts, search/filter/sort, pagination, and JSON Schema validation. DummyJSON simulates writes rather than persisting them, so mutation tests assert echoed response contracts, not database state.

## Commands

No separate Maven install is required; use the wrapper (`mvnw` / `mvnw.cmd`).

```bash
# Full integration suite (Failsafe runs Cucumber during integration-test/verify)
./mvnw --batch-mode --no-transfer-progress clean verify

# Windows
.\mvnw.cmd --batch-mode --no-transfer-progress clean verify

# Regression-tagged subset only
./mvnw --batch-mode --no-transfer-progress clean verify -Dcucumber.filter.tags="@regression"

# Compile only, no API calls (used by CI static validation)
./mvnw --batch-mode --no-transfer-progress clean test-compile

# Convenience wrappers (same regression command, preserve Maven's exit code)
./runSuite.sh
.\runSuite.cmd

# Open the latest Cucumber HTML report
./openReport.sh
.\openReport.ps1
```

To run a single feature or scenario, pass a Cucumber filter tag property, e.g. add a tag like `@focus` to the scenario and run:

```bash
./mvnw --batch-mode --no-transfer-progress clean verify -Dcucumber.filter.tags="@focus"
```

There is no `mvn test` path for the API suite: Surefire is explicitly disabled (`skipTests=true` in `pom.xml`) because the suite runs once, as an integration test, via Failsafe against `RunTests.java`.

## Required environment configuration

Credentials come **only** from environment variables (never from a `.env` file — `.env.example` is a name-only reference and is not auto-loaded):

```text
DUMMYJSON_USERNAME   # required
DUMMYJSON_PASSWORD   # required
API_BASE_URL         # optional, defaults to https://dummyjson.com/auth
```

`utilities.EnvironmentConfig.required(...)` throws `IllegalStateException` if a required variable is missing or blank — compilation and `test-compile` never need credentials, but any run that hits `initAuth()` does.

## Build and reporting lifecycle (why phase order matters)

Maven Failsafe is the **authoritative build gate** — `checkBuildResult` is deliberately set to `false` on the `maven-cucumber-reporting` plugin so that report generation never determines pass/fail. The phase ordering in `pom.xml` exists specifically to preserve diagnostics even when the suite fails:

1. `integration-test` — Failsafe runs `RunTests.java` (the JUnit Platform Cucumber suite).
2. `post-integration-test` — `maven-cucumber-reporting` renders HTML from `target/cucumber/report.json`.
3. `verify` — Failsafe inspects the recorded result and fails the build (non-zero exit) on assertion failures, step errors, or hook/setup errors.

Do not reorder these executions or flip `checkBuildResult` to `true` — that would make report generation (not Failsafe) the source of truth for build success.

Generated artifacts (all under `target/`, all preserved on failure):
- `target/failsafe-reports/` — Failsafe XML
- `target/cucumber/report.json` — Cucumber JSON
- `target/cucumber-html-reports/overview-features.html` — Cucumber HTML
- `target/logs/{informative,debug,trace}.log` — Log4j2 output, sanitized (see below)

## Request/response lifecycle

Each Cucumber scenario gets fully isolated request/response state via `ThreadLocal`, wired through hooks:

- `hooks.Hooks#before` calls `RequestManager.initRequest()`, which builds a fresh `RequestSpecification` (base URI from `EnvironmentConfig.apiBaseUrl()`, JSON content type, `RequestFilter` attached) and stores it in `RequestProvider`'s `ThreadLocal`.
- Step definitions never call REST Assured directly. They go through a `requests.*Request` class (e.g. `PostRequest`, `ProductRequest`, `UserRequest`, `AuthRequest`), each extending `utilities.BaseRequest` to obtain the current thread's request spec, then calling `ResponseManager.setResponse(...)` with the result.
- Authenticated flows call `RequestManager.initAuth()`, which logs in via `AuthRequest`, reads `accessToken` from the response, and applies it as preemptive OAuth2 bearer auth on the thread-local request spec.
- Assertions in step definitions read exclusively through `ResponseManager` (status code, JSON path lookups, typed body deserialization via Jackson, and `doSchemaValidation(schemaFilePath)` against files in `src/test/resources/schemas/`).
- `hooks.Hooks#after` always clears both `RequestProvider` and `ResponseManager` thread-local state, even if the scenario failed — this is what prevents state leakage across scenarios (including when scenarios run in parallel).

## Sanitized logging

`utilities.RequestFilter` (extends REST Assured's `RequestLoggingFilter`) logs every request/response pair through `Logs.debug(...)` but redacts sensitive data before it is ever written:
- Headers: `authorization`, `cookie`, `set-cookie`, `proxy-authorization`, `x-api-key` are replaced with `[REDACTED]`.
- JSON body fields matched case-insensitively by regex — `password`, `accessToken`, `refreshToken`, `token`, `secret`, `apiKey` — have their values replaced with `[REDACTED]`.

When adding new request/response fields or new sensitive data types (new auth schemes, new secret-bearing fields), extend `SENSITIVE_HEADERS` or `SENSITIVE_JSON_FIELD` in `RequestFilter` rather than filtering at the call site — this is the single choke point all diagnostic logging passes through.

Log4j2 (`src/main/resources/log4j2.xml`) fans the same events out to three files by level: `target/logs/informative.log` (info), `target/logs/debug.log` (debug), `target/logs/trace.log` (trace).

## Architecture

```text
src/test/java
├── hooks/          Cucumber lifecycle (Hooks.java): scenario setup/teardown, thread-local cleanup
├── main/           JUnit Platform Cucumber runner (RunTests.java) — the class Failsafe executes
├── models/         Java records for request/response payloads (login, post, product, user)
├── requests/       One class per resource; wraps REST Assured calls, writes into ResponseManager
├── steps/          Thin Gherkin step definitions — delegate to requests/*, assert via ResponseManager
└── utilities/      EnvironmentConfig, RequestManager/RequestProvider, ResponseManager, RequestFilter, Logs

src/test/resources
├── features/       auth/, posts/, products/, users/ — each with a "happy path" and "Unhappy"/"NoAuth" file
├── schemas/        JSON Schema contracts per resource: collection, single-resource, mutation, partial, error
└── junit-platform.properties   # cucumber.features, cucumber.glue=hooks,steps, cucumber.plugin

.github/workflows
├── static-validation.yml   # compile-only gate, no credentials — PRs to main, pushes to main, manual
└── api-regression.yml      # runs @regression via Failsafe using repo Secrets — manual, or on changes to this workflow file itself
```

Feature files tag scenarios with `@regression` (and often `@smoke`); `-Dcucumber.filter.tags` is how both CI and local runs select a subset. `Background:` steps handle authentication (`The user gets authenticated with the server`) for resources that require it; `NoAuth*.feature` files intentionally skip that background to assert unauthenticated behavior.

### Separation between static validation and API regression

The two GitHub Actions workflows are deliberately split:
- **Static Validation** (`clean test-compile`) needs no secrets and runs on every PR/push to `main` — it only proves the code compiles.
- **API Regression** (`clean verify -Dcucumber.filter.tags="@regression"`) makes real network calls to DummyJSON and requires `DUMMYJSON_USERNAME`/`DUMMYJSON_PASSWORD` secrets. It's manually triggered in normal use, and only runs automatically on a PR when the workflow file itself changes (so CI maintenance can be validated pre-merge without accidentally gating every PR on live external-API calls). It uploads Failsafe XML, Cucumber JSON/HTML, and sanitized logs with `if: always()`, retained 7 days.

When adding new scenarios or resources, keep this split intact: don't add steps to `static-validation.yml` that require credentials or network access.

## Repository guardrails

- Keep Maven Failsafe as the authoritative API-suite build gate. Do not move the suite back to Surefire or make Cucumber report generation determine the build result.
- Never hide failures with `testFailureIgnore`, `|| true`, `exit 0`, `continue-on-error`, fragile log parsing, or broad retries.
- Never hardcode, print, commit, or provide fallback values for credentials, tokens, cookies, private endpoints, or other secrets.
- Read DummyJSON credentials only from `DUMMYJSON_USERNAME` and `DUMMYJSON_PASSWORD`. Keep `.env.example` free of real values.
- Keep `static-validation.yml` compile-only and free of credentials, API calls, or other network-dependent test execution.
- Keep `api-regression.yml` explicitly controlled. Do not broaden its triggers, secret access, or permissions without approval.
- Do not change dependency, plugin, action, or Java versions without explicit approval and validation.
- Preserve report publication with `if: always()` when modifying the API regression workflow.
- Distinguish implemented behavior from roadmap ideas. Do not claim persistence, performance guarantees, additional API domains, or scheduled execution unless implemented and verified.
- Prefer the smallest internally consistent change. Do not modify unrelated files.
- Do not commit, push, open pull requests, rewrite history, or rename the repository unless explicitly requested.
- Report only commands actually executed and results actually observed.
