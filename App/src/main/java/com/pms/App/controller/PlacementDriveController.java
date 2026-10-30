package com.pms.App.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.pms.App.model.PlacementDrive;
import com.pms.App.service.PlacementDriveService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

@RestController
@RequestMapping("/api/placement-drives")
public class PlacementDriveController {

    private final PlacementDriveService service;

    public PlacementDriveController(PlacementDriveService service) {
        this.service = service;
    }

    // Create placement drive - OFFICER only
    @PostMapping
    public ResponseEntity<?> createDrive(
            @RequestBody PlacementDrive drive,
            HttpServletRequest httpRequest) {

        HttpSession session = httpRequest.getSession(false);

        if (session == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Please log in first."));
        }

        String role = (String) session.getAttribute("loggedInUserRole");
        Object sessionUserId = session.getAttribute("loggedInUserId");

        if (!"OFFICER".equals(role)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of(
                            "error",
                            "Only placement officers can create placement drives."
                    ));
        }

        if (!(sessionUserId instanceof Integer)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Invalid user session."));
        }

        int result = service.createDrive(drive);

        if (result != 1) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Placement drive creation failed."));
        }

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of(
                        "message", "Placement drive created successfully."
                ));
    }

    // View all placement drives
    @GetMapping
    public ResponseEntity<?> getAllDrives() {
        List<PlacementDrive> drives = service.getAllDrives();
        return ResponseEntity.ok(drives);
    }

    // View one placement drive
    @GetMapping("/{id}")
    public ResponseEntity<?> getDriveById(@PathVariable Long id) {

        PlacementDrive drive = service.getDriveById(id);

        if (drive == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Placement drive not found."));
        }

        return ResponseEntity.ok(drive);
    }

    // Update placement drive - OFFICER only
    @PutMapping("/{id}")
    public ResponseEntity<?> updateDrive(
            @PathVariable Long id,
            @RequestBody PlacementDrive drive,
            HttpServletRequest httpRequest){

        HttpSession session = httpRequest.getSession(false);

        if (session == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Please log in first."));
        }

        String role = (String) session.getAttribute("loggedInUserRole");
        Object sessionUserId = session.getAttribute("loggedInUserId");

        if (!"OFFICER".equals(role)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of(
                            "error",
                            "Only placement officers can update placement drives."
                    ));
        }

        if (!(sessionUserId instanceof Integer)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Invalid user session."));
        }

        int result = service.updateDrive(id, drive);

        if (result == 0) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Placement drive not found."));
        }

        return ResponseEntity.ok(
                Map.of("message", "Placement drive updated successfully.")
        );
    }
    // Delete placement drive - OFFICER only
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteDrive(
            @PathVariable Long id,
            HttpServletRequest httpRequest) {

        HttpSession session = httpRequest.getSession(false);

        if (session == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Please log in first."));
        }

        String role = (String) session.getAttribute("loggedInUserRole");
        Object sessionUserId = session.getAttribute("loggedInUserId");

        if (!"OFFICER".equals(role)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of(
                            "error",
                            "Only placement officers can delete placement drives."
                    ));
        }

        if (!(sessionUserId instanceof Integer)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Invalid user session."));
        }

        int result = service.deleteDrive(id);

        if (result == 0) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Placement drive not found."));
        }

        return ResponseEntity.ok(
                Map.of("message", "Placement drive deleted successfully.")
        );
    }
}