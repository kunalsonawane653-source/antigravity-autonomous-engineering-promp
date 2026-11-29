package com.library.service;

import com.library.entity.*;
import com.library.exception.LibraryOperationException;
import com.library.exception.ResourceNotFoundException;
import com.library.repository.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Optional;

@Service
public class ReturnService {

    private final BookCopyRepository bookCopyRepository;
    private final IssueRecordRepository issueRecordRepository;
    private final BookRepository bookRepository;
    private final StudentRepository studentRepository;
    private final FineRepository fineRepository;
    private final ReservationRepository reservationRepository;
    private final AuditLogService auditLogService;

    @Value("${app.library.fine-per-day-amount:2.00}")
    private BigDecimal finePerDay;

    public ReturnService(BookCopyRepository bookCopyRepository,
                         IssueRecordRepository issueRecordRepository,
                         BookRepository bookRepository,
                         StudentRepository studentRepository,
                         FineRepository fineRepository,
                         ReservationRepository reservationRepository,
                         AuditLogService auditLogService) {
        this.bookCopyRepository = bookCopyRepository;
        this.issueRecordRepository = issueRecordRepository;
        this.bookRepository = bookRepository;
        this.studentRepository = studentRepository;
        this.fineRepository = fineRepository;
        this.reservationRepository = reservationRepository;
        this.auditLogService = auditLogService;
    }

    @Transactional
    public IssueRecord returnBook(String copyBarcode, String librarianUsername) {
        BookCopy copy = bookCopyRepository.findByBarcode(copyBarcode)
            .orElseThrow(() -> new ResourceNotFoundException("Book copy not found with barcode: " + copyBarcode));

        IssueRecord issueRecord = issueRecordRepository.findByCopyIdAndStatus(copy.getId(), IssueRecord.IssueStatus.ACTIVE)
            .orElseThrow(() -> new LibraryOperationException("No active issue record found for copy barcode: " + copyBarcode));

        LocalDate returnDate = LocalDate.now();
        issueRecord.setReturnDate(returnDate);
        issueRecord.setStatus(IssueRecord.IssueStatus.RETURNED);
        issueRecordRepository.save(issueRecord);

        // 1. Decrement student active issues
        Student student = issueRecord.getStudent();
        if (student.getActiveIssueCount() > 0) {
            student.setActiveIssueCount(student.getActiveIssueCount() - 1);
            studentRepository.save(student);
        }

        // 2. Calculate overdue fines if any
        if (returnDate.isAfter(issueRecord.getDueDate())) {
            long overdueDays = ChronoUnit.DAYS.between(issueRecord.getDueDate(), returnDate);
            if (overdueDays > 0) {
                BigDecimal fineAmount = finePerDay.multiply(BigDecimal.valueOf(overdueDays));
                Fine fine = new Fine(issueRecord, fineAmount, (int) overdueDays);
                fineRepository.save(fine);

                auditLogService.log("GENERATE_FINE", "Fine", fine.getId(), librarianUsername,
                    "Generated overdue fine of $" + fineAmount + " for Student " + student.getRollNumber() + " (" + overdueDays + " days overdue)");
            }
        }

        // 3. Check FIFO Reservation Queue for this book
        Book book = copy.getBook();
        Optional<Reservation> nextReservation = reservationRepository.findFirstByBookIdAndStatusOrderByReservationDateAsc(
            book.getId(), Reservation.ReservationStatus.PENDING
        );

        if (nextReservation.isPresent()) {
            Reservation res = nextReservation.get();
            res.setStatus(Reservation.ReservationStatus.FULFILLED);
            res.setNotifiedAt(LocalDateTime.now());
            res.setExpiryDate(LocalDateTime.now().plusDays(2)); // 48-hour hold
            reservationRepository.save(res);

            copy.setStatus(BookCopy.CopyStatus.RESERVED);
            bookCopyRepository.save(copy);

            auditLogService.log("ALLOCATE_RESERVATION", "Reservation", res.getId(), librarianUsername,
                "Copy " + copyBarcode + " reserved for Student " + res.getStudent().getRollNumber() + " from queue.");
        } else {
            copy.setStatus(BookCopy.CopyStatus.AVAILABLE);
            bookCopyRepository.save(copy);

            book.setAvailableCopies(book.getAvailableCopies() + 1);
            bookRepository.save(book);
        }

        auditLogService.log("RETURN_BOOK", "IssueRecord", issueRecord.getId(), librarianUsername,
            "Returned copy " + copyBarcode + " from Student " + student.getRollNumber());

        return issueRecord;
    }
}
