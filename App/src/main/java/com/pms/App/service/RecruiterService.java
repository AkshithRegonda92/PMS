
package com.pms.App.service;

import com.pms.App.dto.RecruiterRegistrationRequest;
import com.pms.App.exception.InvalidRecruiterRequestException;
import com.pms.App.exception.RecruiterAlreadyExistsException;
import com.pms.App.model.Recruiter;
import com.pms.App.repository.RecruiterRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RecruiterService {

    private final RecruiterRepository recruiterRepository;

    public RecruiterService(RecruiterRepository recruiterRepository) {
        this.recruiterRepository = recruiterRepository;
    }

    @Transactional
    public Recruiter registerRecruiter(
            RecruiterRegistrationRequest request,
            int id) {

        validateRequest(request);

        if (recruiterRepository.recruiterExists(id)) {
            throw new RecruiterAlreadyExistsException(
                    "You already have a recruiter profile."
            );
        }

        if (recruiterRepository.companyExists(
                request.getCompanyName().trim())) {
            throw new RecruiterAlreadyExistsException(
                    "This company already has a recruiter account."
            );
        }

        Recruiter recruiter = new Recruiter();
        recruiter.setId(id);
        recruiter.setCompanyName(request.getCompanyName().trim());
        recruiter.setDesignation(request.getDesignation().trim());
        recruiter.setCompanyWebsite(normalizeOptional(request.getCompanyWebsite()));
        recruiter.setCompanyAddress(normalizeOptional(request.getCompanyAddress()));
        recruiter.setContactNumber(request.getContactNumber().trim());
        recruiter.setVerificationStatus("PENDING");

        int rows = recruiterRepository.saveRecruiter(recruiter);

        if (rows != 1) {
            throw new IllegalStateException(
                    "Recruiter registration could not be completed."
            );
        }

        return recruiter;
    }

    private void validateRequest(RecruiterRegistrationRequest request) {
        if (request == null) {
            throw new InvalidRecruiterRequestException(
                    "Recruiter details are required."
            );
        }

        if (isBlank(request.getCompanyName())) {
            throw new InvalidRecruiterRequestException(
                    "Company name is required."
            );
        }

        if (isBlank(request.getDesignation())) {
            throw new InvalidRecruiterRequestException(
                    "Designation is required."
            );
        }

        if (isBlank(request.getContactNumber())) {
            throw new InvalidRecruiterRequestException(
                    "Contact number is required."
            );
        }

        if (request.getCompanyName().trim().length() > 100) {
            throw new InvalidRecruiterRequestException(
                    "Company name must not exceed 100 characters."
            );
        }

        if (request.getDesignation().trim().length() > 100) {
            throw new InvalidRecruiterRequestException(
                    "Designation must not exceed 100 characters."
            );
        }

        if (request.getContactNumber().trim().length() > 20) {
            throw new InvalidRecruiterRequestException(
                    "Contact number must not exceed 20 characters."
            );
        }

        if (request.getCompanyWebsite() != null
                && request.getCompanyWebsite().trim().length() > 255) {
            throw new InvalidRecruiterRequestException(
                    "Company website must not exceed 255 characters."
            );
        }

        if (request.getCompanyAddress() != null
                && request.getCompanyAddress().trim().length() > 255) {
            throw new InvalidRecruiterRequestException(
                    "Company address must not exceed 255 characters."
            );
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private String normalizeOptional(String value) {
        return isBlank(value) ? null : value.trim();
    }
}
