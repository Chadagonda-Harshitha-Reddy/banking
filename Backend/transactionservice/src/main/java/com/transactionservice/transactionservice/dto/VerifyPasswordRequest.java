package com.transactionservice.transactionservice.dto;

public class VerifyPasswordRequest {
    private Long userid;
    private String password;

    public VerifyPasswordRequest() {}
    public VerifyPasswordRequest(Long userid, String password) {
        this.userid = userid;
        this.password = password;
    }

    public Long getUserid() { return userid; }
    public void setUserid(Long userid) { this.userid = userid; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
}