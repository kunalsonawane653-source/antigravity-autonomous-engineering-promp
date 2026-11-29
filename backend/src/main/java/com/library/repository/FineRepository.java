package com.library.repository;

import com.library.entity.Fine;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface FineRepository extends JpaRepository<Fine, Long> {
    Optional<Fine> findByIssueRecordId(Long issueRecordId);
    List<Fine> findByIssueRecordStudentId(Long studentId);
    List<Fine> findByIssueRecordStudentIdAndStatus(Long studentId, Fine.FineStatus status);

    @Query("SELECT COALESCE(SUM(f.amount), 0) FROM Fine f WHERE f.issueRecord.student.id = :studentId AND f.status = 'UNPAID'")
    BigDecimal getTotalUnpaidFineForStudent(@Param("studentId") Long studentId);

    @Query("SELECT f FROM Fine f WHERE f.status = 'UNPAID' ORDER BY f.createdAt DESC")
    List<Fine> findAllUnpaidFines();
}
