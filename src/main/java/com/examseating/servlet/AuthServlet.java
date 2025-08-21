package com.examseating.servlet;

import com.examseating.dao.StudentDAO;
import com.examseating.dao.TeacherDAO;
import com.examseating.model.Student;
import com.examseating.model.Teacher;
import com.examseating.util.PasswordUtil;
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

@WebServlet("/auth/*")
public class AuthServlet extends HttpServlet {
    private StudentDAO studentDAO;
    private TeacherDAO teacherDAO;
    private Gson gson;
    
    @Override
    public void init() throws ServletException {
        studentDAO = new StudentDAO();
        teacherDAO = new TeacherDAO();
        gson = new Gson();
    }
    
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        String pathInfo = request.getPathInfo();
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        
        try {
            if ("/login".equals(pathInfo)) {
                handleLogin(request, response);
            } else if ("/logout".equals(pathInfo)) {
                handleLogout(request, response);
            } else if ("/register".equals(pathInfo)) {
                handleRegister(request, response);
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
    
    private void handleLogin(HttpServletRequest request, HttpServletResponse response) 
            throws IOException, SQLException {
        
        String email = request.getParameter("email");
        String password = request.getParameter("password");
        String userType = request.getParameter("userType");
        
        JsonObject jsonResponse = new JsonObject();
        
        if (email == null || password == null || userType == null) {
            jsonResponse.addProperty("success", false);
            jsonResponse.addProperty("message", "Missing required parameters");
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().write(gson.toJson(jsonResponse));
            return;
        }
        
        // Hash the password for comparison
        String hashedPassword = PasswordUtil.hashPassword(password);
        
        if ("student".equals(userType)) {
            Student student = studentDAO.authenticate(email, hashedPassword);
            if (student != null) {
                HttpSession session = request.getSession();
                session.setAttribute("user", student);
                session.setAttribute("userType", "student");
                session.setAttribute("userId", student.getId());
                
                jsonResponse.addProperty("success", true);
                jsonResponse.addProperty("message", "Login successful");
                jsonResponse.addProperty("redirectUrl", "student-dashboard.html");
                jsonResponse.addProperty("userName", student.getName());
            } else {
                jsonResponse.addProperty("success", false);
                jsonResponse.addProperty("message", "Invalid email or password");
            }
        } else if ("teacher".equals(userType)) {
            Teacher teacher = teacherDAO.authenticate(email, hashedPassword);
            if (teacher != null) {
                HttpSession session = request.getSession();
                session.setAttribute("user", teacher);
                session.setAttribute("userType", "teacher");
                session.setAttribute("userId", teacher.getId());
                
                jsonResponse.addProperty("success", true);
                jsonResponse.addProperty("message", "Login successful");
                jsonResponse.addProperty("redirectUrl", "teacher-dashboard.html");
                jsonResponse.addProperty("userName", teacher.getName());
            } else {
                jsonResponse.addProperty("success", false);
                jsonResponse.addProperty("message", "Invalid email or password");
            }
        } else {
            jsonResponse.addProperty("success", false);
            jsonResponse.addProperty("message", "Invalid user type");
        }
        
        response.getWriter().write(gson.toJson(jsonResponse));
    }
    
    private void handleLogout(HttpServletRequest request, HttpServletResponse response) 
            throws IOException {
        
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        
        JsonObject jsonResponse = new JsonObject();
        jsonResponse.addProperty("success", true);
        jsonResponse.addProperty("message", "Logout successful");
        jsonResponse.addProperty("redirectUrl", "index.html");
        
        response.getWriter().write(gson.toJson(jsonResponse));
    }
    
    private void handleRegister(HttpServletRequest request, HttpServletResponse response) 
            throws IOException, SQLException {
        
        String userType = request.getParameter("userType");
        
        if ("student".equals(userType)) {
            handleStudentRegistration(request, response);
        } else if ("teacher".equals(userType)) {
            handleTeacherRegistration(request, response);
        } else {
            JsonObject jsonResponse = new JsonObject();
            jsonResponse.addProperty("success", false);
            jsonResponse.addProperty("message", "Invalid user type");
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().write(gson.toJson(jsonResponse));
        }
    }
    
    private void handleStudentRegistration(HttpServletRequest request, HttpServletResponse response) 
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
            student.setPassword(PasswordUtil.hashPassword(password));
            student.setDepartment(department);
            student.setYear(year);
            student.setSemester(semester);
            
            if (studentDAO.addStudent(student)) {
                jsonResponse.addProperty("success", true);
                jsonResponse.addProperty("message", "Student registration successful");
                jsonResponse.addProperty("redirectUrl", "student-login.html");
            } else {
                jsonResponse.addProperty("success", false);
                jsonResponse.addProperty("message", "Failed to register student");
            }
            
        } catch (NumberFormatException e) {
            jsonResponse.addProperty("success", false);
            jsonResponse.addProperty("message", "Invalid year or semester format");
        }
        
        response.getWriter().write(gson.toJson(jsonResponse));
    }
    
    private void handleTeacherRegistration(HttpServletRequest request, HttpServletResponse response) 
            throws IOException, SQLException {
        
        String name = request.getParameter("name");
        String email = request.getParameter("email");
        String password = request.getParameter("password");
        String department = request.getParameter("department");
        
        JsonObject jsonResponse = new JsonObject();
        
        if (name == null || email == null || password == null || department == null) {
            jsonResponse.addProperty("success", false);
            jsonResponse.addProperty("message", "Missing required parameters");
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().write(gson.toJson(jsonResponse));
            return;
        }
        
        Teacher teacher = new Teacher();
        teacher.setName(name);
        teacher.setEmail(email);
        teacher.setPassword(PasswordUtil.hashPassword(password));
        teacher.setDepartment(department);
        
        if (teacherDAO.addTeacher(teacher)) {
            jsonResponse.addProperty("success", true);
            jsonResponse.addProperty("message", "Teacher registration successful");
            jsonResponse.addProperty("redirectUrl", "teacher-login.html");
        } else {
            jsonResponse.addProperty("success", false);
            jsonResponse.addProperty("message", "Failed to register teacher");
        }
        
        response.getWriter().write(gson.toJson(jsonResponse));
    }
    
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        String pathInfo = request.getPathInfo();
        
        if ("/check-session".equals(pathInfo)) {
            checkSession(request, response);
        } else {
            response.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
        }
    }
    
    private void checkSession(HttpServletRequest request, HttpServletResponse response) 
            throws IOException {
        
        HttpSession session = request.getSession(false);
        JsonObject jsonResponse = new JsonObject();
        
        if (session != null && session.getAttribute("user") != null) {
            jsonResponse.addProperty("loggedIn", true);
            jsonResponse.addProperty("userType", (String) session.getAttribute("userType"));
            jsonResponse.addProperty("userName", ((com.examseating.model.User) session.getAttribute("user")).getName());
        } else {
            jsonResponse.addProperty("loggedIn", false);
        }
        
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write(gson.toJson(jsonResponse));
    }
}
