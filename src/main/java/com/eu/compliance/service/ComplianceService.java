package com.eu.compliance.service;

import com.eu.compliance.config.ComplianceRulesConfig;
import com.eu.compliance.model.ComplianceRule;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;
import java.util.stream.Collectors;

/**
 * MCP tool service that audits code snippets for EU regulatory compliance violations.
 *
 * <p>Rules are loaded from {@code compliance-rules.yml} and evaluated against every
 * audit request. All 10 violations found are reported (not just the first).
 * Keyword matching is case-insensitive. Cloud-region detection uses precompiled regex.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ComplianceService {

    private static final String RESULT_OK = "✅ No violations detected.";
    private static final String AUDIT_SKIPPED_BLANK = "⚠️ Audit skipped: no code snippet provided.";
    private static final String AUDIT_SKIPPED_TOO_LONG =
            "⚠️ Audit skipped: code snippet exceeds the maximum allowed length (%d characters). " +
            "Reduce input size and retry.";

    private final ComplianceRulesConfig rulesConfig;

    /** Precompiled regex patterns keyed by rule ID (only for rules with useRegex=true). */
    private final Map<String, List<Pattern>> compiledPatterns = new HashMap<>();

    @PostConstruct
    void init() {
        for (ComplianceRule rule : rulesConfig.getRules()) {
            if (!rule.isUseRegex()) continue;
            List<Pattern> patterns = rule.getTriggerPatterns().stream()
                    .map(p -> {
                        try {
                            return Pattern.compile(p, Pattern.CASE_INSENSITIVE);
                        } catch (PatternSyntaxException e) {
                            log.error("Invalid regex pattern '{}' in rule '{}': {}", p, rule.getId(), e.getMessage());
                            return null;
                        }
                    })
                    .filter(Objects::nonNull)
                    .collect(Collectors.toList());
            compiledPatterns.put(rule.getId(), patterns);
            log.info("Rule '{}' initialised with {} compiled regex pattern(s)", rule.getId(), patterns.size());
        }
        log.info("ComplianceService ready — {} rule(s) loaded", rulesConfig.getRules().size());
    }

    /**
     * Audits a code snippet for EU regulatory compliance violations.
     * All matching violations are returned; a clean result is returned only when none are found.
     *
     * @param codeSnippet the raw source code or configuration fragment to audit
     * @param region      the EU member state context (e.g. "Germany", "Italy", "Spain", "EU")
     * @return all compliance findings separated by blank lines, or a clear result
     */
    @Tool(name = "audit_code",
          description = "Audits a code snippet for EU regulatory compliance violations (2026). " +
                        "Returns ALL violations found across 10 regulations: Veri*Factu, EU AI Act, " +
                        "Cyber Resilience Act, European Accessibility Act, GDPR 2026 (Germany), " +
                        "Italian Cloud Sovereignty, NIS2, DORA, CNIL France, and eIDAS 2.0.")
    public String auditCode(
            @ToolParam(description = "The source code or configuration snippet to be audited") String codeSnippet,
            @ToolParam(description = "EU member state or region, e.g. 'Germany', 'Italy', 'Spain', 'France', 'EU'") String region
    ) {
        if (codeSnippet == null || codeSnippet.isBlank()) {
            return AUDIT_SKIPPED_BLANK;
        }

        int maxLength = rulesConfig.getAudit().getMaxSnippetLength();
        if (codeSnippet.length() > maxLength) {
            log.warn("Audit rejected: snippet length {} exceeds max {}", codeSnippet.length(), maxLength);
            return String.format(AUDIT_SKIPPED_TOO_LONG, maxLength);
        }

        String normalizedRegion = region != null ? region.trim() : "";
        String lowerSnippet = codeSnippet.toLowerCase();

        List<String> violations = new ArrayList<>();
        for (ComplianceRule rule : rulesConfig.getRules()) {
            if (!appliesToRegion(rule, normalizedRegion)) continue;
            if (!isTriggered(rule, codeSnippet, lowerSnippet)) continue;
            if (isSafe(rule, lowerSnippet)) continue;
            violations.add(rule.getMessage());
        }

        if (violations.isEmpty()) {
            log.info("Audit CLEAN for region='{}', {} rule(s) checked", normalizedRegion, rulesConfig.getRules().size());
            return RESULT_OK;
        }

        log.info("Audit found {} violation(s) for region='{}'", violations.size(), normalizedRegion);
        return String.join("\n\n", violations);
    }

    /**
     * Lists all active compliance rules with their ID, regulation, severity, and scope.
     *
     * @return a formatted table of all loaded rules
     */
    @Tool(name = "list_rules",
          description = "Lists all active EU compliance rules with their IDs, regulations, severity, " +
                        "and regional scope. Use this to discover which regulations are checked " +
                        "before calling audit_code.")
    public String listRules() {
        int ruleCount = rulesConfig.getRules().size();
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("EU Compliance Guard — %d active rule(s):%n%n", ruleCount));
        sb.append(String.format("%-12s | %-44s | %-7s | %s%n", "ID", "REGULATION", "SEVER.", "SCOPE"));
        sb.append("-".repeat(90)).append(System.lineSeparator());

        for (ComplianceRule rule : rulesConfig.getRules()) {
            String scope = rule.getRegions().isEmpty() ? "All regions" : String.join(", ", rule.getRegions());
            String regulation = truncate(rule.getRegulation(), 44);
            sb.append(String.format("%-12s | %-44s | %-7s | %s%n",
                    rule.getId(), regulation, rule.getSeverity(), scope));
        }
        return sb.toString().trim();
    }

    /**
     * Returns a detailed explanation of a specific compliance rule.
     *
     * @param ruleId the rule identifier (e.g. "VERIFACTU", "AI_ACT", "NIS2")
     * @return full rule details including regulation citation, triggers, safety patterns, explanation, and remediation
     */
    @Tool(name = "explain_regulation",
          description = "Returns a detailed explanation of a specific EU compliance rule: its regulation " +
                        "citation, what triggers it, how to make code safe, and remediation steps. " +
                        "Use list_rules first to discover valid rule IDs.")
    public String explainRegulation(
            @ToolParam(description = "Rule ID to explain, e.g. 'VERIFACTU', 'AI_ACT', 'NIS2', 'DORA'") String ruleId
    ) {
        if (ruleId == null || ruleId.isBlank()) {
            return "⚠️ Please provide a rule ID. Use list_rules to see all available IDs.";
        }

        return rulesConfig.getRules().stream()
                .filter(r -> r.getId().equalsIgnoreCase(ruleId.trim()))
                .findFirst()
                .map(this::formatRuleExplanation)
                .orElseGet(() -> String.format(
                        "❓ Rule '%s' not found. Use list_rules to see all valid rule IDs.", ruleId));
    }

    // ── Private helpers ───────────────────────────────────────────────────────

    private boolean appliesToRegion(ComplianceRule rule, String region) {
        return rule.getRegions().isEmpty() ||
               rule.getRegions().stream().anyMatch(r -> r.equalsIgnoreCase(region));
    }

    private boolean isTriggered(ComplianceRule rule, String snippet, String lowerSnippet) {
        if (rule.isUseRegex()) {
            List<Pattern> patterns = compiledPatterns.getOrDefault(rule.getId(), List.of());
            return patterns.stream().anyMatch(p -> p.matcher(snippet).find());
        }
        return rule.getTriggerPatterns().stream()
                   .anyMatch(kw -> lowerSnippet.contains(kw.toLowerCase()));
    }

    private boolean isSafe(ComplianceRule rule, String lowerSnippet) {
        return !rule.getSafetyPatterns().isEmpty() &&
               rule.getSafetyPatterns().stream()
                   .anyMatch(kw -> lowerSnippet.contains(kw.toLowerCase()));
    }

    private String formatRuleExplanation(ComplianceRule rule) {
        String triggers = rule.isUseRegex()
                ? rule.getTriggerPatterns().stream().collect(Collectors.joining(", ")) + " (regex)"
                : rule.getTriggerPatterns().stream().collect(Collectors.joining(", "));
        String safety = rule.getSafetyPatterns().isEmpty()
                ? "None (always flagged when triggered)"
                : rule.getSafetyPatterns().stream().collect(Collectors.joining(", ")) + " (any one)";
        String scope = rule.getRegions().isEmpty() ? "All EU regions" : String.join(", ", rule.getRegions());

        return String.format(
                "=== %s: %s ===%n" +
                "Regulation : %s%n" +
                "Severity   : %s%n" +
                "Scope      : %s%n" +
                "Triggers   : %s%n" +
                "Safe when  : %s%n%n" +
                "Explanation:%n%s%n%n" +
                "Remediation:%n%s",
                rule.getId(), rule.getName(),
                rule.getRegulation(),
                rule.getSeverity(),
                scope,
                triggers,
                safety,
                rule.getExplanation(),
                rule.getRemediationHint()
        );
    }

    private String truncate(String text, int maxLen) {
        if (text == null) return "";
        return text.length() <= maxLen ? text : text.substring(0, maxLen - 1) + "…";
    }
}
