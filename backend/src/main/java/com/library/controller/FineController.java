package com.library.controller;

import com.library.dto.ApiResponse;
import com.library.dto.FinePaymentDto;
import com.library.entity.Fine;
import com.library.service.FineService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/fines")
@CrossOrigin(origins = "*")
public class FineController {

    private final FineService fineService;

    public FineController(FineService fineService) {
        this.fineService = fineService;
    }

    @GetMapping("/student/{studentId}")
    public ResponseEntity<ApiResponse<List<Fine>>> getStudentFines(@PathVariable Long studentId) {
        return ResponseEntity.ok(ApiResponse.ok("Student fines", fineService.getStudentFines(studentId)));
    }

    @GetMapping("/unpaid")
    @PreAuthorize("hasAnyRole('LIBRARIAN', 'ADMIN')")
    public ResponseEntity<ApiResponse<List<Fine>>> getUnpaidFines() {
        return ResponseEntity.ok(ApiResponse.ok("Unpaid fines", fineService.getAllUnpaidFines()));
    }

    @PostMapping("/pay")
    public ResponseEntity<ApiResponse<Fine>> payFine(@Valid @RequestBody FinePaymentDto dto, Authentication auth) {
        String username = auth != null ? auth.getName() : "user";
        return ResponseEntity.ok(ApiResponse.ok("Fine paid successfully", fineService.payFine(dto, username)));
    }

    @PostMapping("/{id}/waive")
    @PreAuthorize("hasAnyRole('LIBRARIAN', 'ADMIN')")
    public ResponseEntity<ApiResponse<Fine>> waiveFine(@PathVariable Long id, @RequestParam String reason, Authentication auth) {
        String username = auth != null ? auth.getName() : "librarian";
        return ResponseEntity.ok(ApiResponse.ok("Fine waived", fineService.waiveFine(id, reason, username)));
    }
}
