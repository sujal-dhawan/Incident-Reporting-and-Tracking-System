package com.incidenttracker;

import com.incidenttracker.model.Incident;
import com.incidenttracker.model.Severity;
import com.incidenttracker.model.Status;
import com.incidenttracker.repo.CsvIncidentRepository;
import com.incidenttracker.service.IncidentService;

import java.io.IOException;
import java.util.InputMismatchException;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class Main {

    private static final String DATA_FILE = "incidents.csv";

    public static void main(String[] args) {
        try {
            CsvIncidentRepository repo = new CsvIncidentRepository(DATA_FILE);
            IncidentService service = new IncidentService(repo);
            runMenu(service);
        } catch (IOException e) {
            System.err.println("Failed to initialize repository: " + e.getMessage());
        }
    }

    private static void runMenu(IncidentService service) {
        Scanner sc = new Scanner(System.in);
        while (true) {
            System.out.println("\n=== Incident Reporting & Tracking ===");
            System.out.println("1) Create incident");
            System.out.println("2) List all incidents");
            System.out.println("3) Filter by severity");
            System.out.println("4) Filter by status");
            System.out.println("5) Update status");
            System.out.println("6) Update severity");
            System.out.println("7) Assign/Change assignee");
            System.out.println("8) Export report to CSV");
            System.out.println("9) View incident by ID");
            System.out.println("0) Exit");
            System.out.print("Choose: ");

            String choice = sc.nextLine().trim();
            try {
                switch (choice) {
                    case "1":
                        createIncident(service, sc);
                        break;
                    case "2":
                        print(service.listAll());
                        break;
                    case "3":
                        Severity sev = readSeverity(sc);
                        print(service.bySeverity(sev));
                        break;
                    case "4":
                        Status st = readStatus(sc);
                        print(service.byStatus(st));
                        break;
                    case "5":
                        updateStatus(service, sc);
                        break;
                    case "6":
                        updateSeverity(service, sc);
                        break;
                    case "7":
                        assign(service, sc);
                        break;
                    case "8":
                        export(service, sc);
                        break;
                    case "9":
                        viewById(service, sc);
                        break;
                    case "0":
                        System.out.println("Bye!");
                        return;
                    default:
                        System.out.println("Invalid choice.");
                }
            } catch (IOException ex) {
                System.out.println("Error: " + ex.getMessage());
            } catch (InputMismatchException ex) {
                System.out.println("Invalid input type.");
                sc.nextLine(); // clear buffer if needed
            }
        }
    }

    private static void createIncident(IncidentService service, Scanner sc) throws IOException {
        System.out.print("Title: ");
        String title = sc.nextLine().trim();
        System.out.print("Description: ");
        String desc = sc.nextLine().trim();
        Severity sev = readSeverity(sc);
        System.out.print("Assignee (optional, press Enter to skip): ");
        String assignee = sc.nextLine().trim();
        if (assignee.isEmpty()) assignee = null;

        Incident created = service.create(title, desc, sev, assignee);
        System.out.println("Created incident #" + created.getId());
    }

    private static void updateStatus(IncidentService service, Scanner sc) throws IOException {
        int id = readId(sc);
        Status newStatus = readStatus(sc);
        Incident updated = service.updateStatus(id, newStatus);
        System.out.println("Updated: #" + updated.getId() + " → " + updated.getStatus());
    }

    private static void updateSeverity(IncidentService service, Scanner sc) throws IOException {
        int id = readId(sc);
        Severity newSeverity = readSeverity(sc);
        Incident updated = service.updateSeverity(id, newSeverity);
        System.out.println("Updated: #" + updated.getId() + " → " + updated.getSeverity());
    }

    private static void assign(IncidentService service, Scanner sc) throws IOException {
        int id = readId(sc);
        System.out.print("Assignee name (blank to clear): ");
        String a = sc.nextLine().trim();
        if (a.isEmpty()) a = null;
        Incident updated = service.assign(id, a);
        System.out.println("Assigned: #" + updated.getId() + " → " + (updated.getAssignee() == null ? "(unassigned)" : updated.getAssignee()));
    }

    private static void export(IncidentService service, Scanner sc) throws IOException {
        System.out.println("Export options: 1) All  2) By Severity  3) By Status");
        String opt = sc.nextLine().trim();
        List<Incident> data;
        switch (opt) {
            case "2": data = service.bySeverity(readSeverity(sc)); break;
            case "3": data = service.byStatus(readStatus(sc)); break;
            default:  data = service.listAll();
        }
        System.out.print("Output CSV path (e.g., report.csv): ");
        String path = sc.nextLine().trim();
        if (path.isEmpty()) path = "report.csv";
        service.export(data, path);
        System.out.println("Exported " + data.size() + " rows to " + path);
    }

    private static void viewById(IncidentService service, Scanner sc) throws IOException {
        int id = readId(sc);
        Optional<Incident> inc = service.get(id);
        if (inc.isEmpty()) {
            System.out.println("Not found.");
            return;
        }
        print(List.of(inc.get()));
    }

    // Helpers
    private static int readId(Scanner sc) {
        System.out.print("Incident ID: ");
        String raw = sc.nextLine().trim();
        return Integer.parseInt(raw);
    }

    private static Severity readSeverity(Scanner sc) {
        while (true) {
            System.out.print("Severity [LOW, MEDIUM, HIGH, CRITICAL]: ");
            String s = sc.nextLine().trim();
            try {
                return Severity.from(s);
            } catch (Exception e) {
                System.out.println("Invalid severity. Try again.");
            }
        }
    }

    private static Status readStatus(Scanner sc) {
        while (true) {
            System.out.print("Status [OPEN, IN_PROGRESS, RESOLVED]: ");
            String s = sc.nextLine().trim();
            try {
                return Status.from(s);
            } catch (Exception e) {
                System.out.println("Invalid status. Try again.");
            }
        }
    }

    private static void print(List<Incident> list) {
        if (list.isEmpty()) {
            System.out.println("(no incidents)");
            return;
        }
        String fmt = "%-4s %-10s %-10s %-12s %-12s %-20s %-19s%n";
        System.out.printf(fmt, "ID", "SEVERITY", "STATUS", "ASSIGNEE", "TITLE", "CREATED_AT", "UPDATED_AT");
        for (Incident i : list) {
            System.out.printf(fmt,
                    i.getId(),
                    i.getSeverity(),
                    i.getStatus(),
                    i.getAssignee() == null ? "-" : i.getAssignee(),
                    truncate(i.getTitle(), 20),
                    i.getCreatedAt().toString(),
                    i.getUpdatedAt().toString()
            );
        }
        System.out.println("\nDetails:");
        for (Incident i : list) {
            System.out.println("-".repeat(60));
            System.out.println("#" + i.getId() + " | " + i.getTitle());
            System.out.println("Severity: " + i.getSeverity() + " | Status: " + i.getStatus() + " | Assignee: " + (i.getAssignee() == null ? "-" : i.getAssignee()));
            System.out.println("Description: " + i.getDescription());
        }
        System.out.println("-".repeat(60));
    }

    private static String truncate(String s, int n) {
        if (s == null) return "";
        return s.length() <= n ? s : s.substring(0, n - 1) + "…";
    }
}
