package com.yarago.patient.service;

import com.yarago.patient.dto.AdmissionDTO;
import com.yarago.patient.entity.Admission;
import com.yarago.patient.repository.AdmissionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class AdmissionService {

    private final AdmissionRepository admissionRepository;
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm:ss");
    private static final DateTimeFormatter DATETIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");

    @Transactional(readOnly = true)
    public Page<AdmissionDTO> getAllAdmissions(
            Pageable pageable,
            String status,
            Long wardId,
            String departmentId,
            Long patientId,
            String branchId
    ) {
        log.debug("Fetching admissions with filters - status: {}, wardId: {}, departmentId: {}, patientId: {}, branchId: {}",
                status, wardId, departmentId, patientId, branchId);

        Page<Admission> admissions;

        if (status != null) {
            admissions = admissionRepository.findByStatusAndDeletedFalse(
                Admission.AdmissionStatus.valueOf(status),
                pageable
            );
        } else if (wardId != null) {
            admissions = admissionRepository.findByWardIdAndDeletedFalse(wardId, pageable);
        } else if (departmentId != null) {
            admissions = admissionRepository.findByDepartmentIdAndDeletedFalse(departmentId, pageable);
        } else if (branchId != null) {
            admissions = admissionRepository.findByBranchIdAndDeletedFalse(branchId, pageable);
        } else {
            admissions = admissionRepository.findByDeletedFalse(pageable);
        }

        log.info("Found {} admissions (page {} of {})",
                admissions.getNumberOfElements(),
                admissions.getNumber(),
                admissions.getTotalPages());

        List<AdmissionDTO> dtos = admissions.getContent().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());

        return new PageImpl<>(dtos, pageable, admissions.getTotalElements());
    }

    @Transactional(readOnly = true)
    public AdmissionDTO getAdmissionById(Long id) {
        log.debug("Fetching admission by id: {}", id);
        Admission admission = admissionRepository.findById(id)
                .filter(a -> !a.getDeleted())
                .orElseThrow(() -> new RuntimeException("Admission not found with id: " + id));

        return convertToDTO(admission);
    }

    @Transactional(readOnly = true)
    public AdmissionDTO getAdmissionByNumber(String admissionNumber) {
        log.debug("Fetching admission by number: {}", admissionNumber);
        Admission admission = admissionRepository.findByAdmissionNumberAndDeletedFalse(admissionNumber)
                .orElseThrow(() -> new RuntimeException("Admission not found with number: " + admissionNumber));

        return convertToDTO(admission);
    }

    @Transactional(readOnly = true)
    public List<AdmissionDTO> getPatientAdmissions(Long patientId) {
        log.debug("Fetching admissions for patient: {}", patientId);
        List<Admission> admissions = admissionRepository.findByPatientIdAndDeletedFalse(patientId);

        log.info("Found {} admissions for patient {}", admissions.size(), patientId);
        return admissions.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<AdmissionDTO> getActiveAdmissions(Long wardId) {
        log.debug("Fetching active admissions - wardId: {}", wardId);

        List<Admission> admissions;
        if (wardId != null) {
            admissions = admissionRepository.findActiveAdmissionsByWard(wardId);
        } else {
            admissions = admissionRepository.findAllActiveAdmissions();
        }

        log.info("Found {} active admissions", admissions.size());
        return admissions.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<AdmissionDTO> searchAdmissions(String query) {
        log.debug("Searching admissions with query: {}", query);
        List<Admission> admissions = admissionRepository.searchAdmissions(query);

        log.info("Found {} admissions matching query", admissions.size());
        return admissions.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    private AdmissionDTO convertToDTO(Admission admission) {
        return AdmissionDTO.builder()
                .id(admission.getId().toString())
                .admissionId(admission.getAdmissionId())
                .admissionNumber(admission.getAdmissionNumber())
                // Patient details
                .patientId(admission.getPatientId().toString())
                .patientName(admission.getPatientName())
                .patientUhid(admission.getPatientUhid())
                .patientPhone(admission.getPatientPhone())
                .patientAge(admission.getPatientAge())
                .patientGender(admission.getPatientGender())
                // Admission details
                .admissionDate(admission.getAdmissionDate() != null ? admission.getAdmissionDate().format(DATE_FORMATTER) : null)
                .admissionTime(admission.getAdmissionTime() != null ? admission.getAdmissionTime().format(TIME_FORMATTER) : null)
                .admissionType(admission.getAdmissionType().name())
                .admissionCategory(admission.getAdmissionCategory().name())
                // Ward and bed
                .wardId(admission.getWardId().toString())
                .wardName(admission.getWardName())
                .bedId(admission.getBedId().toString())
                .bedNumber(admission.getBedNumber())
                // Medical details
                .primaryDoctorId(admission.getPrimaryDoctorId())
                .primaryDoctorName(admission.getPrimaryDoctorName())
                .departmentId(admission.getDepartmentId())
                .departmentName(admission.getDepartmentName())
                .provisionalDiagnosis(admission.getProvisionalDiagnosis())
                .chiefComplaint(admission.getChiefComplaint())
                .medicalHistory(admission.getMedicalHistory())
                .allergies(admission.getAllergies())
                // Vitals
                .temperature(admission.getTemperature())
                .bloodPressure(admission.getBloodPressure())
                .pulse(admission.getPulse())
                .respiratoryRate(admission.getRespiratoryRate())
                .spo2(admission.getSpo2())
                .weight(admission.getWeight())
                .height(admission.getHeight())
                // Status and discharge
                .status(admission.getStatus().name())
                .dischargeDate(admission.getDischargeDate() != null ? admission.getDischargeDate().format(DATE_FORMATTER) : null)
                .dischargeTime(admission.getDischargeTime() != null ? admission.getDischargeTime().format(TIME_FORMATTER) : null)
                .dischargeSummary(admission.getDischargeSummary())
                .dischargeType(admission.getDischargeType() != null ? admission.getDischargeType().name() : null)
                .dischargedBy(admission.getDischargedBy())
                .dischargedByName(admission.getDischargedByName())
                // Financial
                .advanceAmount(admission.getAdvanceAmount())
                .estimatedCharges(admission.getEstimatedCharges())
                .totalCharges(admission.getTotalCharges())
                .paidAmount(admission.getPaidAmount())
                .balanceAmount(admission.getBalanceAmount())
                // Additional info
                .attendantName(admission.getAttendantName())
                .attendantPhone(admission.getAttendantPhone())
                .attendantRelation(admission.getAttendantRelation())
                .emergencyContactName(admission.getEmergencyContactName())
                .emergencyContactPhone(admission.getEmergencyContactPhone())
                .specialInstructions(admission.getSpecialInstructions())
                // Insurance
                .insuranceProvider(admission.getInsuranceProvider())
                .insurancePolicyNumber(admission.getInsurancePolicyNumber())
                .insuranceClaimNumber(admission.getInsuranceClaimNumber())
                // Metadata
                .branchId(admission.getBranchId())
                .createdBy(admission.getCreatedBy())
                .createdByName(admission.getCreatedByName())
                .createdAt(admission.getCreatedAt() != null ? admission.getCreatedAt().format(DATETIME_FORMATTER) : null)
                .updatedAt(admission.getUpdatedAt() != null ? admission.getUpdatedAt().format(DATETIME_FORMATTER) : null)
                .build();
    }
}
