package com.examseating.model;

import java.sql.Timestamp;

public class ExamHall {
    private int id;
    private String hallName;
    private int capacity;
    private String building;
    private int floor;
    private Timestamp createdAt;
    
    public ExamHall() {}
    
    public ExamHall(int id, String hallName, int capacity, String building, int floor) {
        this.id = id;
        this.hallName = hallName;
        this.capacity = capacity;
        this.building = building;
        this.floor = floor;
    }
    
    // Getters and Setters
    public int getId() {
        return id;
    }
    
    public void setId(int id) {
        this.id = id;
    }
    
    public String getHallName() {
        return hallName;
    }
    
    public void setHallName(String hallName) {
        this.hallName = hallName;
    }
    
    public int getCapacity() {
        return capacity;
    }
    
    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }
    
    public String getBuilding() {
        return building;
    }
    
    public void setBuilding(String building) {
        this.building = building;
    }
    
    public int getFloor() {
        return floor;
    }
    
    public void setFloor(int floor) {
        this.floor = floor;
    }
    
    public Timestamp getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }
    
    @Override
    public String toString() {
        return "ExamHall{" +
                "id=" + id +
                ", hallName='" + hallName + '\'' +
                ", capacity=" + capacity +
                ", building='" + building + '\'' +
                ", floor=" + floor +
                '}';
    }
}
