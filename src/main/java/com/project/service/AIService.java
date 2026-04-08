package com.project.service;

import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;

public class AIService {
    // Replace with your actual API key
    private static final String API_KEY = "your-api-key-here";//****
    private static final String API_URL = "https://api.openai.com/v1/chat/completions";
    
    public JSONObject generateCode(String prompt, String language) {
        try {
            String systemPrompt = "You are an expert programmer. Generate code solutions for the given problem in " + language + ". " +
                                 "Format your response as a JSON object with the following structure: " +
                                 "{\"brute_force\": \"code here\", \"optimized\": \"code here\", " +
                                 "\"explanation\": \"explanation here\", \"complexity\": \"complexity analysis here\"}";
            
            String userPrompt = "Problem: " + prompt + "\nLanguage: " + language;
            
            JSONObject requestBody = new JSONObject();
            requestBody.put("model", "gpt-3.5-turbo");
            requestBody.put("messages", new org.json.JSONArray()
                .put(new JSONObject().put("role", "system").put("content", systemPrompt))
                .put(new JSONObject().put("role", "user").put("content", userPrompt)));
            requestBody.put("temperature", 0.7);
            
            URL url = new URL(API_URL);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setRequestProperty("Authorization", "Bearer " + API_KEY);
            conn.setDoOutput(true);
            
            try (OutputStream os = conn.getOutputStream()) {
                byte[] input = requestBody.toString().getBytes("utf-8");
                os.write(input, 0, input.length);
            }
            
            int responseCode = conn.getResponseCode();
            if (responseCode == HttpURLConnection.HTTP_OK) {
                BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream(), "utf-8"));
                StringBuilder response = new StringBuilder();
                String responseLine;
                while ((responseLine = br.readLine()) != null) {
                    response.append(responseLine.trim());
                }
                
                JSONObject jsonResponse = new JSONObject(response.toString());
                String content = jsonResponse.getJSONArray("choices")
                    .getJSONObject(0)
                    .getJSONObject("message")
                    .getString("content");
                
                // Parse the AI response to extract the JSON
                return parseAIResponse(content);
            } else {
                JSONObject errorResponse = new JSONObject();
                errorResponse.put("error", "API request failed with code: " + responseCode);
                return errorResponse;
            }
            
        } catch (Exception e) {
            e.printStackTrace();
            JSONObject errorResponse = new JSONObject();
            errorResponse.put("error", "Error calling AI API: " + e.getMessage());
            return errorResponse;
        }
    }
    
    private JSONObject parseAIResponse(String content) {
        try {
            // Try to extract JSON from the response
            int start = content.indexOf("{");
            int end = content.lastIndexOf("}") + 1;
            if (start != -1 && end != -1) {
                String jsonStr = content.substring(start, end);
                return new JSONObject(jsonStr);
            }
            
            // If no JSON found, create a structured response
            JSONObject result = new JSONObject();
            result.put("brute_force", "// Brute force solution not available");
            result.put("optimized", "// Optimized solution not available");
            result.put("explanation", content);
            result.put("complexity", "Time: O(n), Space: O(n)");
            return result;
            
        } catch (Exception e) {
            JSONObject errorResponse = new JSONObject();
            errorResponse.put("error", "Failed to parse AI response");
            return errorResponse;
        }
    }
}
