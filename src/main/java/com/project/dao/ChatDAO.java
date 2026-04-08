package com.project.dao;

import com.project.model.Chat;
import com.project.util.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ChatDAO {
    
    // Save chat to database
    public boolean saveChat(Chat chat) {
        String sql = "INSERT INTO chat_history (prompt, language, brute_force_code, optimized_code, explanation, complexity) VALUES (?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            pstmt.setString(1, chat.getPrompt());
            pstmt.setString(2, chat.getLanguage());
            pstmt.setString(3, chat.getBruteForceCode());
            pstmt.setString(4, chat.getOptimizedCode());
            pstmt.setString(5, chat.getExplanation());
            pstmt.setString(6, chat.getComplexity());
            
            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows > 0) {
                ResultSet generatedKeys = pstmt.getGeneratedKeys();
                if (generatedKeys.next()) {
                    chat.setId(generatedKeys.getInt(1));
                }
                return true;
            }
            return false;
            
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    // Get all chat history
    public List<Chat> getAllChats() {
        List<Chat> chats = new ArrayList<>();
        String sql = "SELECT * FROM chat_history ORDER BY created_at DESC";
        
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                Chat chat = new Chat();
                chat.setId(rs.getInt("id"));
                chat.setPrompt(rs.getString("prompt"));
                chat.setLanguage(rs.getString("language"));
                chat.setBruteForceCode(rs.getString("brute_force_code"));
                chat.setOptimizedCode(rs.getString("optimized_code"));
                chat.setExplanation(rs.getString("explanation"));
                chat.setComplexity(rs.getString("complexity"));
                chat.setTimestamp(rs.getTimestamp("created_at"));
                chats.add(chat);
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return chats;
    }
    
    // Get chat by ID
    public Chat getChatById(int id) {
        String sql = "SELECT * FROM chat_history WHERE id = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                Chat chat = new Chat();
                chat.setId(rs.getInt("id"));
                chat.setPrompt(rs.getString("prompt"));
                chat.setLanguage(rs.getString("language"));
                chat.setBruteForceCode(rs.getString("brute_force_code"));
                chat.setOptimizedCode(rs.getString("optimized_code"));
                chat.setExplanation(rs.getString("explanation"));
                chat.setComplexity(rs.getString("complexity"));
                chat.setTimestamp(rs.getTimestamp("created_at"));
                return chat;
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return null;
    }
}