package com.incidenttracker.model;

public enum Severity {
    LOW, MEDIUM, HIGH, CRITICAL;

    public static Severity from(String s) {
        return Severity.valueOf(s.trim().toUpperCase());
    }
}
