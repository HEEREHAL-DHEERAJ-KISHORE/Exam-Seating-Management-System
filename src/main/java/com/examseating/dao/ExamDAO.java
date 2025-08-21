package com.examseating.dao;

import com.examseating.model.Exam;
import com.examseating.util.DatabaseUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ExamDAO {
    
    public List<Exam> getAllExams() throws SQLException {
        List<Exam> exams = new ArrayList<>();
        String sql = "SELECT e.*, t.name as created_by_name FROM exams e " +
                    "LEFT JOIN teachers t ON e.created_by = t.id " +
                    "ORDER BY e.exam_date DESC, e.start_time";
        
        try (Connection conn = DatabaseUtil.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                exams.add(mapResultSetToExam(rs));
            }
        }
        return exams;
    }
    
    public Exam getExamById(int id) throws SQLException {
        String sql = "SELECT e.*, t.name as created_by_name FROM exams e " +
                    "LEFT JOIN teachers t ON e.created_by = t.id " +
                    "WHERE e.id = ?";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToExam(rs);
                }
            }
        }
        return null;
    }
    
    public List<Exam> getExamsByTeacher(int teacherId) throws SQLException {
        List<Exam> exams = new ArrayList<>();
        String sql = "SELECT e.*, t.name as created_by_name FROM exams e " +
                    "LEFT JOIN teachers t ON e.created_by = t.id " +
                    "WHERE e.created_by = ? ORDER BY e.exam_date DESC";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, teacherId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    exams.add(mapResultSetToExam(rs));
                }
            }
        }
        return exams;
    }
    
    public List<Exam> getUpcomingExams() throws SQLException {
        List<Exam> exams = new ArrayList<>();
        String sql = "SELECT e.*, t.name as created_by_name FROM exams e " +
                    "LEFT JOIN teachers t ON e.created_by = t.id " +
                    "WHERE e.exam_date >= CURDATE() " +
                    "ORDER BY e.exam_date ASC, e.start_time ASC";
        
        try (Connection conn = DatabaseUtil.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                exams.add(mapResultSetToExam(rs));
            }
        }
        return exams;
    }
    
    public boolean addExam(Exam exam) throws SQLException {
        String sql = "INSERT INTO exams (subject, exam_date, start_time, end_time, duration, total_marks, created_by) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, exam.getSubject());
            stmt.setDate(2, exam.getExamDate());
            stmt.setTime(3, exam.getStartTime());
            stmt.setTime(4, exam.getEndTime());
            stmt.setInt(5, exam.getDuration());
            stmt.setInt(6, exam.getTotalMarks());
            stmt.setInt(7, exam.getCreatedBy());
            
            return stmt.executeUpdate() > 0;
        }
    }
    
    public boolean updateExam(Exam exam) throws SQLException {
        String sql = "UPDATE exams SET subject = ?, exam_date = ?, start_time = ?, end_time = ?, " +
                    "duration = ?, total_marks = ? WHERE id = ?";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, exam.getSubject());
            stmt.setDate(2, exam.getExamDate());
            stmt.setTime(3, exam.getStartTime());
            stmt.setTime(4, exam.getEndTime());
            stmt.setInt(5, exam.getDuration());
            stmt.setInt(6, exam.getTotalMarks());
            stmt.setInt(7, exam.getId());
            
            return stmt.executeUpdate() > 0;
        }
    }
    
    public boolean deleteExam(int id) throws SQLException {
        String sql = "DELETE FROM exams WHERE id = ?";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        }
    }
    
    public List<Exam> searchExams(String searchTerm) throws SQLException {
        List<Exam> exams = new ArrayList<>();
        String sql = "SELECT e.*, t.name as created_by_name FROM exams e " +
                    "LEFT JOIN teachers t ON e.created_by = t.id " +
                    "WHERE e.subject LIKE ? OR t.name LIKE ? " +
                    "ORDER BY e.exam_date DESC";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            String searchPattern = "%" + searchTerm + "%";
            stmt.setString(1, searchPattern);
            stmt.setString(2, searchPattern);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    exams.add(mapResultSetToExam(rs));
                }
            }
        }
        return exams;
    }
    
    private Exam mapResultSetToExam(ResultSet rs) throws SQLException {
        Exam exam = new Exam();
        exam.setId(rs.getInt("id"));
        exam.setSubject(rs.getString("subject"));
        exam.setExamDate(rs.getDate("exam_date"));
        exam.setStartTime(rs.getTime("start_time"));
        exam.setEndTime(rs.getTime("end_time"));
        exam.setDuration(rs.getInt("duration"));
        exam.setTotalMarks(rs.getInt("total_marks"));
        exam.setCreatedBy(rs.getInt("created_by"));
        exam.setCreatedByName(rs.getString("created_by_name"));
        
        // Convert to string format for display
        if (exam.getExamDate() != null) {
            exam.setExamDateStr(exam.getExamDate().toString());
        }
        if (exam.getStartTime() != null) {
            exam.setStartTimeStr(exam.getStartTime().toString());
        }
        if (exam.getEndTime() != null) {
            exam.setEndTimeStr(exam.getEndTime().toString());
        }
        
        return exam;
    }
}
