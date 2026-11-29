package com.library.dto;

import java.util.List;
import java.util.Map;

public class ChatRequestDto {
    private Long studentId;
    private String query;
    private List<Map<String, String>> conversationHistory;

    public ChatRequestDto() {}

    public ChatRequestDto(String query) {
        this.query = query;
    }

    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }

    public String getQuery() { return query; }
    public void setQuery(String query) { this.query = query; }

    public List<Map<String, String>> getConversationHistory() { return conversationHistory; }
    public void setConversationHistory(List<Map<String, String>> conversationHistory) { this.conversationHistory = conversationHistory; }
}
