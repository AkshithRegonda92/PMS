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
@RequestMapping("/officer")
public class OfficerController {

    private final PlacementRequestService placementRequestService;

    public OfficerController(
            PlacementRequestService placementRequestService) {
        this.placementRequestService = placementRequestService;
    }

    @GetMapping("/placement-requests")
    public ResponseEntity<?> getAllPlacementRequests(
            HttpServletRequest httpRequest) {

        HttpSession session = httpRequest.getSession(false);

        if (session == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Please log in first."));
        }

        String role = (String) session.getAttribute("loggedInUserRole");

        if (!"OFFICER".equals(role)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("error", "Only placement officers can view placement requests."));
        }

        List<PlacementRequest> requests =
                placementRequestService.getAllRequests();

        return ResponseEntity.ok(requests);
    }

    @PutMapping("/placement-requests/{requestId}/status")
    public ResponseEntity<?> updatePlacementRequestStatus(
            @PathVariable int requestId,
            @RequestBody Map<String, String> body,
            HttpServletRequest httpRequest) {

        HttpSession session = httpRequest.getSession(false);

        if (session == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Please log in first."));
        }

        String role = (String) session.getAttribute("loggedInUserRole");

        if (!"OFFICER".equals(role)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("error",
                            "Only placement officers can update placement requests."));
        }

        String status = body.get("status");

        placementRequestService.updateRequestStatus(requestId, status);

        return ResponseEntity.ok(Map.of(
                "message", "Placement request status updated successfully.",
                "requestId", requestId,
                "status", status
        ));
    }
}
