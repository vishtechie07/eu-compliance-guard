# Contributing to EU Compliance Guard

Thank you for your interest in contributing. This guide covers everything you need to make a meaningful contribution, from adding a new compliance rule (no Java required) to submitting a pull request.

---

## Table of Contents

1. [Code of Conduct](#code-of-conduct)
2. [How to Add a New Compliance Rule](#how-to-add-a-new-compliance-rule)
3. [Development Setup](#development-setup)
4. [Running Tests](#running-tests)
5. [Branching and Commit Conventions](#branching-and-commit-conventions)
6. [Pull Request Process](#pull-request-process)

---

## Code of Conduct

Be respectful. Contributions that are abusive, discriminatory, or deliberately harmful will not be accepted.

---

## How to Add a New Compliance Rule

This is the most common contribution and requires **no Java code changes**. All rules are defined in YAML.

### 1. Edit `src/main/resources/compliance-rules.yml`

Add a new entry under `compliance.rules`. Use the schema below:

```yaml
- id: MY_RULE                        # Unique, UPPER_SNAKE_CASE. Used in explainRegulation().
  name: "Human-readable rule name"
  regulation: "Full regulation citation with article number"
  severity: WARNING                  # ERROR or WARNING
  triggerPatterns:
    - "keyword_that_triggers_this_rule"
  useRegex: false                    # Set to true to treat triggerPatterns as Java regex
  safetyPatterns:
    - "keyword_that_makes_it_safe"   # ANY ONE of these prevents the violation
  regions:
    - "France"                       # Restrict to specific EU member states.
                                     # Leave as [] for all regions.
  message: "⚠️ Short violation message shown directly to the Cursor user."
  explanation: >
    Plain-language explanation of the underlying regulation, who it applies to,
    and the enforcement timeline.
  remediationHint: >
    Concrete, actionable steps to make the code compliant. Include example
    variable names or API calls where possible.
```

### 2. Add Tests

Add a new `@Nested` class to `ComplianceServiceExtendedRulesTest.java` or create a new test file if the rule group is large. Each rule needs at minimum:

- A test that triggers the violation
- A test that passes when the safety pattern is present
- A test verifying case-insensitive keyword matching
- A test verifying the region filter (if applicable)

### 3. Update Documentation

- Add the rule to the table in [`docs/compliance-rules.md`](docs/compliance-rules.md)
- Optionally add a deep-dive file under `docs/regulations/`

---

## Development Setup

### Option A — GitHub Codespaces (fastest)

Click **Code → Open with Codespaces** on the repository. The `.devcontainer` configuration provides Java 21 and Maven automatically.

### Option B — Local

**Prerequisites:** Java 21, Maven 3.8+ (or use `./mvnw`)

```bash
git clone https://github.com/vishtechie07/eu-compliance-guard.git
cd eu-compliance-guard
./mvnw clean package -DskipTests   # verify the build works
```

---

## Running Tests

```bash
# Run all 81 unit tests
./mvnw test

# Run tests + generate JaCoCo HTML coverage report
./mvnw verify
# Coverage report: target/site/jacoco/index.html

# Run OWASP dependency vulnerability scan
./mvnw dependency-check:check
# Report: target/dependency-check-report.html
```

All three test classes run without a Spring context — they complete in under 3 seconds.

---

## Branching and Commit Conventions

| Branch | Purpose |
|--------|---------|
| `main` | Stable, released code. Never commit directly. |
| `develop` | Integration branch. All PRs target this. |
| `feature/my-rule` | Short-lived feature branches. |

**Commit message format:**

```
<type>(<scope>): <short summary>

Types: feat, fix, docs, test, chore, refactor
Examples:
  feat(rules): add DPDP India compliance rule
  fix(cra): broaden vulnerability trigger patterns
  docs(regulations): add NIS2 deep-dive document
  test(cloud-it): add ap-south-2 regex coverage
```

---

## Pull Request Process

1. Fork the repository and create a branch from `develop`.
2. Make your changes. Ensure all tests pass (`./mvnw test`).
3. Update `docs/changelog.md` with a one-line summary of your change.
4. Open a PR against `develop`. Fill in the PR template.
5. CI must pass (tests + OWASP scan) before review.
6. A maintainer will review within 5 business days.

---

## Publishing a Release

Releases are automated. When a maintainer pushes a version tag, the CI pipeline builds the fat JAR and publishes it to GitHub Releases automatically:

```bash
git tag v1.1.0
git push origin v1.1.0
```
