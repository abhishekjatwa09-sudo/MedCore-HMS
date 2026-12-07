# Smart Hospital Management and Patient Medical Records System (MedCore HMS)

**B.Tech CSE DBMS Mini-Project (Academic Year 2026–2027)**

---

## 1. Project Overview
MedCore HMS is a full-stack hospital management and electronic medical records (EMR) platform built on a 3NF-normalized **MySQL 8** relational database, a layered **Java 17 + Spring Boot** REST backend secured with **JWT & BCrypt**, a responsive **Bootstrap 5 + Chart.js** SaaS frontend, and an optional **Python FastAPI** AI-assisted analytics microservice.

---

## 2. Folder Structure
```text
SmartHospitalDBMS/
├── backend/                  # Java 17 + Spring Boot + Maven + JPA + Spring Security
├── frontend/                 # HTML5 + CSS3 + JavaScript + Bootstrap 5 + Chart.js
├── ai-service/               # Python FastAPI AI-Assisted Analytics Microservice
├── database/                 # MySQL 8 3NF Schema (16 tables), Seed Data & Init Scripts
└── documentation/            # ER/DFD/Use-Case/Arch Diagrams, SQL Queries, Postman & Report
```

---

## 3. Prerequisites
- **Java JDK 17** (`java -version`)
- **MySQL Server 8.0+** (`mysql --version`)
- **Python 3.10+** (optional, for the FastAPI AI microservice)
- **Postman** (optional, for importing `documentation/SmartHospital_Postman_Collection.json`)

---

## 4. Step-by-Step Installation & Execution Guide

### Step 1: Configure & Seed MySQL 8 Database
1. Ensure MySQL 8 service is running on `localhost:3306`.
2. Run the interactive PowerShell initializer from the project root (it prompts securely for your MySQL root password without storing it in shell history):
   ```powershell
   .\database\init_database.ps1
   ```
   *Alternatively*, open MySQL Workbench or MySQL CLI (`mysql -u root -p`) and execute:
   ```sql
   SOURCE C:/SmartHospitalDBMS/database/db_setup.sql;
   ```
3. Verify 16 tables exist inside `smart_hospital_db`:
   ```sql
   USE smart_hospital_db;
   SHOW TABLES;
   ```

### Step 2: Configure Environment Variables & Run Spring Boot Backend
Set your MySQL password in the terminal session before launching Spring Boot (never hardcode production credentials in git-tracked files):
```powershell
cd backend
$env:DB_URL="jdbc:mysql://localhost:3306/smart_hospital_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC"
$env:DB_USERNAME="root"
$env:DB_PASSWORD="YOUR_MYSQL_PASSWORD"
.\mvnw.cmd spring-boot:run
```
The Spring Boot server starts on **`http://localhost:8080`** and automatically serves the complete frontend UI as well!

### Step 3 (Optional): Run Python FastAPI AI Microservice
```powershell
cd ai-service
python -m venv venv
.\venv\Scripts\activate
pip install -r requirements.txt
uvicorn main:app --host 0.0.0.0 --port 8000 --reload
```
- FastAPI Swagger docs: `http://localhost:8000/docs`
- Note: If the Python FastAPI service is stopped, the Spring Boot backend automatically falls back to its built-in deterministic clinical organizer so core workflows never break.

---

## 5. Default Demo Credentials
| Role | Username | Password | Access Scope |
| :--- | :--- | :--- | :--- |
| **Administrator** | `admin` | `admin123` | Full access: Users, Audit Logs, Doctors, Departments, Patients, Billing, Analytics, Reports |
| **Doctor** | `dr.amit` | `doctor123` | Patients, Appointments, Medical Records, Prescriptions, AI Summaries & Review, Reports |
| **Receptionist** | `receptionist` | `recep123` | Patients, Appointments, Billing, Payments, Reports, Notifications |

---

## 6. Running Automated Tests
```powershell
cd backend
.\mvnw.cmd test
```
