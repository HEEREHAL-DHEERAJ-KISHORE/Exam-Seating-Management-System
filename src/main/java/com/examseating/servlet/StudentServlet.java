package com.examseating.servlet;

import com.examseating.dao.StudentDAO;
import com.examseating.dao.SeatingDAO;
import com.examseating.model.Student;
import com.examseating.model.SeatingArrangement;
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

@WebServlet("/student/*")
public class StudentServlet extends HttpServlet {
    private StudentDAO studentDAO;
    private SeatingDAO seatingDAO;
    private Gson gson;
    
    @Override
    public void init() throws ServletException {
        studentDAO = new StudentDAO();
        seatingDAO = new SeatingDAO();
        gson = new Gson();
    }
    
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        // Check if user is logged in and is a student
        HttpSession session = request.getSession(false);
        if (session == null || !"student".equals(session.getAttribute("userType"))) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }
        
        String pathInfo = request.getPathInfo();
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        
        try {
            if ("/profile".equals(pathInfo)) {
                getStudentProfile(request, response, session);
            } else if ("/seating".equals(pathInfo)) {
                getStudentSeating(request, response, session);
            } else if ("/exams".equals(pathInfo)) {
                getStudentExams(request, response, session);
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
        
        // Check if user is logged in and is a student
        HttpSession session = request.getSession(false);
        if (session == null || !"student".equals(session.getAttribute("userType"))) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }
        
        String pathInfo = request.getPathInfo();
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        
        try {
            if ("/update-profile".equals(pathInfo)) {
                updateStudentProfile(request, response, session);
            } else if ("/change-password".equals(pathInfo)) {
                changePassword(request, response, session);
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
    
    private void getStudentProfile(HttpServletRequest request, HttpServletResponse response, HttpSession session) 
            throws IOException, SQLException {
        
        Integer userId = (Integer) session.getAttribute("userId");
        if (userId == null) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }
        
        Student student = studentDAO.getStudentById(userId);
        if (student != null) {
            // Don't send password in response
            student.setPassword(null);
            
            JsonObject jsonResponse = new JsonObject();
            jsonResponse.addProperty("success", true);
            jsonResponse.add("data", gson.toJsonTree(student));
            
            response.getWriter().write(gson.toJson(jsonResponse));
        } else {
            JsonObject jsonResponse = new JsonObject();
            jsonResponse.addProperty("success", false);
            jsonResponse.addProperty("message", "Student not found");
            response.getWriter().write(gson.toJson(jsonResponse));
        }
    }
    
    private void getStudentSeating(HttpServletRequest request, HttpServletResponse response, HttpSession session) 
            throws IOException, SQLException {
        
        Integer userId = (Integer) session.getAttribute("userId");
        if (userId == null) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }
        
        String examIdStr = request.getParameter("examId");
        if (examIdStr == null) {
            // Get all seating arrangements for the student
            List<SeatingArrangement> arrangements = seatingDAO.getSeatingByStudent(userId);
            
            JsonObject jsonResponse = new JsonObject();
            jsonResponse.addProperty("success", true);
            jsonResponse.add("data", gson.toJsonTree(arrangements));
            
            response.getWriter().write(gson.toJson(jsonResponse));
        } else {
            try {
                int examId = Integer.parseInt(examIdStr);
                SeatingArrangement arrangement = seatingDAO.getSeatingByStudentAndExam(userId, examId);
                
                JsonObject jsonResponse = new JsonObject();
                if (arrangement != null) {
                    jsonResponse.addProperty("success", true);
                    jsonResponse.add("data", gson.toJsonTree(arrangement));
                } else {
                    jsonResponse.addProperty("success", false);
                    jsonResponse.addProperty("message", "No seating arrangement found for this exam");
                }
                
                response.getWriter().write(gson.toJson(jsonResponse));
            } catch (NumberFormatException e) {
                JsonObject jsonResponse = new JsonObject();
                jsonResponse.addProperty("success", false);
                jsonResponse.addProperty("message", "Invalid exam ID");
                response.getWriter().write(gson.toJson(jsonResponse));
            }
        }
    }
    
    private void getStudentExams(HttpServletRequest request, HttpServletResponse response, HttpSession session) 
            throws IOException, SQLException {
        
        Integer userId = (Integer) session.getAttribute("userId");
        if (userId == null) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }
        
        // Get exams where the student has seating arrangements
        List<SeatingArrangement> arrangements = seatingDAO.getSeatingByStudent(userId);
        
        JsonObject jsonResponse = new JsonObject();
        jsonResponse.addProperty("success", true);
        jsonResponse.add("data", gson.toJsonTree(arrangements));
        
        response.getWriter().write(gson.toJson(jsonResponse));
    }
    
    private void updateStudentProfile(HttpServletRequest request, HttpServletResponse response, HttpSession session) 
            throws IOException, SQLException {
        
        Integer userId = (Integer) session.getAttribute("userId");
        if (userId == null) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }
        
        String name = request.getParameter("name");
        String email = request.getParameter("email");
        String department = request.getParameter("department");
        String yearStr = request.getParameter("year");
        String semesterStr = request.getParameter("semester");
        
        JsonObject jsonResponse = new JsonObject();
        
        if (name == null || email == null || department == null || yearStr == null || semesterStr == null) {
            jsonResponse.addProperty("success", false);
            jsonResponse.addProperty("message", "Missing required parameters");
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().write(gson.toJson(jsonResponse));
            return;
        }
        
        try {
            int year = Integer.parseInt(yearStr);
            int semester = Integer.parseInt(semesterStr);
            
            Student student = studentDAO.getStudentById(userId);
            if (student == null) {
                jsonResponse.addProperty("success", false);
                jsonResponse.addProperty("message", "Student not found");
                response.getWriter().write(gson.toJson(jsonResponse));
                return;
            }
            
            student.setName(name);
            student.setEmail(email);
            student.setDepartment(department);
            student.setYear(year);
            student.setSemester(semester);
            
            if (studentDAO.updateStudent(student)) {
                jsonResponse.addProperty("success", true);
                jsonResponse.addProperty("message", "Profile updated successfully");
                
                // Update session
                session.setAttribute("user", student);
            } else {
                jsonResponse.addProperty("success", false);
                jsonResponse.addProperty("message", "Failed to update profile");
            }
            
        } catch (NumberFormatException e) {
            jsonResponse.addProperty("success", false);
            jsonResponse.addProperty("message", "Invalid year or semester format");
        }
        
        response.getWriter().write(gson.toJson(jsonResponse));
    }
    
    private void changePassword(HttpServletRequest request, HttpServletResponse response, HttpSession session) 
            throws IOException, SQLException {
        
        Integer userId = (Integer) session.getAttribute("userId");
        if (userId == null) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }
        
        String currentPassword = request.getParameter("currentPassword");
        String newPassword = request.getParameter("newPassword");
        
        JsonObject jsonResponse = new JsonObject();
        
        if (currentPassword == null || newPassword == null) {
            jsonResponse.addProperty("success", false);
            jsonResponse.addProperty("message", "Missing required parameters");
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().write(gson.toJson(jsonResponse));
            return;
        }
        
        Student student = studentDAO.getStudentById(userId);
        if (student == null) {
            jsonResponse.addProperty("success", false);
            jsonResponse.addProperty("message", "Student not found");
            response.getWriter().write(gson.toJson(jsonResponse));
            return;
        }
        
        // Verify current password
        if (!student.getPassword().equals(com.examseating.util.PasswordUtil.hashPassword(currentPassword))) {
            jsonResponse.addProperty("success", false);
            jsonResponse.addProperty("message", "Current password is incorrect");
            response.getWriter().write(gson.toJson(jsonResponse));
            return;
        }
        
        // Update password
        student.setPassword(com.examseating.util.PasswordUtil.hashPassword(newPassword));
        
        if (studentDAO.updateStudent(student)) {
            jsonResponse.addProperty("success", true);
            jsonResponse.addProperty("message", "Password changed successfully");
            
            // Update session
            session.setAttribute("user", student);
        } else {
            jsonResponse.addProperty("success", false);
            jsonResponse.addProperty("message", "Failed to change password");
        }
        
        response.getWriter().write(gson.toJson(jsonResponse));
    }
}
