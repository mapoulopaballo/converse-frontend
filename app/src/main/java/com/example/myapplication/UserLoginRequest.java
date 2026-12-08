package com.example.myapplication;

public class UserLoginRequest {
    private String emailAddress;
    private  String passwordHash;

    public UserLoginRequest(String emailAddress ,  String passwordHash) {
        this.emailAddress = emailAddress;
        this.passwordHash = passwordHash;
    }

    public String getEmailAddress() {
        return emailAddress;
    }

    public void setEmailAddress(String emailAddress) {
        this.emailAddress = emailAddress;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }
}
