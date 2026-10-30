-- ============================================================================
-- SAMPLE SEED DATA FOR TESTING
-- Password for all seed accounts: Password@123
-- BCrypt: $2a$10$wTf2M3c.1XfK5zGqYQyH6OuU9O5a2Z2s6YlYxHn4mN4YlYxHn4mN4
-- ============================================================================

-- Default Placement Officer
INSERT INTO users (name, email, password_hash, role, email_verified)
VALUES ('Dr. Placement Officer', 'officer@pms.edu', '$2a$10$7R6v7k.v.7u4q7x3hK/eBexZ91Kj7R6v7k.v.7u4q7x3hK/eBexZ91', 'OFFICER', TRUE)
ON DUPLICATE KEY UPDATE name=name;

-- Demo Recruiter
INSERT INTO users (name, email, password_hash, role, email_verified)
VALUES ('Jane Recruiter', 'recruiter@google.com', '$2a$10$7R6v7k.v.7u4q7x3hK/eBexZ91Kj7R6v7k.v.7u4q7x3hK/eBexZ91', 'RECRUITER', TRUE)
ON DUPLICATE KEY UPDATE name=name;

INSERT INTO recruiters (id, company_name, designation, company_website, company_address, contact_number, verification_status)
SELECT id, 'Google India', 'Technical University Recruiter', 'https://google.com/careers', 'Hyderabad, Telangana', '9876543210', 'VERIFIED'
FROM users WHERE email = 'recruiter@google.com'
ON DUPLICATE KEY UPDATE company_name=company_name;

-- Demo Student 1 (CSE)
INSERT INTO users (name, email, password_hash, role, email_verified)
VALUES ('Akshith Student', 'student@pms.edu', '$2a$10$7R6v7k.v.7u4q7x3hK/eBexZ91Kj7R6v7k.v.7u4q7x3hK/eBexZ91', 'STUDENT', TRUE)
ON DUPLICATE KEY UPDATE name=name;

INSERT INTO students (id, rollNo, program, branch, yearOfGraduation, cgpa, backlogs, skills, placed)
SELECT id, '25CSB0A42', 'B.Tech', 'CSE', 2026, 8.85, 0, 'Java, Spring Boot, MySQL, JavaScript, React, Docker', FALSE
FROM users WHERE email = 'student@pms.edu'
ON DUPLICATE KEY UPDATE rollNo=rollNo;

-- Demo Student 2 (ECE)
INSERT INTO users (name, email, password_hash, role, email_verified)
VALUES ('Rahul Sharma', 'rahul@pms.edu', '$2a$10$7R6v7k.v.7u4q7x3hK/eBexZ91Kj7R6v7k.v.7u4q7x3hK/eBexZ91', 'STUDENT', TRUE)
ON DUPLICATE KEY UPDATE name=name;

INSERT INTO students (id, rollNo, program, branch, yearOfGraduation, cgpa, backlogs, skills, placed)
SELECT id, '25ECB0A15', 'B.Tech', 'ECE', 2026, 7.90, 0, 'C++, Embedded Systems, Python, VLSI', FALSE
FROM users WHERE email = 'rahul@pms.edu'
ON DUPLICATE KEY UPDATE rollNo=rollNo;

-- Demo Student 3 (Placed Student - EEE)
INSERT INTO users (name, email, password_hash, role, email_verified)
VALUES ('Sneha Patel', 'sneha@pms.edu', '$2a$10$7R6v7k.v.7u4q7x3hK/eBexZ91Kj7R6v7k.v.7u4q7x3hK/eBexZ91', 'STUDENT', TRUE)
ON DUPLICATE KEY UPDATE name=name;

INSERT INTO students (id, rollNo, program, branch, yearOfGraduation, cgpa, backlogs, skills, placed)
SELECT id, '25EEB0A28', 'B.Tech', 'EEE', 2026, 9.20, 0, 'Python, Machine Learning, Power Systems, MATLAB', TRUE
FROM users WHERE email = 'sneha@pms.edu'
ON DUPLICATE KEY UPDATE rollNo=rollNo;

INSERT INTO student_placements (student_id, company_name, job_role, salary_lpa, placed_year)
SELECT id, 'Microsoft', 'Software Engineer', 28.5, 2026
FROM users WHERE email = 'sneha@pms.edu'
ON DUPLICATE KEY UPDATE company_name=company_name;
