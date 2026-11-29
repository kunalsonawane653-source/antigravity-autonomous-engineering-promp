package com.library.controller;

import com.library.dto.ApiResponse;
import com.library.dto.ReservationRequestDto;
import com.library.entity.Reservation;
import com.library.service.ReservationService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/reservations")
@CrossOrigin(origins = "*")
public class ReservationController {

    private final ReservationService reservationService;

    public ReservationController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Reservation>> createReservation(@Valid @RequestBody ReservationRequestDto request, Authentication auth) {
        String username = auth != null ? auth.getName() : "user";
        Reservation res = reservationService.reserveBook(request, username);
        return ResponseEntity.ok(ApiResponse.ok("Book reserved successfully", res));
    }

    @GetMapping("/student/{studentId}")
    public ResponseEntity<ApiResponse<List<Reservation>>> getStudentReservations(@PathVariable Long studentId) {
        return ResponseEntity.ok(ApiResponse.ok("Reservations found", reservationService.getStudentReservations(studentId)));
    }

    @GetMapping("/book/{bookId}/queue")
    public ResponseEntity<ApiResponse<List<Reservation>>> getBookQueue(@PathVariable Long bookId) {
        return ResponseEntity.ok(ApiResponse.ok("Queue for book", reservationService.getQueueForBook(bookId)));
    }

    @PutMapping("/{id}/cancel")
    public ResponseEntity<ApiResponse<Reservation>> cancelReservation(@PathVariable Long id, Authentication auth) {
        String username = auth != null ? auth.getName() : "user";
        return ResponseEntity.ok(ApiResponse.ok("Reservation cancelled", reservationService.cancelReservation(id, username)));
    }
}
