# ADR 001: STDIO Transport Over HTTP/SSE for Cursor MCP Integration

**Date:** 2026-03-06
**Status:** Accepted
**Deciders:** Vishnuvardhan Kanagaraj

---

## Context

The Model Context Protocol (MCP) specification supports multiple transport layers:

| Transport | Mechanism | Suitable For |
|-----------|-----------|-------------|
| **STDIO** | stdin/stdout JSON-RPC | Local tools, IDE integrations, desktop apps |
| **SSE (Server-Sent Events)** | HTTP long-polling, one-way server push | Browser clients, remote servers |
| **Streamable HTTP** | HTTP bidirectional streaming | Cloud-hosted MCP servers |

EU Compliance Guard needed to choose a transport to support Cursor IDE integration. Cursor's MCP client supports all three transports. The question was which to implement as the primary mode.

---

## Decision

**We chose STDIO as the primary (and only) transport.**

`spring.ai.mcp.server.stdio=true` in `application.properties`.
`spring.main.web-application-type=none` — no HTTP server is started.

---

## Rationale

### 1. Zero Configuration for End Users

STDIO requires no port selection, no firewall rules, no SSL certificates, and no service discovery. The user provides one absolute path in `~/.cursor/mcp.json`:

```json
{ "command": "java", "args": ["-jar", "/path/to/eu-compliance-guard.jar"] }
```

HTTP-based transports would require the user to:
- Choose an available port
- Ensure the port is not blocked by corporate firewall
- Manage process lifecycle independently
- Configure Cursor's MCP client with a URL

### 2. Cursor Manages the Process Lifecycle

With STDIO, Cursor launches the JAR as a child process when needed and terminates it when the session ends. The server requires no daemonisation, systemd service, or process manager. This eliminates an entire class of operational problems.

### 3. Security Surface is Minimal

STDIO has **no network surface**. There is no socket to bind, no authentication to implement, and no TLS to configure. The server inherits the security context of the Cursor process — it can only be called by the local user who owns the Cursor session.

An HTTP server, even on localhost, would be accessible to any process running as the same user, including browser tabs via CORS (if misconfigured) and other local applications.

### 4. Logging Must Be Suppressed — STDIO Purity is Non-Negotiable

STDIO transport encodes MCP messages as JSON-RPC on stdout. **Any non-JSON output to stdout or stderr corrupts the protocol stream** and crashes the connection. This drove two implementation decisions:

- `logback-spring.xml` configures a **file-only** rolling appender — no console appender exists
- `logging.level.root=OFF` in `application.properties` as belt-and-suspenders
- `spring.main.banner-mode=off` and `.logStartupInfo(false)` in `Application.java`

These constraints would not exist with HTTP transport, but HTTP introduces the configuration and security costs above.

### 5. Cross-Platform Behaviour is Identical

STDIO works identically on macOS, Linux, and Windows without any platform-specific networking considerations. HTTP on Windows can trigger firewall UAC dialogs on first run.

---

## Consequences

### Accepted Trade-offs

- **Single-user only:** STDIO servers cannot be shared across machines or users. A team of 10 developers each needs their own running instance. For a compliance linter that runs on the developer's machine, this is acceptable and expected.
- **No remote access:** The server cannot be called from CI pipelines or remote services without a wrapper script that pipes stdin/stdout over SSH or similar.
- **IDE coupling:** STDIO transport is strongly coupled to desktop IDE integrations. If EU Compliance Guard were to evolve into a shared API (e.g., for a web dashboard or CI scan), an additional HTTP transport mode would need to be added.

### Future Consideration

If demand arises for a shared team deployment, the Spring AI MCP framework supports adding `spring-ai-starter-mcp-server-webmvc` alongside the STDIO starter. The tool logic in `ComplianceService` would remain unchanged — only the transport configuration would differ. This is consistent with the project's data-driven, configuration-first design.

---

## Alternatives Considered

| Option | Why Rejected |
|--------|-------------|
| SSE (HTTP long-polling) | Requires embedded Tomcat, port management, firewall configuration. Adds ~50MB to runtime footprint. Overkill for a local linting tool. |
| Streamable HTTP | Designed for cloud-hosted MCP servers. Adds OAuth, TLS, and service discovery concerns irrelevant to a local developer tool. |
| Both STDIO + HTTP | Adds complexity. The current codebase has one clear deployment model. HTTP support can be added in a future version if user demand warrants it. |

---

## References

- [MCP Transport Specification](https://modelcontextprotocol.io/docs/concepts/transports)
- [Spring AI MCP Server Boot Starter Docs](https://docs.spring.io/spring-ai/reference/api/mcp/mcp-server-boot-starter-docs.html)
- [Spring AI STDIO Server Docs](https://docs.spring.io/spring-ai/reference/api/mcp/mcp-stdio-sse-server-boot-starter-docs.html)
