package com.pms.App.service;

import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class OtpService
{
    private final EmailService emailService;
    private final SecureRandom random = new SecureRandom();

    public OtpService(EmailService emailService){
        this.emailService = emailService;
    }

    private static class OtpData{
        String otp;
        long expTime;

        OtpData(String otp,long expTime){
            this.otp = otp;
            this.expTime = expTime;
        }
    }

    private final Set<String> verifiedEmails = ConcurrentHashMap.newKeySet();
    private final ConcurrentHashMap<String,OtpData> otpStorage = new ConcurrentHashMap<>();

    public String generateOtp(String email){
        String otp = String.format("%06d",random.nextInt(1000000));

        long expTime = System.currentTimeMillis() + 5*60*1000;
        otpStorage.put(email,new OtpData(otp,expTime));

        return otp;
    }

    public void sendOtp(String email){
        String otp = generateOtp(email);

        emailService.sendEmail(
                email,
                "Verify Your Email",
                "Your Otp is " + otp + "It is valid for 5 minutes."
        );
    }

    public boolean verifyOtp(String email,String otp){
        OtpData org = otpStorage.get(email);

        if(org == null){
            System.out.println("In b1");
            return false;
        }

        if(System.currentTimeMillis() > org.expTime){
            otpStorage.remove(email);
            System.out.println("In b2");
            return false;
        }

        if(org.otp.equals(otp)){
            otpStorage.remove(email);
            verifiedEmails.add(email);
            System.out.println("In b3");
            return true;
        }

        System.out.println("In b4");
        return false;
    }

    public boolean emailVerified(String email){
        return verifiedEmails.contains(email);
    }
}


