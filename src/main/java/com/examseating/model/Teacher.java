package com.examseating.model;

public class Teacher extends User {
    private String department;
    
    public Teacher() {}
    
    public Teacher(int id, String name, String email, String password, String department) {
        super(id, name, email, password);
        this.department = department;
    }
    
    // Getters and Setters
    public String getDepartment() {
        return department;
    }
    
    public void setDepartment(String department) {
        this.department = department;
    }
    
    @Override
    public String toString() {
        return "Teacher{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", email='" + email + '\'' +
                ", department='" + department + '\'' +
                '}';
    }
}
