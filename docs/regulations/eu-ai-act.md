# EU AI Act — Deep Dive

**Rule ID:** `AI_ACT`
**Official Name:** Regulation (EU) 2024/1689 on Artificial Intelligence
**Relevant Articles:** Article 6 (Classification), Article 9 (Risk Management), Annex III (High-Risk List)
**Enforcement Authority:** National market surveillance authorities; coordinated by EU AI Office

---

## What Is the EU AI Act?

The EU AI Act (Regulation 2024/1689) is the world's first comprehensive legal framework for artificial intelligence. It applies a **risk-based approach**: the higher the risk posed by an AI system, the stricter the obligations.

It entered into force on 1 August 2024, with a phased application timeline:

| Date | What Applies |
|------|-------------|
| 2 February 2025 | Prohibited AI practices banned (Article 5) |
| 2 August 2025 | General-purpose AI model rules (Article 51-56) |
| 2 August 2026 | **Full application including high-risk AI systems** |
| 2 August 2027 | High-risk AI in Annex I products (machinery, medical) |

---

## Risk Tiers

```
┌─────────────────────────────────────────┐
│  UNACCEPTABLE RISK — Prohibited         │  Social scoring, real-time remote
│  (Article 5)                            │  biometric surveillance in public
├─────────────────────────────────────────┤
│  HIGH RISK — Strict Obligations         │  Biometric ID, critical infra,
│  (Articles 8–15, Annex III)             │  employment, education, law enforcement
├─────────────────────────────────────────┤
│  LIMITED RISK — Transparency Only       │  Chatbots, deepfakes, emotion recognition
│  (Articles 50, 52)                      │
├─────────────────────────────────────────┤
│  MINIMAL RISK — No Obligation           │  Spam filters, AI games, recommendations
└─────────────────────────────────────────┘
```

---

## High-Risk AI: Biometrics and Facial Recognition

Biometric identification and facial recognition systems fall under **Annex III, Category 1** — among the highest-risk classifications. This includes:

- Remote biometric identification systems (face, gait, voice)
- Biometric categorisation systems inferring sensitive attributes
- Emotion recognition systems in workplace or education contexts

### Article 9 — Risk Management System

Providers of high-risk AI must maintain a **continuous risk management system** throughout the lifecycle. For biometric systems, Article 9 specifically requires:

1. **Risk identification and analysis** — document all foreseeable risks of misidentification and discrimination
2. **Risk mitigation** — implement measures to address identified risks
3. **Testing** — validate the system against the identified risks before deployment
4. **Consent documentation** — record the legal basis for each processing operation

### What Counts as a Consent Log?

Article 9 does not prescribe a specific format, but a compliant `consent_log` entry for biometric processing should contain:

| Field | Description |
|-------|-------------|
| `subject_id` | Pseudonymised identifier of the data subject |
| `purpose` | Specific purpose of the biometric processing |
| `legal_basis` | Article 6(1) GDPR basis (consent, legitimate interest, etc.) |
| `timestamp` | ISO 8601 datetime of consent capture |
| `consent_version` | Version of the consent notice shown |
| `withdrawal_mechanism` | How the subject can withdraw consent |

**Compliant Java example:**
```java
ConsentLogEntry entry = ConsentLogEntry.builder()
    .subjectId(pseudonymise(userId))
    .purpose("Employee time-and-attendance biometric verification")
    .legalBasis(LegalBasis.EXPLICIT_CONSENT_GDPR_9_2_A)
    .timestamp(Instant.now())
    .consentVersion("v2.1-2026-01")
    .withdrawalMechanism("hr-portal/withdraw-biometric-consent")
    .build();
consent_log.record(entry);

FaceMatch result = facial_recognition.verify(frame, employeeDatabase);
```

---

## What This Tool Checks

The `AI_ACT` rule flags code containing `biometric` or `facial_recognition` (case-insensitive) without also containing `consent_log`. This catches the most common omission: biometric pipeline code that processes data before or without recording the legal basis.

---

## Penalties

Violations of high-risk AI obligations:
- **Providers:** Up to **€15,000,000** or **3% of global annual turnover** (whichever is higher)
- **Prohibited AI:** Up to **€35,000,000** or **7% of global annual turnover**

---

## Official Resources

- [EU AI Act full text (EUR-Lex)](https://eur-lex.europa.eu/legal-content/EN/TXT/?uri=CELEX:32024R1689)
- [EU AI Office](https://digital-strategy.ec.europa.eu/en/policies/ai-office)
- [High-Risk AI System list (Annex III)](https://eur-lex.europa.eu/legal-content/EN/TXT/?uri=CELEX:32024R1689#anx_III)
- [EDPB Guidelines on Biometric Data](https://www.edpb.europa.eu/our-work-tools/documents/public-consultations/2022/guidelines-32019-biometric-data_en)
