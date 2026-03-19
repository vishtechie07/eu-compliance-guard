package com.eu.compliance.service;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for the four extended EU compliance rules:
 * NIS2 Directive, DORA, France CNIL, and eIDAS 2.0.
 */
class ComplianceServiceExtendedRulesTest {

    private static ComplianceService service;

    @BeforeAll
    static void setUpAll() {
        service = ComplianceServiceTestSupport.createService();
    }

    // ── Rule 7: NIS2 ─────────────────────────────────────────────────────────

    @Nested
    @DisplayName("Rule 7 — NIS2 Directive (NIS2)")
    class Nis2Tests {

        @Test
        @DisplayName("network_access without incident_response triggers NIS2 alert")
        void networkAccessWithoutIncidentResponse_shouldAlert() {
            String result = service.auditCode("network_access.open(endpoint)", "EU");
            assertThat(result).contains("NIS2 Alert");
        }

        @Test
        @DisplayName("system_access without access_control triggers NIS2 alert")
        void systemAccessWithoutControl_shouldAlert() {
            String result = service.auditCode("system_access.grant(user)", "EU");
            assertThat(result).contains("NIS2 Alert");
        }

        @Test
        @DisplayName("remote_access is matched case-insensitively")
        void remoteAccessUppercase_shouldAlert() {
            String result = service.auditCode("REMOTE_ACCESS.connect(host)", "EU");
            assertThat(result).contains("NIS2 Alert");
        }

        @Test
        @DisplayName("privileged_access without controls triggers NIS2 alert")
        void privilegedAccess_shouldAlert() {
            String result = service.auditCode("privileged_access.elevate()", "EU");
            assertThat(result).contains("NIS2 Alert");
        }

        @Test
        @DisplayName("network_access with incident_response passes")
        void networkAccessWithIncidentResponse_shouldPass() {
            String result = service.auditCode("network_access.open(endpoint) incident_response.register()", "EU");
            assertThat(result).doesNotContain("NIS2 Alert");
        }

        @Test
        @DisplayName("system_access with access_control passes")
        void systemAccessWithControl_shouldPass() {
            String result = service.auditCode("system_access.grant(user) access_control.verify()", "EU");
            assertThat(result).doesNotContain("NIS2 Alert");
        }

        @Test
        @DisplayName("NIS2 applies to all regions (no region filter)")
        void nis2AppliesToAllRegions() {
            String result = service.auditCode("network_access.open()", "Spain");
            assertThat(result).contains("NIS2 Alert");
        }
    }

    // ── Rule 8: DORA ─────────────────────────────────────────────────────────

    @Nested
    @DisplayName("Rule 8 — DORA Digital Operational Resilience (DORA)")
    class DoraTests {

        @Test
        @DisplayName("payment without resilience_test triggers DORA alert")
        void paymentWithoutResilienceTest_shouldAlert() {
            String result = service.auditCode("processPayment(order)", "EU");
            assertThat(result).contains("DORA Alert");
        }

        @Test
        @DisplayName("financial_transaction without ict_risk triggers DORA alert")
        void financialTransactionWithoutIctRisk_shouldAlert() {
            String result = service.auditCode("financial_transaction.submit(transfer)", "EU");
            assertThat(result).contains("DORA Alert");
        }

        @Test
        @DisplayName("TRADING (uppercase) is matched case-insensitively")
        void tradingUppercase_shouldAlert() {
            String result = service.auditCode("TRADING.execute(order)", "EU");
            assertThat(result).contains("DORA Alert");
        }

        @Test
        @DisplayName("settlement without continuity_plan triggers DORA alert")
        void settlementWithoutContinuity_shouldAlert() {
            String result = service.auditCode("settlement.process(batch)", "EU");
            assertThat(result).contains("DORA Alert");
        }

        @Test
        @DisplayName("payment with resilience_test passes")
        void paymentWithResilienceTest_shouldPass() {
            String result = service.auditCode("processPayment(order) resilience_test.coverage=100%", "EU");
            assertThat(result).doesNotContain("DORA Alert");
        }

        @Test
        @DisplayName("financial_transaction with ict_risk passes")
        void financialTransactionWithIctRisk_shouldPass() {
            String result = service.auditCode("financial_transaction.submit(transfer) ict_risk.assessed()", "EU");
            assertThat(result).doesNotContain("DORA Alert");
        }

        @Test
        @DisplayName("trading with continuity_plan passes")
        void tradingWithContinuityPlan_shouldPass() {
            String result = service.auditCode("trading.execute(order) continuity_plan.ref=DR-2026-01", "EU");
            assertThat(result).doesNotContain("DORA Alert");
        }
    }

    // ── Rule 9: France CNIL ───────────────────────────────────────────────────

    @Nested
    @DisplayName("Rule 9 — France CNIL Cookie Consent (CNIL_FR)")
    class CnilTests {

        @Test
        @DisplayName("cookie without consent_banner in France triggers CNIL warning")
        void cookieWithoutConsent_France_shouldWarn() {
            String result = service.auditCode("document.cookie = 'session=abc'", "France");
            assertThat(result).contains("CNIL Warning");
        }

        @Test
        @DisplayName("analytics without opt_in in France triggers CNIL warning")
        void analyticsWithoutOptIn_France_shouldWarn() {
            String result = service.auditCode("analytics.track(userId, event)", "France");
            assertThat(result).contains("CNIL Warning");
        }

        @Test
        @DisplayName("TRACKER (uppercase) in France is matched case-insensitively")
        void trackerUppercase_France_shouldWarn() {
            String result = service.auditCode("TRACKER.init(apiKey)", "France");
            assertThat(result).contains("CNIL Warning");
        }

        @Test
        @DisplayName("pixel in France without consent_banner triggers warning")
        void pixel_France_shouldWarn() {
            String result = service.auditCode("pixel.fire(fbq, 'PageView')", "France");
            assertThat(result).contains("CNIL Warning");
        }

        @Test
        @DisplayName("cookie with consent_banner in France passes")
        void cookieWithConsentBanner_France_shouldPass() {
            String result = service.auditCode("consent_banner.shown(); document.cookie = 'session=abc'", "France");
            assertThat(result).doesNotContain("CNIL Warning");
        }

        @Test
        @DisplayName("analytics with opt_in in France passes")
        void analyticsWithOptIn_France_shouldPass() {
            String result = service.auditCode("opt_in.confirmed(); analytics.track(userId, event)", "France");
            assertThat(result).doesNotContain("CNIL Warning");
        }

        @Test
        @DisplayName("cookie in non-France region does not trigger CNIL rule")
        void cookieInNonFrance_shouldPass() {
            String result = service.auditCode("document.cookie = 'session=abc'", "Germany");
            assertThat(result).doesNotContain("CNIL Warning");
        }

        @Test
        @DisplayName("region 'france' (lowercase) triggers the rule (case-insensitive region matching)")
        void regionLowercaseFrance_shouldWarn() {
            String result = service.auditCode("analytics.track(user)", "france");
            assertThat(result).contains("CNIL Warning");
        }
    }

    // ── Rule 10: eIDAS 2.0 ───────────────────────────────────────────────────

    @Nested
    @DisplayName("Rule 10 — eIDAS 2.0 Digital Identity (EIDAS2)")
    class EidasTests {

        @Test
        @DisplayName("digital_identity without qualified_trust_service triggers eIDAS alert")
        void digitalIdentityWithoutTrustService_shouldAlert() {
            String result = service.auditCode("digital_identity.authenticate(user)", "EU");
            assertThat(result).contains("eIDAS 2.0 Alert");
        }

        @Test
        @DisplayName("digital_signature without trust_anchor triggers eIDAS alert")
        void digitalSignatureWithoutTrustAnchor_shouldAlert() {
            String result = service.auditCode("digital_signature.sign(document)", "EU");
            assertThat(result).contains("eIDAS 2.0 Alert");
        }

        @Test
        @DisplayName("EIDAS keyword is matched case-insensitively")
        void eidasKeywordUppercase_shouldAlert() {
            String result = service.auditCode("EIDAS.wallet.bind()", "EU");
            assertThat(result).contains("eIDAS 2.0 Alert");
        }

        @Test
        @DisplayName("electronic_seal without qualified_certificate triggers alert")
        void electronicSealWithoutCert_shouldAlert() {
            String result = service.auditCode("electronic_seal.apply(document)", "EU");
            assertThat(result).contains("eIDAS 2.0 Alert");
        }

        @Test
        @DisplayName("digital_identity with qualified_trust_service passes")
        void digitalIdentityWithTrustService_shouldPass() {
            String result = service.auditCode("qualified_trust_service.authenticate(digital_identity)", "EU");
            assertThat(result).doesNotContain("eIDAS 2.0 Alert");
        }

        @Test
        @DisplayName("digital_signature with trust_anchor passes")
        void digitalSignatureWithTrustAnchor_shouldPass() {
            String result = service.auditCode("trust_anchor.verify(); digital_signature.sign(doc)", "EU");
            assertThat(result).doesNotContain("eIDAS 2.0 Alert");
        }

        @Test
        @DisplayName("eIDAS rule applies to all regions")
        void eidasAppliesToAllRegions() {
            String result = service.auditCode("digital_identity.verify(user)", "Italy");
            assertThat(result).contains("eIDAS 2.0 Alert");
        }
    }
}
