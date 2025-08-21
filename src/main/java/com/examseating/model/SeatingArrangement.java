package com.examseating.model;

import java.sql.Timestamp;

public class SeatingArrangement {
    private int id;
    private int examId;
    private int studentId;
    private int hallId;
    private int seatNumber;
    private int rowNumber;
    private int columnNumber;
    private Timestamp createdAt;
    
    // Additional fields for display
    private String studentName;
    private String studentRollNo;
    private String examSubject;
    private String hallName;
    private String building;
    
    public SeatingArrangement() {}
    
    public SeatingArrangement(int examId, int studentId, int hallId, int seatNumber, int rowNumber, int columnNumber) {
        this.examId = examId;
        this.studentId = studentId;
        this.hallId = hallId;
        this.seatNumber = seatNumber;
        this.rowNumber = rowNumber;
        this.columnNumber = columnNumber;
    }
    
    // Getters and Setters
    public int getId() {
        return id;
    }
    
    public void setId(int id) {
        this.id = id;
    }
    
    public int getExamId() {
        return examId;
    }
    
    public void setExamId(int examId) {
        this.examId = examId;
    }
    
    public int getStudentId() {
        return studentId;
    }
    
    public void setStudentId(int studentId) {
        this.studentId = studentId;
    }
    
    public int getHallId() {
        return hallId;
    }
    
    public void setHallId(int hallId) {
        this.hallId = hallId;
    }
    
    public int getSeatNumber() {
        return seatNumber;
    }
    
    public void setSeatNumber(int seatNumber) {
        this.seatNumber = seatNumber;
    }
    
    public int getSeatRow() {
        return rowNumber;
    }
    
    public void setSeatRow(int rowNumber) {
        this.rowNumber = rowNumber;
    }
    
    public int getSeatColumn() {
        return columnNumber;
    }
    
    public void setSeatColumn(int columnNumber) {
        this.columnNumber = columnNumber;
    }
    
    public Timestamp getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }
    
    public String getStudentName() {
        return studentName;
    }
    
    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }
    
    public String getStudentRollNo() {
        return studentRollNo;
    }
    
    public void setStudentRollNo(String studentRollNo) {
        this.studentRollNo = studentRollNo;
    }
    
    public String getExamSubject() {
        return examSubject;
    }
    
    public void setExamSubject(String examSubject) {
        this.examSubject = examSubject;
    }
    
    public String getHallName() {
        return hallName;
    }
    
    public void setHallName(String hallName) {
        this.hallName = hallName;
    }
    
    public String getBuilding() {
        return building;
    }
    
    public void setBuilding(String building) {
        this.building = building;
    }
    
    @Override
    public String toString() {
        return "SeatingArrangement{" +
                "id=" + id +
                ", examId=" + examId +
                ", studentId=" + studentId +
                ", hallId=" + hallId +
                ", seatNumber=" + seatNumber +
                ", rowNumber=" + rowNumber +
                ", columnNumber=" + columnNumber +
                '}';
    }
}
