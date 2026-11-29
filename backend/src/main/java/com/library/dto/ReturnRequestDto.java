package com.library.dto;

import jakarta.validation.constraints.NotBlank;

public class ReturnRequestDto {
    @NotBlank(message = "Barcode cannot be blank")
    private String copyBarcode;

    public ReturnRequestDto() {}
    public ReturnRequestDto(String copyBarcode) {
        this.copyBarcode = copyBarcode;
    }

    public String getCopyBarcode() { return copyBarcode; }
    public void setCopyBarcode(String copyBarcode) { this.copyBarcode = copyBarcode; }
}
