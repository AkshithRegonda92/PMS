package com.pms.App.repository;

import com.pms.App.model.PlacementRequest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;

@Repository
public class PlacementRequestRepository {

    private final JdbcTemplate template;

    public PlacementRequestRepository(JdbcTemplate template) {
        this.template = template;
    }

    public int save(PlacementRequest request) {
        String sql = """
                INSERT INTO placement_requests
                (recruiter_id, company, job_role, salary, openings,
                 min_cgpa, eligible_branches, required_skills,
                 job_description, status)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;

        KeyHolder keyHolder = new GeneratedKeyHolder();

        int rows = template.update(connection -> {
            PreparedStatement statement = connection.prepareStatement(
                    sql, Statement.RETURN_GENERATED_KEYS);

            statement.setInt(1, request.getRecruiterId());
            statement.setString(2, request.getCompany());
            statement.setString(3, request.getJobRole());
            statement.setInt(4, request.getSalary());
            statement.setInt(5, request.getOpenings());
            statement.setDouble(6, request.getMinCgpa());
            statement.setString(7, request.getEligibleBranches());
            statement.setString(8, request.getRequiredSkills());
            statement.setString(9, request.getJobDescription());
            statement.setString(10, request.getStatus());

            return statement;
        }, keyHolder);

        if (rows == 1 && keyHolder.getKey() != null) {
            request.setId(keyHolder.getKey().intValue());
        }

        return rows;
    }

    public PlacementRequest findById(int id) {
        String sql = "SELECT * FROM placement_requests WHERE id = ?";
        List<PlacementRequest> list = template.query(sql, (rs, rowNum) -> {
            PlacementRequest request = new PlacementRequest();
            request.setId(rs.getInt("id"));
            request.setRecruiterId(rs.getInt("recruiter_id"));
            request.setCompany(rs.getString("company"));
            request.setJobRole(rs.getString("job_role"));
            request.setSalary(rs.getInt("salary"));
            request.setOpenings(rs.getInt("openings"));
            request.setMinCgpa(rs.getDouble("min_cgpa"));
            request.setEligibleBranches(rs.getString("eligible_branches"));
            request.setRequiredSkills(rs.getString("required_skills"));
            request.setJobDescription(rs.getString("job_description"));
            request.setStatus(rs.getString("status"));
            return request;
        }, id);

        return list.isEmpty() ? null : list.get(0);
    }

    public List<PlacementRequest> findAll() {
        String sql = """
            SELECT id, recruiter_id, company, job_role, salary, openings,
                   min_cgpa, eligible_branches, required_skills,
                   job_description, status
            FROM placement_requests
            ORDER BY created_at DESC
            """;

        return template.query(sql, (rs, rowNum) -> {
            PlacementRequest request = new PlacementRequest();
            request.setId(rs.getInt("id"));
            request.setRecruiterId(rs.getInt("recruiter_id"));
            request.setCompany(rs.getString("company"));
            request.setJobRole(rs.getString("job_role"));
            request.setSalary(rs.getInt("salary"));
            request.setOpenings(rs.getInt("openings"));
            request.setMinCgpa(rs.getDouble("min_cgpa"));
            request.setEligibleBranches(rs.getString("eligible_branches"));
            request.setRequiredSkills(rs.getString("required_skills"));
            request.setJobDescription(rs.getString("job_description"));
            request.setStatus(rs.getString("status"));
            return request;
        });
    }

    public int updateStatus(int requestId, String status) {
        String sql = """
            UPDATE placement_requests
            SET status = ?
            WHERE id = ?
            """;

        return template.update(sql, status, requestId);
    }

    public List<PlacementRequest> findByRecruiterId(int recruiterId) {
        String sql = """
            SELECT id, recruiter_id, company, job_role, salary, openings,
                   min_cgpa, eligible_branches, required_skills,
                   job_description, status
            FROM placement_requests
            WHERE recruiter_id = ?
            ORDER BY created_at DESC
            """;

        return template.query(sql, (rs, rowNum) -> {
            PlacementRequest request = new PlacementRequest();
            request.setId(rs.getInt("id"));
            request.setRecruiterId(rs.getInt("recruiter_id"));
            request.setCompany(rs.getString("company"));
            request.setJobRole(rs.getString("job_role"));
            request.setSalary(rs.getInt("salary"));
            request.setOpenings(rs.getInt("openings"));
            request.setMinCgpa(rs.getDouble("min_cgpa"));
            request.setEligibleBranches(rs.getString("eligible_branches"));
            request.setRequiredSkills(rs.getString("required_skills"));
            request.setJobDescription(rs.getString("job_description"));
            request.setStatus(rs.getString("status"));
            return request;
        }, recruiterId);
    }

    public List<PlacementRequest> findApprovedRequests() {
        String sql = """
            SELECT id, recruiter_id, company, job_role, salary, openings,
                   min_cgpa, eligible_branches, required_skills,
                   job_description, status
            FROM placement_requests
            WHERE status = ?
            ORDER BY created_at DESC
            """;

        return template.query(sql, (rs, rowNum) -> {
            PlacementRequest request = new PlacementRequest();
            request.setId(rs.getInt("id"));
            request.setRecruiterId(rs.getInt("recruiter_id"));
            request.setCompany(rs.getString("company"));
            request.setJobRole(rs.getString("job_role"));
            request.setSalary(rs.getInt("salary"));
            request.setOpenings(rs.getInt("openings"));
            request.setMinCgpa(rs.getDouble("min_cgpa"));
            request.setEligibleBranches(rs.getString("eligible_branches"));
            request.setRequiredSkills(rs.getString("required_skills"));
            request.setJobDescription(rs.getString("job_description"));
            request.setStatus(rs.getString("status"));
            return request;
        }, "APPROVED");
    }

    public int updateRequest(int id, int recruiterId, PlacementRequest request) {
        String sql = """
            UPDATE placement_requests
            SET company = ?, job_role = ?, salary = ?, openings = ?,
                min_cgpa = ?, eligible_branches = ?, required_skills = ?,
                job_description = ?
            WHERE id = ? AND recruiter_id = ? AND status = 'PENDING'
            """;

        return template.update(sql,
                request.getCompany(),
                request.getJobRole(),
                request.getSalary(),
                request.getOpenings(),
                request.getMinCgpa(),
                request.getEligibleBranches(),
                request.getRequiredSkills(),
                request.getJobDescription(),
                id, recruiterId);
    }

    public int deleteRequest(int id, int recruiterId) {
        String sql = "DELETE FROM placement_requests WHERE id = ? AND recruiter_id = ? AND status = 'PENDING'";
        return template.update(sql, id, recruiterId);
    }
}
