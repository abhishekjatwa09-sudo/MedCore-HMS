-- ============================================================================
-- Migration V2: Enforce 10-digit numeric & unique mobile number on patients
-- Safe, non-destructive migration for existing smart_hospital_db installations.
-- Note: Run pre-flight checks BEFORE executing ALTER TABLE statements.
-- ============================================================================

USE `smart_hospital_db`;

-- Step 1: Pre-flight inspection queries (read-only)
-- Invalid mobile numbers (not exactly 10 digits 0-9):
SELECT id, patient_reg_no, full_name, phone
FROM patients
WHERE phone IS NULL OR phone NOT REGEXP '^[0-9]{10}$';

-- Duplicate mobile numbers:
SELECT phone, COUNT(*) AS occurrence_count, GROUP_CONCAT(patient_reg_no) AS affected_patients
FROM patients
GROUP BY phone
HAVING COUNT(*) > 1;

-- Step 2: Apply VARCHAR(10), UNIQUE, and CHECK constraints on patients.phone
ALTER TABLE `patients`
    MODIFY COLUMN `phone` VARCHAR(10) NOT NULL,
    ADD CONSTRAINT `uk_patients_phone` UNIQUE (`phone`),
    ADD CONSTRAINT `chk_patients_phone_10_digits` CHECK (`phone` REGEXP '^[0-9]{10}$');
