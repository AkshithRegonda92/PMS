package com.pms.App.service;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class PasswordService
{
    BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public String hashPassword(String password){
        return encoder.encode(password);
    }

    public boolean verifyPassword(String password,String passwordHash){
        return encoder.matches(password,passwordHash);
    }
}
