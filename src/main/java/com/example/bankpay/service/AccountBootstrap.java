package com.example.bankpay.service;

import com.example.bankpay.domain.Account;
import com.example.bankpay.repo.AccountRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import java.math.BigDecimal;

@Configuration
public class AccountBootstrap {
    @Bean CommandLineRunner seedAccounts(AccountRepository repo) {
        return args -> {
            if (!repo.existsById("ACC1001")) repo.save(new Account("ACC1001", new BigDecimal("10000.00")));
            if (!repo.existsById("ACC2001")) repo.save(new Account("ACC2001", new BigDecimal("2000.00")));
            if (!repo.existsById("ACC3001")) repo.save(new Account("ACC3001", new BigDecimal("500.00")));
        };
    }
}
