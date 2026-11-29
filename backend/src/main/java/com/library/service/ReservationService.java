package com.library.service;

import com.library.dto.ReservationRequestDto;
import com.library.entity.Book;
import com.library.entity.Reservation;
import com.library.entity.Student;
import com.library.exception.LibraryOperationException;
import com.library.exception.ResourceNotFoundException;
import com.library.repository.BookRepository;
import com.library.repository.ReservationRepository;
import com.library.repository.StudentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final StudentRepository studentRepository;
    private final BookRepository bookRepository;
    private final AuditLogService auditLogService;

    public ReservationService(ReservationRepository reservationRepository,
                              StudentRepository studentRepository,
                              BookRepository bookRepository,
                              AuditLogService auditLogService) {
        this.reservationRepository = reservationRepository;
        this.studentRepository = studentRepository;
        this.bookRepository = bookRepository;
        this.auditLogService = auditLogService;
    }

    @Transactional
    public Reservation reserveBook(ReservationRequestDto request, String username) {
        Student student = studentRepository.findById(request.getStudentId())
            .orElseThrow(() -> new ResourceNotFoundException("Student not found with ID: " + request.getStudentId()));

        Book book = bookRepository.findById(request.getBookId())
            .orElseThrow(() -> new ResourceNotFoundException("Book not found with ID: " + request.getBookId()));

        if (reservationRepository.existsByStudentIdAndBookIdAndStatus(student.getId(), book.getId(), Reservation.ReservationStatus.PENDING)) {
            throw new LibraryOperationException("You already have a pending reservation for book: " + book.getTitle());
        }

        Reservation reservation = new Reservation(student, book);
        Reservation saved = reservationRepository.save(reservation);

        auditLogService.log("RESERVE_BOOK", "Reservation", saved.getId(), username,
            "Student " + student.getRollNumber() + " joined waitlist for book: " + book.getTitle());

        return saved;
    }

    @Transactional(readOnly = true)
    public List<Reservation> getStudentReservations(Long studentId) {
        return reservationRepository.findByStudentId(studentId);
    }

    @Transactional(readOnly = true)
    public List<Reservation> getQueueForBook(Long bookId) {
        return reservationRepository.findByBookIdAndStatusOrderByReservationDateAsc(bookId, Reservation.ReservationStatus.PENDING);
    }

    @Transactional
    public Reservation cancelReservation(Long reservationId, String username) {
        Reservation res = reservationRepository.findById(reservationId)
            .orElseThrow(() -> new ResourceNotFoundException("Reservation not found with ID: " + reservationId));

        res.setStatus(Reservation.ReservationStatus.CANCELLED);
        Reservation saved = reservationRepository.save(res);

        auditLogService.log("CANCEL_RESERVATION", "Reservation", saved.getId(), username,
            "Cancelled reservation for book: " + res.getBook().getTitle());

        return saved;
    }
}
