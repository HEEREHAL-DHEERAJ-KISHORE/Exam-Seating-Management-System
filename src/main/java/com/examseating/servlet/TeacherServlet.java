package com.examseating.servlet;

import com.examseating.dao.TeacherDAO;
import com.examseating.dao.StudentDAO;
import com.examseating.model.Teacher;
import com.examseating.model.Student;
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

@WebServlet("/teacher/*")
public class TeacherServlet extends HttpServlet {
    private TeacherDAO teacherDAO;
    private StudentDAO studentDAO;
    private Gson gson;
    
    @Override
    public void init() throws ServletException {
        teacherDAO = new TeacherDAO();
        studentDAO = new StudentDAO();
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
            if ("/profile".equals(pathInfo)) {
                getTeacherProfile(request, response, session);
            } else if ("/students".equals(pathInfo)) {
                getStudents(request, response);
            } else if ("/students/search".equals(pathInfo)) {
                searchStudents(request, response);
            } else if ("/students/department".equals(pathInfo)) {
                getStudentsByDepartment(request, response);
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
            if ("/update-profile".equals(pathInfo)) {
                updateTeacherProfile(request, response, session);
            } else if ("/change-password".equals(pathInfo)) {
                changePassword(request, response, session);
            } else if ("/students/add".equals(pathInfo)) {
                addStudent(request, response);
            } else if ("/students/update".equals(pathInfo)) {
                updateStudent(request, response);
            } else if ("/students/delete".equals(pathInfo)) {
                deleteStudent(request, response);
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
    
    private void getTeacherProfile(HttpServletRequest request, HttpServletResponse response, HttpSession session) 
            throws IOException, SQLException {
        
        Integer userId = (Integer) session.getAttribute("userId");
        if (userId == null) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }
        
        Teacher teacher = teacherDAO.getTeacherById(userId);
        if (teacher != null) {
            // Don't send password in response
            teacher.setPassword(null);
            
            JsonObject jsonResponse = new JsonObject();
            jsonResponse.addProperty("success", true);
            jsonResponse.add("data", gson.toJsonTree(teacher));
            
            response.getWriter().write(gson.toJson(jsonResponse));
        } else {
            JsonObject jsonResponse = new JsonObject();
            jsonResponse.addProperty("success", false);
            jsonResponse.addProperty("message", "Teacher not found");
            response.getWriter().write(gson.toJson(jsonResponse));
        }
    }
    
    private void getStudents(HttpServletRequest request, HttpServletResponse response) 
            throws IOException, SQLException {
        
        List<Student> students = studentDAO.getAllStudents();
        
        JsonObject jsonResponse = new JsonObject();
        jsonResponse.addProperty("success", true);
        jsonResponse.add("data", gson.toJsonTree(students));
        
        response.getWriter().write(gson.toJson(jsonResponse));
    }
    
    private void searchStudents(HttpServletRequest request, HttpServletResponse response) 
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
        
        List<Student> students = studentDAO.searchStudents(searchTerm.trim());
        
        JsonObject jsonResponse = new JsonObject();
        jsonResponse.addProperty("success", true);
        jsonResponse.add("data", gson.toJsonTree(students));
        
        response.getWriter().write(gson.toJson(jsonResponse));
    }
    
    private void getStudentsByDepartment(HttpServletRequest request, HttpServletResponse response) 
            throws IOException, SQLException {
        
        String department = request.getParameter("department");
        if (department == null || department.trim().isEmpty()) {
            JsonObject jsonResponse = new JsonObject();
            jsonResponse.addProperty("success", false);
            jsonResponse.addProperty("message", "Department is required");
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().write(gson.toJson(jsonResponse));
            return;
        }
        
        List<Student> students = studentDAO.getStudentsByDepartment(department.trim());
        
        JsonObject jsonResponse = new JsonObject();
        jsonResponse.addProperty("success", true);
        jsonResponse.add("data", gson.toJsonTree(students));
        
        response.getWriter().write(gson.toJson(jsonResponse));
    }
    
    private void updateTeacherProfile(HttpServletRequest request, HttpServletResponse response, HttpSession session) 
            throws IOException, SQLException {
        
        Integer userId = (Integer) session.getAttribute("userId");
        if (userId == null) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }
        
        String name = request.getParameter("name");
        String email = request.getParameter("email");
        String department = request.getParameter("department");
        
        JsonObject jsonResponse = new JsonObject();
        
        if (name == null || email == null || department == null) {
            jsonResponse.addProperty("success", false);
            jsonResponse.addProperty("message", "Missing required parameters");
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().write(gson.toJson(jsonResponse));
            return;
        }
        
        Teacher teacher = teacherDAO.getTeacherById(userId);
        if (teacher == null) {
            jsonResponse.addProperty("success", false);
            jsonResponse.addProperty("message", "Teacher not found");
            response.getWriter().write(gson.toJson(jsonResponse));
            return;
        }
        
        teacher.setName(name);
        teacher.setEmail(email);
        teacher.setDepartment(department);
        
        if (teacherDAO.updateTeacher(teacher)) {
            jsonResponse.addProperty("success", true);
            jsonResponse.addProperty("message", "Profile updated successfully");
            
            // Update session
            session.setAttribute("user", teacher);
        } else {
            jsonResponse.addProperty("success", false);
            jsonResponse.addProperty("message", "Failed to update profile");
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
        
        Teacher teacher = teacherDAO.getTeacherById(userId);
        if (teacher == null) {
            jsonResponse.addProperty("success", false);
            jsonResponse.addProperty("message", "Teacher not found");
            response.getWriter().write(gson.toJson(jsonResponse));
            return;
        }
        
        // Verify current password
        if (!teacher.getPassword().equals(com.examseating.util.PasswordUtil.hashPassword(currentPassword))) {
            jsonResponse.addProperty("success", false);
            jsonResponse.addProperty("message", "Current password is incorrect");
            response.getWriter().write(gson.toJson(jsonResponse));
            return;
        }
        
        // Update password
        teacher.setPassword(com.examseating.util.PasswordUtil.hashPassword(newPassword));
        
        if (teacherDAO.updateTeacher(teacher)) {
            jsonResponse.addProperty("success", true);
            jsonResponse.addProperty("message", "Password changed successfully");
            
            // Update session
            session.setAttribute("user", teacher);
        } else {
            jsonResponse.addProperty("success", false);
            jsonResponse.addProperty("message", "Failed to change password");
        }
        
        response.getWriter().write(gson.toJson(jsonResponse));
    }
    
    private void addStudent(HttpServletRequest request, HttpServletResponse response) 
            throws IOException, SQLException {
        
        String rollNo = request.getParameter("rollNo");
        String name = request.getParameter("name");
        String email = request.getParameter("email");
        String password = request.getParameter("password");
        String department = request.getParameter("department");
        String yearStr = request.getParameter("year");
        String semesterStr = request.getParameter("semester");
        
        JsonObject jsonResponse = new JsonObject();
        
        if (rollNo == null || name == null || email == null || password == null || 
            department == null || yearStr == null || semesterStr == null) {
            jsonResponse.addProperty("success", false);
            jsonResponse.addProperty("message", "Missing required parameters");
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().write(gson.toJson(jsonResponse));
            return;
        }
        
        try {
            int year = Integer.parseInt(yearStr);
            int semester = Integer.parseInt(semesterStr);
            
            // Check if student already exists
            if (studentDAO.getStudentByRollNo(rollNo) != null) {
                jsonResponse.addProperty("success", false);
                jsonResponse.addProperty("message", "Student with this roll number already exists");
                response.getWriter().write(gson.toJson(jsonResponse));
                return;
            }
            
            Student student = new Student();
            student.setRollNo(rollNo);
            student.setName(name);
            student.setEmail(email);
            student.setPassword(com.examseating.util.PasswordUtil.hashPassword(password));
            student.setDepartment(department);
            student.setYear(year);
            student.setSemester(semester);
            
            if (studentDAO.addStudent(student)) {
                jsonResponse.addProperty("success", true);
                jsonResponse.addProperty("message", "Student added successfully");
            } else {
                jsonResponse.addProperty("success", false);
                jsonResponse.addProperty("message", "Failed to add student");
            }
            
        } catch (NumberFormatException e) {
            jsonResponse.addProperty("success", false);
            jsonResponse.addProperty("message", "Invalid year or semester format");
        }
        
        response.getWriter().write(gson.toJson(jsonResponse));
    }
    
    private void updateStudent(HttpServletRequest request, HttpServletResponse response) 
            throws IOException, SQLException {
        
        String studentIdStr = request.getParameter("studentId");
        String rollNo = request.getParameter("rollNo");
        String name = request.getParameter("name");
        String email = request.getParameter("email");
        String department = request.getParameter("department");
        String yearStr = request.getParameter("year");
        String semesterStr = request.getParameter("semester");
        
        JsonObject jsonResponse = new JsonObject();
        
        if (studentIdStr == null || rollNo == null || name == null || email == null || 
            department == null || yearStr == null || semesterStr == null) {
            jsonResponse.addProperty("success", false);
            jsonResponse.addProperty("message", "Missing required parameters");
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().write(gson.toJson(jsonResponse));
            return;
        }
        
        try {
            int studentId = Integer.parseInt(studentIdStr);
            int year = Integer.parseInt(yearStr);
            int semester = Integer.parseInt(semesterStr);
            
            Student student = studentDAO.getStudentById(studentId);
            if (student == null) {
                jsonResponse.addProperty("success", false);
                jsonResponse.addProperty("message", "Student not found");
                response.getWriter().write(gson.toJson(jsonResponse));
                return;
            }
            
            student.setRollNo(rollNo);
            student.setName(name);
            student.setEmail(email);
            student.setDepartment(department);
            student.setYear(year);
            student.setSemester(semester);
            
            if (studentDAO.updateStudent(student)) {
                jsonResponse.addProperty("success", true);
                jsonResponse.addProperty("message", "Student updated successfully");
            } else {
                jsonResponse.addProperty("success", false);
                jsonResponse.addProperty("message", "Failed to update student");
            }
            
        } catch (NumberFormatException e) {
            jsonResponse.addProperty("success", false);
            jsonResponse.addProperty("message", "Invalid student ID, year, or semester format");
        }
        
        response.getWriter().write(gson.toJson(jsonResponse));
    }
    
    private void deleteStudent(HttpServletRequest request, HttpServletResponse response) 
            throws IOException, SQLException {
        
        String studentIdStr = request.getParameter("studentId");
        
        JsonObject jsonResponse = new JsonObject();
        
        if (studentIdStr == null) {
            jsonResponse.addProperty("success", false);
            jsonResponse.addProperty("message", "Student ID is required");
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().write(gson.toJson(jsonResponse));
            return;
        }
        
        try {
            int studentId = Integer.parseInt(studentIdStr);
            
            if (studentDAO.deleteStudent(studentId)) {
                jsonResponse.addProperty("success", true);
                jsonResponse.addProperty("message", "Student deleted successfully");
            } else {
                jsonResponse.addProperty("success", false);
                jsonResponse.addProperty("message", "Failed to delete student");
            }
            
        } catch (NumberFormatException e) {
            jsonResponse.addProperty("success", false);
            jsonResponse.addProperty("message", "Invalid student ID format");
        }
        
        response.getWriter().write(gson.toJson(jsonResponse));
    }
}
