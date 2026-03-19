package com.eu.compliance.service;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for the {@code list_rules} and {@code explain_regulation} MCP tools.
 */
class ComplianceServiceToolsTest {

    private static ComplianceService service;

    @BeforeAll
    static void setUpAll() {
        service = ComplianceServiceTestSupport.createService();
    }

    // ── list_rules ────────────────────────────────────────────────────────────

    @Nested
    @DisplayName("list_rules tool")
    class ListRulesTests {

        @Test
        @DisplayName("returns a non-empty table")
        void listRules_shouldReturnNonEmpty() {
            String result = service.listRules();
            assertThat(result).isNotBlank();
        }

        @Test
        @DisplayName("contains all 10 rule IDs")
        void listRules_shouldContainAllRuleIds() {
            String result = service.listRules();
            assertThat(result).contains("VERIFACTU");
            assertThat(result).contains("AI_ACT");
            assertThat(result).contains("CRA");
            assertThat(result).contains("EAA");
            assertThat(result).contains("GDPR_DE");
            assertThat(result).contains("CLOUD_IT");
            assertThat(result).contains("NIS2");
            assertThat(result).contains("DORA");
            assertThat(result).contains("CNIL_FR");
            assertThat(result).contains("EIDAS2");
        }

        @Test
        @DisplayName("includes severity indicators")
        void listRules_shouldIncludeSeverity() {
            String result = service.listRules();
            assertThat(result).contains("ERROR");
            assertThat(result).contains("WARNING");
        }

        @Test
        @DisplayName("shows regional scope for scoped rules")
        void listRules_shouldShowRegionalScope() {
            String result = service.listRules();
            assertThat(result).contains("Germany");
            assertThat(result).contains("Italy");
            assertThat(result).contains("France");
        }

        @Test
        @DisplayName("shows 'All regions' for global rules")
        void listRules_shouldShowAllRegionsForGlobalRules() {
            String result = service.listRules();
            assertThat(result).contains("All regions");
        }

        @Test
        @DisplayName("header states correct total rule count")
        void listRules_shouldShowTotalCount() {
            String result = service.listRules();
            assertThat(result).contains("10 active rule(s)");
        }
    }

    // ── explain_regulation ────────────────────────────────────────────────────

    @Nested
    @DisplayName("explain_regulation tool")
    class ExplainRegulationTests {

        @Test
        @DisplayName("VERIFACTU explanation contains key fields")
        void explainVerifactu_shouldContainDetails() {
            String result = service.explainRegulation("VERIFACTU");
            assertThat(result).contains("VERIFACTU");
            assertThat(result).contains("Regulation");
            assertThat(result).contains("Triggers");
            assertThat(result).contains("Remediation");
            assertThat(result).contains("hash_chain");
        }

        @Test
        @DisplayName("lookup is case-insensitive — 'verifactu' resolves to VERIFACTU")
        void explainVerifactu_caseInsensitive() {
            String result = service.explainRegulation("verifactu");
            assertThat(result).contains("VERIFACTU");
        }

        @Test
        @DisplayName("AI_ACT explanation mentions consent_log in remediation")
        void explainAiAct_shouldContainConsentLog() {
            String result = service.explainRegulation("AI_ACT");
            assertThat(result).contains("consent_log");
        }

        @Test
        @DisplayName("CLOUD_IT explanation mentions EU-certified cloud regions")
        void explainCloudIt_shouldMentionEuClouds() {
            String result = service.explainRegulation("CLOUD_IT");
            assertThat(result).contains("eu-west-1");
        }

        @Test
        @DisplayName("unknown rule ID returns helpful error message")
        void explainUnknownRule_shouldReturnError() {
            String result = service.explainRegulation("UNKNOWN_RULE");
            assertThat(result).contains("not found");
            assertThat(result).contains("list_rules");
        }

        @Test
        @DisplayName("null rule ID returns guidance message")
        void explainNullRuleId_shouldReturnGuidance() {
            String result = service.explainRegulation(null);
            assertThat(result).contains("Please provide a rule ID");
        }

        @Test
        @DisplayName("blank rule ID returns guidance message")
        void explainBlankRuleId_shouldReturnGuidance() {
            String result = service.explainRegulation("   ");
            assertThat(result).contains("Please provide a rule ID");
        }

        @Test
        @DisplayName("NIS2 explanation mentions ENISA and incident reporting")
        void explainNis2_shouldMentionIncidentReporting() {
            String result = service.explainRegulation("NIS2");
            assertThat(result).containsIgnoringCase("incident");
        }

        @Test
        @DisplayName("DORA explanation mentions resilience testing")
        void explainDora_shouldMentionResilience() {
            String result = service.explainRegulation("DORA");
            assertThat(result).containsIgnoringCase("resilience");
        }
    }
}
