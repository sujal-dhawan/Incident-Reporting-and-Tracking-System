package com.incidenttracker.model;

public enum Status {
    OPEN, IN_PROGRESS, RESOLVED;

    public static Status from(String s) {
        return Status.valueOf(s.trim().toUpperCase().replace(' ', '_'));
    }
}
