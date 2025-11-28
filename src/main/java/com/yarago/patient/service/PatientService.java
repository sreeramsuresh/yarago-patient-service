package com.yarago.patient.service;

import com.yarago.common.encryption.DataEncryptionService;
import com.yarago.common.exception.ResourceNotFoundException;
import com.yarago.common.exception.ValidationException;
import com.yarago.patient.dto.*;
import com.yarago.patient.entity.Patient;
import com.yarago.patient.repository.PatientRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service for Patient management with encryption support
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class PatientService {

    private final PatientRepository patientRepository;
    private final DataEncryptionService encryptionService;
    private final ModelMapper modelMapper;

    private static final String UHID_PREFIX = "YRG";
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMdd");

    /**
     * Create a new patient with auto-generated UHID
     */
    @Transactional
    @CacheEvict(value = "patients", allEntries = true)
    public PatientDTO createPatient(CreatePatientRequest request) {
        log.info("Creating new patient: {} {}", request.getFirstName(), request.getLastName());

        // Validate phone uniqueness by searching (cannot check encrypted field directly)
        // This is a limitation of encryption - consider maintaining a hash for uniqueness checks

        Patient patient = new Patient();

        // Generate UHID
        patient.setUhid(generateUhid());

        // Set basic fields
        patient.setFirstName(request.getFirstName());
        patient.setLastName(request.getLastName());
        patient.setDateOfBirth(request.getDateOfBirth());
        patient.setGender(request.getGender());
        patient.setBloodGroup(request.getBloodGroup());
        patient.setCity(request.getCity());
        patient.setState(request.getState());
        patient.setPincode(request.getPincode());
        patient.setEmergencyContactName(request.getEmergencyContactName());
        patient.setEmergencyContactPhone(request.getEmergencyContactPhone());
        patient.setInsuranceProvider(request.getInsuranceProvider());
        patient.setInsurancePolicyNumber(request.getInsurancePolicyNumber());
        patient.setReferredBy(request.getReferredBy());
        patient.setNotes(request.getNotes());
        patient.setRegistrationDate(LocalDate.now());
        patient.setStatus(Patient.PatientStatus.ACTIVE);
        patient.setDeleted(false);

        // Encrypt sensitive fields
        try {
            if (request.getPhone() != null) {
                patient.setPhoneEncrypted(encryptionService.encrypt(request.getPhone()));
            }
            if (request.getEmail() != null) {
                patient.setEmailEncrypted(encryptionService.encrypt(request.getEmail()));
            }
            if (request.getAddress() != null) {
                patient.setAddressEncrypted(encryptionService.encrypt(request.getAddress()));
            }
            if (request.getAadharNumber() != null) {
                patient.setAadharNumberEncrypted(encryptionService.encrypt(request.getAadharNumber()));
            }
        } catch (Exception e) {
            log.error("Error encrypting patient data", e);
            throw new ValidationException("Failed to encrypt patient data: " + e.getMessage());
        }

        Patient savedPatient = patientRepository.save(patient);
        log.info("Patient created successfully with UHID: {}", savedPatient.getUhid());

        return convertToDTO(savedPatient);
    }

    /**
     * Get patient by ID
     */
    @Cacheable(value = "patients", key = "#id")
    @Transactional(readOnly = true)
    public PatientDTO getPatientById(Long id) {
        log.debug("Fetching patient by ID: {}", id);
        Patient patient = patientRepository.findById(id)
                .filter(p -> !p.getDeleted())
                .orElseThrow(() -> new ResourceNotFoundException("Patient", "id", id));
        return convertToDTO(patient);
    }

    /**
     * Get patient by UHID
     */
    @Cacheable(value = "patients", key = "#uhid")
    @Transactional(readOnly = true)
    public PatientDTO getPatientByUhid(String uhid) {
        log.debug("Fetching patient by UHID: {}", uhid);
        Patient patient = patientRepository.findByUhidAndDeletedFalse(uhid)
                .orElseThrow(() -> new ResourceNotFoundException("Patient", "uhid", uhid));
        return convertToDTO(patient);
    }

    /**
     * Get all patients with pagination
     */
    @Transactional(readOnly = true)
    public PatientSearchResponse getAllPatients(Pageable pageable) {
        log.debug("Fetching all patients, page: {}", pageable.getPageNumber());
        Page<Patient> patientPage = patientRepository.findByDeletedFalse(pageable);
        return buildSearchResponse(patientPage);
    }

    /**
     * Search patients by name or UHID
     */
    @Transactional(readOnly = true)
    public PatientSearchResponse searchPatients(String query, Pageable pageable) {
        log.debug("Searching patients with query: {}", query);

        Page<Patient> patientPage;

        // Check if query looks like UHID (starts with YRG)
        if (query.toUpperCase().startsWith(UHID_PREFIX)) {
            patientPage = patientRepository.searchByUhid(query, pageable);
        } else {
            // Search by name
            patientPage = patientRepository.searchByName(query, pageable);
        }

        return buildSearchResponse(patientPage);
    }

    /**
     * Update patient
     */
    @Transactional
    @CacheEvict(value = "patients", allEntries = true)
    public PatientDTO updatePatient(Long id, UpdatePatientRequest request) {
        log.info("Updating patient ID: {}", id);

        Patient patient = patientRepository.findById(id)
                .filter(p -> !p.getDeleted())
                .orElseThrow(() -> new ResourceNotFoundException("Patient", "id", id));

        // Update basic fields if provided
        if (request.getFirstName() != null) patient.setFirstName(request.getFirstName());
        if (request.getLastName() != null) patient.setLastName(request.getLastName());
        if (request.getDateOfBirth() != null) patient.setDateOfBirth(request.getDateOfBirth());
        if (request.getGender() != null) patient.setGender(request.getGender());
        if (request.getBloodGroup() != null) patient.setBloodGroup(request.getBloodGroup());
        if (request.getCity() != null) patient.setCity(request.getCity());
        if (request.getState() != null) patient.setState(request.getState());
        if (request.getPincode() != null) patient.setPincode(request.getPincode());
        if (request.getEmergencyContactName() != null) patient.setEmergencyContactName(request.getEmergencyContactName());
        if (request.getEmergencyContactPhone() != null) patient.setEmergencyContactPhone(request.getEmergencyContactPhone());
        if (request.getInsuranceProvider() != null) patient.setInsuranceProvider(request.getInsuranceProvider());
        if (request.getInsurancePolicyNumber() != null) patient.setInsurancePolicyNumber(request.getInsurancePolicyNumber());
        if (request.getReferredBy() != null) patient.setReferredBy(request.getReferredBy());
        if (request.getStatus() != null) patient.setStatus(request.getStatus());
        if (request.getNotes() != null) patient.setNotes(request.getNotes());

        // Update encrypted fields if provided
        try {
            if (request.getPhone() != null) {
                patient.setPhoneEncrypted(encryptionService.encrypt(request.getPhone()));
            }
            if (request.getEmail() != null) {
                patient.setEmailEncrypted(encryptionService.encrypt(request.getEmail()));
            }
            if (request.getAddress() != null) {
                patient.setAddressEncrypted(encryptionService.encrypt(request.getAddress()));
            }
            if (request.getAadharNumber() != null) {
                patient.setAadharNumberEncrypted(encryptionService.encrypt(request.getAadharNumber()));
            }
        } catch (Exception e) {
            log.error("Error encrypting patient data during update", e);
            throw new ValidationException("Failed to encrypt patient data: " + e.getMessage());
        }

        Patient updatedPatient = patientRepository.save(patient);
        log.info("Patient updated successfully: {}", updatedPatient.getUhid());

        return convertToDTO(updatedPatient);
    }

    /**
     * Soft delete patient
     */
    @Transactional
    @CacheEvict(value = "patients", allEntries = true)
    public void deletePatient(Long id) {
        log.info("Soft deleting patient ID: {}", id);

        Patient patient = patientRepository.findById(id)
                .filter(p -> !p.getDeleted())
                .orElseThrow(() -> new ResourceNotFoundException("Patient", "id", id));

        patient.setDeleted(true);
        patient.setDeletedAt(LocalDateTime.now());
        patient.setStatus(Patient.PatientStatus.INACTIVE);

        patientRepository.save(patient);
        log.info("Patient soft deleted: {}", patient.getUhid());
    }

    /**
     * Get patients by status
     */
    @Transactional(readOnly = true)
    public PatientSearchResponse getPatientsByStatus(Patient.PatientStatus status, Pageable pageable) {
        log.debug("Fetching patients with status: {}", status);
        Page<Patient> patientPage = patientRepository.findByStatusAndDeletedFalse(status, pageable);
        return buildSearchResponse(patientPage);
    }

    /**
     * Get patient statistics
     */
    @Transactional(readOnly = true)
    public PatientStatistics getStatistics() {
        long activeCount = patientRepository.countByStatusAndDeletedFalse(Patient.PatientStatus.ACTIVE);
        long todayCount = patientRepository.countByRegistrationDate(LocalDate.now());

        PatientStatistics stats = new PatientStatistics();
        stats.setTotalActivePatients(activeCount);
        stats.setPatientsRegisteredToday(todayCount);

        return stats;
    }

    /**
     * Generate UHID in format: YRG-YYYYMMDD-XXXX
     * Example: YRG-20250127-0001
     */
    private synchronized String generateUhid() {
        String today = LocalDate.now().format(DATE_FORMATTER);
        String pattern = UHID_PREFIX + "-" + today + "%";

        String lastUhid = patientRepository.findLastUhidByPattern(pattern).orElse(null);

        int nextSequence = 1;
        if (lastUhid != null) {
            // Extract sequence number from last UHID
            String[] parts = lastUhid.split("-");
            if (parts.length == 3) {
                try {
                    nextSequence = Integer.parseInt(parts[2]) + 1;
                } catch (NumberFormatException e) {
                    log.warn("Could not parse sequence from UHID: {}", lastUhid);
                }
            }
        }

        String uhid = String.format("%s-%s-%04d", UHID_PREFIX, today, nextSequence);

        // Verify uniqueness
        if (patientRepository.existsByUhid(uhid)) {
            log.warn("Generated UHID {} already exists, regenerating", uhid);
            return generateUhid(); // Recursive call to generate new one
        }

        log.debug("Generated UHID: {}", uhid);
        return uhid;
    }

    /**
     * Convert Patient entity to DTO with decryption
     */
    private PatientDTO convertToDTO(Patient patient) {
        PatientDTO dto = modelMapper.map(patient, PatientDTO.class);
        dto.setFullName(patient.getFullName());
        dto.setAge(patient.getAge());

        // Decrypt sensitive fields - handle each field individually to prevent one failure from affecting others
        if (patient.getPhoneEncrypted() != null) {
            try {
                dto.setPhone(encryptionService.decrypt(patient.getPhoneEncrypted()));
            } catch (Exception e) {
                log.warn("Failed to decrypt phone for UHID: {} - {}", patient.getUhid(), e.getMessage());
                dto.setPhone(null); // Set to null if decryption fails
            }
        }

        if (patient.getEmailEncrypted() != null) {
            try {
                dto.setEmail(encryptionService.decrypt(patient.getEmailEncrypted()));
            } catch (Exception e) {
                log.warn("Failed to decrypt email for UHID: {} - {}", patient.getUhid(), e.getMessage());
                dto.setEmail(null);
            }
        }

        if (patient.getAddressEncrypted() != null) {
            try {
                dto.setAddress(encryptionService.decrypt(patient.getAddressEncrypted()));
            } catch (Exception e) {
                log.warn("Failed to decrypt address for UHID: {} - {}", patient.getUhid(), e.getMessage());
                dto.setAddress(null);
            }
        }

        if (patient.getAadharNumberEncrypted() != null) {
            try {
                dto.setAadharNumber(encryptionService.decrypt(patient.getAadharNumberEncrypted()));
            } catch (Exception e) {
                log.warn("Failed to decrypt aadhar for UHID: {} - {}", patient.getUhid(), e.getMessage());
                dto.setAadharNumber(null);
            }
        }

        return dto;
    }

    /**
     * Build search response from page
     */
    private PatientSearchResponse buildSearchResponse(Page<Patient> patientPage) {
        List<PatientDTO> patients = patientPage.getContent().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());

        return new PatientSearchResponse(
                patients,
                patientPage.getTotalElements(),
                patientPage.getTotalPages(),
                patientPage.getNumber(),
                patientPage.getSize()
        );
    }

    /**
     * Inner class for statistics
     */
    @lombok.Data
    public static class PatientStatistics {
        private long totalActivePatients;
        private long patientsRegisteredToday;
    }
}
