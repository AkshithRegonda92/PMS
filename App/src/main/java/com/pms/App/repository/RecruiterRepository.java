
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

        Integer count = template.queryForObject(
                sql,
                Integer.class,
                id
        );

        return count != null && count > 0;
    }

    public boolean companyExists(String companyName) {
        String sql = "SELECT COUNT(*) FROM recruiters WHERE LOWER(company_name) = LOWER(?)";

        Integer count = template.queryForObject(
                sql,
                Integer.class,
                companyName
        );

        return count != null && count > 0;
    }

    public int saveRecruiter(Recruiter recruiter) {
        String sql = """
                INSERT INTO recruiters
                (id, company_name, designation, company_website,
                 company_address, contact_number)
                VALUES (?, ?, ?, ?, ?, ?)
                """;

        try {
            return template.update(
                    sql,
                    recruiter.getId(),
                    recruiter.getCompanyName(),
                    recruiter.getDesignation(),
                    recruiter.getCompanyWebsite(),
                    recruiter.getCompanyAddress(),
                    recruiter.getContactNumber()
            );
        } catch (DuplicateKeyException exception) {
            throw new RecruiterAlreadyExistsException(
                    "A recruiter profile or company with these details already exists."
            );
        }
    }
}
