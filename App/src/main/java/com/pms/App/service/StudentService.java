package com.pms.App.service;

import com.pms.App.dto.UpdateStudentProfileRequest;
import com.pms.App.enums.Branch;
import com.pms.App.enums.Result;
import com.pms.App.model.Student;
import com.pms.App.repository.StudentRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.SQLIntegrityConstraintViolationException;

@Service
public class StudentService {

    private final StudentRepository studentRepository;

    public StudentService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    public Result addStudent(UpdateStudentProfileRequest request, int userId) throws SQLIntegrityConstraintViolationException {
        String rollNo = request.getRollNo();
        String program = request.getProgram();
        Branch branch = request.getBranch();
        int yearOfGraduation = request.getYearOfGraduation();
        double cgpa = request.getCgpa();
        int backlogs = request.getBacklogs();
        String skills = request.getSkills();

        if(cgpa < 0 || cgpa > 10) return Result.INVALID_CGPA;

        int rows = studentRepository.saveStudent(new Student(rollNo,program,branch,yearOfGraduation,cgpa,backlogs,skills,null,false,null),userId);

        if(rows == 1){
            return Result.SUCCESS;
        }else if(rows == -1){
            return Result.USER_PROFILE_ALREADY_UPDATED;
        }else{
            System.out.println(rows);
            return Result.INTERNAL_SERVER_ERROR;
        }
    }

    public Result uploadResume(MultipartFile resume,int userId) throws IOException {
        Path directory = Path.of("uploads","resumes");
        Files.createDirectories(directory);

        String fileName = userId + "_resume.pdf";

        Path destination = directory.resolve(fileName);

        resume.transferTo(destination);

        int rows = studentRepository.updateResumePath(fileName,userId);

        if(rows == 1){
            return Result.SUCCESS;
        }else{
            return Result.NO_USER_FOUND;
        }
    }


    public Student getStudentByUserId(int userId) {
        return studentRepository.findStudentByUserId(userId);
    }

}
