package com.library.repository;

import com.library.entity.IssueRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface IssueRecordRepository extends JpaRepository<IssueRecord, Long> {
    List<IssueRecord> findByStudentId(Long studentId);
    List<IssueRecord> findByStudentIdAndStatus(Long studentId, IssueRecord.IssueStatus status);
    Optional<IssueRecord> findByCopyIdAndStatus(Long copyId, IssueRecord.IssueStatus status);
    long countByStudentIdAndStatus(Long studentId, IssueRecord.IssueStatus status);

    @Query("SELECT i FROM IssueRecord i WHERE i.status = 'ACTIVE' AND i.dueDate < :today")
    List<IssueRecord> findOverdueIssues(@Param("today") LocalDate today);

    @Query("SELECT i FROM IssueRecord i WHERE i.student.id = :studentId ORDER BY i.issueDate DESC")
    List<IssueRecord> findStudentHistory(@Param("studentId") Long studentId);
}
