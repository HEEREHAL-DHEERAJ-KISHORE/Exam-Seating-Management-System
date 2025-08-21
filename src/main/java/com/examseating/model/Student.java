package com.examseating.model;

public class Student extends User {
    private String rollNo;
    private String department;
    private int year;
    private int semester;
    
    public Student() {}
    
    public Student(int id, String name, String email, String password, String rollNo, String department, int year, int semester) {
        super(id, name, email, password);
        this.rollNo = rollNo;
        this.department = department;
        this.year = year;
        this.semester = semester;
    }
    
    // Getters and Setters
    public String getRollNo() {
        return rollNo;
    }
    
    public void setRollNo(String rollNo) {
        this.rollNo = rollNo;
    }
    
    public String getDepartment() {
        return department;
    }
    
    public void setDepartment(String department) {
        this.department = department;
    }
    
    public int getYear() {
        return year;
    }
    
    public void setYear(int year) {
        this.year = year;
    }
    
    public int getSemester() {
        return semester;
    }
    
    public void setSemester(int semester) {
        this.semester = semester;
    }
    
    @Override
    public String toString() {
        return "Student{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", email='" + email + '\'' +
                ", rollNo='" + rollNo + '\'' +
                ", department='" + department + '\'' +
                ", year=" + year +
                ", semester=" + semester +
                '}';
    }
}
