# Incident Reporting and Tracking System

A **Java console application** for recording, tracking, and managing incidents.  
It allows users to create incidents, update their severity and status, assign them to team members, filter incidents, and export reports — all stored in a simple CSV file.

---

## Features

- **Create new incidents** with title, description, severity, and optional assignee.
- **List all incidents** in a formatted table.
- **Filter incidents** by severity or status.
- **Update incident status** (e.g., `OPEN` → `IN_PROGRESS` → `RESOLVED`).
- **Update incident severity** (e.g., `LOW`, `MEDIUM`, `HIGH`, `CRITICAL`).
- **Assign or change assignees** for incidents.
- **Export incidents to CSV** (all or filtered by severity/status).
- **View details** of a single incident by its ID.
- **Persistent CSV storage** — no database required.

---

## How It Works

### **Data Storage**
- All incidents are stored in a local CSV file (`incidents.csv`).
- On the first run, the file is created automatically with sample data to test features immediately.

### **Menu-Driven Interface**
- The program runs in the terminal and displays numbered menu options to:
    - Create
    - List
    - Filter
    - Update
    - Assign
    - Export
    - View incidents

### **Workflow Example**
1. Choose **Create Incident** → Enter title, description, severity, and optional assignee.
2. The program assigns a unique ID and saves it to the CSV file.
3. Later, you can update, reassign, or export the incident list.

### **Filtering & Exporting**
- Generate focused reports — for example:
    - All **CRITICAL** incidents
    - All **OPEN** incidents
- The results can be saved to a CSV file for sharing or auditing.

---

## Why This Project Is Useful

- **Portable** — runs anywhere with Java installed, no database needed.
- **Ideal for small teams** tracking incidents quickly.
- **CSV format** is easy to edit, share, or analyze.
- **Beginner-friendly** and easy to extend.

---

## Requirements

- **Java 8 or higher**
- A Java IDE (**IntelliJ IDEA**, **Eclipse**, **NetBeans**) or command-line tools

---

## Installation & Running

### **1. Clone the repository**
```bash
git clone https://github.com/YOUR-USERNAME/incident-tracker.git
cd incident-tracker

```
### **2. Run with an IDE**
Open the project in your IDE

Set Main as the main class

Click Run

## OR
### **Run from the command line**
```bash

javac -d out src/com/incidenttracker/**/*.java
java -cp out com.incidenttracker.Main
```
## Using Sample Data & Generating Output
On first run, incidents.csv will contain a few sample incidents.

Use menu options to:

- List all incidents → view all in table format.

- Filter by severity/status → view specific incidents.

- Export to CSV → save filtered or full data into a CSV file.

- Open exported CSVs in Excel, Google Sheets, or any text editor.

## Future Improvements
- **Add keyword search.**

- **Filter by creation date.**

- **Add user authentication.**

- **Integrate with databases.**

- **Create a GUI version.**