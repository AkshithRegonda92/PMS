package com.pms.App.controller;

import com.pms.App.dto.UpdateStudentProfileRequest;
import com.pms.App.enums.Result;
import com.pms.App.repository.StudentRepository;
import com.pms.App.service.StudentService;
import jakarta.mail.Multipart;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import com.pms.App.dto.StudentProfileResponse;
import com.pms.App.model.Student;
import com.pms.App.model.User;
import com.pms.App.repository.UserRepository;

import java.io.IOException;
import java.sql.SQLIntegrityConstraintViolationException;

@RestController
@RequestMapping("/students")
public class StudentController
{
    private final StudentService studentService;
    private final StudentRepository studentRepository;
    private final UserRepository userRepository;

    public StudentController(StudentService studentService,StudentRepository studentRepository,UserRepository userRepository){
        this.studentService = studentService;
        this.studentRepository = studentRepository;
        this.userRepository = userRepository;
    }

    @PostMapping("/complete-profile/me")
    public ResponseEntity<String> completeProfile(@RequestBody UpdateStudentProfileRequest request, HttpServletRequest req){
        HttpSession session = req.getSession(false);

        if(session == null){
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Please log in first");
        }

        if(!"STUDENT".equals((String) session.getAttribute("loggedInUserRole"))){
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Only students can access this");
        }

        Integer userId = (Integer)(session.getAttribute("loggedInUserId"));

       try{
           Result result = studentService.addStudent(request,userId);

           if(result.equals(Result.SUCCESS)) {
               return ResponseEntity.ok("Profile updated successfully..");
           }

           //System.out.println(result.name());

           return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                   .body(result.name());
       }catch(SQLIntegrityConstraintViolationException e){
           return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                   .body("Profile is already complete..");
       }


    }

    @PostMapping(value = "/upload-resume/me",
                consumes = MediaType.MULTIPART_FORM_DATA_VALUE)

    public ResponseEntity<String> uploadResume(@RequestParam("resume") MultipartFile resume, HttpServletRequest request){
        HttpSession session = request.getSession(false);

        if(session == null){
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Please log in first");
        }

        if(!"STUDENT".equals(session.getAttribute("loggedInUserRole"))){
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Only students can upload the resume");
        }

        int userId = (Integer) session.getAttribute("loggedInUserId");

        if(resume == null || resume.isEmpty()){
            return ResponseEntity.badRequest().body("Please select a file..");
        }

        String fileName = resume.getOriginalFilename();

        if(fileName == null || !fileName.endsWith(".pdf")){
            return ResponseEntity.badRequest().body("Only pdf files allowed..");
        }

        long maxSize = 5 * 1024 * 1024;

        if(resume.getSize() > maxSize){
            return ResponseEntity.badRequest().body("The file can not exceed 5MB");
        }



        try{
            Result result = studentService.uploadResume(resume,userId);

            if(Result.SUCCESS.equals(result)){
                return ResponseEntity.ok("Resume uploaded successfully..");
            }else{
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(result.name());
            }

        }catch(IOException e){
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Could not upload resume, please try again..");
        }
    }


    @GetMapping("/profile/me")
    public ResponseEntity<?> getMyProfile(HttpServletRequest request) {

        HttpSession session = request.getSession(false);

        if (session == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Please log in first");
        }

        if (!"STUDENT".equals(session.getAttribute("loggedInUserRole"))) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Only students can access this");
        }

        Object sessionUserId = session.getAttribute("loggedInUserId");

        if (!(sessionUserId instanceof Integer)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Invalid session. Please log in again.");
        }

        int userId = (Integer) sessionUserId;

        Student student = studentService.getStudentByUserId(userId);

        if (student == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Student profile has not been completed");
        }

        User user = userRepository.findById(userId);

        if (user == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("User not found");
        }

        StudentProfileResponse response = new StudentProfileResponse();

        response.setUserId(user.getUserId());
        response.setName(user.getName());
        response.setEmail(user.getEmail());

        response.setRollNo(student.getRollNo());
        response.setProgram(student.getProgram());
        response.setBranch(student.getBranch());
        response.setYearOfGraduation(student.getYearOfGraduation());
        response.setCgpa(student.getCgpa());
        response.setBacklogs(student.getBacklogs());
        response.setSkills(student.getSkills());
        response.setResumePath(student.getResumePath());
        response.setPlaced(student.isPlaced());

        return ResponseEntity.ok(response);
    }


}
