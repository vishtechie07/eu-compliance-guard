package com.eu.compliance.model;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a single EU compliance rule loaded from compliance-rules.yml.
 *
 * <p>Evaluation logic:
 * <ol>
 *   <li>If {@code regions} is non-empty, the rule is skipped unless the audit region matches.</li>
 *   <li>If any {@code triggerPatterns} match (keyword or regex), evaluation proceeds.</li>
 *   <li>If any {@code safetyPatterns} match, no violation is raised.</li>
 *   <li>Otherwise, a violation is recorded with the {@code message}.</li>
 * </ol>
 */
@Data
public class ComplianceRule {

    /** Unique identifier used in tool responses and explainRegulation() lookups. */
    private String id;

    /** Human-readable rule name. */
    private String name;

    /** Full regulation citation (e.g. "EU AI Act (Regulation 2024/1689), Article 9"). */
    private String regulation;

    /** Violation severity. */
    private Severity severity;

    /**
     * Patterns that trigger rule evaluation when any one matches.
     * Interpreted as plain substrings unless {@code useRegex} is {@code true}.
     */
    private List<String> triggerPatterns = new ArrayList<>();

    /** When {@code true}, {@code triggerPatterns} are compiled as regular expressions. */
    private boolean useRegex;

    /**
     * Patterns that, when any one is found, mark the snippet as safe for this rule.
     * Always evaluated as case-insensitive plain substrings.
     */
    private List<String> safetyPatterns = new ArrayList<>();

    /**
     * Restricts the rule to specific EU member states.
     * An empty list means the rule applies across all regions.
     */
    private List<String> regions = new ArrayList<>();

    /** Short violation message returned directly to the Cursor user. */
    private String message;

    /** Plain-language explanation of the underlying regulation. */
    private String explanation;

    /** Concrete remediation steps to fix the violation. */
    private String remediationHint;
}
