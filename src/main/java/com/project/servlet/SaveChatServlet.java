package com.project.servlet;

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


public class SaveChatServlet extends HttpServlet {
    private ChatDAO chatDAO;
    
    @Override
    public void init() throws ServletException {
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
            
            Chat chat = new Chat();
            chat.setPrompt(requestBody.getString("prompt"));
            chat.setLanguage(requestBody.getString("language"));
            chat.setBruteForceCode(requestBody.optString("brute_force", ""));
            chat.setOptimizedCode(requestBody.optString("optimized", ""));
            chat.setExplanation(requestBody.optString("explanation", ""));
            chat.setComplexity(requestBody.optString("complexity", ""));
            
            boolean saved = chatDAO.saveChat(chat);
            
            JSONObject responseBody = new JSONObject();
            if (saved) {
                responseBody.put("success", true);
                responseBody.put("id", chat.getId());
                responseBody.put("message", "Chat saved successfully");
            } else {
                responseBody.put("success", false);
                responseBody.put("message", "Failed to save chat");
            }
            
            out.print(responseBody.toString());
            
        } catch (Exception e) {
            e.printStackTrace();
            JSONObject errorResponse = new JSONObject();
            errorResponse.put("error", "Failed to save chat: " + e.getMessage());
            out.print(errorResponse.toString());
        }
        
        out.flush();
    }
}
