# Cyber Resilience Act (CRA) — Deep Dive

**Rule ID:** `CRA`
**Official Name:** Regulation (EU) 2024/2847 on Cyber Resilience Requirements for Products with Digital Elements
**Relevant Article:** Article 11 (Vulnerability Handling and Reporting)
**Enforcement Authority:** National market surveillance authorities; ENISA coordination

---

## What Is the Cyber Resilience Act?

The EU Cyber Resilience Act (CRA) establishes mandatory cybersecurity requirements for all **products with digital elements** sold in the EU market — from smart devices to software applications. It shifts cybersecurity responsibility from users to manufacturers.

**Application timeline:**

| Date | Milestone |
|------|-----------|
| 11 December 2024 | Entered into force |
| 11 June 2026 | Vulnerability reporting obligations apply |
| 11 December 2027 | All other requirements apply (security-by-design, SBOM, etc.) |

---

## Who Must Comply?

The CRA applies to **manufacturers** of products with digital elements that are:
- Made available on the EU market
- Intended or reasonably foreseeable to be used by consumers or businesses

This includes:
- Software applications (SaaS, desktop, mobile)
- Firmware and operating systems
- IoT devices (routers, smart home, industrial)
- Network components

**Key exclusion:** Open-source software developed non-commercially is exempt from most obligations (Article 3(2)), though the commercial exploitation of open-source software is not exempt.

---

## Article 11 — Vulnerability Reporting Obligations

Article 11 creates a **mandatory disclosure regime** with strict timelines:

```
Day 0: Manufacturer becomes aware of actively exploited vulnerability
  │
  ├─► 24 hours → Early warning to ENISA
  │
  ├─► 72 hours → Notification to ENISA (with more detail)
  │             → Notification to relevant national CSIRT
  │
  └─► As soon as possible → Advisory to users; mitigation measures
```

### What Must Be Reported?

Article 11(1) triggers on: an **actively exploited vulnerability** in a product with digital elements.

- "Actively exploited" means evidence of exploitation in the wild, not just theoretical vulnerability
- This is distinct from GDPR breach notifications (which are about personal data)
- The report must include: product description, CVE ID (if known), affected versions, impact assessment, mitigation status

### The ENISA Reporting Portal

ENISA operates a centralised Single Reporting Platform (SRP) for CRA notifications. Manufacturers can submit via:

- **API:** `https://euvdb.enisa.europa.eu/api/v1/report` (draft spec as of 2026)
- **Web portal:** [euvdb.enisa.europa.eu](https://euvdb.enisa.europa.eu)

An `ENISA_report` reference in code typically means:
- A reference to the submitted report ID
- A call to the ENISA reporting API
- A documented incident response procedure that includes ENISA notification

---

## Article 13 — Security-by-Design (Related Obligation)

While not checked by the `CRA` rule, Article 13 requires manufacturers to:
- Provide software only without known exploitable vulnerabilities
- Maintain a Software Bill of Materials (SBOM) in machine-readable format (SPDX or CycloneDX)
- Provide security updates for the **expected product lifetime** or at least 5 years

**SBOM generation** can be added to Maven builds via CycloneDX:
```xml
<plugin>
    <groupId>org.cyclonedx</groupId>
    <artifactId>cyclonedx-maven-plugin</artifactId>
    <version>2.8.0</version>
    <executions>
        <execution>
            <phase>package</phase>
            <goals><goal>makeAggregateBom</goal></goals>
        </execution>
    </executions>
</plugin>
```

---

## What This Tool Checks

The `CRA` rule flags code containing the word `vulnerability` (case-insensitive) without also containing `ENISA_report`. This catches vulnerability detection and handling code that doesn't reference the mandatory reporting obligation.

**Flagged pattern:**
```python
if vulnerability_detected(component):
    apply_patch(component)  # ❌ No ENISA_report reference
```

**Safe pattern:**
```python
if vulnerability_detected(component):
    report_id = ENISA_report.submit(
        component=component,
        cve_id=component.cve_id,
        severity="HIGH",
        timestamp=datetime.utcnow().isoformat()
    )
    logger.info("ENISA early warning submitted: %s", report_id)
    apply_patch(component)
```

---

## Penalties

Non-compliance with Article 11 reporting obligations:
- Up to **€15,000,000** or **2.5% of global annual turnover** (whichever is higher)
- For providing incorrect or misleading information to market surveillance authorities: up to **€5,000,000** or **1% of turnover**

---

## Official Resources

- [CRA full text (EUR-Lex)](https://eur-lex.europa.eu/legal-content/EN/TXT/?uri=CELEX:32024R2847)
- [ENISA CRA guidance](https://www.enisa.europa.eu/topics/cyber-resilience-act)
- [ENISA Vulnerability Database (EUVDB)](https://euvdb.enisa.europa.eu)
- [ENISA Coordinated Vulnerability Disclosure policy](https://www.enisa.europa.eu/publications/coordinated-vulnerability-disclosure-policies-in-the-eu)
