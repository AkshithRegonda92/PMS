package com.pms.App.controller;

import com.pms.App.dto.DetailedApplicationResponse;
import com.pms.App.dto.StatisticsDTO;
import com.pms.App.dto.StudentDetailDTO;
import com.pms.App.model.PlacementDrive;
import com.pms.App.model.PlacementRequest;
import com.pms.App.repository.StatisticsRepository;
import com.pms.App.service.ApplicationService;
import com.pms.App.service.PlacementDriveService;
import com.pms.App.service.PlacementRequestService;
import com.pms.App.service.StudentService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/officer")
public class OfficerController {

    private final PlacementRequestService placementRequestService;
    private final PlacementDriveService placementDriveService;
    private final ApplicationService applicationService;
    private final StudentService studentService;
    private final StatisticsRepository statisticsRepository;

    public OfficerController(
            PlacementRequestService placementRequestService,
            PlacementDriveService placementDriveService,
            ApplicationService applicationService,
            StudentService studentService,
            StatisticsRepository statisticsRepository) {
        this.placementRequestService = placementRequestService;
        this.placementDriveService = placementDriveService;
        this.applicationService = applicationService;
        this.studentService = studentService;
        this.statisticsRepository = statisticsRepository;
    }

    private boolean isOfficer(HttpServletRequest httpRequest) {
        HttpSession session = httpRequest.getSession(false);
        if (session == null) return false;
        String role = (String) session.getAttribute("loggedInUserRole");
        return "OFFICER".equals(role);
    }

    @GetMapping("/placement-requests")
    public ResponseEntity<?> getAllPlacementRequests(HttpServletRequest httpRequest) {
        if (!isOfficer(httpRequest)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("error", "Only placement officers can view recruitment requests."));
        }

        List<PlacementRequest> requests = placementRequestService.getAllRequests();
        return ResponseEntity.ok(requests);
    }

    @PutMapping("/placement-requests/{requestId}/status")
    public ResponseEntity<?> updatePlacementRequestStatus(
            @PathVariable int requestId,
            @RequestBody Map<String, String> body,
            HttpServletRequest httpRequest) {

        if (!isOfficer(httpRequest)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("error", "Only placement officers can update placement requests."));
        }

        String status = body.get("status");
        try {
            placementRequestService.updateRequestStatus(requestId, status);
            return ResponseEntity.ok(Map.of(
                    "message", "Placement request status updated successfully.",
                    "requestId", requestId,
                    "status", status
            ));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/placement-requests/{requestId}/create-drive")
    public ResponseEntity<?> createDriveFromRequest(
            @PathVariable int requestId,
            @RequestBody(required = false) PlacementDrive customDrive,
            HttpServletRequest httpRequest) {

        if (!isOfficer(httpRequest)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("error", "Only placement officers can create placement drives."));
        }

        PlacementRequest request = placementRequestService.getRequestById(requestId);
        if (request == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Placement request not found."));
        }

        if (!"APPROVED".equalsIgnoreCase(request.getStatus())) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", "Cannot create drive: recruitment request must be APPROVED first."));
        }

        PlacementDrive drive = new PlacementDrive();
        drive.setRequestId(requestId);
        drive.setCompanyName(request.getCompany());
        drive.setJobRole(request.getJobRole());
        drive.setJobDescription(request.getJobDescription());
        drive.setMinimumCgpa(request.getMinCgpa());
        drive.setMaximumBacklogs(0);
        drive.setEligibleDepartment(request.getEligibleBranches());
        drive.setGraduationYear(LocalDate.now().getYear());
        drive.setApplicationDeadline(LocalDate.now().plusDays(14));
        drive.setDriveDate(LocalDate.now().plusDays(21));
        drive.setJobLocation("Campus / Hybrid");
        drive.setSalaryLpa(Math.round(((double) request.getSalary() / 100000.0) * 100.0) / 100.0);
        drive.setStatus("OPEN");

        if (customDrive != null) {
            if (customDrive.getApplicationDeadline() != null) drive.setApplicationDeadline(customDrive.getApplicationDeadline());
            if (customDrive.getDriveDate() != null) drive.setDriveDate(customDrive.getDriveDate());
            if (customDrive.getJobLocation() != null) drive.setJobLocation(customDrive.getJobLocation());
            if (customDrive.getSalaryLpa() > 0) drive.setSalaryLpa(customDrive.getSalaryLpa());
            if (customDrive.getGraduationYear() > 0) drive.setGraduationYear(customDrive.getGraduationYear());
            if (customDrive.getEligibleDepartment() != null) drive.setEligibleDepartment(customDrive.getEligibleDepartment());
            if (customDrive.getMaximumBacklogs() >= 0) drive.setMaximumBacklogs(customDrive.getMaximumBacklogs());
        }

        int result = placementDriveService.createDrive(drive);
        if (result != 1) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to create placement drive."));
        }

        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                "message", "Placement drive successfully launched from approved request.",
                "drive", drive
        ));
    }

    @GetMapping("/applications")
    public ResponseEntity<?> getApplications(
            @RequestParam(required = false) Long driveId,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String search,
            HttpServletRequest httpRequest) {

        if (!isOfficer(httpRequest)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("error", "Only placement officers can view all student applications."));
        }

        List<DetailedApplicationResponse> list = applicationService.getAllApplications(driveId, status, search);
        return ResponseEntity.ok(list);
    }

    @PutMapping("/applications/{applicationId}/status")
    public ResponseEntity<?> updateApplicationStatus(
            @PathVariable long applicationId,
            @RequestBody Map<String, String> body,
            HttpServletRequest httpRequest) {

        if (!isOfficer(httpRequest)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("error", "Only placement officers can update application status."));
        }

        String status = body.get("status");
        try {
            applicationService.updateApplicationStatus(applicationId, status);
            return ResponseEntity.ok(Map.of(
                    "message", "Application status updated successfully to " + status + ".",
                    "applicationId", applicationId,
                    "status", status
            ));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", e.getMessage()));
        }
    }

    @PutMapping("/applications/bulk-status")
    public ResponseEntity<?> bulkUpdateApplicationStatus(
            @RequestBody Map<String, Object> body,
            HttpServletRequest httpRequest) {

        if (!isOfficer(httpRequest)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("error", "Only placement officers can update application status."));
        }

        List<?> rawIds = (List<?>) body.get("applicationIds");
        String status = (String) body.get("status");

        if (rawIds == null || rawIds.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "No application IDs provided."));
        }

        List<Long> applicationIds = rawIds.stream()
                .map(id -> Long.valueOf(id.toString()))
                .toList();

        try {
            int count = applicationService.bulkUpdateStatus(applicationIds, status);
            return ResponseEntity.ok(Map.of(
                    "message", count + " applications updated to " + status + " successfully.",
                    "count", count,
                    "status", status
            ));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/applications/sync-shortlist")
    public ResponseEntity<?> syncRecruiterShortlist(
            @RequestParam(required = false) Long driveId,
            HttpServletRequest httpRequest) {

        if (!isOfficer(httpRequest)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("error", "Only placement officers can sync shortlists."));
        }

        try {
            int count = applicationService.syncRecruiterShortlist(driveId);
            return ResponseEntity.ok(Map.of(
                    "message", count + " applications updated to SHORTLISTED based on recruiter candidate shortlists.",
                    "count", count
            ));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/students")
    public ResponseEntity<?> searchStudents(
            @RequestParam(required = false) String query,
            @RequestParam(required = false) String branch,
            @RequestParam(required = false) Boolean placed,
            HttpServletRequest httpRequest) {

        if (!isOfficer(httpRequest)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("error", "Only placement officers can search students."));
        }

        List<StudentDetailDTO> students = studentService.searchStudents(query, branch, placed);
        return ResponseEntity.ok(students);
    }

    @GetMapping("/statistics")
    public ResponseEntity<?> getStatistics(HttpServletRequest httpRequest) {
        if (!isOfficer(httpRequest)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("error", "Only placement officers can view placement statistics."));
        }

        StatisticsDTO stats = statisticsRepository.getStatistics();
        return ResponseEntity.ok(stats);
    }
}
