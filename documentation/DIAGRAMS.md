# System Design & DBMS Diagrams

## 1. Entity-Relationship (ER) Diagram — 16 Normalized Tables (3NF)

```mermaid
erDiagram
    ROLES ||--o{ USERS : assigns
    USERS ||--o| DOCTORS : links
    DEPARTMENTS ||--o{ DOCTORS : employs
    DOCTORS ||--o{ DOCTOR_AVAILABILITY : defines
    PATIENTS ||--o{ APPOINTMENTS : books
    DOCTORS ||--o{ APPOINTMENTS : attends
    DEPARTMENTS ||--o{ APPOINTMENTS : hosts
    USERS ||--o{ APPOINTMENTS : creates
    PATIENTS ||--o{ MEDICAL_RECORDS : owns
    DOCTORS ||--o{ MEDICAL_RECORDS : authors
    APPOINTMENTS ||--o| MEDICAL_RECORDS : produces
    PATIENTS ||--o{ PRESCRIPTIONS : receives
    DOCTORS ||--o{ PRESCRIPTIONS : prescribes
    APPOINTMENTS ||--o{ PRESCRIPTIONS : links
    PRESCRIPTIONS ||--|{ PRESCRIPTION_ITEMS : contains
    PATIENTS ||--o{ BILLS : billed_to
    APPOINTMENTS ||--o{ BILLS : generates
    BILLS ||--|{ BILL_ITEMS : itemizes
    BILLS ||--o{ PAYMENTS : settled_by
    USERS ||--o{ PAYMENTS : collects
    USERS ||--o{ NOTIFICATIONS : receives
    PATIENTS ||--o{ NOTIFICATIONS : relates_to
    USERS ||--o{ AUDIT_LOGS : performs
    PATIENTS ||--o{ AI_SUMMARIES : summarizes
    MEDICAL_RECORDS ||--o{ AI_SUMMARIES : source_record
    DOCTORS ||--o{ AI_SUMMARIES : reviews

    ROLES {
        bigint id PK
        varchar name UK
        varchar description
    }
    USERS {
        bigint id PK
        varchar username UK
        varchar password
        varchar email UK
        varchar full_name
        bigint role_id FK
        boolean active
    }
    DEPARTMENTS {
        bigint id PK
        varchar name UK
        varchar code UK
        varchar head_doctor_name
        boolean active
    }
    DOCTORS {
        bigint id PK
        bigint user_id FK
        varchar doctor_code UK
        bigint department_id FK
        varchar specialization
        decimal consultation_fee
    }
    PATIENTS {
        bigint id PK
        varchar patient_reg_no UK
        varchar full_name
        date date_of_birth
        varchar gender
        varchar blood_group
        varchar phone
    }
    DOCTOR_AVAILABILITY {
        bigint id PK
        bigint doctor_id FK
        varchar day_of_week
        time start_time
        time end_time
        int slot_duration_minutes
    }
    APPOINTMENTS {
        bigint id PK
        varchar appointment_number UK
        bigint patient_id FK
        bigint doctor_id FK
        bigint department_id FK
        date appointment_date
        time appointment_time
        varchar status
    }
    MEDICAL_RECORDS {
        bigint id PK
        varchar record_number UK
        bigint patient_id FK
        bigint doctor_id FK
        bigint appointment_id FK
        date visit_date
        text symptoms
        text diagnosis
    }
    PRESCRIPTIONS {
        bigint id PK
        varchar prescription_number UK
        bigint patient_id FK
        bigint doctor_id FK
        bigint appointment_id FK
        date prescription_date
    }
    PRESCRIPTION_ITEMS {
        bigint id PK
        bigint prescription_id FK
        varchar medicine_name
        varchar dosage
        varchar frequency
        varchar duration
    }
    BILLS {
        bigint id PK
        varchar bill_number UK
        bigint patient_id FK
        bigint appointment_id FK
        date bill_date
        decimal total_amount
        decimal paid_amount
        decimal remaining_balance
        varchar payment_status
    }
    BILL_ITEMS {
        bigint id PK
        bigint bill_id FK
        varchar item_type
        varchar item_description
        int quantity
        decimal total_price
    }
    PAYMENTS {
        bigint id PK
        varchar receipt_number UK
        bigint bill_id FK
        decimal amount_paid
        varchar payment_method
        datetime payment_date
    }
    NOTIFICATIONS {
        bigint id PK
        bigint user_id FK
        bigint patient_id FK
        varchar type
        varchar title
        boolean is_read
    }
    AUDIT_LOGS {
        bigint id PK
        bigint user_id FK
        varchar username
        varchar action
        varchar module
        timestamp timestamp
    }
    AI_SUMMARIES {
        bigint id PK
        bigint patient_id FK
        bigint medical_record_id FK
        bigint reviewed_by_doctor_id FK
        varchar summary_type
        varchar status
    }
```

---

## 2. System Architecture Diagram

```mermaid
flowchart LR
    Browser["Frontend SPA (HTML5 / Bootstrap 5 / Chart.js)"] -->|REST + JWT Bearer| Security["Spring Security Filter Chain"]
    Security --> Controllers["REST Controllers (13 Modules)"]
    Controllers --> Services["Transactional Service Layer"]
    Services --> JPA["Spring Data JPA / Hibernate"]
    JPA --> MySQL[("MySQL 8 Database (16 Tables, 3NF)")]
    Services -->|HTTP JSON (Non-PII Clinical Text)| FastAPI["Python FastAPI AI Service (:8000)"]
    FastAPI -->|Summary / Insights / Slot Suggestions| Services
```

---

## 3. Data Flow Diagram — Level 0 (Context Diagram)

```mermaid
flowchart TD
    Admin["Hospital Admin"] -->|User Mgmt, Dept/Doctor Config, Reports| HMS["Smart Hospital Management System (DBMS)"]
    HMS -->|Dashboards, Analytics, Audit Logs| Admin

    Doctor["Medical Doctor"] -->|Diagnoses, Prescriptions, AI Review| HMS
    HMS -->|Patient History, Schedules, AI Summaries| Doctor

    Receptionist["Receptionist"] -->|Patient Registration, Bookings, Payments| HMS
    HMS -->|Invoices, Receipts, Slot Availability| Receptionist
```

---

## 4. Data Flow Diagram — Level 1 (Core Clinical & Billing Flow)

```mermaid
flowchart TD
    P1["1.0 Auth & RBAC"] -->|JWT Session| P2["2.0 Patient & Staff Mgmt"]
    P2 -->|Patient/Doctor IDs| P3["3.0 Appointment & Slot Engine"]
    P3 -->|Booked Visit| P4["4.0 Clinical Records & Prescriptions"]
    P4 -->|Clinical Notes| P7["7.0 AI Summarization & Insights"]
    P7 -->|Doctor Approval| DB6[("ai_summaries")]
    P3 -->|Completed Visit| P5["5.0 Billing & Multi-Payment Engine"]
    P5 -->|Invoices & Receipts| DB5[("bills / payments")]
    P2 --> DB1[("patients / doctors / departments")]
    P3 --> DB2[("appointments")]
    P4 --> DB3[("medical_records / prescriptions")]
    P1 --> DB4[("users / audit_logs")]
    P3 -->|Status Events| P6["6.0 Notifications & Audit Trail"]
    P5 -->|Payment Events| P6
```

---

## 5. Use Case Diagram

```mermaid
flowchart LR
    subgraph Actors
        A["Admin"]
        D["Doctor"]
        R["Receptionist"]
    end

    subgraph System["Smart Hospital Management System"]
        UC1["Login / Change Password"]
        UC2["Manage Users & View Audit Logs"]
        UC3["Manage Doctors & Departments"]
        UC4["Register & Search Patients"]
        UC5["Book / Reschedule / Cancel Appointments"]
        UC6["Create Medical Records & Prescriptions"]
        UC7["Generate & Approve AI Clinical Summaries"]
        UC8["Generate Bills & Record Multiple Payments"]
        UC9["View Analytics Dashboard & Export CSV Reports"]
    end

    A --> UC1
    A --> UC2
    A --> UC3
    A --> UC9

    D --> UC1
    D --> UC4
    D --> UC5
    D --> UC6
    D --> UC7

    R --> UC1
    R --> UC4
    R --> UC5
    R --> UC8
    R --> UC9
```
