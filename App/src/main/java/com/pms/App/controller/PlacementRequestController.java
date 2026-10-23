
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

    public PlacementRequestController(
            PlacementRequestService placementRequestService) {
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

        if (!(sessionUserId instanceof Integer)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "User session contains an invalid ID."));
        }

        int recruiterId = (Integer) sessionUserId;

        PlacementRequest savedRequest =
                placementRequestService.submitRequest(request, recruiterId);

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
                    .body(Map.of("error",
                            "Only recruiters can view their placement requests."));
        }

        Integer recruiterId = (Integer) session.getAttribute("loggedInUserId");

        if (recruiterId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Recruiter session is invalid."));
        }

        List<PlacementRequest> requests =
                placementRequestService.getMyRequests(recruiterId);

        return ResponseEntity.ok(requests);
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

        Object sessionUserId = session.getAttribute("loggedInUserId");

        if (!(sessionUserId instanceof Integer)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Invalid user session."));
        }

        List<PlacementRequest> requests =
                placementRequestService.getApprovedRequests((Integer) sessionUserId);

        return ResponseEntity.ok(requests);
    }

}
