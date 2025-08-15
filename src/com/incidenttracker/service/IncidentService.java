package com.incidenttracker.service;

import com.incidenttracker.model.Incident;
import com.incidenttracker.model.Severity;
import com.incidenttracker.model.Status;
import com.incidenttracker.repo.IncidentRepository;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

public class IncidentService {
    private final IncidentRepository repo;

    public IncidentService(IncidentRepository repo) {
        this.repo = repo;
    }

    public Incident create(String title, String description, Severity severity, String assignee) throws IOException {
        int id = repo.nextId();
        Incident inc = Incident.newIncident(id, title, description, severity, assignee);
        return repo.save(inc);
    }

    public Optional<Incident> get(int id) throws IOException {
        return repo.findById(id);
    }

    public List<Incident> listAll() throws IOException {
        return repo.findAll();
    }

    public List<Incident> bySeverity(Severity s) throws IOException {
        return repo.filterBySeverity(s);
    }

    public List<Incident> byStatus(Status s) throws IOException {
        return repo.filterByStatus(s);
    }

    public Incident updateStatus(int id, Status newStatus) throws IOException {
        Incident inc = repo.findById(id).orElseThrow(() -> new IOException("Incident not found: " + id));
        inc.setStatus(newStatus);
        return repo.update(inc);
    }

    public Incident updateSeverity(int id, Severity newSeverity) throws IOException {
        Incident inc = repo.findById(id).orElseThrow(() -> new IOException("Incident not found: " + id));
        inc.setSeverity(newSeverity);
        return repo.update(inc);
    }

    public Incident assign(int id, String assignee) throws IOException {
        Incident inc = repo.findById(id).orElseThrow(() -> new IOException("Incident not found: " + id));
        inc.setAssignee(assignee);
        return repo.update(inc);
    }

    public void export(List<Incident> incidents, String outPath) throws IOException {
        repo.exportToCsv(incidents, outPath);
    }
}
