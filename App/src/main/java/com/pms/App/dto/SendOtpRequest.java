package com.pms.App.dto;

public class SendOtpRequest
{
    private String email;

    public SendOtpRequest(){
    }

    public void setEmail(String email){
        this.email = email;
    }

    public String getEmail(){
        return this.email;
    }
}
