package com.pms.App.controller;

import com.pms.App.dto.LoginRequest;
import com.pms.App.dto.RegisterRequest;
import com.pms.App.dto.SendOtpRequest;
import com.pms.App.dto.VerifyOtpRequest;
import com.pms.App.enums.Role;
import com.pms.App.model.User;
import com.pms.App.repository.UserRepository;
import com.pms.App.service.AuthService;
import com.pms.App.service.OtpService;
import com.pms.App.service.PasswordService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.Map;

@RestController
public class AuthController {
    private final UserRepository userRepository;
    private final OtpService otpService;
    private final PasswordService passwordService;
    private final AuthService authService;

    public AuthController(UserRepository userRepository, OtpService otpService,
                          PasswordService passwordService, AuthService authService){
        this.userRepository = userRepository;
        this.otpService = otpService;
        this.passwordService = passwordService;
        this.authService = authService;
    }

    @PostMapping("/sign-up")
    public ResponseEntity<?> register(@RequestBody RegisterRequest request){
        String name = request.getName();
        String email = request.getEmail();
        Role role = request.getRole();

        if (name == null || name.trim().isEmpty() || email == null || email.trim().isEmpty()
                || request.getPassword() == null || role == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", "All fields are required."));
        }

        String password_hash = passwordService.hashPassword(request.getPassword());
        Instant created_at = Instant.now();

        boolean validUser = authService.verifyUser(email, role.name());

        if(!validUser){
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("error", "Please enter a valid institutional email."));
        }

        if(!otpService.emailVerified(email)){
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Please verify your email OTP before signing up."));
        }

        if(userRepository.userExistsByEmail(email)){
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("error", "User with this email already exists. Please proceed to login."));
        }

        int rows = userRepository.saveUser(name.trim(), email.trim().toLowerCase(), password_hash, role, true, created_at);

        if(rows == 1){
            return ResponseEntity.ok(Map.of("message", "User registered successfully. You can now login."));
        }

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("error", "Registration failed due to an internal server error."));
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request, HttpSession session, HttpServletRequest req){
        String email = request.getEmail();
        String password = request.getPassword();

        if (email == null || email.trim().isEmpty() || password == null || password.isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", "Email and password are required."));
        }

        email = email.trim().toLowerCase();

        boolean userExists = userRepository.userExistsByEmail(email);

        if(!userExists){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", "User does not exist. Please register first."));
        }

        String passwordHash = userRepository.getPasswordByEmail(email);

        boolean valid = passwordService.verifyPassword(password, passwordHash);

        if(valid){
            User u = userRepository.findByEmail(email);
            req.changeSessionId();
            session.setAttribute("loggedInUserId", u.getUserId());
            session.setAttribute("loggedInUserRole", u.getRole().name());
            session.setAttribute("loggedInUserName", u.getName());
            session.setAttribute("loggedInUserEmail", u.getEmail());

            return ResponseEntity.ok(Map.of(
                    "message", "Login successful.",
                    "userId", u.getUserId(),
                    "name", u.getName(),
                    "email", u.getEmail(),
                    "role", u.getRole().name()
            ));
        } else {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Incorrect password."));
        }
    }

    @GetMapping("/auth/me")
    public ResponseEntity<?> getCurrentUser(HttpServletRequest request) {
        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("loggedInUserId") == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Not authenticated."));
        }

        int userId = (Integer) session.getAttribute("loggedInUserId");
        String role = (String) session.getAttribute("loggedInUserRole");
        String name = (String) session.getAttribute("loggedInUserName");
        String email = (String) session.getAttribute("loggedInUserEmail");

        return ResponseEntity.ok(Map.of(
                "userId", userId,
                "role", role != null ? role : "",
                "name", name != null ? name : "",
                "email", email != null ? email : ""
        ));
    }

    @PostMapping("/send-otp")
    public ResponseEntity<?> sendOtp(@RequestBody SendOtpRequest request){
        String email = request.getEmail();

        if (email == null || email.trim().isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", "Email is required."));
        }

        otpService.sendOtp(email.trim().toLowerCase());

        return ResponseEntity.ok(Map.of("message", "OTP sent successfully to " + email));
    }

    @PostMapping("/verify-otp")
    public ResponseEntity<?> verifyOtp(@RequestBody VerifyOtpRequest request){
        String email = request.getEmail();
        String otp = request.getOtp();

        if (email == null || otp == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", "Email and OTP are required."));
        }

        boolean result = otpService.verifyOtp(email.trim().toLowerCase(), otp.trim());

        if(!result){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", "Invalid or expired OTP."));
        }

        return ResponseEntity.ok(Map.of("message", "Email verified successfully."));
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(HttpServletRequest request){
        HttpSession session = request.getSession(false);

        if(session != null){
            session.invalidate();
        }
        return ResponseEntity.ok(Map.of("message", "Logged out successfully."));
    }
}
