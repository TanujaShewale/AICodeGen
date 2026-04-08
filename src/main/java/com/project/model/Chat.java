package com.project.model;


import java.sql.Timestamp;

public class Chat {
    private int id;
    private String prompt;
    private String language;
    private String bruteForceCode;
    private String optimizedCode;
    private String explanation;
    private String complexity;
    private Timestamp timestamp;
    
    // Constructors
    public Chat() {}
    
    public Chat(int id, String prompt, String language, String bruteForceCode, 
                String optimizedCode, String explanation, String complexity, Timestamp timestamp) {
        this.id = id;
        this.prompt = prompt;
        this.language = language;
        this.bruteForceCode = bruteForceCode;
        this.optimizedCode = optimizedCode;
        this.explanation = explanation;
        this.complexity = complexity;
        this.timestamp = timestamp;
    }
    
    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    
    public String getPrompt() { return prompt; }
    public void setPrompt(String prompt) { this.prompt = prompt; }
    
    public String getLanguage() { return language; }
    public void setLanguage(String language) { this.language = language; }
    
    public String getBruteForceCode() { return bruteForceCode; }
    public void setBruteForceCode(String bruteForceCode) { this.bruteForceCode = bruteForceCode; }
    
    public String getOptimizedCode() { return optimizedCode; }
    public void setOptimizedCode(String optimizedCode) { this.optimizedCode = optimizedCode; }
    
    public String getExplanation() { return explanation; }
    public void setExplanation(String explanation) { this.explanation = explanation; }
    
    public String getComplexity() { return complexity; }
    public void setComplexity(String complexity) { this.complexity = complexity; }
    
    public Timestamp getTimestamp() { return timestamp; }
    public void setTimestamp(Timestamp timestamp) { this.timestamp = timestamp; }
}