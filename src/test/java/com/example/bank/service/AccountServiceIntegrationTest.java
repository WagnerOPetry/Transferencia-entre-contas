package com.example.bank.service;

import com.example.bank.model.Account;
import com.example.bank.repository.AccountRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
public class AccountServiceIntegrationTest {

    @Autowired
    private AccountService service;

    @Test
    public void testCreateAndTransfer() {
        Account a = service.createAccount("Alice", new BigDecimal("100.00"));
        Account b = service.createAccount("Bob", new BigDecimal("50.00"));
        service.transferPessimistic(a.getId(), b.getId(), new BigDecimal("30.00"));
        Account a2 = service.get(a.getId()).get();
        Account b2 = service.get(b.getId()).get();
        // Use compareTo to avoid false negatives due to BigDecimal scale differences
        assertTrue(a2.getBalance().compareTo(new BigDecimal("70.00")) == 0, "Expected Alice balance 70.00");
        assertTrue(b2.getBalance().compareTo(new BigDecimal("80.00")) == 0, "Expected Bob balance 80.00");
    }
}