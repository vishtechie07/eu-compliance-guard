package com.eu.compliance.model;

public enum Severity {
    ERROR("❌"),
    WARNING("⚠️");

    private final String icon;

    Severity(String icon) {
        this.icon = icon;
    }

    public String getIcon() {
        return icon;
    }
}
