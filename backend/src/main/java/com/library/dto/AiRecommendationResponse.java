package com.library.dto;

import java.util.List;

public class AiRecommendationResponse {
    private String studentName;
    private String engine; // "TF-IDF / Cosine Similarity"
    private List<RecommendedBookItem> recommendations;
    private String explanation;

    public static class RecommendedBookItem {
        private Long bookId;
        private String title;
        private String author;
        private String category;
        private double similarityScore;
        private String reason;

        public RecommendedBookItem() {}
        public RecommendedBookItem(Long bookId, String title, String author, String category, double similarityScore, String reason) {
            this.bookId = bookId;
            this.title = title;
            this.author = author;
            this.category = category;
            this.similarityScore = similarityScore;
            this.reason = reason;
        }

        public Long getBookId() { return bookId; }
        public void setBookId(Long bookId) { this.bookId = bookId; }

        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }

        public String getAuthor() { return author; }
        public void setAuthor(String author) { this.author = author; }

        public String getCategory() { return category; }
        public void setCategory(String category) { this.category = category; }

        public double getSimilarityScore() { return similarityScore; }
        public void setSimilarityScore(double similarityScore) { this.similarityScore = similarityScore; }

        public String getReason() { return reason; }
        public void setReason(String reason) { this.reason = reason; }
    }

    public AiRecommendationResponse() {}

    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }

    public String getEngine() { return engine; }
    public void setEngine(String engine) { this.engine = engine; }

    public List<RecommendedBookItem> getRecommendations() { return recommendations; }
    public void setRecommendations(List<RecommendedBookItem> recommendations) { this.recommendations = recommendations; }

    public String getExplanation() { return explanation; }
    public void setExplanation(String explanation) { this.explanation = explanation; }
}
