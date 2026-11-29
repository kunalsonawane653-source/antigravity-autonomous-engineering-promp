package com.library.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class IssueRequestDto {
    @NotNull(message = "Student ID cannot be null")
    private Long studentId;

    @NotBlank(message = "Copy barcode cannot be blank")
    private String copyBarcode;

    private Integer durationDays; // optional, defaults to system config (14 days)

    public IssueRequestDto() {}

    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }

    public String getCopyBarcode() { return copyBarcode; }
    public void setCopyBarcode(String copyBarcode) { this.copyBarcode = copyBarcode; }

    public Integer getDurationDays() { return durationDays; }
    public void setDurationDays(Integer durationDays) { this.durationDays = durationDays; }
}
