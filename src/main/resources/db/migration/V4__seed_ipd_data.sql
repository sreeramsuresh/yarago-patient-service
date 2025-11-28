-- IPD Seed Data for Testing
-- Wards, Beds, and Sample Admissions

-- ==================== SEED WARDS ====================
INSERT INTO wards (ward_id, ward_name, ward_type, floor_number, total_beds, available_beds, occupied_beds, description, facilities, nursing_station_phone, is_active, branch_id, created_by) VALUES
('WARD-GEN-001', 'General Ward A', 'GENERAL', 1, 0, 0, 0, 'General ward for standard patient care', ARRAY['Oxygen', 'Call Bell', 'TV'], '080-12345678', TRUE, 'BRANCH-001', 'SYSTEM'),
('WARD-GEN-002', 'General Ward B', 'GENERAL', 1, 0, 0, 0, 'General ward for standard patient care', ARRAY['Oxygen', 'Call Bell'], '080-12345679', TRUE, 'BRANCH-001', 'SYSTEM'),
('WARD-PVT-001', 'Private Ward A', 'PRIVATE', 2, 0, 0, 0, 'Private rooms with attached bathroom', ARRAY['Oxygen', 'AC', 'TV', 'Refrigerator', 'Call Bell'], '080-12345680', TRUE, 'BRANCH-001', 'SYSTEM'),
('WARD-PVT-002', 'Private Ward B', 'SEMI_PRIVATE', 2, 0, 0, 0, 'Semi-private rooms', ARRAY['Oxygen', 'AC', 'TV', 'Call Bell'], '080-12345681', TRUE, 'BRANCH-001', 'SYSTEM'),
('WARD-ICU-001', 'ICU', 'ICU', 3, 0, 0, 0, 'Intensive Care Unit', ARRAY['Oxygen', 'Ventilator', 'Cardiac Monitor', 'Defibrillator'], '080-12345682', TRUE, 'BRANCH-001', 'SYSTEM');

-- ==================== SEED BEDS ====================
-- General Ward A (20 beds)
INSERT INTO beds (bed_id, bed_number, ward_id, bed_type, status, daily_charges, is_active, created_by)
SELECT
    'BED-GEN-A-' || LPAD(n::text, 3, '0'),
    'A' || LPAD(n::text, 2, '0'),
    (SELECT id FROM wards WHERE ward_id = 'WARD-GEN-001'),
    'STANDARD',
    'AVAILABLE',
    500.00,
    TRUE,
    'SYSTEM'
FROM generate_series(1, 20) n;

-- General Ward B (20 beds)
INSERT INTO beds (bed_id, bed_number, ward_id, bed_type, status, daily_charges, is_active, created_by)
SELECT
    'BED-GEN-B-' || LPAD(n::text, 3, '0'),
    'B' || LPAD(n::text, 2, '0'),
    (SELECT id FROM wards WHERE ward_id = 'WARD-GEN-002'),
    'STANDARD',
    'AVAILABLE',
    500.00,
    TRUE,
    'SYSTEM'
FROM generate_series(1, 20) n;

-- Private Ward A (10 beds)
INSERT INTO beds (bed_id, bed_number, ward_id, bed_type, status, daily_charges, is_active, created_by)
SELECT
    'BED-PVT-A-' || LPAD(n::text, 3, '0'),
    'P' || LPAD(n::text, 2, '0'),
    (SELECT id FROM wards WHERE ward_id = 'WARD-PVT-001'),
    'DELUXE',
    'AVAILABLE',
    2000.00,
    TRUE,
    'SYSTEM'
FROM generate_series(1, 10) n;

-- Semi-Private Ward B (15 beds)
INSERT INTO beds (bed_id, bed_number, ward_id, bed_type, status, daily_charges, is_active, created_by)
SELECT
    'BED-PVT-B-' || LPAD(n::text, 3, '0'),
    'S' || LPAD(n::text, 2, '0'),
    (SELECT id FROM wards WHERE ward_id = 'WARD-PVT-002'),
    'DELUXE',
    'AVAILABLE',
    1500.00,
    TRUE,
    'SYSTEM'
FROM generate_series(1, 15) n;

-- ICU (8 beds)
INSERT INTO beds (bed_id, bed_number, ward_id, bed_type, status, daily_charges, is_active, created_by)
SELECT
    'BED-ICU-' || LPAD(n::text, 3, '0'),
    'ICU-' || LPAD(n::text, 2, '0'),
    (SELECT id FROM wards WHERE ward_id = 'WARD-ICU-001'),
    'ICU',
    'AVAILABLE',
    5000.00,
    TRUE,
    'SYSTEM'
FROM generate_series(1, 8) n;

-- Mark some beds as under maintenance
UPDATE beds SET status = 'MAINTENANCE', notes = 'AC repair in progress'
WHERE bed_number IN ('A05', 'B10');

-- Mark some beds as blocked
UPDATE beds SET status = 'BLOCKED', notes = 'Reserved for emergency surgeries'
WHERE bed_number IN ('ICU-07', 'ICU-08');

-- ==================== SAMPLE ADMISSIONS ====================
-- Create some sample admissions (only if patients exist)
DO $$
DECLARE
    patient_record RECORD;
    ward_gen_id BIGINT;
    bed_gen_id BIGINT;
    admission_counter INTEGER := 1;
BEGIN
    -- Get first general ward and an available bed
    SELECT id INTO ward_gen_id FROM wards WHERE ward_id = 'WARD-GEN-001' LIMIT 1;
    SELECT id INTO bed_gen_id FROM beds WHERE ward_id = ward_gen_id AND status = 'AVAILABLE' LIMIT 1;

    -- Create admission for first 3 patients if they exist
    FOR patient_record IN
        SELECT * FROM patients WHERE deleted = FALSE ORDER BY id LIMIT 3
    LOOP
        -- Insert admission
        INSERT INTO admissions (
            admission_id, admission_number,
            patient_id, patient_name, patient_uhid, patient_phone, patient_age, patient_gender,
            admission_date, admission_time, admission_type, admission_category,
            ward_id, ward_name, bed_id, bed_number,
            primary_doctor_id, primary_doctor_name,
            department_id, department_name,
            provisional_diagnosis, chief_complaint,
            medical_history, allergies,
            temperature, blood_pressure, pulse, respiratory_rate, spo2, weight, height,
            status, advance_amount, estimated_charges,
            attendant_name, attendant_phone, attendant_relation,
            emergency_contact_name, emergency_contact_phone,
            branch_id, created_by, created_by_name
        ) VALUES (
            'ADM-' || TO_CHAR(CURRENT_DATE, 'YYYYMMDD') || '-' || LPAD(admission_counter::text, 4, '0'),
            'ADM-' || TO_CHAR(CURRENT_DATE, 'YYYYMMDD') || '-' || LPAD(admission_counter::text, 4, '0'),
            patient_record.id,
            patient_record.first_name || ' ' || patient_record.last_name,
            patient_record.uhid,
            patient_record.emergency_contact_phone,
            EXTRACT(YEAR FROM AGE(patient_record.date_of_birth)),
            patient_record.gender,
            CURRENT_DATE,
            CURRENT_TIME,
            CASE WHEN admission_counter = 1 THEN 'EMERGENCY' ELSE 'PLANNED' END,
            CASE WHEN admission_counter <= 2 THEN 'SURGERY' ELSE 'OBSERVATION' END,
            ward_gen_id,
            'General Ward A',
            bed_gen_id,
            (SELECT bed_number FROM beds WHERE id = bed_gen_id),
            'DOC-001',
            'Dr. Rajesh Kumar',
            'DEPT-OPH-001',
            'Ophthalmology',
            CASE
                WHEN admission_counter = 1 THEN 'Cataract in right eye'
                WHEN admission_counter = 2 THEN 'Retinal detachment'
                ELSE 'Glaucoma management'
            END,
            CASE
                WHEN admission_counter = 1 THEN 'Blurred vision and difficulty seeing at night'
                WHEN admission_counter = 2 THEN 'Sudden vision loss and floaters'
                ELSE 'High eye pressure and headaches'
            END,
            'No significant past medical history',
            'No known drug allergies',
            98.6, '120/80', 72, 16, 98, 65.5, 165.0,
            'ADMITTED',
            10000.00,
            50000.00,
            patient_record.emergency_contact_name,
            patient_record.emergency_contact_phone,
            'Son',
            patient_record.emergency_contact_name,
            patient_record.emergency_contact_phone,
            'BRANCH-001',
            'SYSTEM',
            'System Administrator'
        );

        -- Update bed status to OCCUPIED
        UPDATE beds
        SET
            status = 'OCCUPIED',
            current_patient_id = patient_record.id,
            current_patient_name = patient_record.first_name || ' ' || patient_record.last_name,
            current_admission_id = (SELECT id FROM admissions WHERE admission_number = 'ADM-' || TO_CHAR(CURRENT_DATE, 'YYYYMMDD') || '-' || LPAD(admission_counter::text, 4, '0')),
            admission_date = CURRENT_TIMESTAMP,
            updated_at = CURRENT_TIMESTAMP
        WHERE id = bed_gen_id;

        -- Get next available bed
        SELECT id INTO bed_gen_id FROM beds WHERE ward_id = ward_gen_id AND status = 'AVAILABLE' LIMIT 1;

        admission_counter := admission_counter + 1;
    END LOOP;

    -- Add initial vitals for admissions
    INSERT INTO admission_vitals (admission_id, recorded_at, temperature, blood_pressure, pulse, respiratory_rate, spo2, notes, recorded_by, recorded_by_name)
    SELECT
        id,
        created_at,
        temperature,
        blood_pressure,
        pulse,
        respiratory_rate,
        spo2,
        'Initial admission vitals',
        created_by,
        created_by_name
    FROM admissions
    WHERE status = 'ADMITTED';

    -- Add bed charges for all admissions
    INSERT INTO admission_charges (admission_id, charge_type, description, amount, quantity, charge_date, added_by, added_by_name)
    SELECT
        a.id,
        'BED',
        'Bed charges for ' || a.bed_number,
        (SELECT daily_charges FROM beds WHERE id = a.bed_id),
        1,
        CURRENT_DATE,
        'SYSTEM',
        'System Administrator'
    FROM admissions a
    WHERE a.status = 'ADMITTED';

EXCEPTION WHEN OTHERS THEN
    RAISE NOTICE 'Error creating sample admissions: %', SQLERRM;
END $$;

-- ==================== UPDATE STATISTICS ====================
-- This ensures ward counts are accurate after bed creation
UPDATE wards w
SET
    total_beds = (SELECT COUNT(*) FROM beds WHERE ward_id = w.id AND deleted = FALSE),
    available_beds = (SELECT COUNT(*) FROM beds WHERE ward_id = w.id AND status = 'AVAILABLE' AND deleted = FALSE),
    occupied_beds = (SELECT COUNT(*) FROM beds WHERE ward_id = w.id AND status = 'OCCUPIED' AND deleted = FALSE);
