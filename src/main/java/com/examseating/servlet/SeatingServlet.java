package com.examseating.servlet;

import com.examseating.dao.SeatingDAO;
import com.examseating.dao.StudentDAO;
import com.examseating.dao.ExamDAO;
import com.examseating.dao.ExamHallDAO;
import com.examseating.model.SeatingArrangement;
import com.examseating.model.Student;
import com.examseating.model.Exam;
import com.examseating.model.ExamHall;
import com.examseating.util.SeatingAlgorithm;
import com.google.gson.Gson;
import com.google.gson.JsonObject;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

@WebServlet("/seating/*")
public class SeatingServlet extends HttpServlet {
    private SeatingDAO seatingDAO;
    private StudentDAO studentDAO;
    private ExamDAO examDAO;
    private ExamHallDAO examHallDAO;
    private Gson gson;
    
    @Override
    public void init() throws ServletException {
        seatingDAO = new SeatingDAO();
        studentDAO = new StudentDAO();
        examDAO = new ExamDAO();
        examHallDAO = new ExamHallDAO();
        gson = new Gson();
    }
    
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        // Check if user is logged in and is a teacher
        HttpSession session = request.getSession(false);
        if (session == null || !"teacher".equals(session.getAttribute("userType"))) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }
        
        String pathInfo = request.getPathInfo();
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        
        try {
            if ("/exam".equals(pathInfo)) {
                getSeatingByExam(request, response);
            } else if ("/student".equals(pathInfo)) {
                getSeatingByStudent(request, response);
            } else if ("/validate".equals(pathInfo)) {
                validateSeating(request, response);
            } else {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
            }
        } catch (Exception e) {
            JsonObject errorResponse = new JsonObject();
            errorResponse.addProperty("success", false);
            errorResponse.addProperty("message", "Server error: " + e.getMessage());
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().write(gson.toJson(errorResponse));
        }
    }
    
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        // Check if user is logged in and is a teacher
        HttpSession session = request.getSession(false);
        if (session == null || !"teacher".equals(session.getAttribute("userType"))) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }
        
        String pathInfo = request.getPathInfo();
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        
        try {
            if ("/generate".equals(pathInfo)) {
                generateSeatingArrangements(request, response);
            } else if ("/regenerate".equals(pathInfo)) {
                regenerateSeatingArrangements(request, response);
            } else if ("/delete".equals(pathInfo)) {
                deleteSeatingArrangements(request, response);
            } else if ("/export".equals(pathInfo)) {
                exportSeatingPlan(request, response);
            } else {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
            }
        } catch (Exception e) {
            JsonObject errorResponse = new JsonObject();
            errorResponse.addProperty("success", false);
            errorResponse.addProperty("message", "Server error: " + e.getMessage());
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().write(gson.toJson(errorResponse));
        }
    }
    
    private void getSeatingByExam(HttpServletRequest request, HttpServletResponse response) 
            throws IOException, SQLException {
        
        String examIdStr = request.getParameter("examId");
        if (examIdStr == null) {
            JsonObject jsonResponse = new JsonObject();
            jsonResponse.addProperty("success", false);
            jsonResponse.addProperty("message", "Exam ID is required");
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().write(gson.toJson(jsonResponse));
            return;
        }
        
        try {
            int examId = Integer.parseInt(examIdStr);
            List<SeatingArrangement> arrangements = seatingDAO.getSeatingByExam(examId);
            
            JsonObject jsonResponse = new JsonObject();
            jsonResponse.addProperty("success", true);
            jsonResponse.add("data", gson.toJsonTree(arrangements));
            
            response.getWriter().write(gson.toJson(jsonResponse));
        } catch (NumberFormatException e) {
            JsonObject jsonResponse = new JsonObject();
            jsonResponse.addProperty("success", false);
            jsonResponse.addProperty("message", "Invalid exam ID format");
            response.getWriter().write(gson.toJson(jsonResponse));
        }
    }
    
    private void getSeatingByStudent(HttpServletRequest request, HttpServletResponse response) 
            throws IOException, SQLException {
        
        String studentIdStr = request.getParameter("studentId");
        if (studentIdStr == null) {
            JsonObject jsonResponse = new JsonObject();
            jsonResponse.addProperty("success", false);
            jsonResponse.addProperty("message", "Student ID is required");
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().write(gson.toJson(jsonResponse));
            return;
        }
        
        try {
            int studentId = Integer.parseInt(studentIdStr);
            List<SeatingArrangement> arrangements = seatingDAO.getSeatingByStudent(studentId);
            
            JsonObject jsonResponse = new JsonObject();
            jsonResponse.addProperty("success", true);
            jsonResponse.add("data", gson.toJsonTree(arrangements));
            
            response.getWriter().write(gson.toJson(jsonResponse));
        } catch (NumberFormatException e) {
            JsonObject jsonResponse = new JsonObject();
            jsonResponse.addProperty("success", false);
            jsonResponse.addProperty("message", "Invalid student ID format");
            response.getWriter().write(gson.toJson(jsonResponse));
        }
    }
    
    private void validateSeating(HttpServletRequest request, HttpServletResponse response) 
            throws IOException, SQLException {
        
        String examIdStr = request.getParameter("examId");
        if (examIdStr == null) {
            JsonObject jsonResponse = new JsonObject();
            jsonResponse.addProperty("success", false);
            jsonResponse.addProperty("message", "Exam ID is required");
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().write(gson.toJson(jsonResponse));
            return;
        }
        
        try {
            int examId = Integer.parseInt(examIdStr);
            List<SeatingArrangement> arrangements = seatingDAO.getSeatingByExam(examId);
            
            boolean isValid = SeatingAlgorithm.validateSeatingArrangements(arrangements);
            
            JsonObject jsonResponse = new JsonObject();
            jsonResponse.addProperty("success", true);
            jsonResponse.addProperty("valid", isValid);
            jsonResponse.addProperty("totalArrangements", arrangements.size());
            
            if (isValid) {
                jsonResponse.addProperty("message", "Seating arrangements are valid");
            } else {
                jsonResponse.addProperty("message", "Seating arrangements have validation errors");
            }
            
            response.getWriter().write(gson.toJson(jsonResponse));
        } catch (NumberFormatException e) {
            JsonObject jsonResponse = new JsonObject();
            jsonResponse.addProperty("success", false);
            jsonResponse.addProperty("message", "Invalid exam ID format");
            response.getWriter().write(gson.toJson(jsonResponse));
        }
    }
    
    private void generateSeatingArrangements(HttpServletRequest request, HttpServletResponse response) 
            throws IOException, SQLException {
        
        String examIdStr = request.getParameter("examId");
        String department = request.getParameter("department");
        
        JsonObject jsonResponse = new JsonObject();
        
        if (examIdStr == null) {
            jsonResponse.addProperty("success", false);
            jsonResponse.addProperty("message", "Exam ID is required");
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().write(gson.toJson(jsonResponse));
            return;
        }
        
        try {
            int examId = Integer.parseInt(examIdStr);
            
            // Get exam details
            Exam exam = examDAO.getExamById(examId);
            if (exam == null) {
                jsonResponse.addProperty("success", false);
                jsonResponse.addProperty("message", "Exam not found");
                response.getWriter().write(gson.toJson(jsonResponse));
                return;
            }
            
            // Get students (filter by department if specified)
            List<Student> students;
            if (department != null && !department.trim().isEmpty()) {
                students = studentDAO.getStudentsByDepartment(department.trim());
            } else {
                students = studentDAO.getAllStudents();
            }
            
            if (students.isEmpty()) {
                jsonResponse.addProperty("success", false);
                jsonResponse.addProperty("message", "No students found for seating arrangement");
                response.getWriter().write(gson.toJson(jsonResponse));
                return;
            }
            
            // Get exam halls
            List<ExamHall> examHalls = examHallDAO.getExamHallsByExam(examId);
            if (examHalls.isEmpty()) {
                jsonResponse.addProperty("success", false);
                jsonResponse.addProperty("message", "No exam halls assigned to this exam");
                response.getWriter().write(gson.toJson(jsonResponse));
                return;
            }
            
            // Check if seating already exists
            List<SeatingArrangement> existingSeating = seatingDAO.getSeatingByExam(examId);
            if (!existingSeating.isEmpty()) {
                jsonResponse.addProperty("success", false);
                jsonResponse.addProperty("message", "Seating arrangements already exist for this exam. Use regenerate instead.");
                response.getWriter().write(gson.toJson(jsonResponse));
                return;
            }
            
            // Generate seating arrangements
            List<SeatingArrangement> arrangements = SeatingAlgorithm.generateSeatingArrangements(
                students, examHalls, examId);
            
            if (arrangements.isEmpty()) {
                jsonResponse.addProperty("success", false);
                jsonResponse.addProperty("message", "Failed to generate seating arrangements");
                response.getWriter().write(gson.toJson(jsonResponse));
                return;
            }
            
            // Save to database
            if (seatingDAO.addSeatingArrangements(arrangements)) {
                jsonResponse.addProperty("success", true);
                jsonResponse.addProperty("message", "Seating arrangements generated successfully");
                jsonResponse.addProperty("totalArrangements", arrangements.size());
                jsonResponse.addProperty("totalStudents", students.size());
                jsonResponse.addProperty("totalHalls", examHalls.size());
            } else {
                jsonResponse.addProperty("success", false);
                jsonResponse.addProperty("message", "Failed to save seating arrangements");
            }
            
        } catch (NumberFormatException e) {
            jsonResponse.addProperty("success", false);
            jsonResponse.addProperty("message", "Invalid exam ID format");
        } catch (Exception e) {
            jsonResponse.addProperty("success", false);
            jsonResponse.addProperty("message", "Error generating seating: " + e.getMessage());
        }
        
        response.getWriter().write(gson.toJson(jsonResponse));
    }
    
    private void regenerateSeatingArrangements(HttpServletRequest request, HttpServletResponse response) 
            throws IOException, SQLException {
        
        String examIdStr = request.getParameter("examId");
        String department = request.getParameter("department");
        
        JsonObject jsonResponse = new JsonObject();
        
        if (examIdStr == null) {
            jsonResponse.addProperty("success", false);
            jsonResponse.addProperty("message", "Exam ID is required");
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().write(gson.toJson(jsonResponse));
            return;
        }
        
        try {
            int examId = Integer.parseInt(examIdStr);
            
            // Delete existing seating arrangements
            if (!seatingDAO.deleteSeatingByExam(examId)) {
                jsonResponse.addProperty("success", false);
                jsonResponse.addProperty("message", "Failed to delete existing seating arrangements");
                response.getWriter().write(gson.toJson(jsonResponse));
                return;
            }
            
            // Generate new seating arrangements (reuse the same logic)
            String examIdParam = String.valueOf(examId);
            request.setAttribute("examId", examIdParam);
            if (department != null) {
                request.setAttribute("department", department);
            }
            
            generateSeatingArrangements(request, response);
            return;
            
        } catch (NumberFormatException e) {
            jsonResponse.addProperty("success", false);
            jsonResponse.addProperty("message", "Invalid exam ID format");
            response.getWriter().write(gson.toJson(jsonResponse));
        }
    }
    
    private void deleteSeatingArrangements(HttpServletRequest request, HttpServletResponse response) 
            throws IOException, SQLException {
        
        String examIdStr = request.getParameter("examId");
        
        JsonObject jsonResponse = new JsonObject();
        
        if (examIdStr == null) {
            jsonResponse.addProperty("success", false);
            jsonResponse.addProperty("message", "Exam ID is required");
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().write(gson.toJson(jsonResponse));
            return;
        }
        
        try {
            int examId = Integer.parseInt(examIdStr);
            
            if (seatingDAO.deleteSeatingByExam(examId)) {
                jsonResponse.addProperty("success", true);
                jsonResponse.addProperty("message", "Seating arrangements deleted successfully");
            } else {
                jsonResponse.addProperty("success", false);
                jsonResponse.addProperty("message", "Failed to delete seating arrangements");
            }
            
        } catch (NumberFormatException e) {
            jsonResponse.addProperty("success", false);
            jsonResponse.addProperty("message", "Invalid exam ID format");
        }
        
        response.getWriter().write(gson.toJson(jsonResponse));
    }
    
    private void exportSeatingPlan(HttpServletRequest request, HttpServletResponse response) 
            throws IOException, SQLException {
        
        String examIdStr = request.getParameter("examId");
        String format = request.getParameter("format"); // "pdf" or "excel"
        
        JsonObject jsonResponse = new JsonObject();
        
        if (examIdStr == null) {
            jsonResponse.addProperty("success", false);
            jsonResponse.addProperty("message", "Exam ID is required");
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().write(gson.toJson(jsonResponse));
            return;
        }
        
        try {
            int examId = Integer.parseInt(examIdStr);
            
            // Get seating arrangements
            List<SeatingArrangement> arrangements = seatingDAO.getSeatingByExam(examId);
            if (arrangements.isEmpty()) {
                jsonResponse.addProperty("success", false);
                jsonResponse.addProperty("message", "No seating arrangements found for this exam");
                response.getWriter().write(gson.toJson(jsonResponse));
                return;
            }
            
            // For now, just return success (actual export implementation would be here)
            jsonResponse.addProperty("success", true);
            jsonResponse.addProperty("message", "Export functionality will be implemented");
            jsonResponse.addProperty("format", format != null ? format : "pdf");
            jsonResponse.addProperty("totalArrangements", arrangements.size());
            
        } catch (NumberFormatException e) {
            jsonResponse.addProperty("success", false);
            jsonResponse.addProperty("message", "Invalid exam ID format");
        }
        
        response.getWriter().write(gson.toJson(jsonResponse));
    }
}
