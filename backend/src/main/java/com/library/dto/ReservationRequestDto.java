package com.library.dto;

import jakarta.validation.constraints.NotNull;

public class ReservationRequestDto {
    @NotNull(message = "Student ID cannot be null")
    private Long studentId;

    @NotNull(message = "Book ID cannot be null")
    private Long bookId;

    public ReservationRequestDto() {}
    public ReservationRequestDto(Long studentId, Long bookId) {
        this.studentId = studentId;
        this.bookId = bookId;
    }

    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }

    public Long getBookId() { return bookId; }
    public void setBookId(Long bookId) { this.bookId = bookId; }
}
