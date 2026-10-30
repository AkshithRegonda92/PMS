package com.pms.App.repository;

import com.pms.App.dto.StudentDetailDTO;
import com.pms.App.enums.Branch;
import com.pms.App.model.Student;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Repository
public class StudentRepository {

    private final JdbcTemplate template;

    public StudentRepository(JdbcTemplate template){
        this.template = template;
    }

    @Transactional
    public int saveStudent(Student student, int userId){
        if (studentExists(userId)) {
            return updateStudent(student, userId);
        }

        String sql = """
            INSERT INTO students
            (id, rollNo, program, branch, yearOfGraduation, cgpa, backlogs, skills, resumePath, placed)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;

        return template.update(
                sql,
                userId,
                student.getRollNo(),
                student.getProgram(),
                student.getBranch() != null ? student.getBranch().name() : "CSE",
                student.getYearOfGraduation(),
                student.getCgpa(),
                student.getBacklogs(),
                student.getSkills(),
                student.getResumePath(),
                student.isPlaced()
        );
    }

    public int updateStudent(Student student, int userId) {
        String sql = """
            UPDATE students
            SET rollNo = ?, program = ?, branch = ?, yearOfGraduation = ?,
                cgpa = ?, backlogs = ?, skills = ?
            WHERE id = ?
            """;

        return template.update(
                sql,
                student.getRollNo(),
                student.getProgram(),
                student.getBranch() != null ? student.getBranch().name() : "CSE",
                student.getYearOfGraduation(),
                student.getCgpa(),
                student.getBacklogs(),
                student.getSkills(),
                userId
        );
    }

    public int updateResumePath(String fileName, int userId){
        String sql = "UPDATE students SET resumePath = ? WHERE id = ?";
        return template.update(sql, fileName, userId);
    }

    public boolean studentExists(int userId) {
        String sql = "SELECT COUNT(*) FROM students WHERE id = ?";
        Integer count = template.queryForObject(sql, Integer.class, userId);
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
                        Branch.valueOf(rs.getString("branch"))
                );
                student.setYearOfGraduation(rs.getInt("yearOfGraduation"));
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

    public int updatePlacementStatus(int userId, boolean placed) {
        String sql = "UPDATE students SET placed = ? WHERE id = ?";
        return template.update(sql, placed, userId);
    }

    public List<StudentDetailDTO> searchStudents(String query, String branch, Boolean placed) {
        StringBuilder sql = new StringBuilder("""
            SELECT s.id, u.name, u.email, s.rollNo, s.program, s.branch,
                   s.yearOfGraduation, s.cgpa, s.backlogs, s.skills, s.resumePath, s.placed
            FROM students s
            JOIN users u ON s.id = u.id
            WHERE 1=1
            """);

        List<Object> params = new ArrayList<>();

        if (query != null && !query.trim().isEmpty()) {
            sql.append(" AND (LOWER(u.name) LIKE ? OR LOWER(s.rollNo) LIKE ? OR LOWER(u.email) LIKE ? OR LOWER(s.skills) LIKE ?)");
            String pattern = "%" + query.trim().toLowerCase() + "%";
            params.add(pattern);
            params.add(pattern);
            params.add(pattern);
            params.add(pattern);
        }

        if (branch != null && !branch.trim().isEmpty() && !"ALL".equalsIgnoreCase(branch)) {
            sql.append(" AND UPPER(s.branch) = UPPER(?)");
            params.add(branch.trim());
        }

        if (placed != null) {
            sql.append(" AND s.placed = ?");
            params.add(placed);
        }

        sql.append(" ORDER BY s.cgpa DESC");

        return template.query(sql.toString(), (rs, rowNum) -> {
            StudentDetailDTO dto = new StudentDetailDTO();
            dto.setId(rs.getInt("id"));
            dto.setName(rs.getString("name"));
            dto.setEmail(rs.getString("email"));
            dto.setRollNo(rs.getString("rollNo"));
            dto.setProgram(rs.getString("program"));
            dto.setBranch(rs.getString("branch"));
            dto.setYearOfGraduation(rs.getInt("yearOfGraduation"));
            dto.setCgpa(rs.getDouble("cgpa"));
            dto.setBacklogs(rs.getInt("backlogs"));
            dto.setSkills(rs.getString("skills"));
            dto.setResumePath(rs.getString("resumePath"));
            dto.setPlaced(rs.getBoolean("placed"));
            return dto;
        }, params.toArray());
    }

    public List<StudentDetailDTO> findEligibleStudents(double minCgpa, List<String> branches, int requestId) {
        StringBuilder sql = new StringBuilder("""
            SELECT s.id, u.name, u.email, s.rollNo, s.program, s.branch,
                   s.yearOfGraduation, s.cgpa, s.backlogs, s.skills, s.resumePath, s.placed,
                   (SELECT COUNT(*) FROM shortlisted_students ss WHERE ss.request_id = ? AND ss.student_id = s.id) AS is_shortlisted
            FROM students s
            JOIN users u ON s.id = u.id
            WHERE s.cgpa >= ?
            """);

        List<Object> params = new ArrayList<>();
        params.add(requestId);
        params.add(minCgpa);

        if (branches != null && !branches.isEmpty()) {
            sql.append(" AND UPPER(s.branch) IN (");
            for (int i = 0; i < branches.size(); i++) {
                sql.append(i > 0 ? ",?" : "?");
                params.add(branches.get(i).trim().toUpperCase());
            }
            sql.append(")");
        }

        sql.append(" ORDER BY s.cgpa DESC");

        return template.query(sql.toString(), (rs, rowNum) -> {
            StudentDetailDTO dto = new StudentDetailDTO();
            dto.setId(rs.getInt("id"));
            dto.setName(rs.getString("name"));
            dto.setEmail(rs.getString("email"));
            dto.setRollNo(rs.getString("rollNo"));
            dto.setProgram(rs.getString("program"));
            dto.setBranch(rs.getString("branch"));
            dto.setYearOfGraduation(rs.getInt("yearOfGraduation"));
            dto.setCgpa(rs.getDouble("cgpa"));
            dto.setBacklogs(rs.getInt("backlogs"));
            dto.setSkills(rs.getString("skills"));
            dto.setResumePath(rs.getString("resumePath"));
            dto.setPlaced(rs.getBoolean("placed"));
            dto.setShortlisted(rs.getInt("is_shortlisted") > 0);
            return dto;
        }, params.toArray());
    }
}
