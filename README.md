# EU Compliance Guard — MCP Server

[![CI](https://github.com/vishtechie07/eu-compliance-guard/actions/workflows/build.yml/badge.svg)](https://github.com/vishtechie07/eu-compliance-guard/actions/workflows/build.yml)
[![Java](https://img.shields.io/badge/Java-21-orange?logo=openjdk&logoColor=white)](https://openjdk.org/projects/jdk/21/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.4.5-brightgreen?logo=springboot&logoColor=white)](https://spring.io/projects/spring-boot)
[![Spring AI](https://img.shields.io/badge/Spring%20AI-1.0.0-6DB33F?logo=spring&logoColor=white)](https://spring.io/projects/spring-ai)
[![License: MIT](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)
[![MCP Transport](https://img.shields.io/badge/MCP-STDIO-blueviolet)](https://modelcontextprotocol.io)

> A Java Spring Boot MCP Server that detects EU regulatory compliance violations in source code snippets — directly inside **Cursor IDE**. No HTTP server. No configuration. Just drop the JAR in Cursor and start auditing.

---

## What It Does

EU Compliance Guard exposes three MCP tools over STDIO transport that Cursor can call during any coding session:

| Tool | Description |
|------|-------------|
| `audit_code` | Audits a code snippet against all 10 active EU regulations and returns every violation found |
| `list_rules` | Lists all active rules with IDs, severity, and regional scope |
| `explain_regulation` | Returns full regulation details, triggers, and remediation steps for any rule ID |

---

## Demo

### MCP Server registered in Cursor — 3 tools live

![Cursor MCP panel showing eu-compliance-guard connected with audit_code, list_rules, and explain_regulation tools](docs/assets/cursor-mcp-panel.png)

---

### `audit_code` — Spain Veri\*Factu violation detected

Snippet: `def create_invoice(order_id, amount): return {'id': order_id}` | Region: `Spain`

![Cursor chat showing Veri*Factu violation: invoice missing hash_chain and qr_code](docs/assets/cursor-audit-verifactu.png)

---

### `audit_code` — Multiple violations in one audit (Germany)

Snippet includes `personal_data` + `facial_recognition` | Region: `Germany`

Two violations returned simultaneously — AI Act (ERROR) and GDPR Germany (WARNING):

![Cursor chat showing two violations: AI Act facial recognition without consent_log, and GDPR Germany personal data without PrivacyByDesign](docs/assets/cursor-audit-multi-violation.png)

---

### `list_rules` — All 10 active regulations

![Cursor chat showing list_rules output with all 10 EU regulations including VERIFACTU, AI_ACT, CRA, EAA, GDPR_DE, CLOUD_IT, NIS2, DORA, CNIL_FR, EIDAS2](docs/assets/cursor-list-rules.png)

---

### `audit_code` — Clean result (no violations)

Snippet: `print('hello world')` | Region: `EU`

![Cursor chat showing clean audit result: No violations detected](docs/assets/cursor-audit-clean.png)

---

## Regulations Covered (2026)

| ID | Regulation | Jurisdiction | Trigger → Violation |
|----|-----------|-------------|---------------------|
| `VERIFACTU` | Spain RD 1007/2023 | Spain | `invoice` without `hash_chain` or `qr_code` |
| `AI_ACT` | EU AI Act Art. 9 | EU-wide | `biometric`/`facial_recognition` without `consent_log` |
| `CRA` | Cyber Resilience Act Art. 11 | EU-wide | `vulnerability` without `ENISA_report` |
| `EAA` | EU Directive 2019/882 / WCAG 2.1 AA | EU-wide | `button` without `aria-label` |
| `GDPR_DE` | GDPR Art. 25 / BfDI 2026 guidance | Germany | `personal_data` without `PrivacyByDesign` |
| `CLOUD_IT` | Italian ACN Cloud Strategy | Italy | Non-EU cloud region (regex: `us-east-*`, `ap-*`, etc.) |
| `NIS2` | NIS2 Directive (2022/2555) Art. 21 | EU-wide | `network_access`/`system_access` without `incident_response` |
| `DORA` | DORA (2022/2554) Art. 11 | EU-wide | `payment`/`financial_transaction` without `resilience_test` |
| `CNIL_FR` | CNIL Guidelines 2021 / ePrivacy | France | `cookie`/`analytics` without `consent_banner` |
| `EIDAS2` | eIDAS 2.0 (2024/1183) Art. 45 | EU-wide | `digital_signature` without `qualified_trust_service` |

> Rules are fully configurable in [`src/main/resources/compliance-rules.yml`](src/main/resources/compliance-rules.yml) — no code changes required to add new regulations.

---

## Quick Start

### Prerequisites

| Tool | Version |
|------|---------|
| Java | 21+ |
| Maven | 3.8+ (or use the included `./mvnw`) |

### Build

```bash
git clone https://github.com/vishtechie07/eu-compliance-guard.git
cd eu-compliance-guard
./mvnw clean package -DskipTests
```

The fat JAR is produced at:
```
target/eu-compliance-guard-1.0.0.jar
```

Or download the latest pre-built JAR directly from [GitHub Releases](https://github.com/vishtechie07/eu-compliance-guard/releases).

---

## Cursor IDE Integration

### Option 1 — `~/.cursor/mcp.json`

```json
{
  "mcpServers": {
    "eu-compliance-guard": {
      "command": "java",
      "args": ["-jar", "/absolute/path/to/eu-compliance-guard-1.0.0.jar"]
    }
  }
}
```

### Option 2 — Docker (no Java required)

```json
{
  "mcpServers": {
    "eu-compliance-guard": {
      "command": "docker",
      "args": ["run", "--rm", "-i", "eu-compliance-guard:1.0.0"]
    }
  }
}
```

### Option 3 — Cursor Settings UI

**Settings → Features → MCP → Add MCP Server**

- **Command:** `java`
- **Args:** `-jar /absolute/path/to/eu-compliance-guard-1.0.0.jar`

Restart Cursor after saving. The tools appear in the MCP panel automatically.

---

## Tool Usage

### `audit_code`

Detects **all** EU compliance violations in a snippet (not just the first).

**Parameters:**

| Parameter | Type | Description |
|-----------|------|-------------|
| `codeSnippet` | `string` | Source code or config fragment to audit (max 50 000 chars) |
| `region` | `string` | EU member state: `Germany`, `Italy`, `Spain`, `France`, or `EU` |

**Example prompt in Cursor:**
```
Audit this for EU compliance, region Germany:

personal_data = fetchUser(id)
db.store(personal_data)
```

**Response:**
```
⚠️ DE Liability Risk: GDPR responsibility shift. personal_data usage in region
'Germany' detected without PrivacyByDesign controls. GDPR Art. 25 & 2026 DE
enforcement guidance impose direct controller liability.
```

---

### `list_rules`

No parameters. Returns a formatted table of all active rules.

**Example prompt:** `"What EU regulations does the compliance guard check?"`

---

### `explain_regulation`

| Parameter | Type | Description |
|-----------|------|-------------|
| `ruleId` | `string` | Rule ID from `list_rules`, e.g. `VERIFACTU`, `NIS2`, `DORA` |

**Example prompt:** `"Explain the NIS2 rule and how to fix a violation"`

---

## Docker

```bash
# Build
docker build -t eu-compliance-guard:1.0.0 .

# Run interactively (for manual MCP JSON-RPC testing)
docker run --rm -i eu-compliance-guard:1.0.0

# With compose
docker compose up
```

---

## Development

```bash
./mvnw test                   # Run all 81 unit tests
./mvnw verify                 # Tests + JaCoCo coverage report
make build                    # Fat JAR
make test                     # Unit tests
make docker-build             # Docker image
```

See [`CONTRIBUTING.md`](CONTRIBUTING.md) for the full development guide, including how to add new compliance rules.

---

## Project Structure

```
eu-compliance-guard/
├── .github/workflows/build.yml   # CI: test → OWASP scan → GitHub Release
├── .devcontainer/                # GitHub Codespaces / VS Code Dev Container
├── Dockerfile                    # Multi-stage build (JDK builder → JRE runtime)
├── docker-compose.yml
├── Makefile
├── pom.xml                       # Spring Boot 3.4.5 + Spring AI 1.0.0
├── .env.example
├── src/main/
│   ├── java/com/eu/compliance/
│   │   ├── Application.java          # STDIO-safe entry point
│   │   ├── config/
│   │   │   ├── McpServerConfig.java  # ToolCallbackProvider registration
│   │   │   └── ComplianceRulesConfig.java  # @ConfigurationProperties
│   │   ├── model/
│   │   │   ├── ComplianceRule.java   # Rule POJO
│   │   │   └── Severity.java         # ERROR / WARNING enum
│   │   └── service/
│   │       └── ComplianceService.java  # audit_code, list_rules, explain_regulation
│   └── resources/
│       ├── application.properties
│       ├── compliance-rules.yml  # All 10 rules — edit here to add new regulations
│       └── logback-spring.xml    # File-only appender (STDIO stream stays clean)
├── src/test/
│   └── java/com/eu/compliance/service/
│       ├── ComplianceServiceTestSupport.java  # YAML loader (no Spring context)
│       ├── ComplianceServiceTest.java          # Rules 1-6 + edge cases (35 tests)
│       ├── ComplianceServiceExtendedRulesTest.java  # Rules 7-10 (29 tests)
│       └── ComplianceServiceToolsTest.java     # list_rules + explain_regulation (17 tests)
└── docs/
    ├── overview.md
    ├── compliance-rules.md
    ├── adr/001-stdio-over-http.md
    ├── regulations/
    │   ├── verifactu.md
    │   ├── eu-ai-act.md
    │   └── cra.md
    └── changelog.md
```

---

## Tech Stack

| Component | Choice | Version |
|-----------|--------|---------|
| Language | Java | 21 |
| Framework | Spring Boot | 3.4.5 |
| MCP Runtime | spring-ai-starter-mcp-server | 1.0.0 |
| Build | Maven | 3.8+ |
| Boilerplate | Lombok | BOM-managed |
| Transport | STDIO | MCP JSON-RPC |
| Containerisation | Docker (multi-stage) | Eclipse Temurin 21 Alpine |
| CI | GitHub Actions | — |
| Coverage | JaCoCo | 0.8.12 |
| Security Scan | OWASP Dependency-Check | 10.0.4 |

---

## Environment Variables

| Variable | Default | Description |
|----------|---------|-------------|
| `MCP_SERVER_NAME` | `eu-compliance-guard` | Server name reported to Cursor |
| `MCP_SERVER_VERSION` | `1.0.0` | Semantic version reported to Cursor |
| `COMPLIANCE_MAX_SNIPPET_LENGTH` | `50000` | Maximum code snippet length in characters |
| `COMPLIANCE_LOG_PATH` | `~/.eu-compliance-guard/audit.log` | Rolling audit log file path |

See [`.env.example`](.env.example) for a copy-paste template.

---

## Disclaimer

See [`DISCLAIMER.md`](DISCLAIMER.md). This tool provides automated guidance only and does not constitute legal advice.

---

## License

[MIT](LICENSE) — © 2026 Vishnuvardhan Kanagaraj
