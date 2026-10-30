package com.pms.App.controller;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;

import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.pms.App.dto.DetailedApplicationResponse;
import com.pms.App.dto.DriveWithEligibilityDTO;
import com.pms.App.dto.StudentProfileResponse;
import com.pms.App.dto.UpdateStudentProfileRequest;
import com.pms.App.enums.Result;
import com.pms.App.model.Application;
import com.pms.App.model.PlacementDrive;
import com.pms.App.model.Student;
import com.pms.App.model.User;
import com.pms.App.repository.UserRepository;
import com.pms.App.service.ApplicationService;
import com.pms.App.service.StudentService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

@RestController
@RequestMapping("/students")
public class StudentController {

    private final StudentService studentService;
    private final UserRepository userRepository;
    private final ApplicationService applicationService;

    public StudentController(StudentService studentService, UserRepository userRepository, ApplicationService applicationService){
        this.studentService = studentService;
        this.userRepository = userRepository;
        this.applicationService = applicationService;
    }

    @PostMapping("/complete-profile/me")
    public ResponseEntity<?> completeProfile(@RequestBody UpdateStudentProfileRequest request, HttpServletRequest req){
        return handleProfileSaveOrUpdate(request, req);
    }

    @PutMapping("/profile/me")
    public ResponseEntity<?> updateProfile(@RequestBody UpdateStudentProfileRequest request, HttpServletRequest req){
        return handleProfileSaveOrUpdate(request, req);
    }

    private ResponseEntity<?> handleProfileSaveOrUpdate(UpdateStudentProfileRequest request, HttpServletRequest req) {
        HttpSession session = req.getSession(false);

        if(session == null){
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Please log in first."));
        }

        if(!"STUDENT".equals(session.getAttribute("loggedInUserRole"))){
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("error", "Only students can update profile."));
        }

        Integer userId = (Integer)(session.getAttribute("loggedInUserId"));

        Result result = studentService.saveOrUpdateProfile(request, userId);

        if(result.equals(Result.SUCCESS)) {
            return ResponseEntity.ok(Map.of("message", "Profile saved successfully."));
        }

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Map.of("error", result.name()));
    }

    @PostMapping(value = "/upload-resume/me", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> uploadResume(@RequestParam("resume") MultipartFile resume, HttpServletRequest request){
        HttpSession session = request.getSession(false);

        if(session == null){
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Please log in first."));
        }

        if(!"STUDENT".equals(session.getAttribute("loggedInUserRole"))){
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("error", "Only students can upload resume."));
        }

        int userId = (Integer) session.getAttribute("loggedInUserId");

        if(resume == null || resume.isEmpty()){
            return ResponseEntity.badRequest().body(Map.of("error", "Please select a file to upload."));
        }

        String fileName = resume.getOriginalFilename();

        if(fileName == null || !fileName.toLowerCase().endsWith(".pdf")){
            return ResponseEntity.badRequest().body(Map.of("error", "Only PDF documents (.pdf) are allowed."));
        }

        long maxSize = 5 * 1024 * 1024; // 5MB

        if(resume.getSize() > maxSize){
            return ResponseEntity.badRequest().body(Map.of("error", "The file size cannot exceed 5MB."));
        }

        try {
            Result result = studentService.uploadResume(resume, userId);

            if(Result.SUCCESS.equals(result)){
                return ResponseEntity.ok(Map.of(
                        "message", "Resume uploaded successfully.",
                        "resumePath", userId + "_resume.pdf"
                ));
            } else {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(Map.of("error", result.name()));
            }
        } catch(IOException e){
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to store resume. Please try again."));
        }
    }

    @GetMapping("/profile/me")
    public ResponseEntity<?> getMyProfile(HttpServletRequest request) {
        HttpSession session = request.getSession(false);

        if (session == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Please log in first."));
        }

        if (!"STUDENT".equals(session.getAttribute("loggedInUserRole"))) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("error", "Only students can view their profile."));
        }

        int userId = (Integer) session.getAttribute("loggedInUserId");
        Student student = studentService.getStudentByUserId(userId);
        User user = userRepository.findById(userId);

        if (user == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "User account not found."));
        }

        StudentProfileResponse response = new StudentProfileResponse();
        response.setUserId(user.getUserId());
        response.setName(user.getName());
        response.setEmail(user.getEmail());

        if (student != null) {
            response.setRollNo(student.getRollNo());
            response.setProgram(student.getProgram());
            response.setBranch(student.getBranch());
            response.setYearOfGraduation(student.getYearOfGraduation());
            response.setCgpa(student.getCgpa());
            response.setBacklogs(student.getBacklogs());
            response.setSkills(student.getSkills());
            response.setResumePath(student.getResumePath());
            response.setPlaced(student.isPlaced());
        }

        return ResponseEntity.ok(response);
    }

    @GetMapping("/placement-drives/available")
    public ResponseEntity<?> getAvailableDrives(HttpServletRequest request) {
        HttpSession session = request.getSession(false);

        if (session == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Please log in first."));
        }

        if (!"STUDENT".equals(session.getAttribute("loggedInUserRole"))) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("error", "Only students can view available placement drives."));
        }

        int userId = (Integer) session.getAttribute("loggedInUserId");
        List<DriveWithEligibilityDTO> drives = studentService.getAllDrivesWithEligibility(userId);
        return ResponseEntity.ok(drives);
    }

    @GetMapping("/placement-drives/eligible")
    public ResponseEntity<?> getEligibleDrives(HttpServletRequest request) {
        HttpSession session = request.getSession(false);

        if (session == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Please log in first."));
        }

        if (!"STUDENT".equals(session.getAttribute("loggedInUserRole"))) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("error", "Only students can view eligible placement drives."));
        }

        int userId = (Integer) session.getAttribute("loggedInUserId");
        List<PlacementDrive> drives = studentService.getEligibleDrives(userId);
        return ResponseEntity.ok(drives);
    }

    @PostMapping("/placement-drives/{driveId}/apply")
    public ResponseEntity<?> applyForDrive(@PathVariable long driveId, HttpServletRequest request) {
        HttpSession session = request.getSession(false);

        if (session == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Please log in first."));
        }

        if (!"STUDENT".equals(session.getAttribute("loggedInUserRole"))) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("error", "Only students can apply for placement drives."));
        }

        int studentId = (Integer) session.getAttribute("loggedInUserId");

        try {
            Application application = applicationService.applyForDrive(studentId, driveId);
            return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                    "message", "Application submitted successfully.",
                    "applicationId", application.getApplicationId(),
                    "status", application.getStatus()
            ));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", e.getMessage()));
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/applications")
    public ResponseEntity<?> getMyApplications(HttpServletRequest request) {
        HttpSession session = request.getSession(false);

        if (session == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Please log in first."));
        }

        if (!"STUDENT".equals(session.getAttribute("loggedInUserRole"))) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("error", "Only students can view their applications."));
        }

        int studentId = (Integer) session.getAttribute("loggedInUserId");
        List<DetailedApplicationResponse> applications = applicationService.getMyApplications(studentId);
        return ResponseEntity.ok(applications);
    }

    @GetMapping("/resume/{fileName}")
    public ResponseEntity<Resource> downloadResume(@PathVariable String fileName) {
        try {
            Path filePath = Paths.get("uploads", "resumes", fileName).normalize();
            if (!Files.exists(filePath)) {
                return ResponseEntity.notFound().build();
            }

            Resource resource = new UrlResource(filePath.toUri());
            return ResponseEntity.ok()
                    .contentType(MediaType.APPLICATION_PDF)
                    .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + fileName + "\"")
                    .body(resource);
        } catch (MalformedURLException e) {
            return ResponseEntity.badRequest().build();
        }
    }
}