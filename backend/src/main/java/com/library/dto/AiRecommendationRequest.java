package com.library.dto;

import java.util.List;

public class AiRecommendationRequest {
    private Long studentId;
    private List<String> preferredGenres;
    private String queryContext;
    private int topN = 5;

    public AiRecommendationRequest() {}

    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }

    public List<String> getPreferredGenres() { return preferredGenres; }
    public void setPreferredGenres(List<String> preferredGenres) { this.preferredGenres = preferredGenres; }

    public String getQueryContext() { return queryContext; }
    public void setQueryContext(String queryContext) { this.queryContext = queryContext; }

    public int getTopN() { return topN; }
    public void setTopN(int topN) { this.topN = topN; }
}
