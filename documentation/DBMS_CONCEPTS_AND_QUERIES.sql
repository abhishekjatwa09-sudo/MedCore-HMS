-- ============================================================================
-- SMART HOSPITAL MANAGEMENT SYSTEM - DBMS CONCEPTS & SQL DEMONSTRATION
-- B.Tech CSE DBMS Mini-Project (2026-2027)
-- Demonstrates: 3NF Normalization, Joins, Subqueries, Aggregations, Views,
-- Stored Procedures, Triggers, Constraints, and ACID Transactions.
-- ============================================================================

USE `smart_hospital_db`;

-- ----------------------------------------------------------------------------
-- 1. MULTI-TABLE INNER JOIN: Patient Consultation & Billing Summary
-- ----------------------------------------------------------------------------
SELECT 
    a.appointment_number,
    p.patient_reg_no,
    p.full_name AS patient_name,
    d.full_name AS doctor_name,
    dept.name AS department_name,
    a.appointment_date,
    a.status AS appointment_status,
    b.bill_number,
    b.total_amount,
    b.paid_amount,
    b.remaining_balance,
    b.payment_status
FROM appointments a
INNER JOIN patients p ON a.patient_id = p.id
INNER JOIN doctors d ON a.doctor_id = d.id
INNER JOIN departments dept ON a.department_id = dept.id
LEFT JOIN bills b ON b.appointment_id = a.id
ORDER BY a.appointment_date DESC, a.appointment_time ASC;

-- ----------------------------------------------------------------------------
-- 2. GROUP BY + AGGREGATE + HAVING: Department Workload & Revenue Report
-- ----------------------------------------------------------------------------
SELECT 
    dept.code AS dept_code,
    dept.name AS department_name,
    COUNT(DISTINCT doc.id) AS total_doctors,
    COUNT(DISTINCT a.id) AS total_appointments,
    SUM(CASE WHEN a.status = 'COMPLETED' THEN 1 ELSE 0 END) AS completed_visits,
    COALESCE(SUM(b.paid_amount), 0.00) AS collected_revenue
FROM departments dept
LEFT JOIN doctors doc ON doc.department_id = dept.id
LEFT JOIN appointments a ON a.department_id = dept.id
LEFT JOIN bills b ON b.appointment_id = a.id
GROUP BY dept.id, dept.code, dept.name
HAVING COUNT(DISTINCT doc.id) >= 0
ORDER BY total_appointments DESC;

-- ----------------------------------------------------------------------------
-- 3. CORRELATED SUBQUERY: Patients with Above-Average Hospital Spend
-- ----------------------------------------------------------------------------
SELECT 
    p.patient_reg_no,
    p.full_name,
    (SELECT COALESCE(SUM(b2.total_amount), 0) FROM bills b2 WHERE b2.patient_id = p.id) AS patient_total_billed
FROM patients p
WHERE (SELECT COALESCE(SUM(b2.total_amount), 0) FROM bills b2 WHERE b2.patient_id = p.id) > (
    SELECT COALESCE(AVG(total_amount), 0) FROM bills
);

-- ----------------------------------------------------------------------------
-- 4. VIEW: Real-time Patient Clinical & Financial Snapshot
-- ----------------------------------------------------------------------------
CREATE OR REPLACE VIEW vw_patient_overview AS
SELECT 
    p.id AS patient_id,
    p.patient_reg_no,
    p.full_name,
    TIMESTAMPDIFF(YEAR, p.date_of_birth, CURDATE()) AS age,
    p.gender,
    p.blood_group,
    p.allergies,
    COUNT(DISTINCT a.id) AS total_appointments,
    COUNT(DISTINCT mr.id) AS total_medical_records,
    COALESCE(SUM(DISTINCT b.total_amount), 0.00) AS total_billed,
    COALESCE(SUM(DISTINCT b.remaining_balance), 0.00) AS outstanding_balance
FROM patients p
LEFT JOIN appointments a ON a.patient_id = p.id
LEFT JOIN medical_records mr ON mr.patient_id = p.id
LEFT JOIN bills b ON b.patient_id = p.id
GROUP BY p.id, p.patient_reg_no, p.full_name, p.date_of_birth, p.gender, p.blood_group, p.allergies;

SELECT * FROM vw_patient_overview;

-- ----------------------------------------------------------------------------
-- 5. STORED PROCEDURE: Book Appointment with Conflict Prevention (ACID)
-- ----------------------------------------------------------------------------
DELIMITER //
CREATE PROCEDURE sp_book_appointment_safe(
    IN p_appt_no VARCHAR(50),
    IN p_patient_id BIGINT,
    IN p_doctor_id BIGINT,
    IN p_dept_id BIGINT,
    IN p_date DATE,
    IN p_time TIME,
    IN p_reason VARCHAR(500)
)
BEGIN
    DECLARE v_conflict INT DEFAULT 0;

    START TRANSACTION;

    SELECT COUNT(*) INTO v_conflict
    FROM appointments
    WHERE doctor_id = p_doctor_id
      AND appointment_date = p_date
      AND appointment_time = p_time
      AND status <> 'CANCELLED'
    FOR UPDATE;

    IF v_conflict > 0 THEN
        ROLLBACK;
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Appointment conflict: Doctor already booked for this slot.';
    ELSE
        INSERT INTO appointments (
            appointment_number, patient_id, doctor_id, department_id,
            appointment_date, appointment_time, status, reason
        ) VALUES (
            p_appt_no, p_patient_id, p_doctor_id, p_dept_id,
            p_date, p_time, 'CONFIRMED', p_reason
        );
        COMMIT;
    END IF;
END //
DELIMITER ;

-- ----------------------------------------------------------------------------
-- 6. TRIGGER: Audit Log Trigger on New Payment Insert
-- ----------------------------------------------------------------------------
DELIMITER //
CREATE TRIGGER trg_after_payment_insert
AFTER INSERT ON payments
FOR EACH ROW
BEGIN
    INSERT INTO audit_logs (user_id, username, role, action, module, record_reference, details, ip_address)
    VALUES (
        NEW.received_by_user_id,
        'DB_TRIGGER',
        'SYSTEM',
        'PAYMENT_INSERT_TRIGGER',
        'BILLING',
        NEW.receipt_number,
        CONCAT('Database trigger verified payment of Rs. ', NEW.amount_paid, ' via ', NEW.payment_method),
        '127.0.0.1'
    );
END //
DELIMITER ;

-- ----------------------------------------------------------------------------
-- 7. INDEX VERIFICATION & EXPLAIN PLAN
-- ----------------------------------------------------------------------------
EXPLAIN SELECT * FROM appointments WHERE appointment_date = '2026-11-24' AND status = 'CONFIRMED';
SHOW INDEX FROM appointments;
