package com.examseating.util;

import com.examseating.model.ExamHall;
import com.examseating.model.SeatingArrangement;
import com.examseating.model.Student;

import java.util.*;

public class SeatingAlgorithm {
    
    /**
     * Generates seating arrangements for students in a given exam
     * @param students List of students to assign seats
     * @param examHalls List of available exam halls
     * @param examId ID of the exam
     * @return List of seating arrangements
     */
    public static List<SeatingArrangement> generateSeatingArrangements(
            List<Student> students, 
            List<ExamHall> examHalls, 
            int examId) {
        
        List<SeatingArrangement> arrangements = new ArrayList<>();
        
        if (students == null || students.isEmpty() || examHalls == null || examHalls.isEmpty()) {
            return arrangements;
        }
        
        // Calculate total capacity
        int totalCapacity = examHalls.stream().mapToInt(ExamHall::getCapacity).sum();
        
        if (students.size() > totalCapacity) {
            throw new RuntimeException("Not enough seats for all students");
        }
        
        // Shuffle students for random assignment
        List<Student> shuffledStudents = new ArrayList<>(students);
        Collections.shuffle(shuffledStudents);
        
        // Assign students to halls
        int studentIndex = 0;
        for (ExamHall hall : examHalls) {
            if (studentIndex >= shuffledStudents.size()) {
                break;
            }
            
            int studentsInThisHall = Math.min(hall.getCapacity(), shuffledStudents.size() - studentIndex);
            List<Student> hallStudents = shuffledStudents.subList(studentIndex, studentIndex + studentsInThisHall);
            
            // Generate seating for this hall
            List<SeatingArrangement> hallArrangements = generateHallSeating(
                hallStudents, hall, examId, studentIndex);
            arrangements.addAll(hallArrangements);
            
            studentIndex += studentsInThisHall;
        }
        
        return arrangements;
    }
    
    /**
     * Generates seating arrangements for students in a specific hall
     */
    private static List<SeatingArrangement> generateHallSeating(
            List<Student> students, 
            ExamHall hall, 
            int examId, 
            int startIndex) {
        
        List<SeatingArrangement> arrangements = new ArrayList<>();
        
        // Calculate hall dimensions (assuming rectangular layout)
        int totalSeats = hall.getCapacity();
        int rows = (int) Math.ceil(Math.sqrt(totalSeats));
        int cols = (int) Math.ceil((double) totalSeats / rows);
        
        // Create available seats grid
        boolean[][] occupiedSeats = new boolean[rows][cols];
        
        // Assign students to seats with proper spacing
        for (int i = 0; i < students.size(); i++) {
            Student student = students.get(i);
            
            // Find available seat with maximum spacing
            int[] seat = findOptimalSeat(occupiedSeats, rows, cols);
            
            if (seat != null) {
                int seatNumber = startIndex + i + 1;
                int row = seat[0];
                int col = seat[1];
                
                SeatingArrangement arrangement = new SeatingArrangement(
                    examId, student.getId(), hall.getId(), seatNumber, row + 1, col + 1);
                arrangements.add(arrangement);
                
                // Mark seat as occupied
                occupiedSeats[row][col] = true;
            }
        }
        
        return arrangements;
    }
    
    /**
     * Finds the optimal seat with maximum distance from other occupied seats
     */
    private static int[] findOptimalSeat(boolean[][] occupiedSeats, int rows, int cols) {
        int[] bestSeat = null;
        double maxDistance = -1;
        
        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                if (!occupiedSeats[row][col]) {
                    double minDistance = calculateMinDistance(row, col, occupiedSeats, rows, cols);
                    if (minDistance > maxDistance) {
                        maxDistance = minDistance;
                        bestSeat = new int[]{row, col};
                    }
                }
            }
        }
        
        return bestSeat;
    }
    
    /**
     * Calculates the minimum distance from a seat to any occupied seat
     */
    private static double calculateMinDistance(int row, int col, boolean[][] occupiedSeats, int rows, int cols) {
        double minDistance = Double.MAX_VALUE;
        
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                if (occupiedSeats[r][c]) {
                    double distance = Math.sqrt(Math.pow(row - r, 2) + Math.pow(col - c, 2));
                    minDistance = Math.min(minDistance, distance);
                }
            }
        }
        
        return minDistance == Double.MAX_VALUE ? 0 : minDistance;
    }
    
    /**
     * Validates seating arrangements to ensure no duplicates
     */
    public static boolean validateSeatingArrangements(List<SeatingArrangement> arrangements) {
        Set<String> seatKeys = new HashSet<>();
        Set<Integer> studentKeys = new HashSet<>();
        
        for (SeatingArrangement arrangement : arrangements) {
            // Check for duplicate seats
            String seatKey = arrangement.getExamId() + "-" + arrangement.getHallId() + "-" + arrangement.getSeatNumber();
            if (seatKeys.contains(seatKey)) {
                return false;
            }
            seatKeys.add(seatKey);
            
            // Check for duplicate student assignments
            if (studentKeys.contains(arrangement.getStudentId())) {
                return false;
            }
            studentKeys.add(arrangement.getStudentId());
        }
        
        return true;
    }
}
