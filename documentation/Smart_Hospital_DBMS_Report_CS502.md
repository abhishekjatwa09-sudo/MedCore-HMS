# DBMS MINI PROJECT (CS 502)
**Session:** July–Dec 2026  
**Project Title:** Smart Hospital Management and Patient Medical Records System Using DBMS and AI-Assisted Analytics  
*Technical Project Report for External / Expert Evaluation*

| Project Information | Details |
| :--- | :--- |
| **Course & Code** | Database Management Systems (DBMS) — **CS 502** |
| **Student Team** | Abhishek Jatwa (`0827CS241007`), Aman Sodhiya (`0827CS241024`), and Ankit Patel (`0827CS241029`) |
| **Platform & Tech Stack** | MySQL 8.0, Java 17, Spring Boot, Spring Data JPA (Hibernate), Spring Security (JWT + BCrypt), HTML5, CSS3, JavaScript, Bootstrap 5, Chart.js, Python FastAPI (AI Analytics Service) |

---

## 1. Problem statement and objectives
Manual hospital registers and fragmented spreadsheets are difficult to search, frequently duplicate patient demographics, allow conflicting doctor appointment slots, fail to highlight drug allergies, and create discrepancies between consultation records, prescriptions, and patient billing balances. This project stores patients, doctors, departments, appointments, medical records, itemized prescriptions, multi-payment invoices, notifications, and audit trails inside a normalized MySQL 8.0 relational database.

**Objectives:** Maintain accurate master records with unique registration codes; schedule and manage doctor appointments while strictly preventing double-booking; restrict medical records and prescriptions to authorized doctors; automate itemized billing and multi-payment balance calculations; provide real-time dashboard charts, filtered reports, and CSV exports; assist staff with non-diagnostic AI record summaries (requiring doctor approval); and demonstrate SQL constraints, joins, aggregation, views, triggers, and ACID transactions.

---

## 2. Functional scope and modules
| Module | Implemented Functionality & Demonstration |
| :--- | :--- |
| **Authentication & User Management** | JWT + BCrypt login/logout, role-based access (Admin, Doctor, Receptionist), admin-controlled user creation, account activation/deactivation, and password change. |
| **Patient Management** | Register/edit/search patients with unique registration numbers (`PAT-YYYY-XXX`), dynamic age calculation from DOB, allergy/history alerts, and 360° patient profile. |
| **Doctor & Department Management** | Manage 7+ departments (Cardiology, Neurology, Orthopedics, Dermatology, Pediatrics, General Medicine, Gynecology), assign doctors, fees, and weekly slot schedules. |
| **Appointment Engine** | Department-doctor cascade booking, dynamic slot generation, conflict prevention (`PENDING`, `CONFIRMED`, `COMPLETED`, `CANCELLED`), rescheduling, and AI slot suggestions. |
| **Medical Records & Prescriptions** | Doctor-only clinical visit records (symptoms, diagnosis, treatment, follow-up), multi-item prescriptions, and formatted printable Rx slips. |
| **Billing & Payment Ledger** | Itemized bills (consultation, procedure, medicine, other, discount, tax), auto total & remaining balance calculation, multiple partial payments per bill, and printable invoices. |
| **Analytics, Reports, AI & Audit** | 10 live MySQL KPI cards, 6 Chart.js charts, global search, CSV reports, DB-backed notifications, immutable audit logs, and FastAPI AI record/history summarization with doctor review. |

---

## 3. Business rules and assumptions
Each department employs one or more doctors, while every doctor belongs to one primary department. A patient receives a unique registration number and may book multiple historical appointments, but a doctor can hold at most one non-cancelled appointment at any given date and time. Only authorized doctors (or admins) can author medical records, create prescriptions, or approve/reject AI-generated clinical summaries (`PENDING_REVIEW` → `APPROVED`/`REJECTED`). AI features never diagnose patients or prescribe medication. Every bill is linked to one patient and supports multiple partial payments until `remaining_balance` reaches zero, transitioning status automatically across `PENDING`, `PARTIALLY_PAID`, and `PAID`.

---

## 4. ER diagram and cardinality
![Figure 1 - Logical ER Diagram](images/fig1_er_diagram.png)  
*Figure 1. Logical ER representation of core clinical and billing entities (underlined = PK; 1 : N = one-to-many; 1 : 1 = one-to-one).*

**Table 1. Relationship and cardinality**
| Relationship | Cardinality | Interpretation |
| :--- | :--- | :--- |
| DEPARTMENT → DOCTOR | 1 : N | One hospital department employs one or more specialist doctors. |
| PATIENT → APPOINTMENT | 1 : N | One registered patient can book multiple consultation visits over time. |
| DOCTOR → APPOINTMENT | 1 : N | One doctor attends many scheduled appointments (at distinct time slots). |
| APPOINTMENT → MEDICAL_RECORD | 1 : 1 | Each completed consultation visit produces at most one clinical medical record. |
| PRESCRIPTION → PRESCRIPTION_ITEMS | 1 : N | One prescription header contains one or more prescribed medicine rows. |
| BILL → PAYMENT | 1 : N | One patient invoice can be settled through multiple partial or full payment receipts. |

---

## 5. ER-to-relational conversion
Every strong entity converts into a relational table with a surrogate auto-increment primary key (`id`) and business-unique identifiers. For each 1:N relationship, the primary key of the “1” side is placed as a foreign key in the “N” table. Repeating attributes are decomposed into `prescription_items`, `bill_items`, and `doctor_availability` across **16 normalized tables**.

*(Full 16-table DDL and key specifications are provided in `database/schema.sql` and `Smart_Hospital_DBMS_Report_CS502.pdf`.)*

---

## 6. Normalization rationale
The database design achieves **3NF**:
- **1NF:** Atomic attributes; repeating medicine lines, invoice items, and doctor schedules separated into child tables.
- **2NF:** Single-column surrogate primary keys (`id`) prevent partial functional dependencies.
- **3NF:** Transitive dependencies eliminated (`departments`, `roles`, and `payments` stored separately via FKs).

---

## 7–14. Schema, Seed Data, CRUD, Transactions, Reports, Testing & Evaluation
See [schema.sql](database/schema.sql), [seed_data.sql](database/seed_data.sql), [DBMS_CONCEPTS_AND_QUERIES.sql](DBMS_CONCEPTS_AND_QUERIES.sql), [TEST_CASES.md](TEST_CASES.md), and the formatted submission PDF [Smart_Hospital_DBMS_Report_CS502.pdf](Smart_Hospital_DBMS_Report_CS502.pdf).

---

## 15. Project implementation evidence
![Figure 2 - Login](images/fig2_login.jpg)  
*Figure 2 — Secure Authentication & Role-Based Login (`localhost:8080`)*

![Figure 3 - Medical Records](images/fig3_medical_records.png)  
*Figure 3 — Medical Records & AI Summarization Module*

![Figure 4 - Appointments](images/fig5_appointments.jpg)  
*Figure 4 — Appointment Scheduling & Filtering Workflow*

![Figure 5 - Billing](images/fig4_billing.png)  
*Figure 5 — Billing, Invoices & Partial Payment Tracking*

---

## 16. Project team photograph and details
![Figure 6 - Team Photo](images/fig6_team_photo.jpg)  
*Figure 6 — Group Photograph: Abhishek Jatwa, Aman Sodhiya, and Ankit Patel*

| Enrollment No. | Student Name | Signature |
| :--- | :--- | :--- |
| 0827CS241007 | Abhishek Jatwa | |
| 0827CS241024 | Aman Sodhiya | |
| 0827CS241029 | Ankit Patel | |

---

## PO / PSO Mapping — Smart Hospital Management System (CS 502)
| Activity / Module | PO / PSO Addressed |
| :--- | :--- |
| Requirement Analysis and Problem Identification | PO1, PO2, PSO2 |
| ER Diagram and Database Design (16 Tables) | PO1, PO2, PO3, PSO3 |
| ER-to-Relational Schema Conversion & 3NF Normalization | PO1, PO2, PO3, PSO3 |
| MySQL 8.0 Tables, Keys, Indexes and Constraints | PO1, PO3, PO5, PSO1, PSO3 |
| Patient, Doctor and Department Management | PO3, PO5, PSO2 |
| CRUD Operations with Spring Data JPA & RBAC Security | PO1, PO3, PO5, PSO1 |
| Safe Appointment Booking & Multi-Payment Transactions | PO2, PO3, PO5, PSO3 |
| Analytics Dashboard, CSV Reports and AI-Assisted Summaries | PO2, PO4, PO5, PSO2 |
| JUnit Testing, Integrity Checks and Validation | PO2, PO4, PSO3 |
| Team Collaboration, Git Management and Documentation | PO8, PO9, PSO2 |
