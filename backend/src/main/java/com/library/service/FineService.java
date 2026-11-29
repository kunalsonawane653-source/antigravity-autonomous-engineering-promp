package com.library.service;

import com.library.dto.FinePaymentDto;
import com.library.entity.Fine;
import com.library.exception.LibraryOperationException;
import com.library.exception.ResourceNotFoundException;
import com.library.repository.FineRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class FineService {

    private final FineRepository fineRepository;
    private final AuditLogService auditLogService;

    public FineService(FineRepository fineRepository, AuditLogService auditLogService) {
        this.fineRepository = fineRepository;
        this.auditLogService = auditLogService;
    }

    @Transactional(readOnly = true)
    public List<Fine> getStudentFines(Long studentId) {
        return fineRepository.findByIssueRecordStudentId(studentId);
    }

    @Transactional(readOnly = true)
    public List<Fine> getAllUnpaidFines() {
        return fineRepository.findAllUnpaidFines();
    }

    @Transactional
    public Fine payFine(FinePaymentDto paymentDto, String username) {
        Fine fine = fineRepository.findById(paymentDto.getFineId())
            .orElseThrow(() -> new ResourceNotFoundException("Fine record not found with ID: " + paymentDto.getFineId()));

        if (fine.getStatus() == Fine.FineStatus.PAID) {
            throw new LibraryOperationException("This fine has already been paid.");
        }

        if (paymentDto.getAmount().compareTo(fine.getAmount()) < 0) {
            throw new LibraryOperationException("Payment amount $" + paymentDto.getAmount() + " is less than due fine $" + fine.getAmount());
        }

        fine.setStatus(Fine.FineStatus.PAID);
        fine.setPaidAt(LocalDateTime.now());
        fine.setPaymentReference(paymentDto.getPaymentReference());
        Fine savedFine = fineRepository.save(fine);

        auditLogService.log("PAY_FINE", "Fine", savedFine.getId(), username,
            "Paid $" + fine.getAmount() + " with ref: " + paymentDto.getPaymentReference());

        return savedFine;
    }

    @Transactional
    public Fine waiveFine(Long fineId, String reason, String librarianUsername) {
        Fine fine = fineRepository.findById(fineId)
            .orElseThrow(() -> new ResourceNotFoundException("Fine record not found with ID: " + fineId));

        fine.setStatus(Fine.FineStatus.WAIVED);
        fine.setPaymentReference("WAIVED: " + reason);
        Fine saved = fineRepository.save(fine);

        auditLogService.log("WAIVE_FINE", "Fine", saved.getId(), librarianUsername,
            "Waived fine of $" + fine.getAmount() + " Reason: " + reason);

        return saved;
    }
}
