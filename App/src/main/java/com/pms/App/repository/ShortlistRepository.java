package com.pms.App.repository;

import com.pms.App.dto.StudentDetailDTO;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class ShortlistRepository {

    private final JdbcTemplate template;

    public ShortlistRepository(JdbcTemplate template) {
        this.template = template;
    }

    public int addShortlist(int requestId, int studentId) {
        String sql = """
            INSERT INTO shortlisted_students (request_id, student_id, status)
            VALUES (?, ?, 'SHORTLISTED')
            ON DUPLICATE KEY UPDATE status = 'SHORTLISTED'
            """;
        return template.update(sql, requestId, studentId);
    }

    public int removeShortlist(int requestId, int studentId) {
        String sql = "DELETE FROM shortlisted_students WHERE request_id = ? AND student_id = ?";
        return template.update(sql, requestId, studentId);
    }

    public boolean isShortlisted(int requestId, int studentId) {
        String sql = "SELECT COUNT(*) FROM shortlisted_students WHERE request_id = ? AND student_id = ?";
        Integer count = template.queryForObject(sql, Integer.class, requestId, studentId);
        return count != null && count > 0;
    }

    public List<StudentDetailDTO> getShortlistedStudents(int requestId) {
        String sql = """
            SELECT s.id, u.name, u.email, s.rollNo, s.program, s.branch,
                   s.yearOfGraduation, s.cgpa, s.backlogs, s.skills, s.resumePath, s.placed
            FROM shortlisted_students ss
            JOIN students s ON ss.student_id = s.id
            JOIN users u ON s.id = u.id
            WHERE ss.request_id = ?
            ORDER BY s.cgpa DESC
            """;

        return template.query(sql, (rs, rowNum) -> {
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
            dto.setShortlisted(true);
            return dto;
        }, requestId);
    }
}
