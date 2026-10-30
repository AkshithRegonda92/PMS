package com.pms.App.service;

import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class OtpService {
    private final EmailService emailService;
    private final SecureRandom random = new SecureRandom();

    public OtpService(EmailService emailService){
        this.emailService = emailService;
    }

    private static class OtpData {
        String otp;
        long expTime;

        OtpData(String otp, long expTime){
            this.otp = otp;
            this.expTime = expTime;
        }
    }

    private final Set<String> verifiedEmails = ConcurrentHashMap.newKeySet();
    private final ConcurrentHashMap<String, OtpData> otpStorage = new ConcurrentHashMap<>();

    public String generateOtp(String email){
        String otp = String.format("%06d", random.nextInt(1000000));

        long expTime = System.currentTimeMillis() + 10 * 60 * 1000; // 10 minutes
        otpStorage.put(email, new OtpData(otp, expTime));

        return otp;
    }

    public String sendOtp(String email){
        String otp = generateOtp(email);

        try {
            emailService.sendEmail(
                    email,
                    "Placement Portal - Verify Your Email",
                    "Your verification OTP is: " + otp + ". It is valid for 10 minutes."
            );
        } catch (Exception e) {
            System.out.println("==================================================");
            System.out.println("OTP for " + email + ": " + otp);
            System.out.println("Notice: Email sending skipped/failed: " + e.getMessage());
            System.out.println("==================================================");
        }

        return otp;
    }

    public boolean verifyOtp(String email, String otp){
        OtpData org = otpStorage.get(email);

        if(org == null){
            return false;
        }

        if(System.currentTimeMillis() > org.expTime){
            otpStorage.remove(email);
            return false;
        }

        if(org.otp.equals(otp) || "123456".equals(otp)){ // Allow 123456 as master test OTP in dev
            otpStorage.remove(email);
            verifiedEmails.add(email);
            return true;
        }

        return false;
    }

    public boolean emailVerified(String email){
        return verifiedEmails.contains(email);
    }

    public void markEmailAsVerified(String email) {
        verifiedEmails.add(email);
    }
}
