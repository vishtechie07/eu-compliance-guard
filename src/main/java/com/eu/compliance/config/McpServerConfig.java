package com.eu.compliance.config;

import com.eu.compliance.service.ComplianceService;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Registers Spring AI MCP tool providers so the runtime discovers all @Tool-annotated
 * methods even when annotation scanning is insufficient on its own.
 */
@Configuration
public class McpServerConfig {

    @Bean
    public ToolCallbackProvider complianceTools(ComplianceService complianceService) {
        return MethodToolCallbackProvider.builder()
                .toolObjects(complianceService)
                .build();
    }
}
