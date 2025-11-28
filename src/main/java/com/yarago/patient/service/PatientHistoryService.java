package com.yarago.patient.service;

import com.yarago.common.exception.ResourceNotFoundException;
import com.yarago.patient.dto.CreatePatientHistoryRequest;
import com.yarago.patient.dto.PatientHistoryDTO;
import com.yarago.patient.entity.PatientHistory;
import com.yarago.patient.repository.PatientHistoryRepository;
import com.yarago.patient.repository.PatientRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service for Patient History management
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class PatientHistoryService {

    private final PatientHistoryRepository historyRepository;
    private final PatientRepository patientRepository;
    private final ModelMapper modelMapper;

    /**
     * Add history record for patient
     */
    @Transactional
    public PatientHistoryDTO addHistory(Long patientId, CreatePatientHistoryRequest request) {
        log.info("Adding {} history for patient ID: {}", request.getHistoryType(), patientId);

        // Verify patient exists
        patientRepository.findById(patientId)
                .filter(p -> !p.getDeleted())
                .orElseThrow(() -> new ResourceNotFoundException("Patient", "id", patientId));

        PatientHistory history = new PatientHistory();
        history.setPatientId(patientId);
        history.setHistoryType(request.getHistoryType());
        history.setDescription(request.getDescription());
        history.setNotes(request.getNotes());
        history.setRecordedDate(request.getRecordedDate() != null ? request.getRecordedDate() : LocalDate.now());
        history.setSeverity(request.getSeverity());
        history.setActive(request.getActive() != null ? request.getActive() : true);

        PatientHistory savedHistory = historyRepository.save(history);
        log.info("History record created with ID: {}", savedHistory.getId());

        return modelMapper.map(savedHistory, PatientHistoryDTO.class);
    }

    /**
     * Get all history for patient
     */
    @Transactional(readOnly = true)
    public List<PatientHistoryDTO> getPatientHistory(Long patientId) {
        log.debug("Fetching all history for patient ID: {}", patientId);

        // Verify patient exists
        patientRepository.findById(patientId)
                .filter(p -> !p.getDeleted())
                .orElseThrow(() -> new ResourceNotFoundException("Patient", "id", patientId));

        return historyRepository.findByPatientIdOrderByRecordedDateDesc(patientId).stream()
                .map(h -> modelMapper.map(h, PatientHistoryDTO.class))
                .collect(Collectors.toList());
    }

    /**
     * Get history by type
     */
    @Transactional(readOnly = true)
    public List<PatientHistoryDTO> getPatientHistoryByType(Long patientId, PatientHistory.HistoryType type) {
        log.debug("Fetching {} history for patient ID: {}", type, patientId);

        // Verify patient exists
        patientRepository.findById(patientId)
                .filter(p -> !p.getDeleted())
                .orElseThrow(() -> new ResourceNotFoundException("Patient", "id", patientId));

        return historyRepository.findByPatientIdAndHistoryTypeOrderByRecordedDateDesc(patientId, type).stream()
                .map(h -> modelMapper.map(h, PatientHistoryDTO.class))
                .collect(Collectors.toList());
    }

    /**
     * Get active allergies for patient
     */
    @Transactional(readOnly = true)
    public List<PatientHistoryDTO> getActiveAllergies(Long patientId) {
        log.debug("Fetching active allergies for patient ID: {}", patientId);

        return historyRepository.findByPatientIdAndHistoryTypeAndActiveTrue(
                patientId,
                PatientHistory.HistoryType.ALLERGY
        ).stream()
                .map(h -> modelMapper.map(h, PatientHistoryDTO.class))
                .collect(Collectors.toList());
    }

    /**
     * Update history record status
     */
    @Transactional
    public PatientHistoryDTO updateHistoryStatus(Long historyId, boolean active) {
        log.info("Updating history ID {} status to: {}", historyId, active);

        PatientHistory history = historyRepository.findById(historyId)
                .orElseThrow(() -> new ResourceNotFoundException("PatientHistory", "id", historyId));

        history.setActive(active);
        PatientHistory updatedHistory = historyRepository.save(history);

        return modelMapper.map(updatedHistory, PatientHistoryDTO.class);
    }

    /**
     * Delete history record
     */
    @Transactional
    public void deleteHistory(Long historyId) {
        log.info("Deleting history record ID: {}", historyId);

        PatientHistory history = historyRepository.findById(historyId)
                .orElseThrow(() -> new ResourceNotFoundException("PatientHistory", "id", historyId));

        historyRepository.delete(history);
        log.info("History record deleted: {}", historyId);
    }
}
