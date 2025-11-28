package com.yarago.patient.service;

import com.yarago.patient.dto.BedDTO;
import com.yarago.patient.entity.Bed;
import com.yarago.patient.entity.Ward;
import com.yarago.patient.repository.BedRepository;
import com.yarago.patient.repository.WardRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class BedService {

    private final BedRepository bedRepository;
    private final WardRepository wardRepository;
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter DATETIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");

    @Transactional(readOnly = true)
    public List<BedDTO> getAllBeds(Long wardId, String status, String bedType, Boolean isActive) {
        log.debug("Fetching beds with filters - wardId: {}, status: {}, bedType: {}, isActive: {}",
                wardId, status, bedType, isActive);

        List<Bed> beds;

        if (wardId != null && status != null) {
            beds = bedRepository.findByWardIdAndStatusAndDeletedFalse(
                wardId,
                Bed.BedStatus.valueOf(status)
            );
        } else if (wardId != null && isActive != null) {
            beds = bedRepository.findByWardIdAndIsActiveAndDeletedFalse(wardId, isActive);
        } else if (status != null && isActive != null) {
            beds = bedRepository.findByStatusAndIsActiveAndDeletedFalse(
                Bed.BedStatus.valueOf(status),
                isActive
            );
        } else if (wardId != null) {
            beds = bedRepository.findByWardIdAndDeletedFalse(wardId);
        } else if (status != null) {
            beds = bedRepository.findByStatusAndDeletedFalse(Bed.BedStatus.valueOf(status));
        } else if (bedType != null) {
            beds = bedRepository.findByBedTypeAndDeletedFalse(Bed.BedType.valueOf(bedType));
        } else if (isActive != null) {
            beds = bedRepository.findByIsActiveAndDeletedFalse(isActive);
        } else {
            beds = bedRepository.findByDeletedFalse();
        }

        log.info("Found {} beds", beds.size());
        return beds.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public BedDTO getBedById(Long id) {
        log.debug("Fetching bed by id: {}", id);
        Bed bed = bedRepository.findById(id)
                .filter(b -> !b.getDeleted())
                .orElseThrow(() -> new RuntimeException("Bed not found with id: " + id));

        return convertToDTO(bed);
    }

    @Transactional(readOnly = true)
    public List<BedDTO> getAvailableBeds(Long wardId, String bedType) {
        log.debug("Fetching available beds - wardId: {}, bedType: {}", wardId, bedType);

        List<Bed> beds;
        if (wardId != null) {
            beds = bedRepository.findAvailableBedsByWard(wardId);
        } else if (bedType != null) {
            beds = bedRepository.findAvailableBedsByType(Bed.BedType.valueOf(bedType));
        } else {
            beds = bedRepository.findAllAvailableBeds();
        }

        log.info("Found {} available beds", beds.size());
        return beds.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    private BedDTO convertToDTO(Bed bed) {
        // Fetch ward name if needed
        String wardName = null;
        if (bed.getWardId() != null) {
            wardName = wardRepository.findById(bed.getWardId())
                    .map(Ward::getWardName)
                    .orElse(null);
        }

        return BedDTO.builder()
                .id(bed.getId().toString())
                .bedId(bed.getBedId())
                .bedNumber(bed.getBedNumber())
                .wardId(bed.getWardId() != null ? bed.getWardId().toString() : null)
                .wardName(wardName)
                .bedType(bed.getBedType().name())
                .status(bed.getStatus().name())
                .dailyCharges(bed.getDailyCharges())
                .currentPatientId(bed.getCurrentPatientId() != null ? bed.getCurrentPatientId().toString() : null)
                .currentPatientName(bed.getCurrentPatientName())
                .currentAdmissionId(bed.getCurrentAdmissionId() != null ? bed.getCurrentAdmissionId().toString() : null)
                .admissionDate(bed.getAdmissionDate() != null ? bed.getAdmissionDate().format(DATETIME_FORMATTER) : null)
                .lastMaintenanceDate(bed.getLastMaintenanceDate() != null ? bed.getLastMaintenanceDate().format(DATE_FORMATTER) : null)
                .notes(bed.getNotes())
                .isActive(bed.getIsActive())
                .createdAt(bed.getCreatedAt() != null ? bed.getCreatedAt().format(DATETIME_FORMATTER) : null)
                .updatedAt(bed.getUpdatedAt() != null ? bed.getUpdatedAt().format(DATETIME_FORMATTER) : null)
                .build();
    }
}
