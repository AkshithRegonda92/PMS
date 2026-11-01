package com.pms.App.repository;

import java.sql.Date;
import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import com.pms.App.model.PlacementDrive;

@Repository
public class PlacementDriveRepository {
    private final JdbcTemplate template;

    public PlacementDriveRepository(JdbcTemplate template){
        this.template = template;
    }

    public int saveDrive(PlacementDrive drive){
        String sql = """
            INSERT INTO placement_drives
            (request_id, company_name, job_role, job_description, minimum_cgpa,
             maximum_backlogs, eligible_department, graduation_year,
             application_deadline, drive_date, job_location, salary_lpa, status)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;

        return template.update(
                sql,
                drive.getRequestId(),
                drive.getCompanyName(),
                drive.getJobRole(),
                drive.getJobDescription(),
                drive.getMinimumCgpa(),
                drive.getMaximumBacklogs(),
                drive.getEligibleDepartment(),
                drive.getGraduationYear(),
                drive.getApplicationDeadline() == null ? null : Date.valueOf(drive.getApplicationDeadline()),
                drive.getDriveDate() == null ? null : Date.valueOf(drive.getDriveDate()),
                drive.getJobLocation(),
                drive.getSalaryLpa(),
                drive.getStatus() != null ? drive.getStatus() : "OPEN"
        );
    }

    public List<PlacementDrive> getAllDrives(){
        String sql = "SELECT * FROM placement_drives ORDER BY created_at DESC";

        return template.query(sql, (rs, rowNum) -> {
            PlacementDrive drive = new PlacementDrive();
            drive.setDriveId(rs.getLong("drive_id"));
            drive.setRequestId((Integer) rs.getObject("request_id"));
            drive.setCompanyName(rs.getString("company_name"));
            drive.setJobRole(rs.getString("job_role"));
            drive.setJobDescription(rs.getString("job_description"));
            drive.setMinimumCgpa(rs.getDouble("minimum_cgpa"));
            drive.setMaximumBacklogs(rs.getInt("maximum_backlogs"));
            drive.setEligibleDepartment(rs.getString("eligible_department"));
            drive.setGraduationYear(rs.getInt("graduation_year"));

            Date deadline = rs.getDate("application_deadline");
            if (deadline != null) {
                drive.setApplicationDeadline(deadline.toLocalDate());
            }

            Date driveDate = rs.getDate("drive_date");
            if (driveDate != null) {
                drive.setDriveDate(driveDate.toLocalDate());
            }

            drive.setJobLocation(rs.getString("job_location"));
            drive.setSalaryLpa(rs.getDouble("salary_lpa"));
            drive.setStatus(rs.getString("status"));

            return drive;
        });
    }

    public PlacementDrive getDriveById(Long id) {
        String sql = "SELECT * FROM placement_drives WHERE drive_id = ?";

        List<PlacementDrive> drives = template.query(sql, (rs, rowNum) -> {
            PlacementDrive drive = new PlacementDrive();
            drive.setDriveId(rs.getLong("drive_id"));
            drive.setRequestId((Integer) rs.getObject("request_id"));
            drive.setCompanyName(rs.getString("company_name"));
            drive.setJobRole(rs.getString("job_role"));
            drive.setJobDescription(rs.getString("job_description"));
            drive.setMinimumCgpa(rs.getDouble("minimum_cgpa"));
            drive.setMaximumBacklogs(rs.getInt("maximum_backlogs"));
            drive.setEligibleDepartment(rs.getString("eligible_department"));
            drive.setGraduationYear(rs.getInt("graduation_year"));

            Date deadline = rs.getDate("application_deadline");
            if (deadline != null) {
                drive.setApplicationDeadline(deadline.toLocalDate());
            }

            Date driveDate = rs.getDate("drive_date");
            if (driveDate != null) {
                drive.setDriveDate(driveDate.toLocalDate());
            }

            drive.setJobLocation(rs.getString("job_location"));
            drive.setSalaryLpa(rs.getDouble("salary_lpa"));
            drive.setStatus(rs.getString("status"));

            return drive;
        }, id);

        return drives.isEmpty() ? null : drives.get(0);
    }

    public int updateDrive(Long id, PlacementDrive drive) {
        String sql = """
            UPDATE placement_drives SET
                company_name = ?, job_role = ?, job_description = ?,
                minimum_cgpa = ?, maximum_backlogs = ?,
                eligible_department = ?, graduation_year = ?,
                application_deadline = ?, drive_date = ?,
                job_location = ?, salary_lpa = ?, status = ?
            WHERE drive_id = ?
            """;

        return template.update(
                sql,
                drive.getCompanyName(),
                drive.getJobRole(),
                drive.getJobDescription(),
                drive.getMinimumCgpa(),
                drive.getMaximumBacklogs(),
                drive.getEligibleDepartment(),
                drive.getGraduationYear(),
                drive.getApplicationDeadline() == null ? null : Date.valueOf(drive.getApplicationDeadline()),
                drive.getDriveDate() == null ? null : Date.valueOf(drive.getDriveDate()),
                drive.getJobLocation(),
                drive.getSalaryLpa(),
                drive.getStatus(),
                id
        );
    }

    public int deleteDrive(Long id) {
        String sql = "DELETE FROM placement_drives WHERE drive_id = ?";
        return template.update(sql, id);
    }

    public List<PlacementDrive> getEligibleDrives(
            double cgpa,
            int backlogs,
            String branch,
            int graduationYear) {

        String sql = """
            SELECT * FROM placement_drives
            WHERE minimum_cgpa <= ?
            AND maximum_backlogs >= ?
            AND (FIND_IN_SET(?, REPLACE(eligible_department, ' ', '')) > 0 OR eligible_department LIKE ? OR eligible_department = 'ALL')
            AND graduation_year = ?
            AND application_deadline >= CURDATE()
            AND UPPER(status) = 'OPEN'
            ORDER BY application_deadline ASC
            """;

        //removes the extra spaces, checks for the branch in the eligible department string, looks for a pattern, or if all departments are eligible..


        String branchPattern = "%" + branch + "%";

        return template.query(sql, (rs, rowNum) -> {
            PlacementDrive drive = new PlacementDrive();
            drive.setDriveId(rs.getLong("drive_id"));
            drive.setRequestId((Integer) rs.getObject("request_id"));
            drive.setCompanyName(rs.getString("company_name"));
            drive.setJobRole(rs.getString("job_role"));
            drive.setJobDescription(rs.getString("job_description"));
            drive.setMinimumCgpa(rs.getDouble("minimum_cgpa"));
            drive.setMaximumBacklogs(rs.getInt("maximum_backlogs"));
            drive.setEligibleDepartment(rs.getString("eligible_department"));
            drive.setGraduationYear(rs.getInt("graduation_year"));

            Date deadline = rs.getDate("application_deadline");
            if (deadline != null) {
                drive.setApplicationDeadline(deadline.toLocalDate());
            }

            Date driveDate = rs.getDate("drive_date");
            if (driveDate != null) {
                drive.setDriveDate(driveDate.toLocalDate());
            }

            drive.setJobLocation(rs.getString("job_location"));
            drive.setSalaryLpa(rs.getDouble("salary_lpa"));
            drive.setStatus(rs.getString("status"));

            return drive;
        }, cgpa, backlogs, branch, branchPattern, graduationYear);
    }
}