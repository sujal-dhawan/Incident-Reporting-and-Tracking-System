package com.incidenttracker.repo;

import com.incidenttracker.model.Incident;
import com.incidenttracker.model.Severity;
import com.incidenttracker.model.Status;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

public interface IncidentRepository {
    int nextId() throws IOException;
    Incident save(Incident incident) throws IOException;
    Optional<Incident> findById(int id) throws IOException;
    List<Incident> findAll() throws IOException;
    Incident update(Incident incident) throws IOException;
    List<Incident> filterBySeverity(Severity severity) throws IOException;
    List<Incident> filterByStatus(Status status) throws IOException;

    // Export (filtered or all) to CSV path
    void exportToCsv(List<Incident> incidents, String outPath) throws IOException;
}
