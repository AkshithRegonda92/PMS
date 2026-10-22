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

import java.io.IOException;
import java.sql.SQLIntegrityConstraintViolationException;

@RestController
@RequestMapping("/students")
public class StudentController
{
    private final StudentService studentService;
    private final StudentRepository studentRepository;

    public StudentController(StudentService studentService,StudentRepository studentRepository){
        this.studentService = studentService;
        this.studentRepository = studentRepository;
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

}
