package com.authservice.authservice.dto;

public class VerifyPasswordRequest {
    private Long userid;
    private String password;

    public Long getUserid() { return userid; }
    public void setUserid(Long userid) { this.userid = userid; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
}
