-- Patient Service Database Schema
-- Version 1.0 - Initial schema with encrypted fields

-- Create patients table
CREATE TABLE patients (
    id BIGSERIAL PRIMARY KEY,
    uhid VARCHAR(20) NOT NULL UNIQUE,
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    date_of_birth DATE,
    gender VARCHAR(10),
    blood_group VARCHAR(10),

    -- Encrypted PII fields
    phone_encrypted VARCHAR(500),
    email_encrypted VARCHAR(500),
    address_encrypted TEXT,
    aadhar_number_encrypted VARCHAR(500),

    city VARCHAR(100),
    state VARCHAR(100),
    pincode VARCHAR(10),
    emergency_contact_name VARCHAR(100),
    emergency_contact_phone VARCHAR(20),
    insurance_provider VARCHAR(100),
    insurance_policy_number VARCHAR(50),
    referred_by VARCHAR(100),
    registration_date DATE,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    profile_image_url VARCHAR(500),
    notes TEXT,

    -- Audit fields
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    created_by VARCHAR(100),
    updated_by VARCHAR(100),
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    deleted_at TIMESTAMP
);

-- Create indexes for patients table
CREATE INDEX idx_patient_uhid ON patients(uhid);
CREATE INDEX idx_patient_phone ON patients(phone_encrypted);
CREATE INDEX idx_patient_status ON patients(status);
CREATE INDEX idx_patient_registration_date ON patients(registration_date);
CREATE INDEX idx_patient_deleted ON patients(deleted);
CREATE INDEX idx_patient_city ON patients(city);
CREATE INDEX idx_patient_created_at ON patients(created_at);

-- Create patient_history table
CREATE TABLE patient_history (
    id BIGSERIAL PRIMARY KEY,
    patient_id BIGINT NOT NULL,
    history_type VARCHAR(20) NOT NULL,
    description TEXT NOT NULL,
    notes TEXT,
    recorded_date DATE,
    recorded_by VARCHAR(100),
    severity VARCHAR(20),
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_patient_history_patient FOREIGN KEY (patient_id)
        REFERENCES patients(id) ON DELETE CASCADE
);

-- Create indexes for patient_history table
CREATE INDEX idx_history_patient ON patient_history(patient_id);
CREATE INDEX idx_history_type ON patient_history(history_type);
CREATE INDEX idx_history_recorded_date ON patient_history(recorded_date);
CREATE INDEX idx_history_active ON patient_history(active);

-- Add check constraints
ALTER TABLE patients ADD CONSTRAINT chk_patient_status
    CHECK (status IN ('ACTIVE', 'INACTIVE', 'DECEASED'));

ALTER TABLE patients ADD CONSTRAINT chk_patient_gender
    CHECK (gender IN ('MALE', 'FEMALE', 'OTHER'));

ALTER TABLE patient_history ADD CONSTRAINT chk_history_type
    CHECK (history_type IN ('MEDICAL', 'SURGICAL', 'FAMILY', 'ALLERGY'));

-- Add comments
COMMENT ON TABLE patients IS 'Patient master table with encrypted PII data';
COMMENT ON TABLE patient_history IS 'Patient medical history including allergies and family history';
COMMENT ON COLUMN patients.phone_encrypted IS 'Encrypted phone number using AES-256';
COMMENT ON COLUMN patients.email_encrypted IS 'Encrypted email using AES-256';
COMMENT ON COLUMN patients.address_encrypted IS 'Encrypted address using AES-256';
COMMENT ON COLUMN patients.aadhar_number_encrypted IS 'Encrypted Aadhar number using AES-256';
