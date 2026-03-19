# Security Policy

## Supported Versions

| Version | Supported |
|---------|-----------|
| 1.x (current) | ✅ Active |

## Reporting a Vulnerability

**Please do not report security vulnerabilities through public GitHub Issues.**

If you discover a security vulnerability in EU Compliance Guard, report it privately:

- **Email:** Open a [GitHub Security Advisory](https://github.com/vishtechie07/eu-compliance-guard/security/advisories/new) (preferred)
- **Response time:** We aim to acknowledge reports within **72 hours** and provide a resolution timeline within **7 days**.

Please include in your report:
- A description of the vulnerability and its potential impact
- Steps to reproduce or a proof-of-concept
- Affected version(s)
- Any suggested mitigations

## Security Considerations for This Project

### STDIO Transport

EU Compliance Guard communicates with Cursor via STDIO (standard input/output). The process is launched as a child of Cursor with the same user permissions. There is no network socket, no authentication layer, and no external connectivity by design.

### Input Validation

- Code snippets are limited to **50,000 characters** by default (configurable via `COMPLIANCE_MAX_SNIPPET_LENGTH`).
- Null and blank inputs are rejected before any processing.
- Regex patterns used for cloud-region detection are precompiled at startup and sourced only from `compliance-rules.yml` — never from user input. This prevents ReDoS attacks.

### Logging

- All logging uses **structured format** and is written to a rolling file (`~/.eu-compliance-guard/audit.log`).
- **Nothing is logged to STDOUT or STDERR**, preventing STDIO stream contamination.
- Sensitive data (actual code snippets) is never logged at INFO level — only metadata (snippet length, region, violation count).

### Dependencies

Dependencies are scanned for known CVEs on every CI run using the **OWASP Dependency-Check** plugin. The build does not fail on CVSS scores below 9.0, but reports are uploaded as CI artifacts for review.

To run a dependency scan locally:
```bash
./mvnw dependency-check:check
```

## Dependency Update Policy

- Spring Boot BOM is updated with every minor release.
- OWASP Dependency-Check is run on every push.
- Dependabot alerts are reviewed and resolved within **14 days** of disclosure.
