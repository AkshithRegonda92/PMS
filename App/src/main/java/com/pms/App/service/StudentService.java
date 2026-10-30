package com.pms.App.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.SQLIntegrityConstraintViolationException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.pms.App.dto.DriveWithEligibilityDTO;
import com.pms.App.dto.StudentDetailDTO;
import com.pms.App.dto.UpdateStudentProfileRequest;
import com.pms.App.enums.Branch;
import com.pms.App.enums.Result;
import com.pms.App.model.PlacementDrive;
import com.pms.App.model.PlacementRequest;
import com.pms.App.model.Student;
import com.pms.App.repository.ApplicationRepository;
import com.pms.App.repository.PlacementDriveRepository;
import com.pms.App.repository.PlacementRequestRepository;
import com.pms.App.repository.StudentRepository;

@Service
public class StudentService {

    private final StudentRepository studentRepository;
    private final PlacementDriveRepository placementDriveRepository;
    private final ApplicationRepository applicationRepository;
    private final PlacementRequestRepository placementRequestRepository;

    public StudentService(
            StudentRepository studentRepository,
            PlacementDriveRepository placementDriveRepository,
            ApplicationRepository applicationRepository,
            PlacementRequestRepository placementRequestRepository) {
        this.studentRepository = studentRepository;
        this.placementDriveRepository = placementDriveRepository;
        this.applicationRepository = applicationRepository;
        this.placementRequestRepository = placementRequestRepository;
    }

    public Result saveOrUpdateProfile(UpdateStudentProfileRequest request, int userId) {
        String rollNo = request.getRollNo();
        String program = request.getProgram();
        Branch branch = request.getBranch();
        int yearOfGraduation = request.getYearOfGraduation();
        double cgpa = request.getCgpa();
        int backlogs = request.getBacklogs();
        String skills = request.getSkills();

        if (rollNo == null || rollNo.trim().isEmpty()) return Result.ROLLNO_MISSING;
        if (program == null || program.trim().isEmpty()) return Result.PROGRAM_MISSING;
        if (branch == null) return Result.BRANCH_MISSING;
        if (cgpa < 0 || cgpa > 10) return Result.INVALID_CGPA;
        if (backlogs < 0) return Result.BACKLOGS_INVALID;

        Student student = new Student(
                rollNo.trim(),
                program.trim(),
                branch,
                yearOfGraduation,
                cgpa,
                backlogs,
                skills != null ? skills.trim() : "",
                null,
                false,
                null
        );

        int rows = studentRepository.saveStudent(student, userId);
        return rows >= 1 ? Result.SUCCESS : Result.INTERNAL_SERVER_ERROR;
    }

    // Keep backwards compatibility with existing addStudent method
    public Result addStudent(UpdateStudentProfileRequest request, int userId) throws SQLIntegrityConstraintViolationException {
        return saveOrUpdateProfile(request, userId);
    }

    public Result uploadResume(MultipartFile resume, int userId) throws IOException {
        Path directory = Path.of("uploads", "resumes");
        Files.createDirectories(directory);

        String fileName = userId + "_resume.pdf";
        Path destination = directory.resolve(fileName);

        resume.transferTo(destination);

        int rows = studentRepository.updateResumePath(fileName, userId);
        return rows >= 1 ? Result.SUCCESS : Result.NO_USER_FOUND;
    }

    public Student getStudentByUserId(int userId) {
        return studentRepository.findStudentByUserId(userId);
    }

    public List<PlacementDrive> getEligibleDrives(int userId){
        Student student = studentRepository.findStudentByUserId(userId);
        if (student == null) {
            throw new IllegalStateException("Student profile not found. Please complete your profile.");
        }
        return placementDriveRepository.getEligibleDrives(
                student.getCgpa(),
                student.getBacklogs(),
                student.getBranch().name(),
                student.getYearOfGraduation()
        );
    }

    public List<DriveWithEligibilityDTO> getAllDrivesWithEligibility(int userId) {
        Student student = studentRepository.findStudentByUserId(userId);
        List<PlacementDrive> allDrives = placementDriveRepository.getAllDrives();
        List<DriveWithEligibilityDTO> result = new ArrayList<>();

        for (PlacementDrive drive : allDrives) {
            boolean eligible = true;
            StringBuilder reason = new StringBuilder();

            boolean alreadyApplied = applicationRepository.hasAlreadyApplied(userId, drive.getDriveId());

            if (student == null) {
                eligible = false;
                reason.append("Please complete your student profile to apply.");
            } else {
                if (!"OPEN".equalsIgnoreCase(drive.getStatus())) {
                    eligible = false;
                    reason.append("Drive status is ").append(drive.getStatus()).append(". ");
                }

                if (drive.getApplicationDeadline() != null && drive.getApplicationDeadline().isBefore(LocalDate.now())) {
                    eligible = false;
                    reason.append("Application deadline has passed. ");
                }

                if (student.getCgpa() < drive.getMinimumCgpa()) {
                    eligible = false;
                    reason.append(String.format("Requires min CGPA %.2f (Yours is %.2f). ", drive.getMinimumCgpa(), student.getCgpa()));
                }

                if (student.getBacklogs() > drive.getMaximumBacklogs()) {
                    eligible = false;
                    reason.append(String.format("Max %d backlogs allowed (You have %d). ", drive.getMaximumBacklogs(), student.getBacklogs()));
                }

                if (drive.getGraduationYear() > 0 && student.getYearOfGraduation() != drive.getGraduationYear()) {
                    eligible = false;
                    reason.append(String.format("Open for batch %d (You are %d). ", drive.getGraduationYear(), student.getYearOfGraduation()));
                }

                String dept = drive.getEligibleDepartment();
                if (dept != null && !dept.equalsIgnoreCase("ALL")) {
                    List<String> allowedBranches = Arrays.stream(dept.split(","))
                            .map(String::trim)
                            .map(String::toUpperCase)
                            .toList();

                    if (!allowedBranches.contains(student.getBranch().name().toUpperCase())) {
                        eligible = false;
                        reason.append(String.format("Open for branches: %s. ", dept));
                    }
                }
            }

            if (eligible && reason.isEmpty()) {
                reason.append(alreadyApplied ? "Already applied." : "Eligible to apply.");
            }

            result.add(new DriveWithEligibilityDTO(
                    drive,
                    eligible,
                    reason.toString().trim(),
                    alreadyApplied,
                    alreadyApplied ? "APPLIED" : null
            ));
        }

        return result;
    }

    public List<StudentDetailDTO> searchStudents(String query, String branch, Boolean placed) {
        return studentRepository.searchStudents(query, branch, placed);
    }

    public List<StudentDetailDTO> getEligibleStudentsForRequest(int requestId) {
        PlacementRequest request = placementRequestRepository.findById(requestId);
        if (request == null) {
            throw new IllegalArgumentException("Placement request not found.");
        }

        List<String> branches = new ArrayList<>();
        if (request.getEligibleBranches() != null && !request.getEligibleBranches().equalsIgnoreCase("ALL")) {
            branches = Arrays.stream(request.getEligibleBranches().split(","))
                    .map(String::trim)
                    .toList();
        }

        return studentRepository.findEligibleStudents(request.getMinCgpa(), branches, requestId);
    }
}