package com.yarago.patient.repository;

import com.yarago.patient.entity.PatientHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository for PatientHistory entity
 */
@Repository
public interface PatientHistoryRepository extends JpaRepository<PatientHistory, Long> {

    /**
     * Find all history records for a patient
     */
    List<PatientHistory> findByPatientIdOrderByRecordedDateDesc(Long patientId);

    /**
     * Find history by type for a patient
     */
    List<PatientHistory> findByPatientIdAndHistoryTypeOrderByRecordedDateDesc(
            Long patientId,
            PatientHistory.HistoryType historyType
    );

    /**
     * Find active history records for a patient
     */
    List<PatientHistory> findByPatientIdAndActiveTrueOrderByRecordedDateDesc(Long patientId);

    /**
     * Find active allergies for a patient
     */
    List<PatientHistory> findByPatientIdAndHistoryTypeAndActiveTrue(
            Long patientId,
            PatientHistory.HistoryType historyType
    );

    /**
     * Count history records by type for a patient
     */
    long countByPatientIdAndHistoryType(Long patientId, PatientHistory.HistoryType historyType);
}
