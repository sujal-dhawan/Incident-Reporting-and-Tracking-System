package com.incidenttracker.model;

import java.time.LocalDateTime;
import java.util.Objects;

public class Incident {
    private int id;
    private String title;
    private String description;
    private Severity severity;
    private Status status;
    private String assignee; // optional
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Incident(int id, String title, String description, Severity severity,
                    Status status, String assignee,
                    LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.severity = severity;
        this.status = status;
        this.assignee = assignee;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public static Incident newIncident(int id, String title, String description,
                                       Severity severity, String assignee) {
        LocalDateTime now = LocalDateTime.now();
        return new Incident(id, title, description, severity, Status.OPEN, assignee, now, now);
    }

    // Getters & setters (only what we need)
    public int getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public Severity getSeverity() { return severity; }
    public Status getStatus() { return status; }
    public String getAssignee() { return assignee; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }

    public void setStatus(Status status) {
        this.status = status;
        this.updatedAt = LocalDateTime.now();
    }

    public void setSeverity(Severity severity) {
        this.severity = severity;
        this.updatedAt = LocalDateTime.now();
    }

    public void setAssignee(String assignee) {
        this.assignee = assignee;
        this.updatedAt = LocalDateTime.now();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Incident)) return false;
        Incident incident = (Incident) o;
        return id == incident.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
