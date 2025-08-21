package com.examseating.model;

import java.sql.Date;
import java.sql.Time;

public class Exam {
    private int id;
    private String subject;
    private Date examDate;
    private Time startTime;
    private Time endTime;
    private int duration; // in minutes
    private int totalMarks;
    private int createdBy;
    private String createdByName;
    private String examDateStr;
    private String startTimeStr;
    private String endTimeStr;
    
    public Exam() {}
    
    public Exam(int id, String subject, Date examDate, Time startTime, Time endTime, int duration, int totalMarks, int createdBy) {
        this.id = id;
        this.subject = subject;
        this.examDate = examDate;
        this.startTime = startTime;
        this.endTime = endTime;
        this.duration = duration;
        this.totalMarks = totalMarks;
        this.createdBy = createdBy;
    }
    
    // Getters and Setters
    public int getId() {
        return id;
    }
    
    public void setId(int id) {
        this.id = id;
    }
    
    public String getSubject() {
        return subject;
    }
    
    public void setSubject(String subject) {
        this.subject = subject;
    }
    
    public Date getExamDate() {
        return examDate;
    }
    
    public void setExamDate(Date examDate) {
        this.examDate = examDate;
    }
    
    public Time getStartTime() {
        return startTime;
    }
    
    public void setStartTime(Time startTime) {
        this.startTime = startTime;
    }
    
    public Time getEndTime() {
        return endTime;
    }
    
    public void setEndTime(Time endTime) {
        this.endTime = endTime;
    }
    
    public int getDuration() {
        return duration;
    }
    
    public void setDuration(int duration) {
        this.duration = duration;
    }
    
    public int getTotalMarks() {
        return totalMarks;
    }
    
    public void setTotalMarks(int totalMarks) {
        this.totalMarks = totalMarks;
    }
    
    public int getCreatedBy() {
        return createdBy;
    }
    
    public void setCreatedBy(int createdBy) {
        this.createdBy = createdBy;
    }
    
    public String getCreatedByName() {
        return createdByName;
    }
    
    public void setCreatedByName(String createdByName) {
        this.createdByName = createdByName;
    }
    
    public String getExamDateStr() {
        return examDateStr;
    }
    
    public void setExamDateStr(String examDateStr) {
        this.examDateStr = examDateStr;
    }
    
    public String getStartTimeStr() {
        return startTimeStr;
    }
    
    public void setStartTimeStr(String startTimeStr) {
        this.startTimeStr = startTimeStr;
    }
    
    public String getEndTimeStr() {
        return endTimeStr;
    }
    
    public void setEndTimeStr(String endTimeStr) {
        this.endTimeStr = endTimeStr;
    }
    
    @Override
    public String toString() {
        return "Exam{" +
                "id=" + id +
                ", subject='" + subject + '\'' +
                ", examDate=" + examDate +
                ", startTime=" + startTime +
                ", endTime=" + endTime +
                ", duration=" + duration +
                ", totalMarks=" + totalMarks +
                ", createdBy=" + createdBy +
                '}';
    }
}
