package com.pms.App.dto;

public class VerifyOtpRequest
{
    private String email;
    private String otp;

    public VerifyOtpRequest(){
    }

    public void setEmail(String email){
        this.email = email;
    }

    public String getEmail(){
        return this.email;
    }

    public void setOtp(String otp){
        this.otp = otp;
    }

    public String getOtp(){
        return this.otp;
    }
}
