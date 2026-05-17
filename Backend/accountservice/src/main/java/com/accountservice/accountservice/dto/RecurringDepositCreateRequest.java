package com.accountservice.accountservice.dto;

import com.accountservice.accountservice.entity.RecurringDeposit;

public class RecurringDepositCreateRequest {
    private Long userid;
    private String password;
    private RecurringDeposit rd;

    public Long getUserid() { return userid; }
    public void setUserid(Long userid) { this.userid = userid; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public RecurringDeposit getRd() { return rd; }
    public void setRd(RecurringDeposit rd) { this.rd = rd; }
}
