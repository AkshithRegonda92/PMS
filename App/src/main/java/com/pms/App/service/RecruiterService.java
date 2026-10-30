package com.pms.App.service;

import com.pms.App.dto.RecruiterRegistrationRequest;
import com.pms.App.dto.StudentDetailDTO;
import com.pms.App.exception.InvalidRecruiterRequestException;
import com.pms.App.exception.RecruiterAlreadyExistsException;
import com.pms.App.model.PlacementRequest;
import com.pms.App.model.Recruiter;
import com.pms.App.repository.PlacementRequestRepository;
import com.pms.App.repository.RecruiterRepository;
import com.pms.App.repository.ShortlistRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class RecruiterService {

    private final RecruiterRepository recruiterRepository;
    private final PlacementRequestRepository placementRequestRepository;
    private final StudentService studentService;
    private final ShortlistRepository shortlistRepository;

    public RecruiterService(
            RecruiterRepository recruiterRepository,
            PlacementRequestRepository placementRequestRepository,
            StudentService studentService,
            ShortlistRepository shortlistRepository) {
        this.recruiterRepository = recruiterRepository;
        this.placementRequestRepository = placementRequestRepository;
        this.studentService = studentService;
        this.shortlistRepository = shortlistRepository;
    }

    public Recruiter getRecruiterProfile(int id) {
        return recruiterRepository.findRecruiterById(id);
    }

    @Transactional
    public Recruiter registerRecruiter(RecruiterRegistrationRequest request, int id) {
        validateRequest(request);

        boolean exists = recruiterRepository.recruiterExists(id);

        Recruiter recruiter = new Recruiter();
        recruiter.setId(id);
        recruiter.setCompanyName(request.getCompanyName().trim());
        recruiter.setDesignation(request.getDesignation().trim());
        recruiter.setCompanyWebsite(normalizeOptional(request.getCompanyWebsite()));
        recruiter.setCompanyAddress(normalizeOptional(request.getCompanyAddress()));
        recruiter.setContactNumber(request.getContactNumber().trim());

        if (exists) {
            recruiterRepository.updateRecruiter(recruiter);
            return recruiter;
        }

        recruiter.setVerificationStatus("VERIFIED");
        int rows = recruiterRepository.saveRecruiter(recruiter);

        if (rows != 1) {
            throw new IllegalStateException("Recruiter registration could not be completed.");
        }

        return recruiter;
    }

    public List<StudentDetailDTO> getEligibleStudentsForRequest(int requestId, int recruiterId) {
        PlacementRequest request = placementRequestRepository.findById(requestId);
        if (request == null) {
            throw new IllegalArgumentException("Placement request not found.");
        }

        if (request.getRecruiterId() != recruiterId) {
            throw new IllegalArgumentException("You are not authorized to view students for this request.");
        }

        if (!"APPROVED".equalsIgnoreCase(request.getStatus())) {
            throw new IllegalStateException("Students can only be viewed once the recruitment request is APPROVED.");
        }

        return studentService.getEligibleStudentsForRequest(requestId);
    }

    public void shortlistStudent(int requestId, int studentId, int recruiterId) {
        PlacementRequest request = placementRequestRepository.findById(requestId);
        if (request == null) {
            throw new IllegalArgumentException("Placement request not found.");
        }

        if (request.getRecruiterId() != recruiterId) {
            throw new IllegalArgumentException("You are not authorized to shortlist for this request.");
        }

        shortlistRepository.addShortlist(requestId, studentId);
    }

    public void removeShortlist(int requestId, int studentId, int recruiterId) {
        PlacementRequest request = placementRequestRepository.findById(requestId);
        if (request == null) {
            throw new IllegalArgumentException("Placement request not found.");
        }

        if (request.getRecruiterId() != recruiterId) {
            throw new IllegalArgumentException("You are not authorized to manage shortlist for this request.");
        }

        shortlistRepository.removeShortlist(requestId, studentId);
    }

    public List<StudentDetailDTO> getShortlistedStudents(int requestId, int recruiterId) {
        PlacementRequest request = placementRequestRepository.findById(requestId);
        if (request == null) {
            throw new IllegalArgumentException("Placement request not found.");
        }

        if (request.getRecruiterId() != recruiterId) {
            throw new IllegalArgumentException("You are not authorized to view this shortlist.");
        }

        return shortlistRepository.getShortlistedStudents(requestId);
    }

    private void validateRequest(RecruiterRegistrationRequest request) {
        if (request == null) {
            throw new InvalidRecruiterRequestException("Recruiter details are required.");
        }

        if (isBlank(request.getCompanyName())) {
            throw new InvalidRecruiterRequestException("Company name is required.");
        }

        if (isBlank(request.getDesignation())) {
            throw new InvalidRecruiterRequestException("Designation is required.");
        }

        if (isBlank(request.getContactNumber())) {
            throw new InvalidRecruiterRequestException("Contact number is required.");
        }

        if (request.getCompanyName().trim().length() > 100) {
            throw new InvalidRecruiterRequestException("Company name must not exceed 100 characters.");
        }

        if (request.getDesignation().trim().length() > 100) {
            throw new InvalidRecruiterRequestException("Designation must not exceed 100 characters.");
        }

        if (request.getContactNumber().trim().length() > 20) {
            throw new InvalidRecruiterRequestException("Contact number must not exceed 20 characters.");
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private String normalizeOptional(String value) {
        return isBlank(value) ? null : value.trim();
    }
}
