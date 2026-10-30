-- ============================================================================
-- Placement Management System (PMS) - Database Schema
-- Database: PMS_DB
-- ============================================================================

CREATE DATABASE IF NOT EXISTS PMS_DB;
USE PMS_DB;

-- 1. USERS TABLE
CREATE TABLE IF NOT EXISTS users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL, -- 'STUDENT', 'RECRUITER', 'OFFICER'
    email_verified BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 2. STUDENTS TABLE
CREATE TABLE IF NOT EXISTS students (
    id INT PRIMARY KEY,
    rollNo VARCHAR(50) NOT NULL,
    program VARCHAR(50) NOT NULL,
    branch VARCHAR(50) NOT NULL,
    yearOfGraduation INT NOT NULL,
    cgpa DOUBLE NOT NULL,
    backlogs INT NOT NULL DEFAULT 0,
    skills TEXT,
    resumePath VARCHAR(255),
    placed BOOLEAN DEFAULT FALSE,
    CONSTRAINT fk_student_user FOREIGN KEY (id) REFERENCES users(id) ON DELETE CASCADE
);

-- 3. RECRUITERS TABLE
CREATE TABLE IF NOT EXISTS recruiters (
    id INT PRIMARY KEY,
    company_name VARCHAR(100) NOT NULL,
    designation VARCHAR(100) NOT NULL,
    company_website VARCHAR(255),
    company_address VARCHAR(255),
    contact_number VARCHAR(20) NOT NULL,
    verification_status VARCHAR(50) DEFAULT 'PENDING',
    CONSTRAINT fk_recruiter_user FOREIGN KEY (id) REFERENCES users(id) ON DELETE CASCADE
);

-- 4. PLACEMENT REQUESTS TABLE (Submitted by Recruiters)
CREATE TABLE IF NOT EXISTS placement_requests (
    id INT AUTO_INCREMENT PRIMARY KEY,
    recruiter_id INT NOT NULL,
    company VARCHAR(100) NOT NULL,
    job_role VARCHAR(100) NOT NULL,
    salary INT NOT NULL,
    openings INT NOT NULL,
    min_cgpa DOUBLE NOT NULL,
    eligible_branches VARCHAR(255) NOT NULL,
    required_skills VARCHAR(500),
    job_description TEXT NOT NULL,
    status VARCHAR(50) DEFAULT 'PENDING', -- 'PENDING', 'APPROVED', 'REJECTED'
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_request_recruiter FOREIGN KEY (recruiter_id) REFERENCES recruiters(id) ON DELETE CASCADE
);

-- 5. PLACEMENT DRIVES TABLE (Managed by Placement Officers)
CREATE TABLE IF NOT EXISTS placement_drives (
    drive_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    request_id INT NULL,
    company_name VARCHAR(100) NOT NULL,
    job_role VARCHAR(100) NOT NULL,
    job_description TEXT,
    minimum_cgpa DOUBLE NOT NULL,
    maximum_backlogs INT NOT NULL DEFAULT 0,
    eligible_department VARCHAR(100) NOT NULL,
    graduation_year INT NOT NULL,
    application_deadline DATE NOT NULL,
    drive_date DATE,
    job_location VARCHAR(100),
    salary_lpa DOUBLE NOT NULL,
    status VARCHAR(50) DEFAULT 'OPEN', -- 'OPEN', 'CLOSED', 'COMPLETED'
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_drive_request FOREIGN KEY (request_id) REFERENCES placement_requests(id) ON DELETE SET NULL
);

-- 6. PLACEMENT APPLICATIONS TABLE (Students applying for drives)
CREATE TABLE IF NOT EXISTS placement_applications (
    application_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id INT NOT NULL,
    drive_id BIGINT NOT NULL,
    application_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    status VARCHAR(50) DEFAULT 'APPLIED', -- 'APPLIED', 'SHORTLISTED', 'SELECTED', 'REJECTED'
    CONSTRAINT fk_app_student FOREIGN KEY (student_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_app_drive FOREIGN KEY (drive_id) REFERENCES placement_drives(drive_id) ON DELETE CASCADE,
    CONSTRAINT unique_student_drive UNIQUE (student_id, drive_id)
);

-- 7. SHORTLISTED STUDENTS TABLE (Recruiters shortlisting eligible students)
CREATE TABLE IF NOT EXISTS shortlisted_students (
    id INT AUTO_INCREMENT PRIMARY KEY,
    request_id INT NOT NULL,
    student_id INT NOT NULL,
    status VARCHAR(50) DEFAULT 'SHORTLISTED',
    shortlisted_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_shortlist_request FOREIGN KEY (request_id) REFERENCES placement_requests(id) ON DELETE CASCADE,
    CONSTRAINT fk_shortlist_student FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE,
    CONSTRAINT unique_request_student UNIQUE (request_id, student_id)
);

-- 8. STUDENT PLACEMENTS TABLE (Tracking placed students & statistics)
CREATE TABLE IF NOT EXISTS student_placements (
    id INT AUTO_INCREMENT PRIMARY KEY,
    student_id INT NOT NULL UNIQUE,
    company_name VARCHAR(100) NOT NULL,
    job_role VARCHAR(100) NOT NULL,
    salary_lpa DOUBLE NOT NULL,
    placed_year INT NOT NULL,
    drive_id BIGINT NULL,
    placed_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_placement_student FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE,
    CONSTRAINT fk_placement_drive FOREIGN KEY (drive_id) REFERENCES placement_drives(drive_id) ON DELETE SET NULL
);

-- ============================================================================
-- INDEXES FOR FAST QUERYING AND RETRIEVAL PERFORMANCE
-- ============================================================================
CREATE INDEX idx_users_email ON users(email);
CREATE INDEX idx_students_branch ON students(branch);
CREATE INDEX idx_students_cgpa ON students(cgpa);
CREATE INDEX idx_drives_status ON placement_drives(status);
CREATE INDEX idx_requests_status ON placement_requests(status);
CREATE INDEX idx_apps_student ON placement_applications(student_id);
CREATE INDEX idx_apps_drive ON placement_applications(drive_id);
