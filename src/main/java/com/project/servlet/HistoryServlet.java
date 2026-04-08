package com.project.servlet;

import com.project.dao.ChatDAO;
import com.project.model.Chat;
import org.json.JSONArray;
import org.json.JSONObject;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;


public class HistoryServlet extends HttpServlet {
    private ChatDAO chatDAO;
    
    @Override
    public void init() throws ServletException {
        chatDAO = new ChatDAO();
    }
    
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();
        
        try {
            List<Chat> chats = chatDAO.getAllChats();
            JSONArray historyArray = new JSONArray();
            
            for (Chat chat : chats) {
                JSONObject chatObj = new JSONObject();
                chatObj.put("id", chat.getId());
                chatObj.put("prompt", chat.getPrompt());
                chatObj.put("language", chat.getLanguage());
                chatObj.put("timestamp", chat.getTimestamp().toString());
                historyArray.put(chatObj);
            }
            
            JSONObject responseBody = new JSONObject();
            responseBody.put("history", historyArray);
            out.print(responseBody.toString());
            
        } catch (Exception e) {
            e.printStackTrace();
            JSONObject errorResponse = new JSONObject();
            errorResponse.put("error", "Failed to fetch history: " + e.getMessage());
            out.print(errorResponse.toString());
        }
        
        out.flush();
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
            int chatId = requestBody.getInt("id");
            
            Chat chat = chatDAO.getChatById(chatId);
            
            if (chat != null) {
                JSONObject responseBody = new JSONObject();
                responseBody.put("id", chat.getId());
                responseBody.put("prompt", chat.getPrompt());
                responseBody.put("language", chat.getLanguage());
                responseBody.put("brute_force", chat.getBruteForceCode());
                responseBody.put("optimized", chat.getOptimizedCode());
                responseBody.put("explanation", chat.getExplanation());
                responseBody.put("complexity", chat.getComplexity());
                responseBody.put("timestamp", chat.getTimestamp().toString());
                out.print(responseBody.toString());
            } else {
                JSONObject errorResponse = new JSONObject();
                errorResponse.put("error", "Chat not found");
                out.print(errorResponse.toString());
            }
            
        } catch (Exception e) {
            e.printStackTrace();
            JSONObject errorResponse = new JSONObject();
            errorResponse.put("error", "Failed to load chat: " + e.getMessage());
            out.print(errorResponse.toString());
        }
        
        out.flush();
    }
}