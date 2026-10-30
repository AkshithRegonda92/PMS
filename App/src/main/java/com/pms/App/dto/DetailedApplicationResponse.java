package com.pms.App.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class DetailedApplicationResponse {
    private Long applicationId;
    private int studentId;
    private String studentName;
    private String studentEmail;
    private String studentRollNo;
    private String studentBranch;
    private double studentCgpa;
    private int studentBacklogs;
    private String studentResumePath;

    private Long driveId;
    private String companyName;
    private String jobRole;
    private double salaryLpa;
    private String jobLocation;
    private LocalDate driveDate;
    private LocalDate applicationDeadline;

    private LocalDateTime applicationDate;
    private String status;

    public DetailedApplicationResponse() {}

    public Long getApplicationId() { return applicationId; }
    public void setApplicationId(Long applicationId) { this.applicationId = applicationId; }

    public int getStudentId() { return studentId; }
    public void setStudentId(int studentId) { this.studentId = studentId; }

    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }

    public String getStudentEmail() { return studentEmail; }
    public void setStudentEmail(String studentEmail) { this.studentEmail = studentEmail; }

    public String getStudentRollNo() { return studentRollNo; }
    public void setStudentRollNo(String studentRollNo) { this.studentRollNo = studentRollNo; }

    public String getStudentBranch() { return studentBranch; }
    public void setStudentBranch(String studentBranch) { this.studentBranch = studentBranch; }

    public double getStudentCgpa() { return studentCgpa; }
    public void setStudentCgpa(double studentCgpa) { this.studentCgpa = studentCgpa; }

    public int getStudentBacklogs() { return studentBacklogs; }
    public void setStudentBacklogs(int studentBacklogs) { this.studentBacklogs = studentBacklogs; }

    public String getStudentResumePath() { return studentResumePath; }
    public void setStudentResumePath(String studentResumePath) { this.studentResumePath = studentResumePath; }

    public Long getDriveId() { return driveId; }
    public void setDriveId(Long driveId) { this.driveId = driveId; }

    public String getCompanyName() { return companyName; }
    public void setCompanyName(String companyName) { this.companyName = companyName; }

    public String getJobRole() { return jobRole; }
    public void setJobRole(String jobRole) { this.jobRole = jobRole; }

    public double getSalaryLpa() { return salaryLpa; }
    public void setSalaryLpa(double salaryLpa) { this.salaryLpa = salaryLpa; }

    public String getJobLocation() { return jobLocation; }
    public void setJobLocation(String jobLocation) { this.jobLocation = jobLocation; }

    public LocalDate getDriveDate() { return driveDate; }
    public void setDriveDate(LocalDate driveDate) { this.driveDate = driveDate; }

    public LocalDate getApplicationDeadline() { return applicationDeadline; }
    public void setApplicationDeadline(LocalDate applicationDeadline) { this.applicationDeadline = applicationDeadline; }

    public LocalDateTime getApplicationDate() { return applicationDate; }
    public void setApplicationDate(LocalDateTime applicationDate) { this.applicationDate = applicationDate; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
