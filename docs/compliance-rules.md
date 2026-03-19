# Compliance Rules Reference

All rules are defined in `src/main/resources/compliance-rules.yml` and evaluated by `ComplianceService.auditCode()`.

**Evaluation logic per rule:**
1. If `regions` is non-empty and the audit region does not match → rule is skipped
2. If any `triggerPatterns` match (case-insensitive substring or regex) → evaluation proceeds
3. If any `safetyPatterns` match (case-insensitive substring) → no violation raised
4. Otherwise → violation message is added to the report

All 10 violations found in a single snippet are returned together.

---

## Rule 1 — Spain Veri\*Factu (VERIFACTU)

**Regulation:** Spanish Royal Decree RD 1007/2023 (mandatory for all taxpayers 2026)
**Severity:** ERROR | **Scope:** All regions
**Triggers:** `invoice` | **Safe when:** `hash_chain` or `qr_code` present

**Violation:** `❌ Veri*Factu Violation: Invoice found without hash_chain or qr_code...`

**Non-compliant:**
```python
def create_invoice(order):
    return {"id": order.id, "amount": order.total}
```
**Compliant:**
```python
def create_invoice(order, prev_hash):
    hash_chain = sha256(prev_hash + str(order.id))
    qr_code = generate_qr(order.id, hash_chain)
    return {"id": order.id, "amount": order.total, "hash_chain": hash_chain, "qr_code": qr_code}
```

---

## Rule 2 — EU AI Act High-Risk (AI_ACT)

**Regulation:** EU AI Act (Regulation 2024/1689), Article 9
**Severity:** ERROR | **Scope:** All regions
**Triggers:** `biometric`, `facial_recognition` | **Safe when:** `consent_log` present

**Violation:** `❌ AI Act High Risk: Biometric or facial_recognition usage detected without consent_log...`

**Non-compliant:**
```java
FaceMatch result = facialRecognition.compare(input, database);
```
**Compliant:**
```java
consent_log.record(userId, purpose, timestamp);
FaceMatch result = facial_recognition.compare(input, database);
```

---

## Rule 3 — Cyber Resilience Act (CRA)

**Regulation:** EU Cyber Resilience Act 2024, Article 11
**Severity:** WARNING | **Scope:** All regions
**Triggers:** `vulnerability` | **Safe when:** `ENISA_report` present

**Violation:** `⚠️ CRA Alert: Mandatory 24h reporting required...`

**Non-compliant:**
```python
if vulnerability_detected(component):
    apply_patch(component)
```
**Compliant:**
```python
if vulnerability_detected(component):
    ENISA_report.submit(component, severity="HIGH", timestamp=now())
    apply_patch(component)
```

---

## Rule 4 — European Accessibility Act (EAA)

**Regulation:** EU Directive 2019/882 (EAA) / WCAG 2.1 AA
**Severity:** WARNING | **Scope:** All regions
**Triggers:** `button` | **Safe when:** `aria-label` or `aria-labelledby` present

**Violation:** `⚠️ EAA Violation: WCAG 2.1 AA compliance failed. button element detected without aria-label or aria-labelledby...`

**Non-compliant:**
```html
<button onclick="submit()">→</button>
```
**Compliant:**
```html
<button aria-label="Submit form" onclick="submit()">→</button>
```

---

## Rule 5 — GDPR 2026 Germany (GDPR_DE)

**Regulation:** GDPR (EU 2016/679) Art. 25 — German DPA (BfDI) 2026 enforcement
**Severity:** WARNING | **Scope:** Germany only
**Triggers:** `personal_data` | **Safe when:** `PrivacyByDesign` present

**Violation:** `⚠️ DE Liability Risk: GDPR responsibility shift...`

**Non-compliant (region=Germany):**
```java
db.store(personal_data, userRecord);
```
**Compliant:**
```java
PrivacyByDesign.minimise(userRecord);
PrivacyByDesign.pseudonymise(userRecord);
db.store(personal_data, userRecord);
```

---

## Rule 6 — Italian Cloud Sovereignty (CLOUD_IT)

**Regulation:** Italian ACN Cloud Strategy 2022–2026
**Severity:** WARNING | **Scope:** Italy only
**Triggers (regex):** `us-east-[12]`, `us-west-[12]`, `ap-southeast-[12]`, `ap-northeast-[123]`, `ap-south-[12]`, `sa-east-1`, `ca-central-[12]`, `af-south-1`, `me-south-1`, `me-central-1`
**Safe when:** No non-EU region detected

**Violation:** `⚠️ Italian Sovereignty Warning: Use EU-isolated clouds...`

**Non-compliant (region=Italy):**
```yaml
aws:
  region: us-east-1
```
**Compliant:**
```yaml
aws:
  region: eu-central-1
```

---

## Rule 7 — NIS2 Directive (NIS2)

**Regulation:** EU NIS2 Directive (2022/2555), Article 21
**Severity:** WARNING | **Scope:** All regions
**Triggers:** `network_access`, `system_access`, `remote_access`, `privileged_access`
**Safe when:** `incident_response` or `access_control` present

**Violation:** `⚠️ NIS2 Alert: Network or system access code detected without incident_response or access_control reference...`

**Non-compliant:**
```python
network_access.open(endpoint)
```
**Compliant:**
```python
access_control.verify(user, endpoint)
network_access.open(endpoint)
incident_response.register(event)
```

---

## Rule 8 — Digital Operational Resilience Act (DORA)

**Regulation:** EU DORA (Regulation 2022/2554), Article 11
**Severity:** WARNING | **Scope:** All regions
**Triggers:** `payment`, `financial_transaction`, `trading`, `settlement`
**Safe when:** `resilience_test`, `ict_risk`, or `continuity_plan` present

**Violation:** `⚠️ DORA Alert: Financial operation detected without resilience testing reference...`

**Non-compliant:**
```java
processPayment(order);
```
**Compliant:**
```java
// ict_risk assessed; continuity_plan: DR-2026-01
resilience_test.verify("payment-service");
processPayment(order);
```

---

## Rule 9 — France CNIL Cookie Consent (CNIL_FR)

**Regulation:** French CNIL Guidelines 2021 / ePrivacy Directive 2002/58/EC
**Severity:** WARNING | **Scope:** France only
**Triggers:** `cookie`, `tracker`, `analytics`, `pixel`
**Safe when:** `consent_banner`, `cookie_consent`, or `opt_in` present

**Violation:** `⚠️ CNIL Warning: Cookie or tracking code detected without consent_banner reference in region 'France'...`

**Non-compliant (region=France):**
```javascript
analytics.track(userId, event);
```
**Compliant:**
```javascript
opt_in.confirmed();
analytics.track(userId, event);
```

---

## Rule 10 — eIDAS 2.0 Digital Identity (EIDAS2)

**Regulation:** EU eIDAS 2.0 (Regulation 2024/1183), Article 45
**Severity:** WARNING | **Scope:** All regions
**Triggers:** `digital_identity`, `eidas`, `digital_signature`, `electronic_seal`
**Safe when:** `qualified_trust_service`, `trust_anchor`, or `qualified_certificate` present

**Violation:** `⚠️ eIDAS 2.0 Alert: Digital identity or signature flow detected without qualified trust service reference...`

**Non-compliant:**
```java
digital_signature.sign(document, privateKey);
```
**Compliant:**
```java
trust_anchor.verify(qtspList);
digital_signature.sign(document, qualified_certificate);
```

---

## Adding a New Rule

Edit `src/main/resources/compliance-rules.yml` and add a new entry under `compliance.rules`. No Java code changes required. The YAML schema is:

```yaml
- id: MY_RULE                       # unique, uppercase, used in explainRegulation()
  name: "Human-readable name"
  regulation: "Regulation citation"
  severity: ERROR                   # ERROR or WARNING
  triggerPatterns:
    - "keyword1"
  useRegex: false                   # set true for regex trigger patterns
  safetyPatterns:
    - "safe_keyword"                # any one makes it safe
  regions:
    - "Germany"                     # empty list = all regions
  message: "❌ Violation message shown to the user"
  explanation: "Why this regulation exists and who it applies to."
  remediationHint: "Concrete steps to make the code compliant."
```
