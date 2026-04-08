package com.project.servlet;

import com.project.service.AIService;
import com.project.dao.ChatDAO;
import com.project.model.Chat;
import org.json.JSONObject;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;


public class CodeGeneratorServlet extends HttpServlet {
    private AIService aiService;
    private ChatDAO chatDAO;
    
    @Override
    public void init() throws ServletException {
        aiService = new AIService();
        chatDAO = new ChatDAO();
    }
    
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();
        
        try {
            // Read request body
            StringBuilder sb = new StringBuilder();
            BufferedReader reader = request.getReader();
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }
            
            JSONObject requestBody = new JSONObject(sb.toString());
            String prompt = requestBody.getString("prompt");
            String language = requestBody.getString("language");
            
            // Validate input
            if (prompt == null || prompt.trim().isEmpty()) {
                JSONObject errorResponse = new JSONObject();
                errorResponse.put("error", "Prompt cannot be empty");
                out.print(errorResponse.toString());
                return;
            }
            
            // Call AI service
            JSONObject aiResponse = aiService.generateCode(prompt, language);
            
            if (aiResponse.has("error")) {
                out.print(aiResponse.toString());
                return;
            }
            
            // Save to database
            Chat chat = new Chat();
            chat.setPrompt(prompt);
            chat.setLanguage(language);
            chat.setBruteForceCode(aiResponse.optString("brute_force", "// Not available"));
            chat.setOptimizedCode(aiResponse.optString("optimized", "// Not available"));
            chat.setExplanation(aiResponse.optString("explanation", "Explanation not available"));
            chat.setComplexity(aiResponse.optString("complexity", "Complexity analysis not available"));
            
            boolean saved = chatDAO.saveChat(chat);
            
            // Prepare response
            JSONObject responseBody = new JSONObject();
            responseBody.put("id", chat.getId());
            responseBody.put("prompt", prompt);
            responseBody.put("language", language);
            responseBody.put("brute_force", chat.getBruteForceCode());
            responseBody.put("optimized", chat.getOptimizedCode());
            responseBody.put("explanation", chat.getExplanation());
            responseBody.put("complexity", chat.getComplexity());
            responseBody.put("saved", saved);
            
            out.print(responseBody.toString());
            
        } catch (Exception e) {
            e.printStackTrace();
            JSONObject errorResponse = new JSONObject();
            errorResponse.put("error", "Server error: " + e.getMessage());
            out.print(errorResponse.toString());
        }
        
        out.flush();
    }
}