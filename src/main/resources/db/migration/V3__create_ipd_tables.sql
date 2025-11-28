-- IPD (Inpatient Department) Schema
-- Version 3.0 - Ward, Bed, and Admission Management

-- ==================== WARDS TABLE ====================
CREATE TABLE wards (
    id BIGSERIAL PRIMARY KEY,
    ward_id VARCHAR(50) NOT NULL UNIQUE,
    ward_name VARCHAR(100) NOT NULL,
    ward_type VARCHAR(20) NOT NULL,  -- GENERAL, PRIVATE, ICU, SEMI_PRIVATE
    floor_number INTEGER NOT NULL,
    total_beds INTEGER NOT NULL DEFAULT 0,
    available_beds INTEGER NOT NULL DEFAULT 0,
    occupied_beds INTEGER NOT NULL DEFAULT 0,
    description TEXT,
    facilities TEXT[], -- Array of facilities (e.g., Oxygen, Ventilator, etc.)
    nursing_station_phone VARCHAR(20),
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    branch_id VARCHAR(50) NOT NULL,

    -- Audit fields
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    created_by VARCHAR(100),
    updated_by VARCHAR(100),
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    deleted_at TIMESTAMP,

    -- Constraints
    CONSTRAINT chk_ward_type CHECK (ward_type IN ('GENERAL', 'PRIVATE', 'ICU', 'SEMI_PRIVATE')),
    CONSTRAINT chk_total_beds CHECK (total_beds >= 0),
    CONSTRAINT chk_available_beds CHECK (available_beds >= 0),
    CONSTRAINT chk_occupied_beds CHECK (occupied_beds >= 0)
);

-- Create indexes for wards
CREATE INDEX idx_ward_id ON wards(ward_id);
CREATE INDEX idx_ward_name ON wards(ward_name);
CREATE INDEX idx_ward_type ON wards(ward_type);
CREATE INDEX idx_ward_is_active ON wards(is_active);
CREATE INDEX idx_ward_branch_id ON wards(branch_id);
CREATE INDEX idx_ward_deleted ON wards(deleted);

-- ==================== BEDS TABLE ====================
CREATE TABLE beds (
    id BIGSERIAL PRIMARY KEY,
    bed_id VARCHAR(50) NOT NULL UNIQUE,
    bed_number VARCHAR(20) NOT NULL,
    ward_id BIGINT NOT NULL,
    bed_type VARCHAR(20) NOT NULL,  -- STANDARD, DELUXE, ICU, ISOLATION
    status VARCHAR(20) NOT NULL DEFAULT 'AVAILABLE',  -- AVAILABLE, OCCUPIED, MAINTENANCE, RESERVED, BLOCKED
    daily_charges DECIMAL(10, 2) NOT NULL DEFAULT 0.00,

    -- Current patient details (denormalized for performance)
    current_patient_id BIGINT,
    current_patient_name VARCHAR(200),
    current_admission_id BIGINT,
    admission_date TIMESTAMP,

    last_maintenance_date DATE,
    notes TEXT,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,

    -- Audit fields
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    created_by VARCHAR(100),
    updated_by VARCHAR(100),
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    deleted_at TIMESTAMP,

    -- Foreign keys
    CONSTRAINT fk_bed_ward FOREIGN KEY (ward_id)
        REFERENCES wards(id) ON DELETE CASCADE,

    -- Constraints
    CONSTRAINT chk_bed_type CHECK (bed_type IN ('STANDARD', 'DELUXE', 'ICU', 'ISOLATION')),
    CONSTRAINT chk_bed_status CHECK (status IN ('AVAILABLE', 'OCCUPIED', 'MAINTENANCE', 'RESERVED', 'BLOCKED')),
    CONSTRAINT chk_daily_charges CHECK (daily_charges >= 0)
);

-- Create indexes for beds
CREATE INDEX idx_bed_id ON beds(bed_id);
CREATE INDEX idx_bed_number ON beds(bed_number);
CREATE INDEX idx_bed_ward_id ON beds(ward_id);
CREATE INDEX idx_bed_type ON beds(bed_type);
CREATE INDEX idx_bed_status ON beds(status);
CREATE INDEX idx_bed_is_active ON beds(is_active);
CREATE INDEX idx_bed_current_patient ON beds(current_patient_id);
CREATE INDEX idx_bed_deleted ON beds(deleted);

-- ==================== ADMISSIONS TABLE ====================
CREATE TABLE admissions (
    id BIGSERIAL PRIMARY KEY,
    admission_id VARCHAR(50) NOT NULL UNIQUE,
    admission_number VARCHAR(50) NOT NULL UNIQUE,

    -- Patient details (denormalized)
    patient_id BIGINT NOT NULL,
    patient_name VARCHAR(200) NOT NULL,
    patient_uhid VARCHAR(20) NOT NULL,
    patient_phone VARCHAR(20),
    patient_age INTEGER,
    patient_gender VARCHAR(10),

    -- Admission details
    admission_date DATE NOT NULL,
    admission_time TIME NOT NULL,
    admission_type VARCHAR(20) NOT NULL,  -- EMERGENCY, PLANNED, TRANSFER
    admission_category VARCHAR(20) NOT NULL,  -- SURGERY, OBSERVATION, TREATMENT

    -- Ward and bed allocation
    ward_id BIGINT NOT NULL,
    ward_name VARCHAR(100) NOT NULL,
    bed_id BIGINT NOT NULL,
    bed_number VARCHAR(20) NOT NULL,

    -- Medical details
    primary_doctor_id VARCHAR(50) NOT NULL,
    primary_doctor_name VARCHAR(100) NOT NULL,
    department_id VARCHAR(50) NOT NULL,
    department_name VARCHAR(100) NOT NULL,
    provisional_diagnosis TEXT NOT NULL,
    chief_complaint TEXT NOT NULL,
    medical_history TEXT,
    allergies TEXT,

    -- Admission vitals
    temperature DECIMAL(4, 1),
    blood_pressure VARCHAR(20),
    pulse INTEGER,
    respiratory_rate INTEGER,
    spo2 INTEGER,
    weight DECIMAL(5, 2),
    height DECIMAL(5, 2),

    -- Status and discharge
    status VARCHAR(20) NOT NULL DEFAULT 'ADMITTED',  -- ADMITTED, DISCHARGED, TRANSFERRED, ABSCONDED, DECEASED
    discharge_date DATE,
    discharge_time TIME,
    discharge_summary TEXT,
    discharge_type VARCHAR(30),  -- NORMAL, AGAINST_MEDICAL_ADVICE, ABSCONDED, LAMA, DEATH
    discharged_by VARCHAR(50),
    discharged_by_name VARCHAR(100),

    -- Financial
    advance_amount DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    estimated_charges DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    total_charges DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    paid_amount DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    balance_amount DECIMAL(10, 2) NOT NULL DEFAULT 0.00,

    -- Additional info
    attendant_name VARCHAR(100),
    attendant_phone VARCHAR(20),
    attendant_relation VARCHAR(50),
    emergency_contact_name VARCHAR(100),
    emergency_contact_phone VARCHAR(20),
    special_instructions TEXT,

    -- Insurance
    insurance_provider VARCHAR(100),
    insurance_policy_number VARCHAR(50),
    insurance_claim_number VARCHAR(50),

    -- Metadata
    branch_id VARCHAR(50) NOT NULL,
    created_by VARCHAR(50) NOT NULL,
    created_by_name VARCHAR(100) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    updated_by VARCHAR(50),
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    deleted_at TIMESTAMP,

    -- Foreign keys
    CONSTRAINT fk_admission_patient FOREIGN KEY (patient_id)
        REFERENCES patients(id) ON DELETE CASCADE,
    CONSTRAINT fk_admission_ward FOREIGN KEY (ward_id)
        REFERENCES wards(id) ON DELETE RESTRICT,
    CONSTRAINT fk_admission_bed FOREIGN KEY (bed_id)
        REFERENCES beds(id) ON DELETE RESTRICT,

    -- Constraints
    CONSTRAINT chk_admission_type CHECK (admission_type IN ('EMERGENCY', 'PLANNED', 'TRANSFER')),
    CONSTRAINT chk_admission_category CHECK (admission_category IN ('SURGERY', 'OBSERVATION', 'TREATMENT')),
    CONSTRAINT chk_admission_status CHECK (status IN ('ADMITTED', 'DISCHARGED', 'TRANSFERRED', 'ABSCONDED', 'DECEASED')),
    CONSTRAINT chk_discharge_type CHECK (discharge_type IN ('NORMAL', 'AGAINST_MEDICAL_ADVICE', 'ABSCONDED', 'LAMA', 'DEATH')),
    CONSTRAINT chk_advance_amount CHECK (advance_amount >= 0),
    CONSTRAINT chk_estimated_charges CHECK (estimated_charges >= 0),
    CONSTRAINT chk_total_charges CHECK (total_charges >= 0),
    CONSTRAINT chk_paid_amount CHECK (paid_amount >= 0)
);

-- Create indexes for admissions
CREATE INDEX idx_admission_id ON admissions(admission_id);
CREATE INDEX idx_admission_number ON admissions(admission_number);
CREATE INDEX idx_admission_patient_id ON admissions(patient_id);
CREATE INDEX idx_admission_patient_uhid ON admissions(patient_uhid);
CREATE INDEX idx_admission_ward_id ON admissions(ward_id);
CREATE INDEX idx_admission_bed_id ON admissions(bed_id);
CREATE INDEX idx_admission_status ON admissions(status);
CREATE INDEX idx_admission_date ON admissions(admission_date);
CREATE INDEX idx_admission_discharge_date ON admissions(discharge_date);
CREATE INDEX idx_admission_branch_id ON admissions(branch_id);
CREATE INDEX idx_admission_department_id ON admissions(department_id);
CREATE INDEX idx_admission_deleted ON admissions(deleted);

-- ==================== ADMISSION VITALS TABLE ====================
CREATE TABLE admission_vitals (
    id BIGSERIAL PRIMARY KEY,
    admission_id BIGINT NOT NULL,
    recorded_at TIMESTAMP NOT NULL,
    temperature DECIMAL(4, 1),
    blood_pressure VARCHAR(20),
    pulse INTEGER,
    respiratory_rate INTEGER,
    spo2 INTEGER,
    notes TEXT,
    recorded_by VARCHAR(50) NOT NULL,
    recorded_by_name VARCHAR(100) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_vitals_admission FOREIGN KEY (admission_id)
        REFERENCES admissions(id) ON DELETE CASCADE
);

CREATE INDEX idx_vitals_admission_id ON admission_vitals(admission_id);
CREATE INDEX idx_vitals_recorded_at ON admission_vitals(recorded_at);

-- ==================== ADMISSION CHARGES TABLE ====================
CREATE TABLE admission_charges (
    id BIGSERIAL PRIMARY KEY,
    admission_id BIGINT NOT NULL,
    charge_type VARCHAR(30) NOT NULL,  -- CONSULTATION, PROCEDURE, INVESTIGATION, MEDICATION, BED, OTHER
    description TEXT NOT NULL,
    amount DECIMAL(10, 2) NOT NULL,
    quantity INTEGER NOT NULL DEFAULT 1,
    charge_date DATE NOT NULL,
    notes TEXT,
    added_by VARCHAR(50) NOT NULL,
    added_by_name VARCHAR(100) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_charges_admission FOREIGN KEY (admission_id)
        REFERENCES admissions(id) ON DELETE CASCADE,
    CONSTRAINT chk_charge_type CHECK (charge_type IN ('CONSULTATION', 'PROCEDURE', 'INVESTIGATION', 'MEDICATION', 'BED', 'OTHER')),
    CONSTRAINT chk_charge_amount CHECK (amount >= 0),
    CONSTRAINT chk_charge_quantity CHECK (quantity > 0)
);

CREATE INDEX idx_charges_admission_id ON admission_charges(admission_id);
CREATE INDEX idx_charges_type ON admission_charges(charge_type);
CREATE INDEX idx_charges_date ON admission_charges(charge_date);

-- ==================== ADMISSION TRANSFERS TABLE ====================
CREATE TABLE admission_transfers (
    id BIGSERIAL PRIMARY KEY,
    admission_id BIGINT NOT NULL,
    from_ward_id BIGINT NOT NULL,
    from_ward_name VARCHAR(100) NOT NULL,
    from_bed_id BIGINT NOT NULL,
    from_bed_number VARCHAR(20) NOT NULL,
    to_ward_id BIGINT NOT NULL,
    to_ward_name VARCHAR(100) NOT NULL,
    to_bed_id BIGINT NOT NULL,
    to_bed_number VARCHAR(20) NOT NULL,
    transfer_reason TEXT NOT NULL,
    transfer_notes TEXT,
    transferred_by VARCHAR(50) NOT NULL,
    transferred_by_name VARCHAR(100) NOT NULL,
    transferred_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_transfer_admission FOREIGN KEY (admission_id)
        REFERENCES admissions(id) ON DELETE CASCADE
);

CREATE INDEX idx_transfer_admission_id ON admission_transfers(admission_id);
CREATE INDEX idx_transfer_transferred_at ON admission_transfers(transferred_at);

-- ==================== COMMENTS ====================
COMMENT ON TABLE wards IS 'Ward/Department master table for IPD';
COMMENT ON TABLE beds IS 'Bed inventory and allocation tracking';
COMMENT ON TABLE admissions IS 'Patient admissions with complete medical and billing info';
COMMENT ON TABLE admission_vitals IS 'Time-series vitals tracking for admitted patients';
COMMENT ON TABLE admission_charges IS 'Itemized charges for IPD billing';
COMMENT ON TABLE admission_transfers IS 'Patient transfer history between wards/beds';

-- ==================== TRIGGERS ====================
-- Trigger to update ward bed counts when bed status changes
CREATE OR REPLACE FUNCTION update_ward_bed_counts()
RETURNS TRIGGER AS $$
BEGIN
    -- Recalculate ward bed counts
    UPDATE wards
    SET
        total_beds = (SELECT COUNT(*) FROM beds WHERE ward_id = NEW.ward_id AND deleted = FALSE),
        available_beds = (SELECT COUNT(*) FROM beds WHERE ward_id = NEW.ward_id AND status = 'AVAILABLE' AND deleted = FALSE),
        occupied_beds = (SELECT COUNT(*) FROM beds WHERE ward_id = NEW.ward_id AND status = 'OCCUPIED' AND deleted = FALSE),
        updated_at = CURRENT_TIMESTAMP
    WHERE id = NEW.ward_id;

    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_update_ward_counts_on_bed_change
AFTER INSERT OR UPDATE OR DELETE ON beds
FOR EACH ROW
EXECUTE FUNCTION update_ward_bed_counts();

-- Trigger to update timestamps
CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_wards_updated_at
BEFORE UPDATE ON wards
FOR EACH ROW
EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER trg_beds_updated_at
BEFORE UPDATE ON beds
FOR EACH ROW
EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER trg_admissions_updated_at
BEFORE UPDATE ON admissions
FOR EACH ROW
EXECUTE FUNCTION update_updated_at_column();
