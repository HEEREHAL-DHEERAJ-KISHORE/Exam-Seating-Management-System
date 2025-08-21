-- Exam Seating Management System Database Schema
-- Create database
CREATE DATABASE IF NOT EXISTS exam_seating_db;
USE exam_seating_db;

-- Teachers table
CREATE TABLE teachers (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    department VARCHAR(100),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- Students table
CREATE TABLE students (
    id INT PRIMARY KEY AUTO_INCREMENT,
    roll_no VARCHAR(20) UNIQUE NOT NULL,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    department VARCHAR(100) NOT NULL,
    year INT NOT NULL,
    semester INT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- Exam halls table
CREATE TABLE exam_halls (
    id INT PRIMARY KEY AUTO_INCREMENT,
    hall_name VARCHAR(100) NOT NULL,
    capacity INT NOT NULL,
    building VARCHAR(100),
    floor INT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Exams table
CREATE TABLE exams (
    id INT PRIMARY KEY AUTO_INCREMENT,
    subject VARCHAR(100) NOT NULL,
    exam_date DATE NOT NULL,
    start_time TIME NOT NULL,
    end_time TIME NOT NULL,
    duration INT NOT NULL, -- in minutes
    total_marks INT NOT NULL,
    created_by INT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (created_by) REFERENCES teachers(id) ON DELETE CASCADE
);

-- Exam hall assignments
CREATE TABLE exam_hall_assignments (
    id INT PRIMARY KEY AUTO_INCREMENT,
    exam_id INT NOT NULL,
    hall_id INT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (exam_id) REFERENCES exams(id) ON DELETE CASCADE,
    FOREIGN KEY (hall_id) REFERENCES exam_halls(id) ON DELETE CASCADE
);

-- Seating arrangements
CREATE TABLE seating_arrangements (
    id INT PRIMARY KEY AUTO_INCREMENT,
    exam_id INT NOT NULL,
    student_id INT NOT NULL,
    hall_id INT NOT NULL,
    seat_number INT NOT NULL,
    seat_row INT NOT NULL,
    seat_column INT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (exam_id) REFERENCES exams(id) ON DELETE CASCADE,
    FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE,
    FOREIGN KEY (hall_id) REFERENCES exam_halls(id) ON DELETE CASCADE,
    UNIQUE KEY unique_seat (exam_id, hall_id, seat_number),
    UNIQUE KEY unique_student_exam (exam_id, student_id)
);

-- Insert sample data
INSERT INTO teachers (name, email, password, department) VALUES
('Admin Teacher', 'admin@university.edu', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVEFDa', 'Computer Science'),
('John Doe', 'john.doe@university.edu', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVEFDa', 'Mathematics'),
('Jane Smith', 'jane.smith@university.edu', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVEFDa', 'Physics');

INSERT INTO students (roll_no, name, email, password, department, year, semester) VALUES
('CS001', 'Alice Johnson', 'alice.johnson@student.edu', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVEFDa', 'Computer Science', 3, 5),
('CS002', 'Bob Wilson', 'bob.wilson@student.edu', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVEFDa', 'Computer Science', 3, 5),
('CS003', 'Carol Brown', 'carol.brown@student.edu', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVEFDa', 'Computer Science', 3, 5),
('CS004', 'David Lee', 'david.lee@student.edu', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVEFDa', 'Computer Science', 3, 5),
('CS005', 'Eva Davis', 'eva.davis@student.edu', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVEFDa', 'Computer Science', 3, 5),
('MATH001', 'Frank Miller', 'frank.miller@student.edu', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVEFDa', 'Mathematics', 2, 3),
('MATH002', 'Grace Taylor', 'grace.taylor@student.edu', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVEFDa', 'Mathematics', 2, 3),
('PHY001', 'Henry Anderson', 'henry.anderson@student.edu', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVEFDa', 'Physics', 4, 7);

INSERT INTO exam_halls (hall_name, capacity, building, floor) VALUES
('Hall A', 50, 'Main Building', 1),
('Hall B', 40, 'Main Building', 1),
('Hall C', 60, 'Science Building', 2),
('Hall D', 30, 'Science Building', 2);

INSERT INTO exams (subject, exam_date, start_time, end_time, duration, total_marks, created_by) VALUES
('Data Structures', '2024-01-15', '09:00:00', '12:00:00', 180, 100, 1),
('Calculus', '2024-01-16', '14:00:00', '17:00:00', 180, 100, 2),
('Quantum Mechanics', '2024-01-17', '10:00:00', '13:00:00', 180, 100, 3);

INSERT INTO exam_hall_assignments (exam_id, hall_id) VALUES
(1, 1), (1, 2), -- Data Structures in Hall A and B
(2, 3), -- Calculus in Hall C
(3, 4); -- Quantum Mechanics in Hall D

-- Create indexes for better performance
CREATE INDEX idx_students_roll_no ON students(roll_no);
CREATE INDEX idx_students_department ON students(department);
CREATE INDEX idx_exams_date ON exams(exam_date);
CREATE INDEX idx_seating_exam ON seating_arrangements(exam_id);
CREATE INDEX idx_seating_student ON seating_arrangements(student_id);
CREATE INDEX idx_seating_hall ON seating_arrangements(hall_id);
