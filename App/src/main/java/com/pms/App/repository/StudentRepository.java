package com.pms.App.repository;

import com.pms.App.model.Student;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.sql.SQLIntegrityConstraintViolationException;

@Repository
public class StudentRepository {

    private final JdbcTemplate template;

    public StudentRepository(JdbcTemplate template){
        this.template = template;
    }

    @Transactional
    public int saveStudent(Student student,int userId){

        boolean studentExists = studentExists(userId);

        if(!studentExists) {

            String sql = "INSERT INTO students VALUES (?,?,?,?,?,?,?,?,?,?)";

            return template.update(
                    sql,
                    userId,
                    student.getRollNo(),
                    student.getProgram(),
                    student.getBranch().name(),
                    student.getYearOfGraduation(),
                    student.getCgpa(),
                    student.getBacklogs(),
                    student.getSkills(),
                    student.getResumePath(),
                    student.isPlaced()
            );
        }else{
            return -1;
        }
    }

    public int updateResumePath(String fileName,int userId){
        String sql = "UPDATE students SET resumePath = ? WHERE id = ?";

        return template.update(
                sql,
                fileName,
                userId
        );
    }

    public boolean studentExists(int userId) {
        String sql = "SELECT COUNT(*) FROM students WHERE id = ?";

        Integer count = template.queryForObject(
                sql,
                Integer.class,
                userId
        );

        return count != null && count > 0;
    }


    public Student findStudentByUserId(int userId) {
        String sql = "SELECT * FROM students WHERE id = ?";

        return template.query(sql, rs -> {
            if (rs.next()) {
                Student student = new Student();

                student.setUserId(rs.getInt("id"));
                student.setRollNo(rs.getString("rollNo"));
                student.setProgram(rs.getString("program"));
                student.setBranch(
                        com.pms.App.enums.Branch.valueOf(rs.getString("branch"))
                );
                student.setYearOfGraduation(
                        rs.getInt("yearOfGraduation")
                );
                student.setCgpa(rs.getDouble("cgpa"));
                student.setBacklogs(rs.getInt("backlogs"));
                student.setSkills(rs.getString("skills"));
                student.setResumePath(rs.getString("resumePath"));
                student.setPlaced(rs.getBoolean("placed"));

                return student;
            }

            return null;
        }, userId);
    }

}
