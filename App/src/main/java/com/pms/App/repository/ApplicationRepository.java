package com.pms.App.repository;

import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import com.pms.App.dto.DetailedApplicationResponse;
import com.pms.App.model.Application;

@Repository
public class ApplicationRepository {

    private final JdbcTemplate template;

    public ApplicationRepository(JdbcTemplate template) {
        this.template = template;
    }

    public boolean hasAlreadyApplied(int studentId, long driveId) {
        String sql = "SELECT COUNT(*) FROM placement_applications WHERE student_id = ? AND drive_id = ?";
        Integer count = template.queryForObject(sql, Integer.class, studentId, driveId);
        return count != null && count > 0;
    }

    public Application saveApplication(Application application) {
        String sql = "INSERT INTO placement_applications (student_id, drive_id, status) VALUES (?, ?, ?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();

        template.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1, application.getStudentId());
            ps.setLong(2, application.getDriveId());
            ps.setString(3, "APPLIED");
            return ps;
        }, keyHolder);

        if (keyHolder.getKey() != null) {
            application.setApplicationId(keyHolder.getKey().longValue());
        }

        application.setStatus("APPLIED");
        return application;
    }

    public List<Application> getApplicationsByStudentId(int studentId) {
        String sql = "SELECT * FROM placement_applications WHERE student_id = ? ORDER BY application_date DESC";

        return template.query(sql, (rs, rowNum) -> {
            Application application = new Application();
            application.setApplicationId(rs.getLong("application_id"));
            application.setStudentId(rs.getInt("student_id"));
            application.setDriveId(rs.getLong("drive_id"));

            Timestamp timestamp = rs.getTimestamp("application_date");
            if (timestamp != null) {
                application.setApplicationDate(timestamp.toLocalDateTime());
            }

            application.setStatus(rs.getString("status"));
            return application;
        }, studentId);
    }

    public List<DetailedApplicationResponse> getDetailedApplicationsByStudentId(int studentId) {
        String sql = """
            SELECT pa.application_id, pa.student_id, pa.drive_id, pa.application_date, pa.status,
                   pd.company_name, pd.job_role, pd.salary_lpa, pd.job_location,
                   pd.drive_date, pd.application_deadline,
                   u.name AS student_name, u.email AS student_email,
                   s.rollNo AS student_rollNo, s.branch AS student_branch,
                   s.cgpa AS student_cgpa, s.backlogs AS student_backlogs, s.resumePath AS student_resumePath
            FROM placement_applications pa
            JOIN placement_drives pd ON pa.drive_id = pd.drive_id
            JOIN users u ON pa.student_id = u.id
            LEFT JOIN students s ON pa.student_id = s.id
            WHERE pa.student_id = ?
            ORDER BY pa.application_date DESC
            """;

        return template.query(sql, (rs, rowNum) -> mapDetailedApplication(rs), studentId);
    }

    public List<DetailedApplicationResponse> getAllApplicationsDetailed(Long driveId, String status, String search) {
        StringBuilder sql = new StringBuilder("""
            SELECT pa.application_id, pa.student_id, pa.drive_id, pa.application_date, pa.status,
                   pd.company_name, pd.job_role, pd.salary_lpa, pd.job_location,
                   pd.drive_date, pd.application_deadline,
                   u.name AS student_name, u.email AS student_email,
                   s.rollNo AS student_rollNo, s.branch AS student_branch,
                   s.cgpa AS student_cgpa, s.backlogs AS student_backlogs, s.resumePath AS student_resumePath
            FROM placement_applications pa
            JOIN placement_drives pd ON pa.drive_id = pd.drive_id
            JOIN users u ON pa.student_id = u.id
            LEFT JOIN students s ON pa.student_id = s.id
            WHERE 1=1
            """);

        List<Object> params = new ArrayList<>();

        if (driveId != null && driveId > 0) {
            sql.append(" AND pa.drive_id = ?");
            params.add(driveId);
        }

        if (status != null && !status.trim().isEmpty() && !"ALL".equalsIgnoreCase(status)) {
            sql.append(" AND UPPER(pa.status) = UPPER(?)");
            params.add(status.trim());
        }

        if (search != null && !search.trim().isEmpty()) {
            sql.append(" AND (LOWER(u.name) LIKE ? OR LOWER(s.rollNo) LIKE ? OR LOWER(pd.company_name) LIKE ? OR LOWER(pd.job_role) LIKE ?)");
            String pattern = "%" + search.trim().toLowerCase() + "%";
            params.add(pattern);
            params.add(pattern);
            params.add(pattern);
            params.add(pattern);
        }

        sql.append(" ORDER BY pa.application_date DESC");

        return template.query(sql.toString(), (rs, rowNum) -> mapDetailedApplication(rs), params.toArray());
    }

    public DetailedApplicationResponse getApplicationById(long applicationId) {
        String sql = """
            SELECT pa.application_id, pa.student_id, pa.drive_id, pa.application_date, pa.status,
                   pd.company_name, pd.job_role, pd.salary_lpa, pd.job_location,
                   pd.drive_date, pd.application_deadline,
                   u.name AS student_name, u.email AS student_email,
                   s.rollNo AS student_rollNo, s.branch AS student_branch,
                   s.cgpa AS student_cgpa, s.backlogs AS student_backlogs, s.resumePath AS student_resumePath
            FROM placement_applications pa
            JOIN placement_drives pd ON pa.drive_id = pd.drive_id
            JOIN users u ON pa.student_id = u.id
            LEFT JOIN students s ON pa.student_id = s.id
            WHERE pa.application_id = ?
            """;

        List<DetailedApplicationResponse> list = template.query(sql, (rs, rowNum) -> mapDetailedApplication(rs), applicationId);
        return list.isEmpty() ? null : list.get(0);
    }

    public int updateStatus(long applicationId, String status) {
        String sql = "UPDATE placement_applications SET status = ? WHERE application_id = ?";
        return template.update(sql, status, applicationId);
    }

    public int bulkUpdateStatus(List<Long> applicationIds, String status) {
        if (applicationIds == null || applicationIds.isEmpty()) return 0;
        String inSql = String.join(",", java.util.Collections.nCopies(applicationIds.size(), "?"));
        String sql = "UPDATE placement_applications SET status = ? WHERE application_id IN (" + inSql + ")";
        List<Object> params = new ArrayList<>();
        params.add(status);
        params.addAll(applicationIds);
        return template.update(sql, params.toArray());
    }

    public int syncRecruiterShortlistForDrive(Long driveId) {
        if (driveId != null && driveId > 0) {
            String sql = """
                UPDATE placement_applications pa
                JOIN placement_drives pd ON pa.drive_id = pd.drive_id
                JOIN shortlisted_students ss ON ss.student_id = pa.student_id AND ss.request_id = pd.request_id
                SET pa.status = 'SHORTLISTED'
                WHERE pa.drive_id = ?
                """;
            return template.update(sql, driveId);
        } else {
            String sql = """
                UPDATE placement_applications pa
                JOIN placement_drives pd ON pa.drive_id = pd.drive_id
                JOIN shortlisted_students ss ON ss.student_id = pa.student_id AND ss.request_id = pd.request_id
                SET pa.status = 'SHORTLISTED'
                """;
            return template.update(sql);
        }
    }

    public void recordPlacement(int studentId, String companyName, String jobRole, double salaryLpa, int placedYear, Long driveId) {
        String sql = """
            INSERT INTO student_placements
            (student_id, company_name, job_role, salary_lpa, placed_year, drive_id)
            VALUES (?, ?, ?, ?, ?, ?)
            ON DUPLICATE KEY UPDATE
                company_name = VALUES(company_name),
                job_role = VALUES(job_role),
                salary_lpa = VALUES(salary_lpa),
                placed_year = VALUES(placed_year),
                drive_id = VALUES(drive_id)
            """;

        template.update(sql, studentId, companyName, jobRole, salaryLpa, placedYear, driveId);
        template.update("UPDATE students SET placed = TRUE WHERE id = ?", studentId);
    }

    private DetailedApplicationResponse mapDetailedApplication(java.sql.ResultSet rs) throws java.sql.SQLException {
        DetailedApplicationResponse dto = new DetailedApplicationResponse();
        dto.setApplicationId(rs.getLong("application_id"));
        dto.setStudentId(rs.getInt("student_id"));
        dto.setStudentName(rs.getString("student_name"));
        dto.setStudentEmail(rs.getString("student_email"));
        dto.setStudentRollNo(rs.getString("student_rollNo"));
        dto.setStudentBranch(rs.getString("student_branch"));
        dto.setStudentCgpa(rs.getDouble("student_cgpa"));
        dto.setStudentBacklogs(rs.getInt("student_backlogs"));
        dto.setStudentResumePath(rs.getString("student_resumePath"));

        dto.setDriveId(rs.getLong("drive_id"));
        dto.setCompanyName(rs.getString("company_name"));
        dto.setJobRole(rs.getString("job_role"));
        dto.setSalaryLpa(rs.getDouble("salary_lpa"));
        dto.setJobLocation(rs.getString("job_location"));

        Date driveDate = rs.getDate("drive_date");
        if (driveDate != null) dto.setDriveDate(driveDate.toLocalDate());

        Date deadline = rs.getDate("application_deadline");
        if (deadline != null) dto.setApplicationDeadline(deadline.toLocalDate());

        Timestamp appDate = rs.getTimestamp("application_date");
        if (appDate != null) dto.setApplicationDate(appDate.toLocalDateTime());

        dto.setStatus(rs.getString("status"));
        return dto;
    }
}