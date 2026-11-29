package com.library.service;

import com.library.dto.BookDto;
import com.library.entity.Author;
import com.library.entity.Book;
import com.library.entity.BookCopy;
import com.library.entity.Category;
import com.library.exception.LibraryOperationException;
import com.library.exception.ResourceNotFoundException;
import com.library.repository.AuthorRepository;
import com.library.repository.BookCopyRepository;
import com.library.repository.BookRepository;
import com.library.repository.CategoryRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class BookService {

    private final BookRepository bookRepository;
    private final BookCopyRepository bookCopyRepository;
    private final CategoryRepository categoryRepository;
    private final AuthorRepository authorRepository;
    private final AuditLogService auditLogService;

    public BookService(BookRepository bookRepository,
                       BookCopyRepository bookCopyRepository,
                       CategoryRepository categoryRepository,
                       AuthorRepository authorRepository,
                       AuditLogService auditLogService) {
        this.bookRepository = bookRepository;
        this.bookCopyRepository = bookCopyRepository;
        this.categoryRepository = categoryRepository;
        this.authorRepository = authorRepository;
        this.auditLogService = auditLogService;
    }

    @Transactional(readOnly = true)
    public List<BookDto> getAllBooks() {
        return bookRepository.findAll().stream().map(this::mapToDto).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public Page<BookDto> searchBooks(String query, Pageable pageable) {
        if (query == null || query.isBlank()) {
            return bookRepository.findAll(pageable).map(this::mapToDto);
        }
        return bookRepository.searchBooks(query.trim(), pageable).map(this::mapToDto);
    }

    @Transactional(readOnly = true)
    public BookDto getBookById(Long id) {
        Book book = bookRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Book not found with ID: " + id));
        return mapToDto(book);
    }

    @Transactional
    public BookDto createBook(BookDto dto, String username) {
        if (bookRepository.existsByIsbn(dto.getIsbn())) {
            throw new LibraryOperationException("Book with ISBN " + dto.getIsbn() + " already exists.");
        }

        Category category = categoryRepository.findById(dto.getCategoryId())
            .orElseThrow(() -> new ResourceNotFoundException("Category not found with ID: " + dto.getCategoryId()));

        Author author = authorRepository.findById(dto.getAuthorId())
            .orElseThrow(() -> new ResourceNotFoundException("Author not found with ID: " + dto.getAuthorId()));

        Book book = new Book(dto.getTitle(), dto.getIsbn(), category, author, dto.getDescription(), dto.getPublicationYear());
        Book savedBook = bookRepository.save(book);

        auditLogService.log("CREATE_BOOK", "Book", savedBook.getId(), username, "Created book: " + savedBook.getTitle());
        return mapToDto(savedBook);
    }

    @Transactional
    public BookCopy addCopy(Long bookId, String barcode, String shelfLocation, String username) {
        Book book = bookRepository.findById(bookId)
            .orElseThrow(() -> new ResourceNotFoundException("Book not found with ID: " + bookId));

        if (bookCopyRepository.existsByBarcode(barcode)) {
            throw new LibraryOperationException("Copy with barcode " + barcode + " already exists.");
        }

        BookCopy copy = new BookCopy(barcode, book, shelfLocation);
        book.addCopy(copy);
        bookRepository.save(book);

        auditLogService.log("ADD_BOOK_COPY", "BookCopy", copy.getId(), username, "Added barcode: " + barcode + " for book: " + book.getTitle());
        return copy;
    }

    public BookDto mapToDto(Book book) {
        BookDto dto = new BookDto();
        dto.setId(book.getId());
        dto.setTitle(book.getTitle());
        dto.setIsbn(book.getIsbn());
        dto.setDescription(book.getDescription());
        dto.setPublicationYear(book.getPublicationYear());
        dto.setTotalCopies(book.getTotalCopies());
        dto.setAvailableCopies(book.getAvailableCopies());

        if (book.getCategory() != null) {
            dto.setCategoryId(book.getCategory().getId());
            dto.setCategoryName(book.getCategory().getName());
        }

        if (book.getAuthor() != null) {
            dto.setAuthorId(book.getAuthor().getId());
            dto.setAuthorName(book.getAuthor().getName());
        }

        return dto;
    }
}
