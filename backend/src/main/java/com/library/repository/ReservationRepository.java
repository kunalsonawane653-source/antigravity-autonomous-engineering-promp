package com.library.repository;

import com.library.entity.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    List<Reservation> findByStudentId(Long studentId);
    List<Reservation> findByBookIdAndStatusOrderByReservationDateAsc(Long bookId, Reservation.ReservationStatus status);
    Optional<Reservation> findFirstByBookIdAndStatusOrderByReservationDateAsc(Long bookId, Reservation.ReservationStatus status);
    boolean existsByStudentIdAndBookIdAndStatus(Long studentId, Long bookId, Reservation.ReservationStatus status);

    @Query("SELECT r FROM Reservation r WHERE r.status = 'PENDING' ORDER BY r.reservationDate ASC")
    List<Reservation> findAllActiveQueue();
}
