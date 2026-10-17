package com.pms.App.model;

public class User
{
    private String userId;
    private String name;
    private String email;
    private String password_hash;
    private Role role;
    private boolean email_verified;

    public User(){
    }

    public String getUserId(){
        return this.userId;
    }

    public String getName(){
        return this.name;
    }

    public String getEmail(){
        return this.email;
    }

    public String getPassword_hash(){
        return this.password_hash;
    }

    public Role getRole(){
        return this.role;
    }

    public boolean getEmail_verified(){
        return this.email_verified;
    }

    public void setUserId(String userId){
        this.userId = userId;
    }

    public void setName(String name){
        this.name = name;
    }

    public void setEmail(String email){
        this.email = email;
    }

    public void setPassword_hash(String passwordHash){
        this.password_hash = passwordHash;
    }

    public void setRole(Role role){
        this.role = role;
    }

    public void setEmail_verified(boolean email_verified){
        this.email_verified = email_verified;
    }
}
