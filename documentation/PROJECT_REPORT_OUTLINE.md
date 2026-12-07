# B.Tech CSE DBMS Mini-Project Report & Presentation Guide (2026–2027)

## Project Title
**Smart Hospital Management and Patient Medical Records System Using DBMS and AI-Assisted Analytics**

---

## 1. Abstract
Hospitals and clinics generate high volumes of interconnected patient, scheduling, diagnostic, prescription, and financial billing data. Traditional paper-based or fragmented spreadsheet workflows lead to appointment double-booking, missing allergy alerts, unlinked prescriptions, and billing discrepancies. This project implements a full-stack **Smart Hospital Management System (MedCore HMS)** backed by a **3NF-normalized MySQL 8 database** of 16 relational tables, a layered **Java 17 / Spring Boot** REST API with **JWT & Role-Based Access Control (RBAC)**, a responsive **Bootstrap 5 + Chart.js** web dashboard, and a modular **Python FastAPI** AI-assisted analytics microservice with human-in-the-loop doctor approval safeguards.

---

## 2. Problem Statement & Objectives
- **Eliminate Data Redundancy & Anomalies:** Normalize patient, doctor, department, appointment, clinical, and billing entities up to **3NF**.
- **Enforce Data Integrity & Concurrency:** Prevent conflicting doctor appointments using database unique constraints (`uk_doctor_datetime`) and `@Transactional` service validation.
- **Role-Based Security:** Separate privileges cleanly across `ROLE_ADMIN`, `ROLE_DOCTOR`, and `ROLE_RECEPTIONIST` using stateless JWT tokens and BCrypt password hashing.
- **AI-Assisted Productivity (Non-Diagnostic):** Provide clinical record summarization, chronological patient history digests, workload analytics, and smart slot recommendations without ever diagnosing or prescribing autonomously.

---

## 3. Database Normalization Rationale (1NF -> 2NF -> 3NF)
- **1NF:** Every table holds atomic values; repeating groups (e.g. multiple medicines in one prescription, multiple charges in one bill, multiple schedule windows for a doctor) are separated into `prescription_items`, `bill_items`, and `doctor_availability`.
- **2NF:** All tables use single-column surrogate primary keys (`BIGINT AUTO_INCREMENT`) alongside business unique keys (`patient_reg_no`, `appointment_number`, `bill_number`), ensuring zero partial functional dependencies.
- **3NF:** Transitive dependencies are eliminated:
  - Department attributes (`name`, `location`, `head_doctor_name`) reside in `departments`, referenced by `department_id` in `doctors` and `appointments`.
  - Role definitions reside in `roles`, referenced by `role_id` in `users`.
  - Multiple partial/full payments are stored in `payments` referencing `bills`, keeping payment history decoupled from invoice header totals.

---

## 4. Viva-Voce Frequently Asked Questions (Q&A)
1. **How do you prevent double-booking of a doctor at the same date and time?**
   - *Answer:* Two layers: (1) Service-layer validation checks `existsByDoctorIdAndAppointmentDateAndAppointmentTimeAndStatusNot(..., "CANCELLED")` inside a `@Transactional` boundary, and (2) MySQL enforces a composite unique key `uk_doctor_datetime (doctor_id, appointment_date, appointment_time)`.
2. **How are multiple partial payments against a single bill handled?**
   - *Answer:* `bills` and `payments` have a `1:N` relationship. Each payment creates a unique `receipt_number` row in `payments`, adds `amount_paid` to `bills.paid_amount`, recalculates `remaining_balance`, and updates `payment_status` automatically (`PENDING` -> `PARTIALLY_PAID` -> `PAID`).
3. **Why is the AI service separated into Python FastAPI and why does it require doctor approval?**
   - *Answer:* Decoupling into FastAPI keeps ML/NLP workloads modular. For patient safety and academic ethics, the AI service never diagnoses or prescribes; all generated summaries are persisted in `ai_summaries` with `status = 'PENDING_REVIEW'` until an authorized doctor marks them `APPROVED` or `REJECTED`.
4. **How is security enforced?**
   - *Answer:* Passwords are salted and hashed with BCrypt, API routes use stateless JWT Bearer authentication (`JwtUtils` + `AuthTokenFilter`), method-level authorization uses `@PreAuthorize`, parameterized JPA/JPQL queries prevent SQL injection, and critical actions are logged in `audit_logs`.

---

## 5. Presentation Demo Script (5-Minute Walkthrough)
1. **Login as Admin (`admin` / `admin123`)** -> Showcase KPIs, 6 real-time Chart.js charts, and click **Generate AI Operational Insights**.
2. **Departments & Doctors** -> Show the 7 seeded departments and open a Doctor's **Weekly Availability Slots**.
3. **Patient Registration & Profile** -> Register a patient (show live age calculation) -> Open **Patient Profile** to show 360-degree tabs.
4. **Book Appointment + Conflict Check** -> Use **AI Smart Slot Assistant** -> Book a slot -> Attempt to book the same slot again to demonstrate conflict prevention!
5. **Doctor Workflow (`dr.amit` / `doctor123`)** -> Create Medical Record -> Generate **AI Summary** & **Approve** it -> Write multi-item Prescription & click **Print**.
6. **Receptionist Billing (`receptionist` / `recep123`)** -> Generate Bill -> Record Partial Payment -> Record Remaining Payment -> Print Invoice.
7. **Reports & Audit Trail (`admin`)** -> Export CSV Report and inspect `audit_logs`.
