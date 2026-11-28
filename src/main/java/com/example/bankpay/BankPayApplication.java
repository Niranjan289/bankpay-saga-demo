package com.example.bankpay;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class BankPayApplication {
    public static void main(String[] args) {
        SpringApplication.run(BankPayApplication.class, args);
    }
}
