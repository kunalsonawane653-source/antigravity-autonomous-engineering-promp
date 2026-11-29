package com.library.dto;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class ChatResponseDto {
    private String response;
    private String model;
    private List<String> suggestedActions = new ArrayList<>();
    private List<Map<String, Object>> recommendedBooks = new ArrayList<>();

    public ChatResponseDto() {}

    public ChatResponseDto(String response, String model) {
        this.response = response;
        this.model = model;
    }

    public String getResponse() { return response; }
    public void setResponse(String response) { this.response = response; }

    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }

    public List<String> getSuggestedActions() { return suggestedActions; }
    public void setSuggestedActions(List<String> suggestedActions) { this.suggestedActions = suggestedActions; }

    public List<Map<String, Object>> getRecommendedBooks() { return recommendedBooks; }
    public void setRecommendedBooks(List<Map<String, Object>> recommendedBooks) { this.recommendedBooks = recommendedBooks; }
}
