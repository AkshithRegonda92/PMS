package com.pms.App.repository;

import com.pms.App.dto.StatisticsDTO;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class StatisticsRepository {

    private final JdbcTemplate template;

    public StatisticsRepository(JdbcTemplate template) {
        this.template = template;
    }

    public StatisticsDTO getStatistics() {
        StatisticsDTO stats = new StatisticsDTO();

        // Total students
        Integer totalStudents = template.queryForObject(
                "SELECT COUNT(*) FROM students", Integer.class);
        stats.setTotalStudents(totalStudents != null ? totalStudents : 0);

        // Placed students
        Integer placedStudents = template.queryForObject(
                "SELECT COUNT(*) FROM students WHERE placed = TRUE", Integer.class);
        stats.setPlacedStudents(placedStudents != null ? placedStudents : 0);
        stats.setUnplacedStudents(Math.max(0, stats.getTotalStudents() - stats.getPlacedStudents()));

        // Placement rate
        if (stats.getTotalStudents() > 0) {
            double rate = ((double) stats.getPlacedStudents() / stats.getTotalStudents()) * 100.0;
            stats.setPlacementRate(Math.round(rate * 100.0) / 100.0);
        } else {
            stats.setPlacementRate(0.0);
        }

        // Package stats from student_placements
        Double avgPkg = template.queryForObject(
                "SELECT COALESCE(AVG(salary_lpa), 0) FROM student_placements", Double.class);
        stats.setAveragePackageLpa(avgPkg != null ? Math.round(avgPkg * 100.0) / 100.0 : 0.0);

        Double maxPkg = template.queryForObject(
                "SELECT COALESCE(MAX(salary_lpa), 0) FROM student_placements", Double.class);
        stats.setHighestPackageLpa(maxPkg != null ? Math.round(maxPkg * 100.0) / 100.0 : 0.0);

        // Counts of drives, requests, applications
        Integer totalDrives = template.queryForObject(
                "SELECT COUNT(*) FROM placement_drives", Integer.class);
        stats.setTotalDrives(totalDrives != null ? totalDrives : 0);

        Integer totalRequests = template.queryForObject(
                "SELECT COUNT(*) FROM placement_requests", Integer.class);
        stats.setTotalRequests(totalRequests != null ? totalRequests : 0);

        Integer totalApps = template.queryForObject(
                "SELECT COUNT(*) FROM placement_applications", Integer.class);
        stats.setTotalApplications(totalApps != null ? totalApps : 0);

        // Department-wise stats
        String deptSql = """
            SELECT s.branch,
                   COUNT(s.id) AS total_students,
                   SUM(CASE WHEN s.placed = TRUE THEN 1 ELSE 0 END) AS placed_students,
                   COALESCE(AVG(sp.salary_lpa), 0) AS avg_package
            FROM students s
            LEFT JOIN student_placements sp ON s.id = sp.student_id
            GROUP BY s.branch
            ORDER BY total_students DESC
            """;

        List<StatisticsDTO.DepartmentStat> deptStats = template.query(deptSql, (rs, rowNum) -> {
            String branch = rs.getString("branch");
            int total = rs.getInt("total_students");
            int placed = rs.getInt("placed_students");
            double avg = rs.getDouble("avg_package");
            double rate = total > 0 ? ((double) placed / total) * 100.0 : 0.0;

            return new StatisticsDTO.DepartmentStat(
                    branch, total, placed,
                    Math.round(rate * 100.0) / 100.0,
                    Math.round(avg * 100.0) / 100.0
            );
        });
        stats.setDepartmentStats(deptStats);

        // Company-wise stats
        String compSql = """
            SELECT sp.company_name,
                   COUNT(sp.student_id) AS placed_count,
                   AVG(sp.salary_lpa) AS avg_package,
                   MAX(sp.salary_lpa) AS max_package
            FROM student_placements sp
            GROUP BY sp.company_name
            ORDER BY placed_count DESC, avg_package DESC
            """;

        List<StatisticsDTO.CompanyStat> compStats = template.query(compSql, (rs, rowNum) -> {
            String company = rs.getString("company_name");
            int count = rs.getInt("placed_count");
            double avg = rs.getDouble("avg_package");
            double max = rs.getDouble("max_package");

            return new StatisticsDTO.CompanyStat(
                    company, count,
                    Math.round(avg * 100.0) / 100.0,
                    Math.round(max * 100.0) / 100.0
            );
        });
        stats.setCompanyStats(compStats);

        return stats;
    }
}
