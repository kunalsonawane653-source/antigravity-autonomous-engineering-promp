package com.library;

import com.library.dto.BookDto;
import com.library.entity.Author;
import com.library.entity.Book;
import com.library.entity.Category;
import com.library.repository.AuthorRepository;
import com.library.repository.BookCopyRepository;
import com.library.repository.BookRepository;
import com.library.repository.CategoryRepository;
import com.library.service.AuditLogService;
import com.library.service.BookService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class BookServiceTest {

    @Mock
    private BookRepository bookRepository;
    @Mock
    private BookCopyRepository bookCopyRepository;
    @Mock
    private CategoryRepository categoryRepository;
    @Mock
    private AuthorRepository authorRepository;
    @Mock
    private AuditLogService auditLogService;

    @InjectMocks
    private BookService bookService;

    private Book testBook;
    private Category category;
    private Author author;

    @BeforeEach
    void setUp() {
        category = new Category("Computer Science", "Computing books");
        category.setId(1L);
        author = new Author("Robert C. Martin", "Uncle Bob");
        author.setId(1L);
        testBook = new Book("Clean Code", "9780132350884", category, author, "A Handbook of Agile Software Craftsmanship", 2008);
        testBook.setId(10L);
    }

    @Test
    void testGetBookById_Success() {
        when(bookRepository.findById(10L)).thenReturn(Optional.of(testBook));

        BookDto dto = bookService.getBookById(10L);

        assertNotNull(dto);
        assertEquals("Clean Code", dto.getTitle());
        assertEquals("9780132350884", dto.getIsbn());
        assertEquals("Computer Science", dto.getCategoryName());
        assertEquals("Robert C. Martin", dto.getAuthorName());
    }

    @Test
    void testCreateBook_Success() {
        BookDto newDto = new BookDto();
        newDto.setTitle("Clean Architecture");
        newDto.setIsbn("9780134494166");
        newDto.setCategoryId(1L);
        newDto.setAuthorId(1L);
        newDto.setPublicationYear(2017);

        when(bookRepository.existsByIsbn("9780134494166")).thenReturn(false);
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));
        when(authorRepository.findById(1L)).thenReturn(Optional.of(author));
        when(bookRepository.save(any(Book.class))).thenAnswer(i -> {
            Book b = i.getArgument(0);
            b.setId(11L);
            return b;
        });

        BookDto created = bookService.createBook(newDto, "admin");

        assertNotNull(created);
        assertEquals(11L, created.getId());
        assertEquals("Clean Architecture", created.getTitle());
        verify(auditLogService, times(1)).log(eq("CREATE_BOOK"), eq("Book"), eq(11L), eq("admin"), anyString());
    }
}
