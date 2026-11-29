package com.library;

import com.library.dto.AiRecommendationRequest;
import com.library.dto.AiRecommendationResponse;
import com.library.dto.ChatRequestDto;
import com.library.dto.ChatResponseDto;
import com.library.entity.Author;
import com.library.entity.Book;
import com.library.entity.Category;
import com.library.repository.BookRepository;
import com.library.repository.IssueRecordRepository;
import com.library.repository.StudentRepository;
import com.library.service.AiIntegrationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class AiIntegrationServiceTest {

    @Mock
    private StudentRepository studentRepository;
    @Mock
    private IssueRecordRepository issueRecordRepository;
    @Mock
    private BookRepository bookRepository;

    @InjectMocks
    private AiIntegrationService aiIntegrationService;

    private Book book;

    @BeforeEach
    void setUp() {
        Category cat = new Category("Artificial Intelligence", "AI concepts");
        Author author = new Author("Stuart Russell", "AI expert");
        book = new Book("Artificial Intelligence: A Modern Approach", "9780136042594", cat, author, "Standard text", 2020);
        book.setId(1L);
    }

    @Test
    void testChatResponse_AlgorithmRecommendation() {
        ChatRequestDto req = new ChatRequestDto("Recommend me an algorithm book for exams");
        ChatResponseDto res = aiIntegrationService.getChatResponse(req);

        assertNotNull(res);
        assertNotNull(res.getResponse());
        assertTrue(res.getResponse().contains("Introduction to Algorithms") || res.getResponse().contains("CLRS"));
        assertNotNull(res.getRecommendedBooks());
        assertFalse(res.getRecommendedBooks().isEmpty());
    }

    @Test
    void testChatResponse_CleanCodeRecommendation() {
        ChatRequestDto req = new ChatRequestDto("Recommend clean code and software design");
        ChatResponseDto res = aiIntegrationService.getChatResponse(req);

        assertNotNull(res);
        assertTrue(res.getResponse().contains("Clean Code"));
        assertEquals(1, res.getRecommendedBooks().size());
        assertEquals("Software Engineering", res.getRecommendedBooks().get(0).get("category"));
    }

    @Test
    void testChatResponse_RulesAndPolicies() {
        ChatRequestDto req = new ChatRequestDto("What are the borrowing rules and overdue fines?");
        ChatResponseDto res = aiIntegrationService.getChatResponse(req);

        assertNotNull(res);
        assertTrue(res.getResponse().contains("14 days"));
        assertTrue(res.getResponse().contains("$2.00"));
    }

    @Test
    void testFallbackRecommendations() {
        when(bookRepository.findAll()).thenReturn(List.of(book));

        AiRecommendationRequest req = new AiRecommendationRequest();
        req.setStudentId(999L);
        req.setPreferredGenres(List.of("Artificial Intelligence"));
        req.setTopN(5);

        AiRecommendationResponse res = aiIntegrationService.getRecommendations(req);

        assertNotNull(res);
        assertNotNull(res.getRecommendations());
        assertFalse(res.getRecommendations().isEmpty());
        assertEquals("Artificial Intelligence: A Modern Approach", res.getRecommendations().get(0).getTitle());
    }
}
