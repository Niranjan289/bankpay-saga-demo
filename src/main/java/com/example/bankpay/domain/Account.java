package com.example.bankpay.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name="account")
public class Account {
    @Id private String accountId;
    @Column(nullable=false, precision=19, scale=2) private BigDecimal balance;
    @Column(nullable=false) private boolean active=true;
    protected Account(){}
    public Account(String id, BigDecimal balance){this.accountId=id;this.balance=balance;}
    public String getAccountId(){return accountId;} public BigDecimal getBalance(){return balance;}
    public boolean isActive(){return active;}
    public void setBalance(BigDecimal b){balance=b;} public void setActive(boolean a){active=a;}
}
