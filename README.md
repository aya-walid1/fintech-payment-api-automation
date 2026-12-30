# FinTech Payment API Automation Framework

A Java API automation portfolio project for fictional payment and refund workflows using **Rest Assured, TestNG, Maven, and WireMock**. All data is synthetic; no real payment network is contacted.

## What this demonstrates
- Positive and negative API testing for payment authorization and refunds.
- Authentication and field-level validation checks.
- Idempotency-key propagation verification.
- HTTP status, content type, and JSON response assertions.
- Deterministic tests using WireMock.
- CI execution on Java 17 and 21 with downloadable reports.

## Stack
Java 17+, Rest Assured, TestNG, WireMock, Maven, GitHub Actions.

## Run locally
Prerequisites: JDK 17 or 21 and Maven 3.9+.
```bash
mvn clean test
```
The mock service starts on a free local port. No API key or external service is required. Reports are written to `target/surefire-reports/`.

## Scenarios
| Scenario | Expected | Assertion |
|---|---:|---|
| Valid card payment | 201 | Authorized status, amount, currency, payment ID |
| Missing bearer token | 401 | `UNAUTHORIZED` |
| Zero amount | 422 | `INVALID_AMOUNT` and field |
| Unsupported currency | 422 | `UNSUPPORTED_CURRENCY` |
| Refund request | 202 | Refund ID, pending status, amount |
| Idempotency header | 201 | Header forwarded to payment service |

## Structure
```text
src/test/java/com/ayaw/fintech/
  config/PaymentApiTestBase.java
  tests/PaymentApiTests.java
src/test/resources/testng.xml
.github/workflows/api-tests.yml
```

## Engineering notes
The suite uses WireMock to keep tests isolated and repeatable. In a real project, the same assertions can target a controlled sandbox through configuration. Further extensions could include JSON Schema validation, token lifecycle tests, partial refunds, timeout/retry behavior, and database reconciliation.

## Security
Only synthetic data is included. Never commit real cardholder data, CVV/PIN values, tokens, production URLs, merchant credentials, or employer-owned source code. This is an independent portfolio project and is not affiliated with any payment provider.
