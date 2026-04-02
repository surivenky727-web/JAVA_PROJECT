CREATE DATABASE outpass_db;
USE outpass_db;

CREATE TABLE students (
    student_id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100),
    email VARCHAR(100) UNIQUE,
    password VARCHAR(100)
);

CREATE TABLE outpass_requests (
    request_id INT AUTO_INCREMENT PRIMARY KEY,
    student_id INT,
    reason VARCHAR(255),
    start_date DATE,
    end_date DATE,
    status VARCHAR(20),
    FOREIGN KEY (student_id) REFERENCES students(student_id)
);
