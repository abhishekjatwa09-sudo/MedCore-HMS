# System Test Cases — Smart Hospital Management System

| Test ID | Module | Test Scenario | Input / Action | Expected Result | Verification |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **TC-01** | Auth | Valid Admin Login | `POST /api/auth/login` with `admin` / `admin123` | HTTP 200, valid JWT token, role `ROLE_ADMIN`, audit log `LOGIN` recorded | Ready for Live Run |
| **TC-02** | Auth | Invalid Credentials | `POST /api/auth/login` with wrong password | HTTP 401 Unauthorized, error message returned | Ready for Live Run |
| **TC-03** | Security | Role Authorization (RBAC) | Receptionist calls `POST /api/prescriptions` or `GET /api/users` | HTTP 403 Forbidden (`Access denied`) | Ready for Live Run |
| **TC-04** | User Mgmt | Create Staff User | Admin submits `POST /api/users` with `ROLE_DOCTOR` | HTTP 201 Created, BCrypt-hashed password stored | Ready for Live Run |
| **TC-05** | Patient | Register Patient & Auto Age | `POST /api/patients` with valid DOB | Auto-generates `PAT-YYYY-XXX`, computes age dynamically | JUnit Verified |
| **TC-06** | Patient | Prevent Duplicate Phone | `POST /api/patients` with existing phone number | HTTP 400 Bad Request (`phone number already registered`) | JUnit Verified |
| **TC-07** | Patient | Global & Local Search | `GET /api/patients/search?query=Rohan` | Returns matching patient records | Ready for Live Run |
| **TC-08** | Doctor | Doctor Schedule Slots | Add Monday `09:00-13:00` 30-min window via `POST /api/doctors/{id}/availabilities` | Generates 8 discrete time slots for Mondays | Ready for Live Run |
| **TC-09** | Department | Seeded Departments | `GET /api/departments` | Returns Cardiology, Neurology, Orthopedics, Dermatology, Pediatrics, General Medicine, Gynecology | Schema Seeded |
| **TC-10** | Appointment | Book Appointment | Select Patient, Dept, Doctor, Date, Open Slot -> `POST /api/appointments` | HTTP 201, unique `APT-YYYY-XXX`, notification triggered | Ready for Live Run |
| **TC-11** | Appointment | Prevent Conflicting Booking | Book same Doctor + Date + Time again (non-cancelled) | HTTP 400 Bad Request (`already has a booked appointment`) + MySQL `UNIQUE KEY uk_doctor_datetime` | JUnit Verified |
| **TC-12** | Appointment | Reschedule Appointment | `PUT /api/appointments/{id}/reschedule` with open slot | Updates date/time, validates conflict, logs audit entry | Ready for Live Run |
| **TC-13** | Medical Record | Doctor Creates Record | `POST /api/medical-records` linked to appointment | Creates `MED-YYYY-XXX`, marks appointment `COMPLETED` | Ready for Live Run |
| **TC-14** | Prescription | Multi-Item Prescription | `POST /api/prescriptions` with 2 medicines | Creates `RX-YYYY-XXX` + child rows in `prescription_items` | Ready for Live Run |
| **TC-15** | Billing | Auto Subtotal & Net Total | Consultation 800 + Proc 400 + Med 300 + Other 100 - Discount 100 + Tax 50 | Subtotal = 1600.00, Total = 1550.00, Status = `PENDING` | JUnit Verified |
| **TC-16** | Payments | Multiple Partial Payments | Pay Rs. 400 on Rs. 1000 bill, then pay Rs. 600 | After 1st: `PARTIALLY_PAID` (600 due); after 2nd: `PAID` (0 due) | JUnit Verified |
| **TC-17** | Dashboard | Live Analytics & Charts | `GET /api/dashboard/stats` and `/charts` | Returns live MySQL counts and Chart.js series | Ready for Live Run |
| **TC-18** | Reports | CSV Export | `GET /api/reports/revenue/export` | Downloads valid UTF-8 `.csv` spreadsheet | Ready for Live Run |
| **TC-19** | AI Service | Record Summary & Approval | `POST /api/ai/summarize-record/{id}` then Doctor `PUT .../review?status=APPROVED` | Starts as `PENDING_REVIEW`, transitions to `APPROVED` with doctor ID | Ready for Live Run |
| **TC-20** | Audit Logs | Immutable Trail | Perform Create/Update/Login -> `GET /api/audit-logs` | Records user, role, module, action, reference, timestamp | Ready for Live Run |
