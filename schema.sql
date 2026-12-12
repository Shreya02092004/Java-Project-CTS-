CREATE DATABASE IF NOT EXISTS cert_verify_db;
USE cert_verify_db;

CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(120) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    roll_number VARCHAR(50) UNIQUE,
    department VARCHAR(100),
    role VARCHAR(20) NOT NULL DEFAULT 'STUDENT',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS certificates (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    certificate_code VARCHAR(40) UNIQUE,
    student_id BIGINT NOT NULL,
    certificate_type VARCHAR(100) NOT NULL,
    course_name VARCHAR(150) NOT NULL,
    issue_date DATE,
    remarks VARCHAR(255),
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    digital_hash VARCHAR(64),
    verified_by BIGINT,
    requested_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_student FOREIGN KEY (student_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_admin FOREIGN KEY (verified_by) REFERENCES users(id) ON DELETE SET NULL
);
