package com.examseating.dao;

import com.examseating.model.ExamHall;
import com.examseating.util.DatabaseUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ExamHallDAO {
    
    public List<ExamHall> getAllExamHalls() throws SQLException {
        List<ExamHall> halls = new ArrayList<>();
        String sql = "SELECT * FROM exam_halls ORDER BY hall_name";
        
        try (Connection conn = DatabaseUtil.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                halls.add(mapResultSetToExamHall(rs));
            }
        }
        return halls;
    }
    
    public ExamHall getExamHallById(int id) throws SQLException {
        String sql = "SELECT * FROM exam_halls WHERE id = ?";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToExamHall(rs);
                }
            }
        }
        return null;
    }
    
    public List<ExamHall> getExamHallsByExam(int examId) throws SQLException {
        List<ExamHall> halls = new ArrayList<>();
        String sql = "SELECT eh.* FROM exam_halls eh " +
                    "INNER JOIN exam_hall_assignments eha ON eh.id = eha.hall_id " +
                    "WHERE eha.exam_id = ? ORDER BY eh.hall_name";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, examId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    halls.add(mapResultSetToExamHall(rs));
                }
            }
        }
        return halls;
    }
    
    public boolean addExamHall(ExamHall hall) throws SQLException {
        String sql = "INSERT INTO exam_halls (hall_name, capacity, building, floor) VALUES (?, ?, ?, ?)";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, hall.getHallName());
            stmt.setInt(2, hall.getCapacity());
            stmt.setString(3, hall.getBuilding());
            stmt.setInt(4, hall.getFloor());
            
            return stmt.executeUpdate() > 0;
        }
    }
    
    public boolean updateExamHall(ExamHall hall) throws SQLException {
        String sql = "UPDATE exam_halls SET hall_name = ?, capacity = ?, building = ?, floor = ? WHERE id = ?";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, hall.getHallName());
            stmt.setInt(2, hall.getCapacity());
            stmt.setString(3, hall.getBuilding());
            stmt.setInt(4, hall.getFloor());
            stmt.setInt(5, hall.getId());
            
            return stmt.executeUpdate() > 0;
        }
    }
    
    public boolean deleteExamHall(int id) throws SQLException {
        String sql = "DELETE FROM exam_halls WHERE id = ?";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        }
    }
    
    public boolean assignHallToExam(int examId, int hallId) throws SQLException {
        String sql = "INSERT INTO exam_hall_assignments (exam_id, hall_id) VALUES (?, ?)";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, examId);
            stmt.setInt(2, hallId);
            
            return stmt.executeUpdate() > 0;
        }
    }
    
    public boolean removeHallFromExam(int examId, int hallId) throws SQLException {
        String sql = "DELETE FROM exam_hall_assignments WHERE exam_id = ? AND hall_id = ?";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, examId);
            stmt.setInt(2, hallId);
            
            return stmt.executeUpdate() > 0;
        }
    }
    
    public int getTotalCapacity() throws SQLException {
        String sql = "SELECT SUM(capacity) FROM exam_halls";
        
        try (Connection conn = DatabaseUtil.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            if (rs.next()) {
                return rs.getInt(1);
            }
        }
        return 0;
    }
    
    private ExamHall mapResultSetToExamHall(ResultSet rs) throws SQLException {
        ExamHall hall = new ExamHall();
        hall.setId(rs.getInt("id"));
        hall.setHallName(rs.getString("hall_name"));
        hall.setCapacity(rs.getInt("capacity"));
        hall.setBuilding(rs.getString("building"));
        hall.setFloor(rs.getInt("floor"));
        hall.setCreatedAt(rs.getTimestamp("created_at"));
        return hall;
    }
}
