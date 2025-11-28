package com.yarago.patient.service;

import com.yarago.patient.dto.WardDTO;
import com.yarago.patient.entity.Ward;
import com.yarago.patient.repository.WardRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class WardService {

    private final WardRepository wardRepository;
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");

    @Transactional(readOnly = true)
    public List<WardDTO> getAllWards(Boolean isActive, String wardType, String branchId) {
        log.debug("Fetching wards with filters - isActive: {}, wardType: {}, branchId: {}", isActive, wardType, branchId);

        List<Ward> wards;

        if (isActive != null && wardType != null) {
            wards = wardRepository.findByIsActiveAndWardTypeAndDeletedFalse(
                isActive,
                Ward.WardType.valueOf(wardType)
            );
        } else if (isActive != null && branchId != null) {
            wards = wardRepository.findByIsActiveAndBranchIdAndDeletedFalse(isActive, branchId);
        } else if (isActive != null) {
            wards = wardRepository.findByIsActiveAndDeletedFalse(isActive);
        } else if (wardType != null) {
            wards = wardRepository.findByWardTypeAndDeletedFalse(Ward.WardType.valueOf(wardType));
        } else if (branchId != null) {
            wards = wardRepository.findByBranchIdAndDeletedFalse(branchId);
        } else {
            wards = wardRepository.findByDeletedFalse();
        }

        log.info("Found {} wards", wards.size());
        return wards.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public WardDTO getWardById(Long id) {
        log.debug("Fetching ward by id: {}", id);
        Ward ward = wardRepository.findById(id)
                .filter(w -> !w.getDeleted())
                .orElseThrow(() -> new RuntimeException("Ward not found with id: " + id));

        return convertToDTO(ward);
    }

    @Transactional(readOnly = true)
    public List<WardDTO> getWardsWithAvailableBeds() {
        log.debug("Fetching wards with available beds");
        List<Ward> wards = wardRepository.findWardsWithAvailableBeds();

        log.info("Found {} wards with available beds", wards.size());
        return wards.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    private WardDTO convertToDTO(Ward ward) {
        return WardDTO.builder()
                .id(ward.getId().toString())
                .wardId(ward.getWardId())
                .wardName(ward.getWardName())
                .wardType(ward.getWardType().name())
                .floorNumber(ward.getFloorNumber())
                .totalBeds(ward.getTotalBeds())
                .availableBeds(ward.getAvailableBeds())
                .occupiedBeds(ward.getOccupiedBeds())
                .description(ward.getDescription())
                .facilities(ward.getFacilities() != null ? Arrays.asList(ward.getFacilities()) : List.of())
                .nursingStationPhone(ward.getNursingStationPhone())
                .isActive(ward.getIsActive())
                .branchId(ward.getBranchId())
                .createdAt(ward.getCreatedAt() != null ? ward.getCreatedAt().format(FORMATTER) : null)
                .updatedAt(ward.getUpdatedAt() != null ? ward.getUpdatedAt().format(FORMATTER) : null)
                .build();
    }
}
