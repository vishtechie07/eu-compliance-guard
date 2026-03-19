package com.eu.compliance.config;

import com.eu.compliance.model.ComplianceRule;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.ArrayList;
import java.util.List;

/**
 * Binds the {@code compliance.*} namespace from {@code compliance-rules.yml}
 * and {@code application.properties} into strongly-typed Spring beans.
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "compliance")
public class ComplianceRulesConfig {

    /** Audit runtime settings (input limits, file logging path). */
    private AuditConfig audit = new AuditConfig();

    /** Ordered list of compliance rules loaded from compliance-rules.yml. */
    private List<ComplianceRule> rules = new ArrayList<>();

    @Data
    public static class AuditConfig {

        /**
         * Maximum number of characters accepted in a single code snippet.
         * Requests exceeding this are rejected to prevent memory abuse.
         * Configurable via {@code COMPLIANCE_MAX_SNIPPET_LENGTH} environment variable.
         */
        private int maxSnippetLength = 50_000;

        /**
         * Absolute path to the rolling audit log file.
         * Configurable via {@code COMPLIANCE_LOG_PATH} environment variable.
         */
        private String logPath = System.getProperty("user.home") + "/.eu-compliance-guard/audit.log";
    }
}
