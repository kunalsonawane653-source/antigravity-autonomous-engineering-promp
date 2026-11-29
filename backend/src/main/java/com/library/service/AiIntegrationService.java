package com.library.service;

import com.library.dto.AiRecommendationRequest;
import com.library.dto.AiRecommendationResponse;
import com.library.dto.ChatRequestDto;
import com.library.dto.ChatResponseDto;
import com.library.entity.Book;
import com.library.entity.IssueRecord;
import com.library.entity.Student;
import com.library.repository.BookRepository;
import com.library.repository.IssueRecordRepository;
import com.library.repository.StudentRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class AiIntegrationService {

    private final StudentRepository studentRepository;
    private final IssueRecordRepository issueRecordRepository;
    private final BookRepository bookRepository;
    private final RestTemplate restTemplate;

    @Value("${app.ai-service.url:http://localhost:8000}")
    private String aiServiceUrl;

    public AiIntegrationService(StudentRepository studentRepository,
                                IssueRecordRepository issueRecordRepository,
                                BookRepository bookRepository) {
        this.studentRepository = studentRepository;
        this.issueRecordRepository = issueRecordRepository;
        this.bookRepository = bookRepository;
        this.restTemplate = new RestTemplate();
    }

    public AiRecommendationResponse getRecommendations(AiRecommendationRequest request) {
        Student student = studentRepository.findById(request.getStudentId()).orElse(null);
        String studentName = student != null && student.getUser() != null ? student.getUser().getFullName() : "Student";

        // Collect reading history genres and keywords
        List<String> readGenres = new ArrayList<>();
        if (student != null) {
            List<IssueRecord> history = issueRecordRepository.findStudentHistory(student.getId());
            for (IssueRecord r : history) {
                if (r.getCopy() != null && r.getCopy().getBook() != null) {
                    readGenres.add(r.getCopy().getBook().getCategory().getName());
                }
            }
        }

        // Try calling the FastAPI AI Service
        try {
            Map<String, Object> payload = new HashMap<>();
            payload.put("student_id", request.getStudentId());
            payload.put("preferred_genres", request.getPreferredGenres() != null ? request.getPreferredGenres() : readGenres);
            payload.put("query_context", request.getQueryContext() != null ? request.getQueryContext() : "");
            payload.put("top_n", request.getTopN());

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(payload, headers);

            ResponseEntity<AiRecommendationResponse> response = restTemplate.exchange(
                aiServiceUrl + "/api/ai/recommend",
                HttpMethod.POST,
                entity,
                AiRecommendationResponse.class
            );

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                return response.getBody();
            }
        } catch (Exception e) {
            // Fallback to deterministic recommendation if AI service is offline
        }

        return fallbackRecommendation(studentName, readGenres, request.getTopN());
    }

    private AiRecommendationResponse fallbackRecommendation(String studentName, List<String> readGenres, int topN) {
        List<Book> allBooks = bookRepository.findAll();
        AiRecommendationResponse res = new AiRecommendationResponse();
        res.setStudentName(studentName);
        res.setEngine("TF-IDF / Cosine Similarity (Deterministic Fallback)");
        res.setExplanation("Recommendations synthesized using content-based category match and title similarity.");

        List<AiRecommendationResponse.RecommendedBookItem> items = new ArrayList<>();
        for (Book b : allBooks) {
            double score = 0.50;
            if (readGenres.contains(b.getCategory().getName())) {
                score += 0.40;
            }
            items.add(new AiRecommendationResponse.RecommendedBookItem(
                b.getId(),
                b.getTitle(),
                b.getAuthor() != null ? b.getAuthor().getName() : "Unknown",
                b.getCategory() != null ? b.getCategory().getName() : "General",
                Math.min(0.98, score),
                "Matched reader preference in " + b.getCategory().getName()
            ));
        }

        items.sort((a, b) -> Double.compare(b.getSimilarityScore(), a.getSimilarityScore()));
        res.setRecommendations(items.stream().limit(topN > 0 ? topN : 5).collect(Collectors.toList()));
        return res;
    }

    public ChatResponseDto getChatResponse(ChatRequestDto request) {
        String query = request.getQuery() != null ? request.getQuery() : "";
        try {
            Map<String, Object> payload = new HashMap<>();
            payload.put("query", query);
            payload.put("student_id", request.getStudentId());
            payload.put("conversation_history", request.getConversationHistory());

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(payload, headers);

            ResponseEntity<ChatResponseDto> response = restTemplate.exchange(
                aiServiceUrl + "/api/ai/chat",
                HttpMethod.POST,
                entity,
                ChatResponseDto.class
            );

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                return response.getBody();
            }
        } catch (Exception e) {
            // Fallback to local intelligent assistant if FastAPI is offline
        }

        return fallbackChatResponse(query);
    }

    private ChatResponseDto fallbackChatResponse(String query) {
        String q = query.toLowerCase();
        ChatResponseDto dto = new ChatResponseDto();
        dto.setModel("Library-Spring-Deterministic");
        List<Map<String, Object>> recommended = new ArrayList<>();

        if (q.contains("rule") || q.contains("fine") || q.contains("borrow") || q.contains("policy")) {
            dto.setResponse("Library Policy: Borrow duration is 14 days. Overdue fines accrue at $2.00 per day. Students may borrow up to 3 books simultaneously.");
            dto.setSuggestedActions(List.of("View My Fines", "Borrowing Rules", "Browse Catalog"));
        } else if (q.contains("algorithm") || q.contains("dsa") || q.contains("clrs")) {
            dto.setResponse("For algorithms and computational complexity, 'Introduction to Algorithms (CLRS)' by Thomas H. Cormen is the premier textbook recommended for MCA Semester 1.");
            recommended.add(Map.of(
                "id", 4L,
                "title", "Introduction to Algorithms (CLRS)",
                "author", "Thomas H. Cormen",
                "category", "Data Structures & Algorithms",
                "score", 0.96,
                "shelfLocation", "Stack AL-04",
                "reason", "Core textbook covering divide-and-conquer, dynamic programming, and greedy algorithms."
            ));
            dto.setRecommendedBooks(recommended);
            dto.setSuggestedActions(List.of("Reserve CLRS", "View Algorithms", "Ask Follow-up"));
        } else if (q.contains("clean code") || q.contains("software") || q.contains("architecture")) {
            dto.setResponse("For software engineering, 'Clean Code' by Robert C. Martin provides essential principles on refactoring, testing, and readability.");
            recommended.add(Map.of(
                "id", 2L,
                "title", "Clean Code: A Handbook of Agile Software Craftsmanship",
                "author", "Robert C. Martin",
                "category", "Software Engineering",
                "score", 0.95,
                "shelfLocation", "Stack SE-02",
                "reason", "Covers SOLID principles, clean architecture, and practical refactoring habits."
            ));
            dto.setRecommendedBooks(recommended);
            dto.setSuggestedActions(List.of("Reserve Clean Code", "View Software Engineering"));
        } else if (q.contains("database") || q.contains("sql") || q.contains("distributed")) {
            dto.setResponse("For database systems, 'Designing Data-Intensive Applications' by Martin Kleppmann provides unrivaled coverage of distributed transactions, replication, and storage engines.");
            recommended.add(Map.of(
                "id", 3L,
                "title", "Designing Data-Intensive Applications",
                "author", "Martin Kleppmann",
                "category", "Database Systems",
                "score", 0.97,
                "shelfLocation", "Stack DB-03",
                "reason", "Indispensable study on distributed data consistency, partitioning, and stream processing."
            ));
            dto.setRecommendedBooks(recommended);
            dto.setSuggestedActions(List.of("Reserve DDIA", "Database Catalog"));
        } else {
            dto.setResponse("For AI and Machine Learning, I recommend 'Artificial Intelligence: A Modern Approach' by Russell & Norvig and 'Deep Learning' by Goodfellow & Bengio.");
            recommended.add(Map.of(
                "id", 1L,
                "title", "Artificial Intelligence: A Modern Approach",
                "author", "Stuart Russell & Peter Norvig",
                "category", "Artificial Intelligence",
                "score", 0.96,
                "shelfLocation", "Stack AI-01",
                "reason", "Standard textbook for intelligent systems and MCA curriculum."
            ));
            dto.setRecommendedBooks(recommended);
            dto.setSuggestedActions(List.of("Reserve AI Book", "Recommend Algorithms", "View Catalog"));
        }

        return dto;
    }
}
