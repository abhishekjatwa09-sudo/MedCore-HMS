# Smart Hospital Management & Patient Medical Records System (MedCore HMS)

> **B.Tech CSE DBMS Mini-Project (2026–2027)**  
> A full-stack Hospital Management & Electronic Medical Records (EMR) platform built on a **3NF-normalized MySQL 8 database**, **Java 17 + Spring Boot** REST backend with **JWT & RBAC**, responsive **Bootstrap 5 + Chart.js** SaaS frontend, and a modular **Python FastAPI** AI-assisted analytics microservice.

---

## Tech Stack
- **Backend:** Java 17, Spring Boot 4.1.1, Spring Data JPA, Hibernate, Spring Security (JWT + BCrypt)
- **Database:** MySQL 8.0 (16 normalized relational tables in 3NF)
- **Frontend:** HTML5, CSS3, JavaScript (ES6+), Bootstrap 5, Bootstrap Icons, Chart.js
- **AI Microservice:** Python FastAPI + Pydantic (local deterministic clinical summarizer & analytics engine)
- **Build & Testing:** Maven Wrapper (`mvnw`), JUnit 5, Mockito, Postman Collection

---

## Repository Structure
```text
SmartHospitalDBMS/
├── backend/            # Spring Boot REST API + Embedded Static Frontend
├── frontend/           # Standalone Modular SaaS Frontend (17 Pages)
├── ai-service/         # Python FastAPI AI-Assisted Analytics Microservice
├── database/           # MySQL 8 Schema (16 tables), Seed Data & PowerShell Setup
├── documentation/      # ER/DFD/Use-Case/Arch Diagrams, SQL Queries, Postman & Report
└── start_hospital.ps1  # Secure One-Click Launcher (Database + Server + Browser)
```

---

## Key Features
- **Role-Based Authentication & Security:** Admin, Doctor, and Receptionist roles with JWT tokens, BCrypt password hashing, password change, and user activation/deactivation.
- **Patient & Doctor Management:** Patient registration with auto-generated IDs, live age calculation, allergy/history alerts, 360° patient profile, doctor schedules, and 7 sample hospital departments.
- **Smart Appointment Engine:** Department → Doctor cascade, dynamic slot generation, database-enforced double-booking prevention (`uk_doctor_datetime`), rescheduling, and AI Smart Slot Assistant.
- **Clinical Records & Prescriptions:** Doctor-restricted medical records, multi-item digital prescriptions, and formatted print slips.
- **Billing & Multi-Payment Ledger:** Automatic subtotal/discount/tax/net total calculation, multiple partial payments against a single invoice, remaining balance tracking, and printable invoices.
- **Live Analytics & Reports:** 10 real-time MySQL KPI cards, 6 Chart.js charts, global search, filtered reports, and UTF-8 CSV exports.
- **AI-Assisted Analytics (Non-Diagnostic):** Summarizes medical records and patient histories with mandatory doctor approval (`PENDING_REVIEW` → `APPROVED`/`REJECTED`), plus operational workload insights.
- **Notifications & Audit Logs:** Database-backed notifications and immutable audit trail for authentication, clinical, billing, and user actions.

---

## Quick Start

### Option 1: One-Click Secure Launcher (Windows PowerShell)
```powershell
.\start_hospital.ps1
```
Enter your MySQL `root` password privately when prompted. The script initializes `smart_hospital_db` (if needed), launches Spring Boot on `http://localhost:8080`, and opens your browser automatically.

### Option 2: Manual Setup
See the complete installation, API, diagrams, and SQL guide in [documentation/README.md](documentation/README.md).

### Demo Credentials
| Role | Username | Password |
| :--- | :--- | :--- |
| **Admin** | `admin` | `admin123` |
| **Doctor** | `dr.amit` | `doctor123` |
| **Receptionist** | `receptionist` | `recep123` |
