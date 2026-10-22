
package com.pms.App.controller;

import com.pms.App.dto.RecruiterRegistrationRequest;
import com.pms.App.model.Recruiter;
import com.pms.App.service.RecruiterService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/recruiters")
public class RecruiterController {

    private final RecruiterService recruiterService;

    public RecruiterController(RecruiterService recruiterService) {
        this.recruiterService = recruiterService;
    }

    @PostMapping("/register/me")
    public ResponseEntity<?> registerRecruiter(
            @RequestBody RecruiterRegistrationRequest request,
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
                    .body(Map.of("error", "Only recruiters can register a recruiter profile."));
        }

        if (!(sessionUserId instanceof Integer)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "User session contains an invalid ID."));
        }

        int id = (Integer) sessionUserId;

        Recruiter recruiter = recruiterService.registerRecruiter(request, id);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of(
                        "message", "Recruiter profile submitted successfully for verification.",
                        "verificationStatus", recruiter.getVerificationStatus()
                ));
    }
}
