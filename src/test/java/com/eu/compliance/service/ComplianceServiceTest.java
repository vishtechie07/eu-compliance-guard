package com.eu.compliance.service;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for the core 6 audit rules and edge cases in {@link ComplianceService}.
 * No Spring context is loaded — uses {@link ComplianceServiceTestSupport} to bootstrap.
 */
class ComplianceServiceTest {

    private static ComplianceService service;

    @BeforeAll
    static void setUpAll() {
        service = ComplianceServiceTestSupport.createService();
    }

    // ── Rule 1: Veri*Factu ────────────────────────────────────────────────────

    @Nested
    @DisplayName("Rule 1 — Spain Veri*Factu (VERIFACTU)")
    class VerifactuTests {

        @Test
        @DisplayName("invoice without hash_chain and qr_code triggers violation")
        void invoiceWithoutChainAndQr_shouldViolate() {
            String result = service.auditCode("create_invoice(order)", "Spain");
            assertThat(result).contains("Veri*Factu Violation");
        }

        @Test
        @DisplayName("Invoice (capital I) is matched case-insensitively")
        void invoiceMixedCase_shouldViolate() {
            String result = service.auditCode("processInvoice(order)", "EU");
            assertThat(result).contains("Veri*Factu Violation");
        }

        @Test
        @DisplayName("invoice with hash_chain (any safety pattern present) passes")
        void invoiceWithHashChainOnly_shouldPass() {
            String result = service.auditCode("invoice hash_chain", "Spain");
            assertThat(result).isEqualTo("✅ No violations detected.");
        }

        @Test
        @DisplayName("invoice with both hash_chain and qr_code passes")
        void invoiceWithBothFields_shouldPass() {
            String result = service.auditCode("invoice hash_chain qr_code", "Spain");
            assertThat(result).isEqualTo("✅ No violations detected.");
        }

        @Test
        @DisplayName("code without invoice keyword does not trigger rule")
        void noInvoice_shouldPass() {
            String result = service.auditCode("processOrder()", "Spain");
            assertThat(result).isEqualTo("✅ No violations detected.");
        }
    }

    // ── Rule 2: EU AI Act ─────────────────────────────────────────────────────

    @Nested
    @DisplayName("Rule 2 — EU AI Act (AI_ACT)")
    class AiActTests {

        @Test
        @DisplayName("biometric without consent_log triggers violation")
        void biometricWithoutConsent_shouldViolate() {
            String result = service.auditCode("biometric.scan(user)", "EU");
            assertThat(result).contains("AI Act High Risk");
        }

        @Test
        @DisplayName("BIOMETRIC (uppercase) is matched case-insensitively")
        void biometricUppercase_shouldViolate() {
            String result = service.auditCode("BIOMETRIC.scan(user)", "EU");
            assertThat(result).contains("AI Act High Risk");
        }

        @Test
        @DisplayName("facial_recognition without consent_log triggers violation")
        void facialRecognitionWithoutConsent_shouldViolate() {
            String result = service.auditCode("facial_recognition.verify(frame)", "EU");
            assertThat(result).contains("AI Act High Risk");
        }

        @Test
        @DisplayName("biometric with consent_log passes")
        void biometricWithConsent_shouldPass() {
            String result = service.auditCode("biometric.scan(user) consent_log.record()", "EU");
            assertThat(result).isEqualTo("✅ No violations detected.");
        }

        @Test
        @DisplayName("facial_recognition with CONSENT_LOG (uppercase) passes (case-insensitive safety)")
        void facialRecognitionWithUppercaseConsent_shouldPass() {
            String result = service.auditCode("facial_recognition.verify(frame) CONSENT_LOG.write()", "EU");
            assertThat(result).isEqualTo("✅ No violations detected.");
        }
    }

    // ── Rule 3: Cyber Resilience Act ─────────────────────────────────────────

    @Nested
    @DisplayName("Rule 3 — Cyber Resilience Act (CRA)")
    class CraTests {

        @Test
        @DisplayName("vulnerability without ENISA_report triggers alert")
        void vulnerabilityWithoutReport_shouldAlert() {
            String result = service.auditCode("if (vulnerability detected) { patch(); }", "EU");
            assertThat(result).contains("CRA Alert");
        }

        @Test
        @DisplayName("VULNERABILITY (uppercase) is matched case-insensitively")
        void vulnerabilityUppercase_shouldAlert() {
            String result = service.auditCode("VULNERABILITY detected", "EU");
            assertThat(result).contains("CRA Alert");
        }

        @Test
        @DisplayName("vulnerability with ENISA_report passes")
        void vulnerabilityWithReport_shouldPass() {
            String result = service.auditCode("vulnerability ENISA_report submitted", "EU");
            assertThat(result).isEqualTo("✅ No violations detected.");
        }

        @Test
        @DisplayName("code without vulnerability keyword does not trigger rule")
        void noVulnerability_shouldPass() {
            String result = service.auditCode("securePatch.apply()", "EU");
            assertThat(result).isEqualTo("✅ No violations detected.");
        }
    }

    // ── Rule 4: European Accessibility Act ───────────────────────────────────

    @Nested
    @DisplayName("Rule 4 — European Accessibility Act (EAA)")
    class EaaTests {

        @Test
        @DisplayName("button without aria-label triggers violation")
        void buttonWithoutAriaLabel_shouldViolate() {
            String result = service.auditCode("<button>Submit</button>", "EU");
            assertThat(result).contains("EAA Violation");
        }

        @Test
        @DisplayName("BUTTON (uppercase) is matched case-insensitively")
        void buttonUppercase_shouldViolate() {
            String result = service.auditCode("<BUTTON>Submit</BUTTON>", "EU");
            assertThat(result).contains("EAA Violation");
        }

        @Test
        @DisplayName("button with aria-label passes")
        void buttonWithAriaLabel_shouldPass() {
            String result = service.auditCode("<button aria-label=\"Submit form\">Submit</button>", "EU");
            assertThat(result).isEqualTo("✅ No violations detected.");
        }

        @Test
        @DisplayName("button with aria-labelledby (alternative safety pattern) passes")
        void buttonWithAriaLabelledBy_shouldPass() {
            String result = service.auditCode("<button aria-labelledby=\"heading\">→</button>", "EU");
            assertThat(result).isEqualTo("✅ No violations detected.");
        }
    }

    // ── Rule 5: GDPR 2026 (Germany) ──────────────────────────────────────────

    @Nested
    @DisplayName("Rule 5 — GDPR 2026 Germany (GDPR_DE)")
    class GdprGermanyTests {

        @Test
        @DisplayName("personal_data without PrivacyByDesign in Germany triggers liability warning")
        void personalDataWithoutPBD_Germany_shouldWarn() {
            String result = service.auditCode("store(personal_data, db)", "Germany");
            assertThat(result).contains("DE Liability Risk");
        }

        @Test
        @DisplayName("personal_data with PrivacyByDesign in Germany passes")
        void personalDataWithPBD_Germany_shouldPass() {
            String result = service.auditCode("store(personal_data, db) PrivacyByDesign.enforce()", "Germany");
            assertThat(result).isEqualTo("✅ No violations detected.");
        }

        @Test
        @DisplayName("personal_data without PrivacyByDesign in non-Germany region does not trigger")
        void personalDataWithoutPBD_NonGermany_shouldPass() {
            String result = service.auditCode("store(personal_data, db)", "France");
            assertThat(result).doesNotContain("DE Liability Risk");
        }

        @Test
        @DisplayName("region check is case-insensitive — 'germany' triggers the rule")
        void regionCaseInsensitive_shouldViolate() {
            String result = service.auditCode("store(personal_data, db)", "germany");
            assertThat(result).contains("DE Liability Risk");
        }

        @Test
        @DisplayName("PRIVACYBYDESIGN (uppercase) is recognised as a safety pattern")
        void privacyByDesignUppercase_shouldPass() {
            String result = service.auditCode("store(personal_data, db) PRIVACYBYDESIGN", "Germany");
            assertThat(result).isEqualTo("✅ No violations detected.");
        }
    }

    // ── Rule 6: Italy Cloud Sovereignty ──────────────────────────────────────

    @Nested
    @DisplayName("Rule 6 — Italian Cloud Sovereignty (CLOUD_IT)")
    class ItalyCloudTests {

        @Test
        @DisplayName("us-east-1 in Italy triggers sovereignty warning")
        void usEast1InItaly_shouldWarn() {
            String result = service.auditCode("region: us-east-1", "Italy");
            assertThat(result).contains("Italian Sovereignty Warning");
        }

        @Test
        @DisplayName("us-east-2 (regex variant) in Italy triggers sovereignty warning")
        void usEast2InItaly_shouldWarn() {
            String result = service.auditCode("endpoint: https://s3.us-east-2.amazonaws.com/bucket", "Italy");
            assertThat(result).contains("Italian Sovereignty Warning");
        }

        @Test
        @DisplayName("ap-southeast-1 (Asia Pacific) in Italy triggers sovereignty warning")
        void apSoutheastInItaly_shouldWarn() {
            String result = service.auditCode("region=ap-southeast-1", "Italy");
            assertThat(result).contains("Italian Sovereignty Warning");
        }

        @Test
        @DisplayName("eu-west-1 (EU region) in Italy passes")
        void euWest1InItaly_shouldPass() {
            String result = service.auditCode("endpoint: https://s3.eu-west-1.amazonaws.com/bucket", "Italy");
            assertThat(result).isEqualTo("✅ No violations detected.");
        }

        @Test
        @DisplayName("us-east-1 in non-Italy region does not trigger the rule")
        void usEast1InNonItaly_shouldPass() {
            String result = service.auditCode("endpoint: https://s3.us-east-1.amazonaws.com/bucket", "Spain");
            assertThat(result).doesNotContain("Italian Sovereignty Warning");
        }

        @Test
        @DisplayName("region check is case-insensitive — 'italy' triggers the rule")
        void regionCaseInsensitiveItaly_shouldWarn() {
            String result = service.auditCode("region: us-east-1", "italy");
            assertThat(result).contains("Italian Sovereignty Warning");
        }
    }

    // ── Multi-violation ───────────────────────────────────────────────────────

    @Nested
    @DisplayName("Multi-violation reporting")
    class MultiViolationTests {

        @Test
        @DisplayName("snippet with two violations returns both in one response")
        void twoViolations_shouldReturnBoth() {
            // Triggers Veri*Factu AND AI Act
            String result = service.auditCode("create_invoice(order); biometric.scan(user)", "EU");
            assertThat(result).contains("Veri*Factu Violation");
            assertThat(result).contains("AI Act High Risk");
        }

        @Test
        @DisplayName("snippet with three violations returns all three")
        void threeViolations_shouldReturnAll() {
            // Triggers AI Act + CRA + EAA
            String result = service.auditCode("biometric.scan(user); vulnerability found; <button>X</button>", "EU");
            assertThat(result).contains("AI Act High Risk");
            assertThat(result).contains("CRA Alert");
            assertThat(result).contains("EAA Violation");
        }
    }

    // ── Edge cases ────────────────────────────────────────────────────────────

    @Nested
    @DisplayName("Edge cases and security guards")
    class EdgeCaseTests {

        @Test
        @DisplayName("null region is handled gracefully")
        void nullRegion_shouldNotThrow() {
            String result = service.auditCode("create_invoice(order)", null);
            assertThat(result).contains("Veri*Factu Violation");
        }

        @Test
        @DisplayName("blank code snippet returns skip message")
        void blankSnippet_shouldSkip() {
            String result = service.auditCode("   ", "EU");
            assertThat(result).startsWith("⚠️ Audit skipped: no code snippet provided.");
        }

        @Test
        @DisplayName("null code snippet returns skip message")
        void nullSnippet_shouldSkip() {
            String result = service.auditCode(null, "EU");
            assertThat(result).startsWith("⚠️ Audit skipped: no code snippet provided.");
        }

        @Test
        @DisplayName("code snippet exceeding max length is rejected")
        void oversizedSnippet_shouldBeRejected() {
            String huge = "x".repeat(50_001);
            String result = service.auditCode(huge, "EU");
            assertThat(result).contains("exceeds the maximum allowed length");
        }

        @Test
        @DisplayName("snippet at exactly max length is accepted")
        void snippetAtMaxLength_shouldBeAccepted() {
            String atLimit = "x".repeat(50_000);
            String result = service.auditCode(atLimit, "EU");
            assertThat(result).isEqualTo("✅ No violations detected.");
        }

        @Test
        @DisplayName("clean code with no violations returns clear result")
        void cleanCode_shouldPass() {
            String result = service.auditCode("public class HelloWorld { void run() {} }", "EU");
            assertThat(result).isEqualTo("✅ No violations detected.");
        }
    }
}
