package com.pms.App.controller;

import com.pms.App.dto.LoginRequest;
import com.pms.App.dto.RegisterRequest;
import com.pms.App.dto.SendOtpRequest;
import com.pms.App.dto.VerifyOtpRequest;
import com.pms.App.enums.Role;
import com.pms.App.model.User;
import com.pms.App.repository.UserRepository;
import com.pms.App.service.AuthService;
import com.pms.App.service.EmailService;
import com.pms.App.service.OtpService;
import com.pms.App.service.PasswordService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;

@RestController
public class AuthController
{
    private final UserRepository userRepository;
    private final OtpService otpService;
    private final PasswordService passwordService;
    private final EmailService emailService;
    private final AuthService authService;

    public AuthController(UserRepository userRepository, OtpService otpService, EmailService emailService,PasswordService passwordService,AuthService authService){
        this.userRepository = userRepository;
        this.otpService = otpService;
        this.emailService = emailService;
        this.passwordService = passwordService;
        this.authService = authService;
    }

    @PostMapping("/sign-up")
    public ResponseEntity<String> register(@RequestBody RegisterRequest request){

        String name = request.getName();
        String email = request.getEmail();
        String password_hash = passwordService.hashPassword(request.getPassword());
        Role role = request.getRole();
        Instant created_at = Instant.now();

        boolean validUser = authService.verifyUser(email,role.name());

        if(!validUser){
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Please enter a valid email..");
        }

        if(!otpService.emailVerified(request.getEmail())){
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Please verify your email..");
        }

        if(userRepository.userExistsByEmail(request.getEmail())){
            return ResponseEntity.status(HttpStatus.CONFLICT).body("User already exists. Please proceed to login..");
        }

        int rows = userRepository.saveUser(name,email,password_hash,role,true,created_at);

        if(rows == 1){
            return ResponseEntity.ok("User registered successfully..");
        }

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("Registration failed due to some internal server error..");


    }

    @PostMapping("/login")
    public ResponseEntity<String> login(@RequestBody LoginRequest request, HttpSession session, HttpServletRequest req){
        String email = request.getEmail();
        String password = request.getPassword();

        boolean userExists = userRepository.userExistsByEmail(email);

        if(!userExists){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("User does not exist.. Please register first..");
        }

        String passwordHash = userRepository.getPasswordByEmail(email);

        boolean valid = passwordService.verifyPassword(password,passwordHash);

        if(valid){
            User u = userRepository.findByEmail(request.getEmail());
            req.changeSessionId();
            session.setAttribute("loggedInUserId",u.getUserId());
            session.setAttribute("loggedInUserRole", u.getRole().name());
            return ResponseEntity.ok("Log in is successfull..");
        }else{
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Please enter the correct password");
        }


    }

    @PostMapping("/send-otp")
    public ResponseEntity<String> sendOtp(@RequestBody SendOtpRequest request){
        String email = request.getEmail();

        otpService.sendOtp(email);

        return ResponseEntity.ok("Otp sent successfully..");
    }

    @PostMapping("/verify-otp")
    public ResponseEntity<String> verifyOtp(@RequestBody VerifyOtpRequest request){
        String email = request.getEmail();
        String otp = request.getOtp();

        boolean result = otpService.verifyOtp(email,otp);

        if(!result){
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Invalid or expired otp");
        }

        return ResponseEntity.ok("Email verified successfully");
    }

    @PostMapping("/logout")
    public ResponseEntity<String> logout(HttpServletRequest request){
        HttpSession session = request.getSession(false);

        if(session == null || session.getAttribute("loggedInUserId") == null){
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("You are not logged in...");
        }

        session.invalidate();
        return ResponseEntity.ok("Logged out successfully..");
    }

//    @PostMapping("/test")
//    public ResponseEntity<String> test(HttpServletRequest request){
//        HttpSession session = request.getSession();
//
//        if(session == null || session.getAttribute("loggedInUserId") == null){
//            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("You need to log in first..");
//        }
//
//        String role = (String) session.getAttribute("loggedInUserRole");
//        if(!"OFFICER".equals(role)){
//            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("You are not allowed to perform this operation..");
//        }
//
//        return ResponseEntity.ok("Welcome to your dashboard");
//    }

}
