-- Seed data for patients
-- Note: Encrypted fields would normally be encrypted by the application layer
-- For demo purposes, storing plain text with _ENC suffix to indicate these should be encrypted

INSERT INTO patients (uhid, first_name, last_name, date_of_birth, gender, blood_group, phone_encrypted, email_encrypted,
                     address_encrypted, city, state, pincode, emergency_contact_name, emergency_contact_phone,
                     registration_date, status, created_at) VALUES
-- Recent registrations (today's date will be set by application)
('YRG-20250127-0001', 'Rajesh', 'Kumar', '1975-05-15', 'MALE', 'B+', '9876543210_ENC', 'rajesh.kumar@email.com_ENC',
 '123, MG Road, Koramangala_ENC', 'Bangalore', 'Karnataka', '560034', 'Sunita Kumar', '9876543211', '2025-01-27', 'ACTIVE', CURRENT_TIMESTAMP - INTERVAL '2 hours'),

('YRG-20250127-0002', 'Priya', 'Sharma', '1990-08-22', 'FEMALE', 'O+', '9876543212_ENC', 'priya.sharma@email.com_ENC',
 '456, Indiranagar, 1st Stage_ENC', 'Bangalore', 'Karnataka', '560038', 'Amit Sharma', '9876543213', '2025-01-27', 'ACTIVE', CURRENT_TIMESTAMP - INTERVAL '1 hour'),

('YRG-20250127-0003', 'Mohammed', 'Farooq', '1982-03-10', 'MALE', 'A+', '9876543214_ENC', 'mohammed.f@email.com_ENC',
 '789, Frazer Town, Main Road_ENC', 'Bangalore', 'Karnataka', '560005', 'Ayesha Farooq', '9876543215', '2025-01-27', 'ACTIVE', CURRENT_TIMESTAMP - INTERVAL '30 minutes'),

-- Previous days
('YRG-20250126-0001', 'Lakshmi', 'Narayan', '1968-11-30', 'FEMALE', 'AB+', '9876543216_ENC', 'lakshmi.n@email.com_ENC',
 '234, Jayanagar 4th Block_ENC', 'Bangalore', 'Karnataka', '560041', 'Venkatesh Narayan', '9876543217', '2025-01-26', 'ACTIVE', CURRENT_TIMESTAMP - INTERVAL '1 day'),

('YRG-20250126-0002', 'Suresh', 'Reddy', '1955-07-18', 'MALE', 'O-', '9876543218_ENC', 'suresh.reddy@email.com_ENC',
 '567, BTM Layout, 2nd Stage_ENC', 'Bangalore', 'Karnataka', '560076', 'Anitha Reddy', '9876543219', '2025-01-26', 'ACTIVE', CURRENT_TIMESTAMP - INTERVAL '1 day'),

('YRG-20250125-0001', 'Deepa', 'Menon', '1985-12-05', 'FEMALE', 'B-', '9876543220_ENC', 'deepa.menon@email.com_ENC',
 '890, Whitefield, ITPL Road_ENC', 'Bangalore', 'Karnataka', '560066', 'Rahul Menon', '9876543221', '2025-01-25', 'ACTIVE', CURRENT_TIMESTAMP - INTERVAL '2 days'),

('YRG-20250125-0002', 'Arun', 'Patel', '1978-04-25', 'MALE', 'A-', '9876543222_ENC', 'arun.patel@email.com_ENC',
 '123, HSR Layout, Sector 1_ENC', 'Bangalore', 'Karnataka', '560102', 'Kavita Patel', '9876543223', '2025-01-25', 'ACTIVE', CURRENT_TIMESTAMP - INTERVAL '2 days'),

-- Older registrations
('YRG-20250120-0001', 'Sanjay', 'Gupta', '1992-09-14', 'MALE', 'O+', '9876543224_ENC', 'sanjay.gupta@email.com_ENC',
 '456, Malleshwaram, 8th Cross_ENC', 'Bangalore', 'Karnataka', '560003', 'Pooja Gupta', '9876543225', '2025-01-20', 'ACTIVE', CURRENT_TIMESTAMP - INTERVAL '7 days'),

('YRG-20250120-0002', 'Meena', 'Iyer', '1965-06-08', 'FEMALE', 'AB-', '9876543226_ENC', 'meena.iyer@email.com_ENC',
 '789, Basavanagudi, Bull Temple Road_ENC', 'Bangalore', 'Karnataka', '560004', 'Krishna Iyer', '9876543227', '2025-01-20', 'ACTIVE', CURRENT_TIMESTAMP - INTERVAL '7 days'),

('YRG-20250118-0001', 'Vivek', 'Nair', '1988-02-28', 'MALE', 'B+', '9876543228_ENC', 'vivek.nair@email.com_ENC',
 '234, JP Nagar, 5th Phase_ENC', 'Bangalore', 'Karnataka', '560078', 'Divya Nair', '9876543229', '2025-01-18', 'ACTIVE', CURRENT_TIMESTAMP - INTERVAL '9 days'),

-- More patients with varied profiles
('YRG-20250115-0001', 'Anita', 'Das', '1970-10-12', 'FEMALE', 'A+', '9876543230_ENC', 'anita.das@email.com_ENC',
 '567, Banashankari, 3rd Stage_ENC', 'Bangalore', 'Karnataka', '560085', 'Subhash Das', '9876543231', '2025-01-15', 'ACTIVE', CURRENT_TIMESTAMP - INTERVAL '12 days'),

('YRG-20250115-0002', 'Ramesh', 'Joshi', '1960-01-20', 'MALE', 'O+', '9876543232_ENC', 'ramesh.joshi@email.com_ENC',
 '890, Yelahanka, New Town_ENC', 'Bangalore', 'Karnataka', '560064', 'Savita Joshi', '9876543233', '2025-01-15', 'ACTIVE', CURRENT_TIMESTAMP - INTERVAL '12 days'),

('YRG-20250110-0001', 'Kavitha', 'Rao', '1995-07-03', 'FEMALE', 'B-', '9876543234_ENC', 'kavitha.rao@email.com_ENC',
 '123, Marathahalli, Outer Ring Road_ENC', 'Bangalore', 'Karnataka', '560037', 'Prakash Rao', '9876543235', '2025-01-10', 'ACTIVE', CURRENT_TIMESTAMP - INTERVAL '17 days'),

('YRG-20250110-0002', 'Vikram', 'Singh', '1973-11-27', 'MALE', 'AB+', '9876543236_ENC', 'vikram.singh@email.com_ENC',
 '456, RT Nagar, Main Road_ENC', 'Bangalore', 'Karnataka', '560032', 'Anjali Singh', '9876543237', '2025-01-10', 'ACTIVE', CURRENT_TIMESTAMP - INTERVAL '17 days'),

('YRG-20250108-0001', 'Shanti', 'Pillai', '1958-08-16', 'FEMALE', 'O-', '9876543238_ENC', 'shanti.pillai@email.com_ENC',
 '789, Hebbal, Bellary Road_ENC', 'Bangalore', 'Karnataka', '560024', 'Ravi Pillai', '9876543239', '2025-01-08', 'ACTIVE', CURRENT_TIMESTAMP - INTERVAL '19 days'),

-- Patients from other cities
('YRG-20250105-0001', 'Arjun', 'Verma', '1987-04-09', 'MALE', 'A+', '9876543240_ENC', 'arjun.verma@email.com_ENC',
 '234, Residency Road_ENC', 'Mysore', 'Karnataka', '570001', 'Neha Verma', '9876543241', '2025-01-05', 'ACTIVE', CURRENT_TIMESTAMP - INTERVAL '22 days'),

('YRG-20250105-0002', 'Geeta', 'Bhat', '1963-12-22', 'FEMALE', 'B+', '9876543242_ENC', 'geeta.bhat@email.com_ENC',
 '567, MG Road_ENC', 'Mangalore', 'Karnataka', '575001', 'Mohan Bhat', '9876543243', '2025-01-05', 'ACTIVE', CURRENT_TIMESTAMP - INTERVAL '22 days'),

('YRG-20250103-0001', 'Harish', 'Desai', '1980-06-30', 'MALE', 'O+', '9876543244_ENC', 'harish.desai@email.com_ENC',
 '890, Station Road_ENC', 'Hubli', 'Karnataka', '580020', 'Rekha Desai', '9876543245', '2025-01-03', 'ACTIVE', CURRENT_TIMESTAMP - INTERVAL '24 days'),

('YRG-20250103-0002', 'Indira', 'Hegde', '1976-03-18', 'FEMALE', 'AB-', '9876543246_ENC', 'indira.hegde@email.com_ENC',
 '123, Car Street_ENC', 'Udupi', 'Karnataka', '576101', 'Ganesh Hegde', '9876543247', '2025-01-03', 'ACTIVE', CURRENT_TIMESTAMP - INTERVAL '24 days'),

('YRG-20250101-0001', 'Karthik', 'Shetty', '1991-09-07', 'MALE', 'A-', '9876543248_ENC', 'karthik.shetty@email.com_ENC',
 '456, Temple Road_ENC', 'Manipal', 'Karnataka', '576104', 'Priyanka Shetty', '9876543249', '2025-01-01', 'ACTIVE', CURRENT_TIMESTAMP - INTERVAL '26 days'),

-- Elderly patients
('YRG-20241228-0001', 'Laxman', 'Murthy', '1948-05-11', 'MALE', 'B+', '9876543250_ENC', 'laxman.murthy@email.com_ENC',
 '789, Sadashivanagar_ENC', 'Bangalore', 'Karnataka', '560080', 'Saraswathi Murthy', '9876543251', '2024-12-28', 'ACTIVE', CURRENT_TIMESTAMP - INTERVAL '30 days'),

('YRG-20241228-0002', 'Mangala', 'Rao', '1952-11-04', 'FEMALE', 'O+', '9876543252_ENC', 'mangala.rao@email.com_ENC',
 '234, Rajajinagar, 2nd Block_ENC', 'Bangalore', 'Karnataka', '560010', 'Shankar Rao', '9876543253', '2024-12-28', 'ACTIVE', CURRENT_TIMESTAMP - INTERVAL '30 days'),

-- Young patients
('YRG-20241225-0001', 'Nikhil', 'Kapoor', '2005-07-19', 'MALE', 'A+', '9876543254_ENC', 'nikhil.kapoor@email.com_ENC',
 '567, Electronic City, Phase 1_ENC', 'Bangalore', 'Karnataka', '560100', 'Rajesh Kapoor', '9876543255', '2024-12-25', 'ACTIVE', CURRENT_TIMESTAMP - INTERVAL '33 days'),

('YRG-20241225-0002', 'Sneha', 'Kulkarni', '2008-02-14', 'FEMALE', 'B-', '9876543256_ENC', 'sneha.kulkarni@email.com_ENC',
 '890, Silk Board_ENC', 'Bangalore', 'Karnataka', '560068', 'Vijay Kulkarni', '9876543257', '2024-12-25', 'ACTIVE', CURRENT_TIMESTAMP - INTERVAL '33 days'),

-- Patients with insurance
('YRG-20241220-0001', 'Prakash', 'Agarwal', '1969-10-28', 'MALE', 'O-', '9876543258_ENC', 'prakash.agarwal@email.com_ENC',
 '123, Richmond Road_ENC', 'Bangalore', 'Karnataka', '560025', 'Sunita Agarwal', '9876543259', '2024-12-20', 'ACTIVE', CURRENT_TIMESTAMP - INTERVAL '38 days'),

('YRG-20241220-0002', 'Radha', 'Krishnan', '1974-06-12', 'FEMALE', 'AB+', '9876543260_ENC', 'radha.krishnan@email.com_ENC',
 '456, Brigade Road_ENC', 'Bangalore', 'Karnataka', '560001', 'Mohan Krishnan', '9876543261', '2024-12-20', 'ACTIVE', CURRENT_TIMESTAMP - INTERVAL '38 days'),

-- Additional patients for variety
('YRG-20241215-0001', 'Satish', 'Nambiar', '1983-08-21', 'MALE', 'A+', '9876543262_ENC', 'satish.nambiar@email.com_ENC',
 '789, Cunningham Road_ENC', 'Bangalore', 'Karnataka', '560052', 'Leela Nambiar', '9876543263', '2024-12-15', 'ACTIVE', CURRENT_TIMESTAMP - INTERVAL '43 days'),

('YRG-20241215-0002', 'Usha', 'Srinivas', '1967-01-15', 'FEMALE', 'B+', '9876543264_ENC', 'usha.srinivas@email.com_ENC',
 '234, Palace Road_ENC', 'Bangalore', 'Karnataka', '560020', 'Kumar Srinivas', '9876543265', '2024-12-15', 'ACTIVE', CURRENT_TIMESTAMP - INTERVAL '43 days'),

('YRG-20241210-0001', 'Varun', 'Mehta', '1996-05-03', 'MALE', 'O+', '9876543266_ENC', 'varun.mehta@email.com_ENC',
 '567, Lavelle Road_ENC', 'Bangalore', 'Karnataka', '560001', 'Nisha Mehta', '9876543267', '2024-12-10', 'ACTIVE', CURRENT_TIMESTAMP - INTERVAL '48 days'),

('YRG-20241210-0002', 'Yamini', 'Subramanian', '1972-11-09', 'FEMALE', 'A-', '9876543268_ENC', 'yamini.subramanian@email.com_ENC',
 '890, Residency Road_ENC', 'Bangalore', 'Karnataka', '560025', 'Raman Subramanian', '9876543269', '2024-12-10', 'ACTIVE', CURRENT_TIMESTAMP - INTERVAL '48 days'),

-- Inactive/Special status patients
('YRG-20241205-0001', 'Zaheer', 'Khan', '1957-03-26', 'MALE', 'AB-', '9876543270_ENC', 'zaheer.khan@email.com_ENC',
 '123, Commercial Street_ENC', 'Bangalore', 'Karnataka', '560001', 'Fatima Khan', '9876543271', '2024-12-05', 'INACTIVE', CURRENT_TIMESTAMP - INTERVAL '53 days'),

('YRG-20241201-0001', 'Asha', 'Devi', '1945-12-08', 'FEMALE', 'O+', '9876543272_ENC', 'asha.devi@email.com_ENC',
 '456, Shivajinagar_ENC', 'Bangalore', 'Karnataka', '560051', 'Ramesh Devi', '9876543273', '2024-12-01', 'ACTIVE', CURRENT_TIMESTAMP - INTERVAL '57 days');

-- Update insurance information for some patients
UPDATE patients SET insurance_provider = 'Star Health Insurance', insurance_policy_number = 'STAR2024001' WHERE uhid = 'YRG-20241220-0001';
UPDATE patients SET insurance_provider = 'ICICI Lombard', insurance_policy_number = 'ICICI2024002' WHERE uhid = 'YRG-20241220-0002';
UPDATE patients SET insurance_provider = 'HDFC ERGO', insurance_policy_number = 'HDFC2024003' WHERE uhid = 'YRG-20250120-0001';
UPDATE patients SET insurance_provider = 'Bajaj Allianz', insurance_policy_number = 'BAJAJ2024004' WHERE uhid = 'YRG-20250115-0001';
UPDATE patients SET insurance_provider = 'Max Bupa', insurance_policy_number = 'MAX2024005' WHERE uhid = 'YRG-20250110-0002';

-- Add some patient history records
INSERT INTO patient_history (patient_id, history_type, description, notes, recorded_date, severity, active) VALUES
-- Medical history
((SELECT id FROM patients WHERE uhid = 'YRG-20250127-0001'), 'MEDICAL', 'Diabetes Mellitus Type 2', 'Controlled with Metformin 500mg twice daily', '2025-01-27', NULL, true),
((SELECT id FROM patients WHERE uhid = 'YRG-20250126-0002'), 'MEDICAL', 'Hypertension', 'On Amlodipine 5mg once daily', '2025-01-26', NULL, true),
((SELECT id FROM patients WHERE uhid = 'YRG-20241228-0001'), 'MEDICAL', 'Cataract in both eyes', 'Mature cataract, surgery recommended', '2024-12-28', NULL, true),

-- Surgical history
((SELECT id FROM patients WHERE uhid = 'YRG-20250125-0001'), 'SURGICAL', 'Appendectomy', 'Performed in 2018, no complications', '2025-01-25', NULL, true),
((SELECT id FROM patients WHERE uhid = 'YRG-20241220-0001'), 'SURGICAL', 'LASIK eye surgery', 'Done in 2015 for myopia correction', '2024-12-20', NULL, true),

-- Allergies
((SELECT id FROM patients WHERE uhid = 'YRG-20250127-0002'), 'ALLERGY', 'Penicillin allergy', 'Causes skin rash and itching', '2025-01-27', 'MODERATE', true),
((SELECT id FROM patients WHERE uhid = 'YRG-20250126-0001'), 'ALLERGY', 'Dust allergy', 'Seasonal allergic rhinitis', '2025-01-26', 'MILD', true),
((SELECT id FROM patients WHERE uhid = 'YRG-20250120-0002'), 'ALLERGY', 'Sulfa drug allergy', 'Severe reaction with previous exposure', '2025-01-20', 'SEVERE', true),
((SELECT id FROM patients WHERE uhid = 'YRG-20241228-0002'), 'ALLERGY', 'Tropicamide sensitivity', 'Mild discomfort with dilation drops', '2024-12-28', 'MILD', true),

-- Family history
((SELECT id FROM patients WHERE uhid = 'YRG-20250127-0001'), 'FAMILY', 'Father had diabetes', 'Diagnosed at age 55', '2025-01-27', NULL, true),
((SELECT id FROM patients WHERE uhid = 'YRG-20250125-0002'), 'FAMILY', 'Mother had glaucoma', 'Required treatment in her 60s', '2025-01-25', NULL, true),
((SELECT id FROM patients WHERE uhid = 'YRG-20250120-0001'), 'FAMILY', 'Brother has myopia', 'High degree myopia -8.00D', '2025-01-20', NULL, true);
