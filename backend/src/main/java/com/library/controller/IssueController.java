package com.library.controller;

import com.library.dto.ApiResponse;
import com.library.dto.IssueRequestDto;
import com.library.dto.ReturnRequestDto;
import com.library.entity.IssueRecord;
import com.library.service.IssueService;
import com.library.service.ReturnService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/issues")
@CrossOrigin(origins = "*")
public class IssueController {

    private final IssueService issueService;
    private final ReturnService returnService;

    public IssueController(IssueService issueService, ReturnService returnService) {
        this.issueService = issueService;
        this.returnService = returnService;
    }

    @PostMapping("/issue")
    @PreAuthorize("hasAnyRole('LIBRARIAN', 'ADMIN')")
    public ResponseEntity<ApiResponse<IssueRecord>> issueBook(@Valid @RequestBody IssueRequestDto request, Authentication auth) {
        String username = auth != null ? auth.getName() : "librarian";
        IssueRecord record = issueService.issueBook(request, username);
        return ResponseEntity.ok(ApiResponse.ok("Book issued successfully", record));
    }

    @PostMapping("/return")
    @PreAuthorize("hasAnyRole('LIBRARIAN', 'ADMIN')")
    public ResponseEntity<ApiResponse<IssueRecord>> returnBook(@Valid @RequestBody ReturnRequestDto request, Authentication auth) {
        String username = auth != null ? auth.getName() : "librarian";
        IssueRecord record = returnService.returnBook(request.getCopyBarcode(), username);
        return ResponseEntity.ok(ApiResponse.ok("Book returned successfully", record));
    }
}
