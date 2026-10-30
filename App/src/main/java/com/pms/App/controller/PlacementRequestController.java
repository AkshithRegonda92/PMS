package com.pms.App.controller;

import com.pms.App.model.PlacementRequest;
import com.pms.App.service.PlacementRequestService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/placement-requests")
public class PlacementRequestController {

    private final PlacementRequestService placementRequestService;

    public PlacementRequestController(PlacementRequestService placementRequestService) {
        this.placementRequestService = placementRequestService;
    }

    @PostMapping
    public ResponseEntity<?> submitRequest(
            @RequestBody PlacementRequest request,
            HttpServletRequest httpRequest) {

        HttpSession session = httpRequest.getSession(false);

        if (session == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Please log in first."));
        }

        String role = (String) session.getAttribute("loggedInUserRole");
        Object sessionUserId = session.getAttribute("loggedInUserId");

        if (!"RECRUITER".equals(role)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("error", "Only recruiters can submit placement requests."));
        }

        int recruiterId = (Integer) sessionUserId;

        PlacementRequest savedRequest = placementRequestService.submitRequest(request, recruiterId);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of(
                        "message", "Placement request submitted successfully.",
                        "requestId", savedRequest.getId(),
                        "status", savedRequest.getStatus()
                ));
    }

    @GetMapping("/my")
    public ResponseEntity<?> getMyRequests(HttpServletRequest httpRequest) {
        HttpSession session = httpRequest.getSession(false);

        if (session == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Please log in first."));
        }

        String role = (String) session.getAttribute("loggedInUserRole");

        if (!"RECRUITER".equals(role)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("error", "Only recruiters can view their placement requests."));
        }

        int recruiterId = (Integer) session.getAttribute("loggedInUserId");
        List<PlacementRequest> requests = placementRequestService.getMyRequests(recruiterId);

        return ResponseEntity.ok(requests);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getRequestById(@PathVariable int id, HttpServletRequest httpRequest) {
        HttpSession session = httpRequest.getSession(false);

        if (session == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Please log in first."));
        }

        PlacementRequest request = placementRequestService.getRequestById(id);
        if (request == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Placement request not found."));
        }

        return ResponseEntity.ok(request);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateRequest(
            @PathVariable int id,
            @RequestBody PlacementRequest request,
            HttpServletRequest httpRequest) {

        HttpSession session = httpRequest.getSession(false);

        if (session == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Please log in first."));
        }

        String role = (String) session.getAttribute("loggedInUserRole");

        if (!"RECRUITER".equals(role)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("error", "Only recruiters can update placement requests."));
        }

        int recruiterId = (Integer) session.getAttribute("loggedInUserId");

        try {
            placementRequestService.updatePendingRequest(id, request, recruiterId);
            return ResponseEntity.ok(Map.of("message", "Placement request updated successfully."));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteRequest(@PathVariable int id, HttpServletRequest httpRequest) {
        HttpSession session = httpRequest.getSession(false);

        if (session == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Please log in first."));
        }

        String role = (String) session.getAttribute("loggedInUserRole");

        if (!"RECRUITER".equals(role)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("error", "Only recruiters can delete placement requests."));
        }

        int recruiterId = (Integer) session.getAttribute("loggedInUserId");

        try {
            placementRequestService.deletePendingRequest(id, recruiterId);
            return ResponseEntity.ok(Map.of("message", "Placement request deleted successfully."));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/approved")
    public ResponseEntity<?> getApprovedRequests(HttpServletRequest httpRequest) {
        HttpSession session = httpRequest.getSession(false);

        if (session == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Please log in first."));
        }

        String role = (String) session.getAttribute("loggedInUserRole");

        if (!"STUDENT".equals(role)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("error", "Only students can view approved placement requests."));
        }

        int userId = (Integer) session.getAttribute("loggedInUserId");
        List<PlacementRequest> requests = placementRequestService.getApprovedRequests(userId);

        return ResponseEntity.ok(requests);
    }
}
