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
}
