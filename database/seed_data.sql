-- ============================================================================
-- SMART HOSPITAL MANAGEMENT AND PATIENT MEDICAL RECORDS SYSTEM
-- DBMS MINI-PROJECT (2026-2027)
-- Synthetic Seed Data Script
-- ============================================================================

USE `smart_hospital_db`;

SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------------------------------------------------------
-- 1. SEED ROLES
-- ----------------------------------------------------------------------------
INSERT INTO `roles` (`id`, `name`, `description`) VALUES
(1, 'ROLE_ADMIN', 'Hospital Administrator with full system and user management access'),
(2, 'ROLE_DOCTOR', 'Medical Doctor with patient records and prescription management access'),
(3, 'ROLE_RECEPTIONIST', 'Front-desk Receptionist managing patient intake, appointments and billing');

-- ----------------------------------------------------------------------------
-- 2. SEED USERS (Passwords: admin123, doctor123, recep123)
-- ----------------------------------------------------------------------------
INSERT INTO `users` (`id`, `username`, `password`, `email`, `full_name`, `phone`, `role_id`, `active`) VALUES
(1, 'admin', '$2a$10$1E4znZ1W.q3a.mZQYd5zxOeka6.6LdpwGzZCaAkuw7KyvVA9vubey', 'admin@smarthospital.org', 'System Administrator', '9876543210', 1, TRUE),
(2, 'dr.amit', '$2a$10$pN2YFy86MS6r7K85GAGl1uMUKsgIWu8scwq.D6IBAeMwnd3y2hzMO', 'amit.sharma@smarthospital.org', 'Dr. Amit Sharma', '9876500001', 2, TRUE),
(3, 'dr.priya', '$2a$10$pN2YFy86MS6r7K85GAGl1uMUKsgIWu8scwq.D6IBAeMwnd3y2hzMO', 'priya.verma@smarthospital.org', 'Dr. Priya Verma', '9876500002', 2, TRUE),
(4, 'dr.rajesh', '$2a$10$pN2YFy86MS6r7K85GAGl1uMUKsgIWu8scwq.D6IBAeMwnd3y2hzMO', 'rajesh.patel@smarthospital.org', 'Dr. Rajesh Patel', '9876500003', 2, TRUE),
(5, 'dr.sunita', '$2a$10$pN2YFy86MS6r7K85GAGl1uMUKsgIWu8scwq.D6IBAeMwnd3y2hzMO', 'sunita.rao@smarthospital.org', 'Dr. Sunita Rao', '9876500004', 2, TRUE),
(6, 'dr.vikram', '$2a$10$pN2YFy86MS6r7K85GAGl1uMUKsgIWu8scwq.D6IBAeMwnd3y2hzMO', 'vikram.mehta@smarthospital.org', 'Dr. Vikram Mehta', '9876500005', 2, TRUE),
(7, 'receptionist', '$2a$10$7kiREaS32xVk9LC78TofPeqTKlTduuwHEiigvkpIGS491Y4QFf3Iq', 'reception@smarthospital.org', 'Aarav Gupta', '9876500009', 3, TRUE);

-- ----------------------------------------------------------------------------
-- 3. SEED DEPARTMENTS
-- ----------------------------------------------------------------------------
INSERT INTO `departments` (`id`, `name`, `code`, `description`, `head_doctor_name`, `location`, `active`) VALUES
(1, 'Cardiology', 'CARD', 'Comprehensive heart and cardiovascular disease diagnostic and treatment center', 'Dr. Amit Sharma', 'Block A, 2nd Floor', TRUE),
(2, 'Neurology', 'NEUR', 'Advanced brain, spine and nervous system medical care', 'Dr. Priya Verma', 'Block B, 3rd Floor', TRUE),
(3, 'Orthopedics', 'ORTH', 'Bone, joint, spine and musculoskeletal trauma center', 'Dr. Rajesh Patel', 'Block A, 1st Floor', TRUE),
(4, 'Dermatology', 'DERM', 'Clinical skin, hair and nail treatments and allergy clinics', 'Dr. Sunita Rao', 'Block C, Ground Floor', TRUE),
(5, 'Pediatrics', 'PED', 'Child healthcare, vaccinations and adolescent medicine', 'Dr. Sneha Joshi', 'Block B, 1st Floor', TRUE),
(6, 'General Medicine', 'GEN', 'Primary care, fever clinic, diabetes and general internal medicine', 'Dr. Vikram Mehta', 'Block A, Ground Floor', TRUE),
(7, 'Gynecology', 'GYN', 'Maternal care, obstetrics and women health services', 'Dr. Ananya Sen', 'Block C, 2nd Floor', TRUE);

-- ----------------------------------------------------------------------------
-- 4. SEED DOCTORS
-- ----------------------------------------------------------------------------
INSERT INTO `doctors` (`id`, `user_id`, `doctor_code`, `full_name`, `email`, `phone`, `department_id`, `specialization`, `qualification`, `experience_years`, `consultation_fee`, `room_number`, `available_days`, `active`) VALUES
(1, 2, 'DOC-1001', 'Dr. Amit Sharma', 'amit.sharma@smarthospital.org', '9876500001', 1, 'Cardiology', 'MBBS, MD (Medicine), DM (Cardiology)', 14, 800.00, 'Room 204', 'Monday,Wednesday,Friday', TRUE),
(2, 3, 'DOC-1002', 'Dr. Priya Verma', 'priya.verma@smarthospital.org', '9876500002', 2, 'Neurology', 'MBBS, MD, DM (Neurology)', 11, 900.00, 'Room 310', 'Tuesday,Thursday,Saturday', TRUE),
(3, 4, 'DOC-1003', 'Dr. Rajesh Patel', 'rajesh.patel@smarthospital.org', '9876500003', 3, 'Orthopedics', 'MBBS, MS (Orthopedics), M.Ch', 16, 750.00, 'Room 105', 'Monday,Tuesday,Thursday,Friday', TRUE),
(4, 5, 'DOC-1004', 'Dr. Sunita Rao', 'sunita.rao@smarthospital.org', '9876500004', 4, 'Dermatology', 'MBBS, MD (Dermatology)', 9, 600.00, 'Room 012', 'Monday,Wednesday,Friday', TRUE),
(5, 6, 'DOC-1005', 'Dr. Vikram Mehta', 'vikram.mehta@smarthospital.org', '9876500005', 6, 'General Medicine', 'MBBS, MD (General Medicine)', 12, 500.00, 'Room 008', 'Monday,Tuesday,Wednesday,Thursday,Friday,Saturday', TRUE);

-- ----------------------------------------------------------------------------
-- 5. SEED DOCTOR AVAILABILITY
-- ----------------------------------------------------------------------------
INSERT INTO `doctor_availability` (`doctor_id`, `day_of_week`, `start_time`, `end_time`, `slot_duration_minutes`, `is_active`) VALUES
(1, 'MONDAY', '09:00:00', '13:00:00', 30, TRUE),
(1, 'WEDNESDAY', '09:00:00', '13:00:00', 30, TRUE),
(1, 'FRIDAY', '09:00:00', '13:00:00', 30, TRUE),
(2, 'TUESDAY', '10:00:00', '14:00:00', 30, TRUE),
(2, 'THURSDAY', '10:00:00', '14:00:00', 30, TRUE),
(2, 'SATURDAY', '10:00:00', '13:00:00', 30, TRUE),
(3, 'MONDAY', '14:00:00', '18:00:00', 30, TRUE),
(3, 'THURSDAY', '14:00:00', '18:00:00', 30, TRUE),
(4, 'MONDAY', '09:30:00', '13:30:00', 30, TRUE),
(4, 'FRIDAY', '09:30:00', '13:30:00', 30, TRUE),
(5, 'MONDAY', '09:00:00', '17:00:00', 30, TRUE),
(5, 'TUESDAY', '09:00:00', '17:00:00', 30, TRUE),
(5, 'WEDNESDAY', '09:00:00', '17:00:00', 30, TRUE),
(5, 'THURSDAY', '09:00:00', '17:00:00', 30, TRUE),
(5, 'FRIDAY', '09:00:00', '17:00:00', 30, TRUE);

-- ----------------------------------------------------------------------------
-- 6. SEED PATIENTS
-- ----------------------------------------------------------------------------
INSERT INTO `patients` (`id`, `patient_reg_no`, `full_name`, `date_of_birth`, `gender`, `blood_group`, `phone`, `email`, `address`, `emergency_contact_name`, `emergency_contact_phone`, `allergies`, `medical_history`) VALUES
(1, 'PAT-2026-001', 'Rohan Kulkarni', '1985-04-12', 'MALE', 'B+', '9822011223', 'rohan.kulkarni@example.com', 'Flat 402, Shivajinagar, Pune', 'Snehal Kulkarni (Wife)', '9822011224', 'Penicillin', 'Hypertension diagnosed 2021'),
(2, 'PAT-2026-002', 'Meera Nambiar', '1992-08-25', 'FEMALE', 'O+', '9845033445', 'meera.nambiar@example.com', '12 Indiranagar 100ft Rd, Bengaluru', 'Suresh Nambiar (Father)', '9845033446', 'None known', 'Migraine with aura since 2019'),
(3, 'PAT-2026-003', 'Karan Singhania', '1978-11-03', 'MALE', 'A+', '9811055667', 'karan.s@example.com', 'B-14 Greater Kailash 1, New Delhi', 'Pooja Singhania (Wife)', '9811055668', 'Sulfa drugs', 'Type 2 Diabetes Mellitus, Dyslipidemia'),
(4, 'PAT-2026-004', 'Ananya Deshmukh', '2001-02-18', 'FEMALE', 'AB+', '9766077889', 'ananya.d@example.com', 'A-301 Baner Heights, Pune', 'Sunil Deshmukh (Father)', '9766077890', 'Dust mites, Aspirin', 'Allergic dermatitis, mild asthma'),
(5, 'PAT-2026-005', 'Harish Chandra', '1962-06-30', 'MALE', 'O-', '9443099001', 'harish.chandra@example.com', '77 Anna Nagar East, Chennai', 'Lakshmi Chandra (Wife)', '9443099002', 'None known', 'Osteoarthritis of bilateral knees, Coronary Angioplasty 2022'),
(6, 'PAT-2026-006', 'Pooja Bhatt', '1995-12-14', 'FEMALE', 'B-', '9988112233', 'pooja.bhatt@example.com', 'Plot 88 Jubilee Hills, Hyderabad', 'Ramesh Bhatt (Brother)', '9988112234', 'Ibuprofen', 'Recurrent tension headaches');

-- ----------------------------------------------------------------------------
-- 7. SEED APPOINTMENTS
-- ----------------------------------------------------------------------------
INSERT INTO `appointments` (`id`, `appointment_number`, `patient_id`, `doctor_id`, `department_id`, `appointment_date`, `appointment_time`, `status`, `reason`, `created_by_user_id`) VALUES
(1, 'APT-2026-001', 1, 1, 1, '2026-11-20', '09:30:00', 'COMPLETED', 'Routine cardiology review and ECG assessment for mild chest tightness', 7),
(2, 'APT-2026-002', 2, 2, 2, '2026-11-21', '10:30:00', 'COMPLETED', 'Severe pulsating headache on right side accompanied by nausea and photophobia', 7),
(3, 'APT-2026-003', 3, 5, 6, '2026-11-22', '11:00:00', 'COMPLETED', 'Uncontrolled fasting glucose levels and chronic fatigue evaluation', 7),
(4, 'APT-2026-004', 4, 4, 4, '2026-11-24', '10:00:00', 'CONFIRMED', 'Eczematous dry rashes on bilateral forearms and severe pruritus', 7),
(5, 'APT-2026-005', 5, 3, 3, '2026-11-25', '14:30:00', 'CONFIRMED', 'Knee joint pain exacerbation during stair climbing and morning stiffness', 7),
(6, 'APT-2026-006', 6, 2, 2, '2026-11-26', '11:30:00', 'PENDING', 'Follow-up for neuro headache management and sleep disturbance', 7);

-- ----------------------------------------------------------------------------
-- 8. SEED MEDICAL RECORDS
-- ----------------------------------------------------------------------------
INSERT INTO `medical_records` (`id`, `record_number`, `patient_id`, `doctor_id`, `appointment_id`, `visit_date`, `symptoms`, `diagnosis`, `treatment_notes`, `follow_up_recommendations`) VALUES
(1, 'MED-2026-001', 1, 1, 1, '2026-11-20', 
'Exertional dyspnea on brisk walking, occasional retrosternal discomfort. BP 138/88 mmHg, Pulse 76 bpm.',
'Stage 1 Essential Hypertension with mild angina-equivalent symptoms. 2D Echo shows normal LVEF 60%, no regional wall motion abnormalities.',
'Advised dietary sodium restriction (<2g/day), daily 30-min aerobic walking. Prescribed Telmisartan 40mg and Atorvastatin 10mg.',
'Review in Cardiology OPD after 4 weeks with fresh lipid profile and serum electrolytes.'),

(2, 'MED-2026-002', 2, 2, 2, '2026-11-21',
'Unilateral throbbing fronto-temporal headache lasting 14 hours. Marked phonophobia and nausea.',
'Acute Episode of Migraine without Aura. Cranial nerves normal. No focal neurological deficits.',
'Prescribed acute abortive therapy with Zolmitriptan 2.5mg and Prochlorperazine. Advised migraine trigger diary maintaining sleep hygiene.',
'Follow up in 2 weeks or SOS if frequency exceeds 3 episodes per week.'),

(3, 'MED-2026-003', 3, 5, 3, '2026-11-22',
'Polyuria, polydipsia, fatigue. Fasting Blood Sugar 186 mg/dL, HbA1c 8.2%. BMI 28.4.',
'Uncontrolled Type 2 Diabetes Mellitus with Metabolic Syndrome.',
'Titrated Metformin to 1000mg BD. Added Empagliflozin 10mg OD morning. Referred to clinical clinical nutritionist for 1500 kcal diabetic diet.',
'Repeat FBS/PPBS in 15 days; repeat HbA1c in 3 months.');

-- ----------------------------------------------------------------------------
-- 9. SEED PRESCRIPTIONS
-- ----------------------------------------------------------------------------
INSERT INTO `prescriptions` (`id`, `prescription_number`, `patient_id`, `doctor_id`, `appointment_id`, `prescription_date`, `general_advice`) VALUES
(1, 'RX-2026-001', 1, 1, 1, '2026-11-20', 'Low salt diet, avoid strenuous unaccustomed weight lifting, maintain regular blood pressure monitoring log'),
(2, 'RX-2026-002', 2, 2, 2, '2026-11-21', 'Rest in quiet dark room during headache attack, adequate hydration (2.5L/day), avoid skipping meals'),
(3, 'RX-2026-003', 3, 5, 3, '2026-11-22', 'Strict diabetic diet, 45 minutes brisk walking daily, foot care examination daily');

-- ----------------------------------------------------------------------------
-- 10. SEED PRESCRIPTION ITEMS
-- ----------------------------------------------------------------------------
INSERT INTO `prescription_items` (`prescription_id`, `medicine_name`, `dosage`, `frequency`, `duration`, `instructions`) VALUES
(1, 'Tab. Telmisartan', '40 mg', '1-0-0 (Morning)', '30 Days', 'Take after breakfast with water'),
(1, 'Tab. Atorvastatin', '10 mg', '0-0-1 (Night)', '30 Days', 'Take after dinner at bedtime'),
(2, 'Tab. Zolmitriptan', '2.5 mg', '1 tablet SOS', '5 Days', 'Take at onset of severe headache; max 2 doses in 24 hrs'),
(2, 'Tab. Naproxen', '250 mg', '1-0-1 (After Food)', '3 Days', 'For accompanying neck and cranial tenderness'),
(3, 'Tab. Metformin SR', '1000 mg', '1-0-1 (With Meals)', '30 Days', 'Take immediately after lunch and dinner'),
(3, 'Tab. Empagliflozin', '10 mg', '1-0-0 (Morning)', '30 Days', 'Take morning before food with plenty of water');

-- ----------------------------------------------------------------------------
-- 11. SEED BILLS
-- ----------------------------------------------------------------------------
INSERT INTO `bills` (`id`, `bill_number`, `patient_id`, `appointment_id`, `bill_date`, `consultation_charges`, `procedure_charges`, `medicine_charges`, `other_charges`, `subtotal`, `discount_amount`, `tax_amount`, `total_amount`, `paid_amount`, `remaining_balance`, `payment_status`, `notes`) VALUES
(1, 'INV-2026-001', 1, 1, '2026-11-20', 800.00, 450.00, 320.00, 0.00, 1570.00, 70.00, 0.00, 1500.00, 1500.00, 0.00, 'PAID', 'Cardiology OPD consultation + 12-lead ECG procedure + pharmacy'),
(2, 'INV-2026-002', 2, 2, '2026-11-21', 900.00, 0.00, 280.00, 0.00, 1180.00, 0.00, 0.00, 1180.00, 1180.00, 0.00, 'PAID', 'Neurology specialist consultation + acute migraine meds'),
(3, 'INV-2026-003', 3, 3, '2026-11-22', 500.00, 600.00, 450.00, 50.00, 1600.00, 100.00, 0.00, 1500.00, 1000.00, 500.00, 'PARTIALLY_PAID', 'General Medicine OPD + HbA1c Lab panel. Partial payment received, 500 balance due');

-- ----------------------------------------------------------------------------
-- 12. SEED BILL ITEMS
-- ----------------------------------------------------------------------------
INSERT INTO `bill_items` (`bill_id`, `item_type`, `item_description`, `quantity`, `unit_price`, `total_price`) VALUES
(1, 'CONSULTATION', 'Cardiology Specialist Consultation (Dr. Amit Sharma)', 1, 800.00, 800.00),
(1, 'PROCEDURE', '12-Lead Electrocardiogram (ECG) Recording', 1, 450.00, 450.00),
(1, 'MEDICINE', 'Telmisartan 40mg (Strip of 10) + Atorvastatin 10mg', 1, 320.00, 320.00),
(2, 'CONSULTATION', 'Neurology Specialist Consultation (Dr. Priya Verma)', 1, 900.00, 900.00),
(2, 'MEDICINE', 'Zolmitriptan & Naproxen Dispensation', 1, 280.00, 280.00),
(3, 'CONSULTATION', 'General Medicine Consultation (Dr. Vikram Mehta)', 1, 500.00, 500.00),
(3, 'LAB_TEST', 'Glycated Hemoglobin (HbA1c) & Fasting Plasma Glucose', 1, 600.00, 600.00),
(3, 'MEDICINE', 'Metformin 1000mg SR + Empagliflozin 10mg', 1, 450.00, 450.00),
(3, 'OTHER', 'Electronic Patient Registration Card Fee', 1, 50.00, 50.00);

-- ----------------------------------------------------------------------------
-- 13. SEED PAYMENTS
-- ----------------------------------------------------------------------------
INSERT INTO `payments` (`id`, `receipt_number`, `bill_id`, `amount_paid`, `payment_method`, `transaction_reference`, `payment_date`, `received_by_user_id`, `payment_status`) VALUES
(1, 'REC-2026-001', 1, 1500.00, 'UPI', 'UPI-REF-99210291039', '2026-11-20 10:15:00', 7, 'SUCCESS'),
(2, 'REC-2026-002', 2, 1180.00, 'CREDIT_CARD', 'CC-REF-4589230198', '2026-11-21 11:20:00', 7, 'SUCCESS'),
(3, 'REC-2026-003', 3, 1000.00, 'CASH', 'CASH-REC-00109', '2026-11-22 12:00:00', 7, 'SUCCESS');

-- ----------------------------------------------------------------------------
-- 14. SEED NOTIFICATIONS
-- ----------------------------------------------------------------------------
INSERT INTO `notifications` (`id`, `user_id`, `patient_id`, `type`, `title`, `message`, `is_read`, `created_at`) VALUES
(1, 1, 1, 'APPOINTMENT_CONFIRMED', 'Appointment Confirmed', 'Appointment APT-2026-001 confirmed for Rohan Kulkarni with Dr. Amit Sharma on 2026-11-20.', TRUE, '2026-11-19 14:00:00'),
(2, 7, 3, 'PAYMENT_PENDING', 'Pending Payment Balance', 'Invoice INV-2026-003 for Karan Singhania has a pending balance of Rs. 500.00.', FALSE, '2026-11-22 12:05:00'),
(3, 2, 4, 'NEW_APPOINTMENT', 'New Appointment Scheduled', 'New appointment APT-2026-004 scheduled with Dr. Sunita Rao for patient Ananya Deshmukh.', FALSE, '2026-11-23 16:30:00');

-- ----------------------------------------------------------------------------
-- 15. SEED AUDIT LOGS
-- ----------------------------------------------------------------------------
INSERT INTO `audit_logs` (`id`, `user_id`, `username`, `role`, `action`, `module`, `record_reference`, `details`, `ip_address`, `timestamp`) VALUES
(1, 1, 'admin', 'ROLE_ADMIN', 'SYSTEM_INIT', 'DATABASE', 'DB_INIT', 'Smart Hospital DBMS initialized with 16 normalized relational tables and seed data', '127.0.0.1', '2026-11-20 08:00:00'),
(2, 7, 'receptionist', 'ROLE_RECEPTIONIST', 'CREATE', 'PATIENT', 'PAT-2026-001', 'Registered new patient Rohan Kulkarni', '192.168.1.15', '2026-11-20 09:00:00'),
(3, 7, 'receptionist', 'ROLE_RECEPTIONIST', 'CREATE', 'APPOINTMENT', 'APT-2026-001', 'Booked appointment with Dr. Amit Sharma', '192.168.1.15', '2026-11-20 09:10:00'),
(4, 2, 'dr.amit', 'ROLE_DOCTOR', 'CREATE', 'MEDICAL_RECORD', 'MED-2026-001', 'Recorded clinical consultation diagnosis: Stage 1 Essential Hypertension', '192.168.1.25', '2026-11-20 10:05:00'),
(5, 7, 'receptionist', 'ROLE_RECEPTIONIST', 'CREATE', 'BILLING', 'INV-2026-001', 'Generated bill for Rs 1500 and collected full payment via UPI', '192.168.1.15', '2026-11-20 10:20:00');

-- ----------------------------------------------------------------------------
-- 16. SEED AI SUMMARIES
-- ----------------------------------------------------------------------------
INSERT INTO `ai_summaries` (`id`, `patient_id`, `medical_record_id`, `summary_type`, `original_text`, `generated_summary`, `highlighted_points`, `reviewed_by_doctor_id`, `status`) VALUES
(1, 1, 1, 'RECORD_SUMMARY', 
'Exertional dyspnea on brisk walking, occasional retrosternal discomfort. BP 138/88 mmHg, Pulse 76 bpm. Stage 1 Essential Hypertension with mild angina-equivalent symptoms. 2D Echo shows normal LVEF 60%, no regional wall motion abnormalities. Advised dietary sodium restriction (<2g/day), daily 30-min aerobic walking. Prescribed Telmisartan 40mg and Atorvastatin 10mg.',
'41-year-old male presenting with exertional dyspnea and retrosternal discomfort. Diagnosed with Stage 1 Hypertension. Normal left ventricular systolic function (EF 60%). Initiated on ARB antihypertensive and statin therapy with lifestyle modifications.',
'• Key Diagnosis: Stage 1 Hypertension\n• Normal LVEF (60%)\n• Medications: Telmisartan 40mg, Atorvastatin 10mg\n• Known Penicillin allergy flagged in record',
1, 'APPROVED');

SET FOREIGN_KEY_CHECKS = 1;
