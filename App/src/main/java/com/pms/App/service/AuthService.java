package com.pms.App.service;

import org.springframework.stereotype.Service;

@Service
public class AuthService
{
    public boolean verifyUser(String email,String role){
        boolean containsNITW = (email.contains("nitw")) || ("RECRUITER".equals(role));

        boolean isStudent = (!"STUDENT".equals(role)) || (email.contains("student"));

        //return containsNITW && isStudent;
        return true;
    }
}
