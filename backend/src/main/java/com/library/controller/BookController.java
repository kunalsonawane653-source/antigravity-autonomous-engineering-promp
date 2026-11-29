package com.library.controller;

import com.library.dto.ApiResponse;
import com.library.dto.BookDto;
import com.library.entity.BookCopy;
import com.library.service.BookService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/books")
@CrossOrigin(origins = "*")
public class BookController {

    private final BookService bookService;

    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<BookDto>>> getAllBooks() {
        return ResponseEntity.ok(ApiResponse.ok("Books fetched successfully", bookService.getAllBooks()));
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<Page<BookDto>>> searchBooks(
            @RequestParam(required = false) String query,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "title") String sortBy) {
        Page<BookDto> result = bookService.searchBooks(query, PageRequest.of(page, size, Sort.by(sortBy)));
        return ResponseEntity.ok(ApiResponse.ok("Books found", result));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<BookDto>> getBookById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok("Book details", bookService.getBookById(id)));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('LIBRARIAN', 'ADMIN')")
    public ResponseEntity<ApiResponse<BookDto>> createBook(@Valid @RequestBody BookDto dto, Authentication auth) {
        String username = auth != null ? auth.getName() : "system";
        BookDto created = bookService.createBook(dto, username);
        return ResponseEntity.ok(ApiResponse.ok("Book created successfully", created));
    }

    @PostMapping("/{id}/copies")
    @PreAuthorize("hasAnyRole('LIBRARIAN', 'ADMIN')")
    public ResponseEntity<ApiResponse<BookCopy>> addCopy(
            @PathVariable Long id,
            @RequestParam String barcode,
            @RequestParam(defaultValue = "General Stack") String shelfLocation,
            Authentication auth) {
        String username = auth != null ? auth.getName() : "system";
        BookCopy copy = bookService.addCopy(id, barcode, shelfLocation, username);
        return ResponseEntity.ok(ApiResponse.ok("Copy registered successfully", copy));
    }
}
