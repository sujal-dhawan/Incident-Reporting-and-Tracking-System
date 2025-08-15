package com.incidenttracker.repo;

import com.incidenttracker.model.Incident;
import com.incidenttracker.model.Severity;
import com.incidenttracker.model.Status;
import com.incidenttracker.util.CsvUtils;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

public class CsvIncidentRepository implements IncidentRepository {

    private final File file;
    private static final DateTimeFormatter FMT = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    public CsvIncidentRepository(String filePath) throws IOException {
        this.file = new File(filePath);
        if (!file.exists()) {
            file.getParentFile(); // ensure directory exists if using nested paths
            try (Writer w = new BufferedWriter(new OutputStreamWriter(
                    new FileOutputStream(file), StandardCharsets.UTF_8))) {
                w.write("id,title,description,severity,status,assignee,createdAt,updatedAt\n");

                // --- Sample seed data ---
                LocalDateTime now = LocalDateTime.now();
                DateTimeFormatter fmt = DateTimeFormatter.ISO_LOCAL_DATE_TIME;
                w.write("1,Server Down,Main production server not responding,CRITICAL,OPEN,John Doe,"
                        + now.minusDays(2).format(fmt) + "," + now.minusDays(1).format(fmt) + "\n");
                w.write("2,UI Bug,Login button alignment issue,LOW,IN_PROGRESS,Jane Smith,"
                        + now.minusDays(5).format(fmt) + "," + now.minusDays(3).format(fmt) + "\n");
                w.write("3,Data Loss,Lost customer data during sync,HIGH,RESOLVED,Bob Johnson,"
                        + now.minusDays(4).format(fmt) + "," + now.minusDays(2).format(fmt) + "\n");
                w.write("4,Security Breach,Unauthorized access detected,CRITICAL,OPEN,Alice Brown,"
                        + now.minusDays(1).format(fmt) + "," + now.format(fmt) + "\n");
            }
        }
    }

    @Override
    public synchronized int nextId() throws IOException {
        return findAll().stream().mapToInt(Incident::getId).max().orElse(0) + 1;
    }

    @Override
    public synchronized Incident save(Incident incident) throws IOException {
        List<Incident> all = findAll();
        all.add(incident);
        writeAll(all);
        return incident;
    }

    @Override
    public synchronized Optional<Incident> findById(int id) throws IOException {
        return findAll().stream().filter(i -> i.getId() == id).findFirst();
    }

    @Override
    public synchronized List<Incident> findAll() throws IOException {
        List<Incident> out = new ArrayList<>();
        try (BufferedReader br = Files.newBufferedReader(file.toPath(), StandardCharsets.UTF_8)) {
            String line;
            boolean header = true;
            while ((line = br.readLine()) != null) {
                if (header) { header = false; continue; }
                if (line.trim().isEmpty()) continue;
                List<String> f = CsvUtils.parse(line);
                if (f.size() < 8) continue; // skip corrupt rows
                int id = Integer.parseInt(f.get(0));
                String title = f.get(1);
                String desc = f.get(2);
                Severity sev = Severity.from(f.get(3));
                Status status = Status.from(f.get(4));
                String assignee = f.get(5).isEmpty() ? null : f.get(5);
                LocalDateTime created = LocalDateTime.parse(f.get(6), FMT);
                LocalDateTime updated = LocalDateTime.parse(f.get(7), FMT);
                out.add(new Incident(id, title, desc, sev, status, assignee, created, updated));
            }
        }
        return out;
    }

    @Override
    public synchronized Incident update(Incident incident) throws IOException {
        List<Incident> all = findAll();
        boolean replaced = false;
        for (int i = 0; i < all.size(); i++) {
            if (all.get(i).getId() == incident.getId()) {
                all.set(i, incident);
                replaced = true;
                break;
            }
        }
        if (!replaced) throw new IOException("Incident not found: " + incident.getId());
        writeAll(all);
        return incident;
    }

    @Override
    public List<Incident> filterBySeverity(Severity severity) throws IOException {
        return findAll().stream().filter(i -> i.getSeverity() == severity).collect(Collectors.toList());
    }

    @Override
    public List<Incident> filterByStatus(Status status) throws IOException {
        return findAll().stream().filter(i -> i.getStatus() == status).collect(Collectors.toList());
    }

    @Override
    public synchronized void exportToCsv(List<Incident> incidents, String outPath) throws IOException {
        File out = new File(outPath);
        try (Writer w = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(out), StandardCharsets.UTF_8))) {
            w.write("id,title,description,severity,status,assignee,createdAt,updatedAt\n");
            for (Incident i : incidents) {
                w.write(row(i));
                w.write('\n');
            }
        }
    }

    private void writeAll(List<Incident> all) throws IOException {
        try (Writer w = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8))) {
            w.write("id,title,description,severity,status,assignee,createdAt,updatedAt\n");
            for (Incident i : all) {
                w.write(row(i));
                w.write('\n');
            }
        }
    }

    private String row(Incident i) {
        return String.join(",",
                String.valueOf(i.getId()),
                CsvUtils.esc(i.getTitle()),
                CsvUtils.esc(i.getDescription()),
                CsvUtils.esc(i.getSeverity().name()),
                CsvUtils.esc(i.getStatus().name()),
                CsvUtils.esc(i.getAssignee() == null ? "" : i.getAssignee()),
                CsvUtils.esc(i.getCreatedAt().format(FMT)),
                CsvUtils.esc(i.getUpdatedAt().format(FMT))
        );
    }
}
