package com.library;

import com.library.dto.IssueRequestDto;
import com.library.entity.*;
import com.library.exception.LibraryOperationException;
import com.library.repository.*;
import com.library.service.AuditLogService;
import com.library.service.IssueService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class IssueServiceTest {

    @Mock
    private StudentRepository studentRepository;
    @Mock
    private BookCopyRepository bookCopyRepository;
    @Mock
    private BookRepository bookRepository;
    @Mock
    private IssueRecordRepository issueRecordRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private FineRepository fineRepository;
    @Mock
    private AuditLogService auditLogService;

    @InjectMocks
    private IssueService issueService;

    private Student student;
    private User librarian;
    private Book book;
    private BookCopy copy;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(issueService, "maxBorrowLimit", 3);
        ReflectionTestUtils.setField(issueService, "defaultBorrowDays", 14);

        User studentUser = new User("lavanya", "pass", "Lavanya Sonawane", "lavanya@example.com", Role.ROLE_STUDENT);
        student = new Student(studentUser, "146", "MCA", "First Semester");
        student.setId(1L);

        librarian = new User("librarian", "pass", "Chief Librarian", "librarian@example.com", Role.ROLE_LIBRARIAN);
        librarian.setId(2L);

        Category cat = new Category("AI & ML", "Artificial Intelligence");
        Author auth = new Author("Stuart Russell", "AI Pioneer");
        book = new Book("Artificial Intelligence: A Modern Approach", "9780136042594", cat, auth, "AI Bible", 2020);
        book.setId(5L);
        book.setAvailableCopies(2);

        copy = new BookCopy("BC-AI-001", book, "Aisle 3");
        copy.setId(101L);
    }

    @Test
    void testIssueBook_ExceedLimit_ThrowsException() {
        IssueRequestDto dto = new IssueRequestDto();
        dto.setStudentId(1L);
        dto.setCopyBarcode("BC-AI-001");

        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));
        when(userRepository.findByUsername("librarian")).thenReturn(Optional.of(librarian));
        when(issueRecordRepository.countByStudentIdAndStatus(1L, IssueRecord.IssueStatus.ACTIVE)).thenReturn(3L);

        LibraryOperationException ex = assertThrows(LibraryOperationException.class, () -> {
            issueService.issueBook(dto, "librarian");
        });

        assertTrue(ex.getMessage().contains("Borrow limit exceeded"));
    }

    @Test
    void testIssueBook_WithUnpaidFine_ThrowsException() {
        IssueRequestDto dto = new IssueRequestDto();
        dto.setStudentId(1L);
        dto.setCopyBarcode("BC-AI-001");

        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));
        when(userRepository.findByUsername("librarian")).thenReturn(Optional.of(librarian));
        when(issueRecordRepository.countByStudentIdAndStatus(1L, IssueRecord.IssueStatus.ACTIVE)).thenReturn(1L);
        when(fineRepository.getTotalUnpaidFineForStudent(1L)).thenReturn(new BigDecimal("10.00"));

        LibraryOperationException ex = assertThrows(LibraryOperationException.class, () -> {
            issueService.issueBook(dto, "librarian");
        });

        assertTrue(ex.getMessage().contains("unpaid overdue fines"));
    }

    @Test
    void testIssueBook_Success() {
        IssueRequestDto dto = new IssueRequestDto();
        dto.setStudentId(1L);
        dto.setCopyBarcode("BC-AI-001");

        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));
        when(userRepository.findByUsername("librarian")).thenReturn(Optional.of(librarian));
        when(issueRecordRepository.countByStudentIdAndStatus(1L, IssueRecord.IssueStatus.ACTIVE)).thenReturn(0L);
        when(fineRepository.getTotalUnpaidFineForStudent(1L)).thenReturn(BigDecimal.ZERO);
        when(bookCopyRepository.findByBarcode("BC-AI-001")).thenReturn(Optional.of(copy));
        when(issueRecordRepository.save(any(IssueRecord.class))).thenAnswer(i -> {
            IssueRecord r = i.getArgument(0);
            r.setId(500L);
            return r;
        });

        IssueRecord result = issueService.issueBook(dto, "librarian");

        assertNotNull(result);
        assertEquals(BookCopy.CopyStatus.ISSUED, copy.getStatus());
        assertEquals(1, book.getAvailableCopies());
        assertEquals(1, student.getActiveIssueCount());
        verify(issueRecordRepository, times(1)).save(any(IssueRecord.class));
    }
}
