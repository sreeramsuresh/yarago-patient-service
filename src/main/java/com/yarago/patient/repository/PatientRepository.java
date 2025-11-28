package com.yarago.patient.repository;

import com.yarago.patient.entity.Patient;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Repository for Patient entity
 */
@Repository
public interface PatientRepository extends JpaRepository<Patient, Long> {

    /**
     * Find patient by UHID
     */
    Optional<Patient> findByUhidAndDeletedFalse(String uhid);

    /**
     * Find all non-deleted patients
     */
    Page<Patient> findByDeletedFalse(Pageable pageable);

    /**
     * Find patients by status
     */
    Page<Patient> findByStatusAndDeletedFalse(Patient.PatientStatus status, Pageable pageable);

    /**
     * Search patients by name (case-insensitive)
     */
    @Query("SELECT p FROM Patient p WHERE p.deleted = false AND " +
           "(LOWER(p.firstName) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           "LOWER(p.lastName) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           "LOWER(CONCAT(p.firstName, ' ', p.lastName)) LIKE LOWER(CONCAT('%', :query, '%')))")
    Page<Patient> searchByName(@Param("query") String query, Pageable pageable);

    /**
     * Search patients by UHID pattern
     */
    @Query("SELECT p FROM Patient p WHERE p.deleted = false AND " +
           "LOWER(p.uhid) LIKE LOWER(CONCAT('%', :uhid, '%'))")
    Page<Patient> searchByUhid(@Param("uhid") String uhid, Pageable pageable);

    /**
     * Find patients registered between dates
     */
    List<Patient> findByRegistrationDateBetweenAndDeletedFalse(LocalDate startDate, LocalDate endDate);

    /**
     * Find patients by city
     */
    Page<Patient> findByCityAndDeletedFalse(String city, Pageable pageable);

    /**
     * Check if UHID exists
     */
    boolean existsByUhid(String uhid);

    /**
     * Count patients by status
     */
    long countByStatusAndDeletedFalse(Patient.PatientStatus status);

    /**
     * Count patients registered today
     */
    @Query("SELECT COUNT(p) FROM Patient p WHERE p.registrationDate = :date AND p.deleted = false")
    long countByRegistrationDate(@Param("date") LocalDate date);

    /**
     * Get last UHID for today (for auto-generation)
     */
    @Query("SELECT p.uhid FROM Patient p WHERE p.uhid LIKE :pattern ORDER BY p.uhid DESC LIMIT 1")
    Optional<String> findLastUhidByPattern(@Param("pattern") String pattern);
}
