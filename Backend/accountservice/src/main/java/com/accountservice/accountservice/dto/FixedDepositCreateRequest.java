package com.accountservice.accountservice.dto;

import com.accountservice.accountservice.entity.FixedDeposit;

public class FixedDepositCreateRequest {
    private Long userid;
    private String password;
    private FixedDeposit fd;

    public Long getUserid() { return userid; }
    public void setUserid(Long userid) { this.userid = userid; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public FixedDeposit getFd() { return fd; }
    public void setFd(FixedDeposit fd) { this.fd = fd; }
}
