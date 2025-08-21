package com.examseating.dao;

import com.examseating.model.SeatingArrangement;
import com.examseating.util.DatabaseUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SeatingDAO {
    
    public List<SeatingArrangement> getSeatingByExam(int examId) throws SQLException {
        List<SeatingArrangement> arrangements = new ArrayList<>();
        String sql = "SELECT sa.*, s.name as student_name, s.roll_no as student_roll_no, " +
                    "e.subject as exam_subject, eh.hall_name, eh.building " +
                    "FROM seating_arrangements sa " +
                    "LEFT JOIN students s ON sa.student_id = s.id " +
                    "LEFT JOIN exams e ON sa.exam_id = e.id " +
                    "LEFT JOIN exam_halls eh ON sa.hall_id = eh.id " +
                    "WHERE sa.exam_id = ? ORDER BY sa.hall_id, sa.seat_number";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, examId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    arrangements.add(mapResultSetToSeatingArrangement(rs));
                }
            }
        }
        return arrangements;
    }
    
    public List<SeatingArrangement> getSeatingByStudent(int studentId) throws SQLException {
        List<SeatingArrangement> arrangements = new ArrayList<>();
        String sql = "SELECT sa.*, s.name as student_name, s.roll_no as student_roll_no, " +
                    "e.subject as exam_subject, eh.hall_name, eh.building " +
                    "FROM seating_arrangements sa " +
                    "LEFT JOIN students s ON sa.student_id = s.id " +
                    "LEFT JOIN exams e ON sa.exam_id = e.id " +
                    "LEFT JOIN exam_halls eh ON sa.hall_id = eh.id " +
                    "WHERE sa.student_id = ? ORDER BY e.exam_date ASC";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, studentId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    arrangements.add(mapResultSetToSeatingArrangement(rs));
                }
            }
        }
        return arrangements;
    }
    
    public SeatingArrangement getSeatingByStudentAndExam(int studentId, int examId) throws SQLException {
        String sql = "SELECT sa.*, s.name as student_name, s.roll_no as student_roll_no, " +
                    "e.subject as exam_subject, eh.hall_name, eh.building " +
                    "FROM seating_arrangements sa " +
                    "LEFT JOIN students s ON sa.student_id = s.id " +
                    "LEFT JOIN exams e ON sa.exam_id = e.id " +
                    "LEFT JOIN exam_halls eh ON sa.hall_id = eh.id " +
                    "WHERE sa.student_id = ? AND sa.exam_id = ?";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, studentId);
            stmt.setInt(2, examId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToSeatingArrangement(rs);
                }
            }
        }
        return null;
    }
    
    public boolean addSeatingArrangement(SeatingArrangement arrangement) throws SQLException {
        String sql = "INSERT INTO seating_arrangements (exam_id, student_id, hall_id, seat_number, seat_row, seat_column) " +
                    "VALUES (?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, arrangement.getExamId());
            stmt.setInt(2, arrangement.getStudentId());
            stmt.setInt(3, arrangement.getHallId());
            stmt.setInt(4, arrangement.getSeatNumber());
            stmt.setInt(5, arrangement.getSeatRow());
            stmt.setInt(6, arrangement.getSeatColumn());
            
            return stmt.executeUpdate() > 0;
        }
    }
    
    public boolean addSeatingArrangements(List<SeatingArrangement> arrangements) throws SQLException {
        String sql = "INSERT INTO seating_arrangements (exam_id, student_id, hall_id, seat_number, seat_row, seat_column) " +
                    "VALUES (?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            conn.setAutoCommit(false);
            
            try {
                for (SeatingArrangement arrangement : arrangements) {
                    stmt.setInt(1, arrangement.getExamId());
                    stmt.setInt(2, arrangement.getStudentId());
                    stmt.setInt(3, arrangement.getHallId());
                    stmt.setInt(4, arrangement.getSeatNumber());
                    stmt.setInt(5, arrangement.getSeatRow());
                    stmt.setInt(6, arrangement.getSeatColumn());
                    
                    stmt.addBatch();
                }
                
                int[] results = stmt.executeBatch();
                conn.commit();
                
                // Check if all insertions were successful
                for (int result : results) {
                    if (result <= 0) {
                        return false;
                    }
                }
                return true;
                
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }
    
    public boolean deleteSeatingByExam(int examId) throws SQLException {
        String sql = "DELETE FROM seating_arrangements WHERE exam_id = ?";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, examId);
            return stmt.executeUpdate() > 0;
        }
    }
    
    public boolean deleteSeatingByStudent(int studentId) throws SQLException {
        String sql = "DELETE FROM seating_arrangements WHERE student_id = ?";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, studentId);
            return stmt.executeUpdate() > 0;
        }
    }
    
    public boolean isSeatOccupied(int examId, int hallId, int seatNumber) throws SQLException {
        String sql = "SELECT COUNT(*) FROM seating_arrangements WHERE exam_id = ? AND hall_id = ? AND seat_number = ?";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, examId);
            stmt.setInt(2, hallId);
            stmt.setInt(3, seatNumber);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }
    
    public boolean isStudentAssigned(int examId, int studentId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM seating_arrangements WHERE exam_id = ? AND student_id = ?";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, examId);
            stmt.setInt(2, studentId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }
    
    private SeatingArrangement mapResultSetToSeatingArrangement(ResultSet rs) throws SQLException {
        SeatingArrangement arrangement = new SeatingArrangement();
        arrangement.setId(rs.getInt("id"));
        arrangement.setExamId(rs.getInt("exam_id"));
        arrangement.setStudentId(rs.getInt("student_id"));
        arrangement.setHallId(rs.getInt("hall_id"));
        arrangement.setSeatNumber(rs.getInt("seat_number"));
        arrangement.setSeatRow(rs.getInt("seat_row"));
        arrangement.setSeatColumn(rs.getInt("seat_column"));
        arrangement.setCreatedAt(rs.getTimestamp("created_at"));
        
        // Additional display fields
        arrangement.setStudentName(rs.getString("student_name"));
        arrangement.setStudentRollNo(rs.getString("student_roll_no"));
        arrangement.setExamSubject(rs.getString("exam_subject"));
        arrangement.setHallName(rs.getString("hall_name"));
        arrangement.setBuilding(rs.getString("building"));
        
        return arrangement;
    }
}
