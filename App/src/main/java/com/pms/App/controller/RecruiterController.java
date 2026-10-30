package com.pms.App.controller;

import com.pms.App.dto.RecruiterRegistrationRequest;
import com.pms.App.dto.StudentDetailDTO;
import com.pms.App.model.Recruiter;
import com.pms.App.service.RecruiterService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/recruiters")
public class RecruiterController {

    private final RecruiterService recruiterService;

    public RecruiterController(RecruiterService recruiterService) {
        this.recruiterService = recruiterService;
    }

    @PostMapping("/register/me")
    public ResponseEntity<?> registerRecruiter(
            @RequestBody RecruiterRegistrationRequest request,
            HttpServletRequest httpRequest) {

        HttpSession session = httpRequest.getSession(false);

        if (session == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Please log in first."));
        }

        String role = (String) session.getAttribute("loggedInUserRole");
        Object sessionUserId = session.getAttribute("loggedInUserId");

        if (!"RECRUITER".equals(role)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("error", "Only recruiters can register a recruiter profile."));
        }

        int id = (Integer) sessionUserId;

        Recruiter recruiter = recruiterService.registerRecruiter(request, id);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of(
                        "message", "Recruiter profile saved successfully.",
                        "verificationStatus", recruiter.getVerificationStatus() != null ? recruiter.getVerificationStatus() : "VERIFIED"
                ));
    }

    @GetMapping("/profile/me")
    public ResponseEntity<?> getRecruiterProfile(HttpServletRequest httpRequest) {
        HttpSession session = httpRequest.getSession(false);

        if (session == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Please log in first."));
        }

        if (!"RECRUITER".equals(session.getAttribute("loggedInUserRole"))) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("error", "Only recruiters can access this."));
        }

        int id = (Integer) session.getAttribute("loggedInUserId");
        Recruiter recruiter = recruiterService.getRecruiterProfile(id);

        if (recruiter == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Recruiter profile has not been created yet."));
        }

        return ResponseEntity.ok(recruiter);
    }

    @GetMapping("/requests/{requestId}/eligible-students")
    public ResponseEntity<?> getEligibleStudents(
            @PathVariable int requestId,
            HttpServletRequest httpRequest) {

        HttpSession session = httpRequest.getSession(false);

        if (session == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Please log in first."));
        }

        if (!"RECRUITER".equals(session.getAttribute("loggedInUserRole"))) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("error", "Only recruiters can access this."));
        }

        int recruiterId = (Integer) session.getAttribute("loggedInUserId");

        try {
            List<StudentDetailDTO> students = recruiterService.getEligibleStudentsForRequest(requestId, recruiterId);
            return ResponseEntity.ok(students);
        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/requests/{requestId}/shortlist/{studentId}")
    public ResponseEntity<?> shortlistStudent(
            @PathVariable int requestId,
            @PathVariable int studentId,
            HttpServletRequest httpRequest) {

        HttpSession session = httpRequest.getSession(false);

        if (session == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Please log in first."));
        }

        if (!"RECRUITER".equals(session.getAttribute("loggedInUserRole"))) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("error", "Only recruiters can shortlist students."));
        }

        int recruiterId = (Integer) session.getAttribute("loggedInUserId");

        try {
            recruiterService.shortlistStudent(requestId, studentId, recruiterId);
            return ResponseEntity.ok(Map.of("message", "Student shortlisted successfully."));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", e.getMessage()));
        }
    }

    @DeleteMapping("/requests/{requestId}/shortlist/{studentId}")
    public ResponseEntity<?> removeShortlist(
            @PathVariable int requestId,
            @PathVariable int studentId,
            HttpServletRequest httpRequest) {

        HttpSession session = httpRequest.getSession(false);

        if (session == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Please log in first."));
        }

        if (!"RECRUITER".equals(session.getAttribute("loggedInUserRole"))) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("error", "Only recruiters can manage shortlist."));
        }

        int recruiterId = (Integer) session.getAttribute("loggedInUserId");

        try {
            recruiterService.removeShortlist(requestId, studentId, recruiterId);
            return ResponseEntity.ok(Map.of("message", "Student removed from shortlist."));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/requests/{requestId}/shortlist")
    public ResponseEntity<?> getShortlistedStudents(
            @PathVariable int requestId,
            HttpServletRequest httpRequest) {

        HttpSession session = httpRequest.getSession(false);

        if (session == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Please log in first."));
        }

        if (!"RECRUITER".equals(session.getAttribute("loggedInUserRole"))) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("error", "Only recruiters can view shortlist."));
        }

        int recruiterId = (Integer) session.getAttribute("loggedInUserId");

        try {
            List<StudentDetailDTO> list = recruiterService.getShortlistedStudents(requestId, recruiterId);
            return ResponseEntity.ok(list);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", e.getMessage()));
        }
    }
}
