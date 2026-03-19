package com.eu.compliance.service;

import com.eu.compliance.config.ComplianceRulesConfig;
import org.springframework.boot.context.properties.bind.Binder;
import org.springframework.boot.context.properties.source.MapConfigurationPropertySource;
import org.springframework.beans.factory.config.YamlPropertiesFactoryBean;
import org.springframework.core.io.ClassPathResource;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Properties;

/**
 * Test helper that loads {@code compliance-rules.yml} from the classpath and instantiates
 * a fully configured {@link ComplianceService} without starting a Spring context.
 *
 * <p>Using Spring's {@link Binder} with {@link MapConfigurationPropertySource} ensures the
 * same relaxed binding logic applies in tests as in production.
 */
final class ComplianceServiceTestSupport {

    private ComplianceServiceTestSupport() {}

    /**
     * Creates a {@link ComplianceService} backed by the real {@code compliance-rules.yml}.
     * {@link jakarta.annotation.PostConstruct} is triggered manually so regex patterns
     * are precompiled exactly as they would be in production.
     */
    static ComplianceService createService() {
        YamlPropertiesFactoryBean factory = new YamlPropertiesFactoryBean();
        factory.setResources(new ClassPathResource("compliance-rules.yml"));
        Properties props = Objects.requireNonNull(factory.getObject(),
                "compliance-rules.yml must be on the test classpath");

        Map<String, Object> propMap = new LinkedHashMap<>();
        props.forEach((k, v) -> propMap.put(k.toString(), v));

        ComplianceRulesConfig config = new Binder(new MapConfigurationPropertySource(propMap))
                .bind("compliance", ComplianceRulesConfig.class)
                .get();

        ComplianceService service = new ComplianceService(config);
        service.init();
        return service;
    }
}
