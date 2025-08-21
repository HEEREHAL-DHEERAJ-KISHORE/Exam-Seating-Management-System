package com.examseating.servlet;

import com.examseating.dao.ExamDAO;
import com.examseating.dao.ExamHallDAO;
import com.examseating.model.Exam;
import com.examseating.model.ExamHall;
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
import java.sql.Date;
import java.sql.Time;
import java.util.List;

@WebServlet("/exam/*")
public class ExamServlet extends HttpServlet {
    private ExamDAO examDAO;
    private ExamHallDAO examHallDAO;
    private Gson gson;
    
    @Override
    public void init() throws ServletException {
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
            if ("/all".equals(pathInfo)) {
                getAllExams(request, response);
            } else if ("/upcoming".equals(pathInfo)) {
                getUpcomingExams(request, response);
            } else if ("/teacher".equals(pathInfo)) {
                getExamsByTeacher(request, response, session);
            } else if ("/search".equals(pathInfo)) {
                searchExams(request, response);
            } else if ("/halls".equals(pathInfo)) {
                getExamHalls(request, response);
            } else if ("/halls/available".equals(pathInfo)) {
                getAvailableHalls(request, response);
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
            if ("/add".equals(pathInfo)) {
                addExam(request, response, session);
            } else if ("/update".equals(pathInfo)) {
                updateExam(request, response, session);
            } else if ("/delete".equals(pathInfo)) {
                deleteExam(request, response);
            } else if ("/assign-hall".equals(pathInfo)) {
                assignHallToExam(request, response);
            } else if ("/remove-hall".equals(pathInfo)) {
                removeHallFromExam(request, response);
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
    
    private void getAllExams(HttpServletRequest request, HttpServletResponse response) 
            throws IOException, SQLException {
        
        List<Exam> exams = examDAO.getAllExams();
        
        JsonObject jsonResponse = new JsonObject();
        jsonResponse.addProperty("success", true);
        jsonResponse.add("data", gson.toJsonTree(exams));
        
        response.getWriter().write(gson.toJson(jsonResponse));
    }
    
    private void getUpcomingExams(HttpServletRequest request, HttpServletResponse response) 
            throws IOException, SQLException {
        
        List<Exam> exams = examDAO.getUpcomingExams();
        
        JsonObject jsonResponse = new JsonObject();
        jsonResponse.addProperty("success", true);
        jsonResponse.add("data", gson.toJsonTree(exams));
        
        response.getWriter().write(gson.toJson(jsonResponse));
    }
    
    private void getExamsByTeacher(HttpServletRequest request, HttpServletResponse response, HttpSession session) 
            throws IOException, SQLException {
        
        Integer teacherId = (Integer) session.getAttribute("userId");
        if (teacherId == null) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }
        
        List<Exam> exams = examDAO.getExamsByTeacher(teacherId);
        
        JsonObject jsonResponse = new JsonObject();
        jsonResponse.addProperty("success", true);
        jsonResponse.add("data", gson.toJsonTree(exams));
        
        response.getWriter().write(gson.toJson(jsonResponse));
    }
    
    private void searchExams(HttpServletRequest request, HttpServletResponse response) 
            throws IOException, SQLException {
        
        String searchTerm = request.getParameter("searchTerm");
        if (searchTerm == null || searchTerm.trim().isEmpty()) {
            JsonObject jsonResponse = new JsonObject();
            jsonResponse.addProperty("success", false);
            jsonResponse.addProperty("message", "Search term is required");
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().write(gson.toJson(jsonResponse));
            return;
        }
        
        List<Exam> exams = examDAO.searchExams(searchTerm.trim());
        
        JsonObject jsonResponse = new JsonObject();
        jsonResponse.addProperty("success", true);
        jsonResponse.add("data", gson.toJsonTree(exams));
        
        response.getWriter().write(gson.toJson(jsonResponse));
    }
    
    private void getExamHalls(HttpServletRequest request, HttpServletResponse response) 
            throws IOException, SQLException {
        
        List<ExamHall> halls = examHallDAO.getAllExamHalls();
        
        JsonObject jsonResponse = new JsonObject();
        jsonResponse.addProperty("success", true);
        jsonResponse.add("data", gson.toJsonTree(halls));
        
        response.getWriter().write(gson.toJson(jsonResponse));
    }
    
    private void getAvailableHalls(HttpServletRequest request, HttpServletResponse response) 
            throws IOException, SQLException {
        
        String examIdStr = request.getParameter("examId");
        if (examIdStr == null) {
            // Get all halls
            List<ExamHall> halls = examHallDAO.getAllExamHalls();
            
            JsonObject jsonResponse = new JsonObject();
            jsonResponse.addProperty("success", true);
            jsonResponse.add("data", gson.toJsonTree(halls));
            
            response.getWriter().write(gson.toJson(jsonResponse));
        } else {
            try {
                int examId = Integer.parseInt(examIdStr);
                List<ExamHall> halls = examHallDAO.getExamHallsByExam(examId);
                
                JsonObject jsonResponse = new JsonObject();
                jsonResponse.addProperty("success", true);
                jsonResponse.add("data", gson.toJsonTree(halls));
                
                response.getWriter().write(gson.toJson(jsonResponse));
            } catch (NumberFormatException e) {
                JsonObject jsonResponse = new JsonObject();
                jsonResponse.addProperty("success", false);
                jsonResponse.addProperty("message", "Invalid exam ID");
                response.getWriter().write(gson.toJson(jsonResponse));
            }
        }
    }
    
    private void addExam(HttpServletRequest request, HttpServletResponse response, HttpSession session) 
            throws IOException, SQLException {
        
        Integer teacherId = (Integer) session.getAttribute("userId");
        if (teacherId == null) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }
        
        String subject = request.getParameter("subject");
        String examDateStr = request.getParameter("examDate");
        String startTimeStr = request.getParameter("startTime");
        String endTimeStr = request.getParameter("endTime");
        String durationStr = request.getParameter("duration");
        String totalMarksStr = request.getParameter("totalMarks");
        
        JsonObject jsonResponse = new JsonObject();
        
        if (subject == null || examDateStr == null || startTimeStr == null || 
            endTimeStr == null || durationStr == null || totalMarksStr == null) {
            jsonResponse.addProperty("success", false);
            jsonResponse.addProperty("message", "Missing required parameters");
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().write(gson.toJson(jsonResponse));
            return;
        }
        
        try {
            Date examDate = Date.valueOf(examDateStr);
            Time startTime = Time.valueOf(startTimeStr);
            Time endTime = Time.valueOf(endTimeStr);
            int duration = Integer.parseInt(durationStr);
            int totalMarks = Integer.parseInt(totalMarksStr);
            
            Exam exam = new Exam();
            exam.setSubject(subject);
            exam.setExamDate(examDate);
            exam.setStartTime(startTime);
            exam.setEndTime(endTime);
            exam.setDuration(duration);
            exam.setTotalMarks(totalMarks);
            exam.setCreatedBy(teacherId);
            
            if (examDAO.addExam(exam)) {
                jsonResponse.addProperty("success", true);
                jsonResponse.addProperty("message", "Exam created successfully");
            } else {
                jsonResponse.addProperty("success", false);
                jsonResponse.addProperty("message", "Failed to create exam");
            }
            
        } catch (IllegalArgumentException e) {
            jsonResponse.addProperty("success", false);
            jsonResponse.addProperty("message", "Invalid input format: " + e.getMessage());
        }
        
        response.getWriter().write(gson.toJson(jsonResponse));
    }
    
    private void updateExam(HttpServletRequest request, HttpServletResponse response, HttpSession session) 
            throws IOException, SQLException {
        
        String examIdStr = request.getParameter("examId");
        String subject = request.getParameter("subject");
        String examDateStr = request.getParameter("examDate");
        String startTimeStr = request.getParameter("startTime");
        String endTimeStr = request.getParameter("endTime");
        String durationStr = request.getParameter("duration");
        String totalMarksStr = request.getParameter("totalMarks");
        
        JsonObject jsonResponse = new JsonObject();
        
        if (examIdStr == null || subject == null || examDateStr == null || startTimeStr == null || 
            endTimeStr == null || durationStr == null || totalMarksStr == null) {
            jsonResponse.addProperty("success", false);
            jsonResponse.addProperty("message", "Missing required parameters");
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().write(gson.toJson(jsonResponse));
            return;
        }
        
        try {
            int examId = Integer.parseInt(examIdStr);
            Date examDate = Date.valueOf(examDateStr);
            Time startTime = Time.valueOf(startTimeStr);
            Time endTime = Time.valueOf(endTimeStr);
            int duration = Integer.parseInt(durationStr);
            int totalMarks = Integer.parseInt(totalMarksStr);
            
            Exam exam = examDAO.getExamById(examId);
            if (exam == null) {
                jsonResponse.addProperty("success", false);
                jsonResponse.addProperty("message", "Exam not found");
                response.getWriter().write(gson.toJson(jsonResponse));
                return;
            }
            
            exam.setSubject(subject);
            exam.setExamDate(examDate);
            exam.setStartTime(startTime);
            exam.setEndTime(endTime);
            exam.setDuration(duration);
            exam.setTotalMarks(totalMarks);
            
            if (examDAO.updateExam(exam)) {
                jsonResponse.addProperty("success", true);
                jsonResponse.addProperty("message", "Exam updated successfully");
            } else {
                jsonResponse.addProperty("success", false);
                jsonResponse.addProperty("message", "Failed to update exam");
            }
            
        } catch (IllegalArgumentException e) {
            jsonResponse.addProperty("success", false);
            jsonResponse.addProperty("message", "Invalid input format: " + e.getMessage());
        }

        response.getWriter().write(gson.toJson(jsonResponse));
    }
    
    private void deleteExam(HttpServletRequest request, HttpServletResponse response) 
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
            
            if (examDAO.deleteExam(examId)) {
                jsonResponse.addProperty("success", true);
                jsonResponse.addProperty("message", "Exam deleted successfully");
            } else {
                jsonResponse.addProperty("success", false);
                jsonResponse.addProperty("message", "Failed to delete exam");
            }
            
        } catch (NumberFormatException e) {
            jsonResponse.addProperty("success", false);
            jsonResponse.addProperty("message", "Invalid exam ID format");
        }
        
        response.getWriter().write(gson.toJson(jsonResponse));
    }
    
    private void assignHallToExam(HttpServletRequest request, HttpServletResponse response) 
            throws IOException, SQLException {
        
        String examIdStr = request.getParameter("examId");
        String hallIdStr = request.getParameter("hallId");
        
        JsonObject jsonResponse = new JsonObject();
        
        if (examIdStr == null || hallIdStr == null) {
            jsonResponse.addProperty("success", false);
            jsonResponse.addProperty("message", "Exam ID and Hall ID are required");
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().write(gson.toJson(jsonResponse));
            return;
        }
        
        try {
            int examId = Integer.parseInt(examIdStr);
            int hallId = Integer.parseInt(hallIdStr);
            
            if (examHallDAO.assignHallToExam(examId, hallId)) {
                jsonResponse.addProperty("success", true);
                jsonResponse.addProperty("message", "Hall assigned to exam successfully");
            } else {
                jsonResponse.addProperty("success", false);
                jsonResponse.addProperty("message", "Failed to assign hall to exam");
            }
            
        } catch (NumberFormatException e) {
            jsonResponse.addProperty("success", false);
            jsonResponse.addProperty("message", "Invalid exam ID or hall ID format");
        }
        
        response.getWriter().write(gson.toJson(jsonResponse));
    }
    
    private void removeHallFromExam(HttpServletRequest request, HttpServletResponse response) 
            throws IOException, SQLException {
        
        String examIdStr = request.getParameter("examId");
        String hallIdStr = request.getParameter("hallId");
        
        JsonObject jsonResponse = new JsonObject();
        
        if (examIdStr == null || hallIdStr == null) {
            jsonResponse.addProperty("success", false);
            jsonResponse.addProperty("message", "Exam ID and Hall ID are required");
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().write(gson.toJson(jsonResponse));
            return;
        }
        
        try {
            int examId = Integer.parseInt(examIdStr);
            int hallId = Integer.parseInt(hallIdStr);
            
            if (examHallDAO.removeHallFromExam(examId, hallId)) {
                jsonResponse.addProperty("success", true);
                jsonResponse.addProperty("message", "Hall removed from exam successfully");
            } else {
                jsonResponse.addProperty("success", false);
                jsonResponse.addProperty("message", "Failed to remove hall from exam");
            }
            
        } catch (NumberFormatException e) {
            jsonResponse.addProperty("success", false);
            jsonResponse.addProperty("message", "Invalid exam ID or hall ID format");
        }
        
        response.getWriter().write(gson.toJson(jsonResponse));
    }
}
