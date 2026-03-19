# EU Compliance Guard — Overview

## Purpose

EU Compliance Guard is a Java Spring Boot MCP Server that audits source code snippets for EU regulatory compliance violations. It exposes three tools over STDIO transport, allowing Cursor IDE to call them natively during coding sessions.

The server is stateless, requires no database, and adds zero latency to developer workflows. Rules are fully configurable via `compliance-rules.yml` — no code changes needed to add or modify regulations.

---

## Architecture

```mermaid
flowchart TD
    Cursor["Cursor IDE"] -->|"STDIO stdin/stdout"| MCP["Spring AI MCP Runtime"]

    MCP --> T1["audit_code"]
    MCP --> T2["list_rules"]
    MCP --> T3["explain_regulation"]

    T1 --> Service["ComplianceService"]
    T2 --> Service
    T3 --> Service

    Service --> YAML["compliance-rules.yml\n(10 rules, YAML-configurable)"]
    Service --> R1["VERIFACTU — Spain"]
    Service --> R2["AI_ACT — EU"]
    Service --> R3["CRA — EU"]
    Service --> R4["EAA — EU"]
    Service --> R5["GDPR_DE — Germany"]
    Service --> R6["CLOUD_IT — Italy"]
    Service --> R7["NIS2 — EU"]
    Service --> R8["DORA — EU"]
    Service --> R9["CNIL_FR — France"]
    Service --> R10["EIDAS2 — EU"]

    Service --> Log["audit.log (file only,\nno STDIO contamination)"]
    Service --> Result["String response to Cursor"]
```

---

## Components

| File | Role |
|------|------|
| `Application.java` | Spring Boot entry point; banner and logging disabled for STDIO safety |
| `McpServerConfig.java` | Registers `ComplianceService` as a `ToolCallbackProvider` bean |
| `ComplianceRulesConfig.java` | `@ConfigurationProperties` binding for `compliance.*` namespace |
| `ComplianceRule.java` | Rule POJO (id, triggers, safety patterns, regions, message, explanation) |
| `Severity.java` | `ERROR` / `WARNING` enum with icon fields |
| `ComplianceService.java` | All `@Tool`-annotated logic: `audit_code`, `list_rules`, `explain_regulation` |
| `compliance-rules.yml` | All 10 rule definitions — edit here to add new regulations, no Java changes needed |
| `application.properties` | STDIO transport, audit config (size limit, log path), logging levels |
| `logback-spring.xml` | File-only rolling appender — no STDIO contamination |

---

## MCP Tools

### `audit_code`

| Parameter | Type | Required | Description |
|-----------|------|----------|-------------|
| `codeSnippet` | string | yes | Raw source code or config to audit (max 50 000 chars) |
| `region` | string | yes | EU member state (e.g. `Germany`, `Italy`, `Spain`, `France`, `EU`) |

Returns all violations found separated by blank lines, or `✅ No violations detected.`

### `list_rules`

No inputs. Returns a formatted table of all 10 active rules with IDs, regulations, severity, and regional scope.

### `explain_regulation`

| Parameter | Type | Required | Description |
|-----------|------|----------|-------------|
| `ruleId` | string | yes | Rule ID to explain, e.g. `VERIFACTU`, `AI_ACT`, `NIS2` |

Returns full rule details including regulation citation, triggers, safety patterns, explanation, and remediation steps.

---

## Documentation Index

| Document | Description |
|----------|-------------|
| [README.md](../README.md) | Quick start, Cursor integration, Docker, environment variables |
| [Overview](overview.md) | This file — architecture and component reference |
| [Compliance Rules](compliance-rules.md) | All 10 rules with examples, triggers, and remediation |
| [ADR-001: STDIO vs HTTP](adr/001-stdio-over-http.md) | Architecture decision record for transport choice |
| [Veri*Factu Deep Dive](regulations/verifactu.md) | Spain RD 1007/2023 — hash chain, QR code, AEAT |
| [EU AI Act Deep Dive](regulations/eu-ai-act.md) | Risk tiers, biometric consent logging, Article 9 |
| [CRA Deep Dive](regulations/cra.md) | 24h ENISA reporting, SBOM, Article 11 |
| [Changelog](changelog.md) | History of all changes |
| [CONTRIBUTING.md](../CONTRIBUTING.md) | How to add rules, development setup, PR process |
| [SECURITY.md](../SECURITY.md) | Vulnerability disclosure policy |
| [DISCLAIMER.md](../DISCLAIMER.md) | Legal disclaimer — not legal advice |
