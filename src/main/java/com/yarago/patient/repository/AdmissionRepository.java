package com.yarago.patient.repository;

import com.yarago.patient.entity.Admission;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface AdmissionRepository extends JpaRepository<Admission, Long> {

    Optional<Admission> findByAdmissionIdAndDeletedFalse(String admissionId);

    Optional<Admission> findByAdmissionNumberAndDeletedFalse(String admissionNumber);

    Page<Admission> findByDeletedFalse(Pageable pageable);

    List<Admission> findByPatientIdAndDeletedFalse(Long patientId);

    List<Admission> findByPatientUhidAndDeletedFalse(String patientUhid);

    Page<Admission> findByStatusAndDeletedFalse(Admission.AdmissionStatus status, Pageable pageable);

    List<Admission> findByStatusAndDeletedFalse(Admission.AdmissionStatus status);

    Page<Admission> findByWardIdAndDeletedFalse(Long wardId, Pageable pageable);

    List<Admission> findByWardIdAndStatusAndDeletedFalse(Long wardId, Admission.AdmissionStatus status);

    Page<Admission> findByDepartmentIdAndDeletedFalse(String departmentId, Pageable pageable);

    Page<Admission> findByBranchIdAndDeletedFalse(String branchId, Pageable pageable);

    @Query("SELECT a FROM Admission a WHERE a.deleted = false AND a.status = 'ADMITTED' ORDER BY a.admissionDate DESC, a.admissionTime DESC")
    List<Admission> findAllActiveAdmissions();

    @Query("SELECT a FROM Admission a WHERE a.deleted = false AND a.status = 'ADMITTED' AND a.wardId = :wardId ORDER BY a.admissionDate DESC")
    List<Admission> findActiveAdmissionsByWard(Long wardId);

    @Query("SELECT a FROM Admission a WHERE a.deleted = false AND a.admissionDate BETWEEN :fromDate AND :toDate ORDER BY a.admissionDate DESC")
    Page<Admission> findAdmissionsByDateRange(LocalDate fromDate, LocalDate toDate, Pageable pageable);

    @Query("SELECT a FROM Admission a WHERE a.deleted = false AND (LOWER(a.patientName) LIKE LOWER(CONCAT('%', :query, '%')) OR LOWER(a.patientUhid) LIKE LOWER(CONCAT('%', :query, '%')) OR LOWER(a.admissionNumber) LIKE LOWER(CONCAT('%', :query, '%')))")
    List<Admission> searchAdmissions(String query);

    @Query("SELECT COUNT(a) FROM Admission a WHERE a.deleted = false AND a.status = 'ADMITTED'")
    long countActiveAdmissions();

    @Query("SELECT COUNT(a) FROM Admission a WHERE a.deleted = false AND a.status = 'ADMITTED' AND a.wardId = :wardId")
    long countActiveAdmissionsByWard(Long wardId);

    @Query("SELECT COUNT(a) FROM Admission a WHERE a.deleted = false AND a.admissionDate BETWEEN :fromDate AND :toDate")
    long countAdmissionsByDateRange(LocalDate fromDate, LocalDate toDate);

    boolean existsByAdmissionNumberAndDeletedFalse(String admissionNumber);

    boolean existsByPatientIdAndStatusAndDeletedFalse(Long patientId, Admission.AdmissionStatus status);
}
