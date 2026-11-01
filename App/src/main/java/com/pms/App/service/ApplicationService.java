package com.pms.App.service;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.pms.App.dto.DetailedApplicationResponse;
import com.pms.App.model.Application;
import com.pms.App.model.PlacementDrive;
import com.pms.App.model.Student;
import com.pms.App.repository.ApplicationRepository;
import com.pms.App.repository.PlacementDriveRepository;
import com.pms.App.repository.StudentRepository;

@Service
public class ApplicationService {

    private final ApplicationRepository applicationRepository;
    private final PlacementDriveRepository placementDriveRepository;
    private final StudentRepository studentRepository;

    public ApplicationService(
            ApplicationRepository applicationRepository,
            PlacementDriveRepository placementDriveRepository,
            StudentRepository studentRepository) {
        this.applicationRepository = applicationRepository;
        this.placementDriveRepository = placementDriveRepository;
        this.studentRepository = studentRepository;
    }

    public Application applyForDrive(int studentId, long driveId) {
        PlacementDrive drive = placementDriveRepository.getDriveById(driveId);

        if (drive == null) {
            throw new IllegalArgumentException("Placement drive not found.");
        }

        if (!"OPEN".equalsIgnoreCase(drive.getStatus())) {
            throw new IllegalStateException("Applications are closed for this drive.");
        }

        if (drive.getApplicationDeadline() != null && drive.getApplicationDeadline().isBefore(LocalDate.now())) {
            throw new IllegalStateException("The application deadline has passed.");
        }

        Student student = studentRepository.findStudentByUserId(studentId);

        if (student == null) {
            throw new IllegalStateException("Student profile not found. Please complete your profile first.");
        }

        if (student.getCgpa() < drive.getMinimumCgpa()) {
            throw new IllegalStateException(String.format("Minimum CGPA requirement is %.2f. Your CGPA is %.2f.",
                    drive.getMinimumCgpa(), student.getCgpa()));
        }

        if (student.getBacklogs() > drive.getMaximumBacklogs()) {
            throw new IllegalStateException(String.format("Maximum backlogs allowed is %d. You have %d.",
                    drive.getMaximumBacklogs(), student.getBacklogs()));
        }

        String dept = drive.getEligibleDepartment();
        if (dept != null && !dept.equalsIgnoreCase("ALL")) {
            List<String> allowedBranches = Arrays.stream(dept.split(","))
                    .map(String::trim)
                    .map(String::toUpperCase)
                    .toList();

            if (!allowedBranches.contains(student.getBranch().name().toUpperCase())) {
                throw new IllegalStateException(String.format("Your branch (%s) is not eligible for this drive.",
                        student.getBranch().name()));
            }
        }

        if (drive.getGraduationYear() > 0 && student.getYearOfGraduation() != drive.getGraduationYear()) {
            throw new IllegalStateException(String.format("This drive is open only for graduating batch %d.",
                    drive.getGraduationYear()));
        }

        if (applicationRepository.hasAlreadyApplied(studentId, driveId)) {
            throw new IllegalStateException("You have already applied for this placement drive.");
        }

        Application application = new Application();
        application.setStudentId(studentId);
        application.setDriveId(driveId);

        return applicationRepository.saveApplication(application);
    }

    public List<DetailedApplicationResponse> getMyApplications(int studentId) {
        return applicationRepository.getDetailedApplicationsByStudentId(studentId);
    }

    public List<DetailedApplicationResponse> getAllApplications(Long driveId, String status, String search) {
        return applicationRepository.getAllApplicationsDetailed(driveId, status, search);
    }

    @Transactional
    public void updateApplicationStatus(long applicationId, String status) {
        if (status == null || status.trim().isEmpty()) {
            throw new IllegalArgumentException("Status cannot be empty.");
        }

        status = status.trim().toUpperCase();

        int rows = applicationRepository.updateStatus(applicationId, status);
        if (rows == 0) {
            throw new IllegalArgumentException("Application not found.");
        }

        // If marked as SELECTED, automatically record placement!
        if ("SELECTED".equals(status)) {
            DetailedApplicationResponse app = applicationRepository.getApplicationById(applicationId);
            if (app != null) {
                int currentYear = app.getDriveDate() != null ? app.getDriveDate().getYear() : LocalDate.now().getYear();
                applicationRepository.recordPlacement(
                        app.getStudentId(),
                        app.getCompanyName(),
                        app.getJobRole(),
                        app.getSalaryLpa(),
                        currentYear,
                        app.getDriveId()
                );
            }
        }
    }

    @Transactional
    public int bulkUpdateStatus(List<Long> applicationIds, String status) {
        if (applicationIds == null || applicationIds.isEmpty()) {
            return 0;
        }

        if (status == null || status.trim().isEmpty()) {
            throw new IllegalArgumentException("Status cannot be empty.");
        }

        status = status.trim().toUpperCase();

        int count = applicationRepository.bulkUpdateStatus(applicationIds, status);

        if ("SELECTED".equals(status)) {
            for (Long appId : applicationIds) {
                DetailedApplicationResponse app = applicationRepository.getApplicationById(appId);
                if (app != null) {
                    int currentYear = app.getDriveDate() != null ? app.getDriveDate().getYear() : LocalDate.now().getYear();
                    applicationRepository.recordPlacement(
                            app.getStudentId(),
                            app.getCompanyName(),
                            app.getJobRole(),
                            app.getSalaryLpa(),
                            currentYear,
                            app.getDriveId()
                    );
                }
            }
        }

        return count;
    }

    @Transactional
    public int syncRecruiterShortlist(Long driveId) {
        return applicationRepository.syncRecruiterShortlistForDrive(driveId);
    }
}