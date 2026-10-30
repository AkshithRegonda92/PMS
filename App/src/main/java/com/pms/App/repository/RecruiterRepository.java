package com.pms.App.repository;

import com.pms.App.exception.RecruiterAlreadyExistsException;
import com.pms.App.model.Recruiter;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class RecruiterRepository {

    private final JdbcTemplate template;

    public RecruiterRepository(JdbcTemplate template) {
        this.template = template;
    }

    public boolean recruiterExists(long id) {
        String sql = "SELECT COUNT(*) FROM recruiters WHERE id = ?";
        Integer count = template.queryForObject(sql, Integer.class, id);
        return count != null && count > 0;
    }

    public boolean companyExists(String companyName) {
        String sql = "SELECT COUNT(*) FROM recruiters WHERE LOWER(company_name) = LOWER(?)";
        Integer count = template.queryForObject(sql, Integer.class, companyName);
        return count != null && count > 0;
    }

    public Recruiter findRecruiterById(int id) {
        String sql = "SELECT * FROM recruiters WHERE id = ?";
        return template.query(sql, rs -> {
            if (rs.next()) {
                Recruiter r = new Recruiter();
                r.setId(rs.getInt("id"));
                r.setCompanyName(rs.getString("company_name"));
                r.setDesignation(rs.getString("designation"));
                r.setCompanyWebsite(rs.getString("company_website"));
                r.setCompanyAddress(rs.getString("company_address"));
                r.setContactNumber(rs.getString("contact_number"));
                r.setVerificationStatus(rs.getString("verification_status"));
                return r;
            }
            return null;
        }, id);
    }

    public int saveRecruiter(Recruiter recruiter) {
        String sql = """
                INSERT INTO recruiters
                (id, company_name, designation, company_website,
                 company_address, contact_number, verification_status)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """;

        try {
            return template.update(
                    sql,
                    recruiter.getId(),
                    recruiter.getCompanyName(),
                    recruiter.getDesignation(),
                    recruiter.getCompanyWebsite(),
                    recruiter.getCompanyAddress(),
                    recruiter.getContactNumber(),
                    recruiter.getVerificationStatus() != null ? recruiter.getVerificationStatus() : "PENDING"
            );
        } catch (DuplicateKeyException exception) {
            throw new RecruiterAlreadyExistsException(
                    "A recruiter profile or company with these details already exists."
            );
        }
    }

    public int updateRecruiter(Recruiter recruiter) {
        String sql = """
            UPDATE recruiters
            SET company_name = ?, designation = ?, company_website = ?,
                company_address = ?, contact_number = ?
            WHERE id = ?
            """;

        return template.update(
                sql,
                recruiter.getCompanyName(),
                recruiter.getDesignation(),
                recruiter.getCompanyWebsite(),
                recruiter.getCompanyAddress(),
                recruiter.getContactNumber(),
                recruiter.getId()
        );
    }
}
