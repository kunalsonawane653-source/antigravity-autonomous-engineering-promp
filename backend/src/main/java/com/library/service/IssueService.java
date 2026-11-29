package com.library.service;

import com.library.dto.IssueRequestDto;
import com.library.entity.*;
import com.library.exception.LibraryOperationException;
import com.library.exception.ResourceNotFoundException;
import com.library.repository.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;

@Service
public class IssueService {

    private final StudentRepository studentRepository;
    private final BookCopyRepository bookCopyRepository;
    private final BookRepository bookRepository;
    private final IssueRecordRepository issueRecordRepository;
    private final UserRepository userRepository;
    private final FineRepository fineRepository;
    private final AuditLogService auditLogService;

    @Value("${app.library.borrow-duration-days:14}")
    private int defaultBorrowDays;

    @Value("${app.library.max-borrow-limit:3}")
    private int maxBorrowLimit;

    public IssueService(StudentRepository studentRepository,
                        BookCopyRepository bookCopyRepository,
                        BookRepository bookRepository,
                        IssueRecordRepository issueRecordRepository,
                        UserRepository userRepository,
                        FineRepository fineRepository,
                        AuditLogService auditLogService) {
        this.studentRepository = studentRepository;
        this.bookCopyRepository = bookCopyRepository;
        this.bookRepository = bookRepository;
        this.issueRecordRepository = issueRecordRepository;
        this.userRepository = userRepository;
        this.fineRepository = fineRepository;
        this.auditLogService = auditLogService;
    }

    @Transactional
    public IssueRecord issueBook(IssueRequestDto request, String librarianUsername) {
        Student student = studentRepository.findById(request.getStudentId())
            .orElseThrow(() -> new ResourceNotFoundException("Student not found with ID: " + request.getStudentId()));

        User librarian = userRepository.findByUsername(librarianUsername)
            .orElseThrow(() -> new ResourceNotFoundException("Librarian not found with username: " + librarianUsername));

        // 1. Check student active loans limit
        long currentLoans = issueRecordRepository.countByStudentIdAndStatus(student.getId(), IssueRecord.IssueStatus.ACTIVE);
        if (currentLoans >= maxBorrowLimit) {
            throw new LibraryOperationException("Borrow limit exceeded. Student already has " + currentLoans + " active book loans (Limit: " + maxBorrowLimit + ").");
        }

        // 2. Check unpaid fines balance
        BigDecimal unpaidFine = fineRepository.getTotalUnpaidFineForStudent(student.getId());
        if (unpaidFine != null && unpaidFine.compareTo(BigDecimal.ZERO) > 0) {
            throw new LibraryOperationException("Cannot issue book. Student has unpaid overdue fines: $" + unpaidFine);
        }

        // 3. Find Book Copy by Barcode
        BookCopy copy = bookCopyRepository.findByBarcode(request.getCopyBarcode())
            .orElseThrow(() -> new ResourceNotFoundException("Book copy not found with barcode: " + request.getCopyBarcode()));

        if (copy.getStatus() != BookCopy.CopyStatus.AVAILABLE) {
            throw new LibraryOperationException("Copy with barcode " + request.getCopyBarcode() + " is not available. Status: " + copy.getStatus());
        }

        // 4. Update Copy & Book status
        copy.setStatus(BookCopy.CopyStatus.ISSUED);
        bookCopyRepository.save(copy);

        Book book = copy.getBook();
        if (book.getAvailableCopies() > 0) {
            book.setAvailableCopies(book.getAvailableCopies() - 1);
            bookRepository.save(book);
        }

        // 5. Update Student active count
        student.setActiveIssueCount(student.getActiveIssueCount() + 1);
        studentRepository.save(student);

        // 6. Create Issue Record
        int duration = request.getDurationDays() != null && request.getDurationDays() > 0 ? request.getDurationDays() : defaultBorrowDays;
        LocalDate issueDate = LocalDate.now();
        LocalDate dueDate = issueDate.plusDays(duration);

        IssueRecord issueRecord = new IssueRecord(student, copy, issueDate, dueDate, librarian);
        IssueRecord savedRecord = issueRecordRepository.save(issueRecord);

        // 7. Audit log
        auditLogService.log("ISSUE_BOOK", "IssueRecord", savedRecord.getId(), librarianUsername,
            "Issued copy " + copy.getBarcode() + " (" + book.getTitle() + ") to Student " + student.getRollNumber() + ", Due: " + dueDate);

        return savedRecord;
    }
}
