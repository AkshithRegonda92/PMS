package com.pms.App.service;

import com.pms.App.exception.InvalidRecruiterRequestException;
import com.pms.App.model.PlacementRequest;
import com.pms.App.model.Student;
import com.pms.App.repository.PlacementRequestRepository;
import com.pms.App.repository.RecruiterRepository;
import com.pms.App.repository.StudentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PlacementRequestService {

    private final PlacementRequestRepository placementRequestRepository;
    private final RecruiterRepository recruiterRepository;
    private final StudentRepository studentRepository;

    public PlacementRequestService(
            PlacementRequestRepository placementRequestRepository,
            RecruiterRepository recruiterRepository,
            StudentRepository studentRepository) {
        this.placementRequestRepository = placementRequestRepository;
        this.recruiterRepository = recruiterRepository;
        this.studentRepository = studentRepository;
    }

    @Transactional
    public PlacementRequest submitRequest(
            PlacementRequest request,
            int recruiterId) {

        validateRequest(request);

        if (!recruiterRepository.recruiterExists(recruiterId)) {
            throw new InvalidRecruiterRequestException(
                    "Please register your recruiter profile first."
            );
        }

        request.setId(0);
        request.setRecruiterId(recruiterId);
        request.setStatus("PENDING");

        int rows = placementRequestRepository.save(request);

        if (rows != 1) {
            throw new IllegalStateException(
                    "Placement request could not be submitted."
            );
        }

        return request;
    }

    public PlacementRequest getRequestById(int id) {
        return placementRequestRepository.findById(id);
    }

    public void updatePendingRequest(int id, PlacementRequest request, int recruiterId) {
        validateRequest(request);

        int rows = placementRequestRepository.updateRequest(id, recruiterId, request);
        if (rows == 0) {
            throw new IllegalStateException("Only PENDING requests owned by you can be updated.");
        }
    }

    public void deletePendingRequest(int id, int recruiterId) {
        int rows = placementRequestRepository.deleteRequest(id, recruiterId);
        if (rows == 0) {
            throw new IllegalStateException("Only PENDING requests owned by you can be deleted.");
        }
    }

    private void validateRequest(PlacementRequest request) {
        if (request == null) {
            throw new InvalidRecruiterRequestException("Placement request details are required.");
        }

        if (isBlank(request.getCompany())) {
            throw new InvalidRecruiterRequestException("Company name is required.");
        }

        if (isBlank(request.getJobRole())) {
            throw new InvalidRecruiterRequestException("Job role is required.");
        }

        if (request.getSalary() <= 0) {
            throw new InvalidRecruiterRequestException("Salary must be greater than zero.");
        }

        if (request.getOpenings() <= 0) {
            throw new InvalidRecruiterRequestException("Number of openings must be greater than zero.");
        }

        if (request.getMinCgpa() < 0 || request.getMinCgpa() > 10) {
            throw new InvalidRecruiterRequestException("Minimum CGPA must be between 0 and 10.");
        }

        if (isBlank(request.getEligibleBranches())) {
            throw new InvalidRecruiterRequestException("Eligible branches are required.");
        }

        if (isBlank(request.getJobDescription())) {
            throw new InvalidRecruiterRequestException("Job description is required.");
        }

        request.setCompany(request.getCompany().trim());
        request.setJobRole(request.getJobRole().trim());
        request.setEligibleBranches(request.getEligibleBranches().trim());
        request.setRequiredSkills(normalizeOptional(request.getRequiredSkills()));
        request.setJobDescription(request.getJobDescription().trim());
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private String normalizeOptional(String value) {
        return isBlank(value) ? null : value.trim();
    }

    public List<PlacementRequest> getAllRequests() {
        return placementRequestRepository.findAll();
    }

    public void updateRequestStatus(int requestId, String status) {
        if (requestId <= 0) {
            throw new IllegalArgumentException("Invalid placement request ID.");
        }

        if (status == null || (!status.equals("APPROVED") && !status.equals("REJECTED"))) {
            throw new IllegalArgumentException("Status must be APPROVED or REJECTED.");
        }

        int rowsUpdated = placementRequestRepository.updateStatus(requestId, status);

        if (rowsUpdated == 0) {
            throw new IllegalArgumentException("Placement request not found.");
        }
    }

    public List<PlacementRequest> getMyRequests(int recruiterId) {
        if (recruiterId <= 0) {
            throw new IllegalArgumentException("Invalid recruiter ID.");
        }

        return placementRequestRepository.findByRecruiterId(recruiterId);
    }

    public List<PlacementRequest> getApprovedRequests(int userId) {
        if (userId <= 0) {
            throw new IllegalArgumentException("Invalid student ID.");
        }

        Student student = studentRepository.findStudentByUserId(userId);

        if (student == null) {
            throw new IllegalArgumentException("Please complete your student profile first.");
        }

        if (student.getBacklogs() > 0) {
            return List.of();
        }

        List<PlacementRequest> approvedRequests = placementRequestRepository.findApprovedRequests();

        return approvedRequests.stream()
                .filter(request -> student.getCgpa() >= request.getMinCgpa())
                .filter(request -> isBranchEligible(student.getBranch().name(), request.getEligibleBranches()))
                .toList();
    }

    private boolean isBranchEligible(String studentBranch, String eligibleBranches) {
        if (studentBranch == null || eligibleBranches == null) {
            return false;
        }

        return java.util.Arrays.stream(eligibleBranches.split(","))
                .map(String::trim)
                .anyMatch(branch -> branch.equalsIgnoreCase(studentBranch));
    }
}
