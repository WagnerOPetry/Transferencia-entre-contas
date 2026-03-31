package com.example.bank.service;

import com.example.bank.model.Account;
import com.example.bank.repository.AccountRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AccountServiceTest {

    @Mock
    private AccountRepository repo;

    @InjectMocks
    private AccountService service;

    @Test
    public void testCreditOptimistic_success() {
        Account a = new Account("Alice", new BigDecimal("100.00"));
        a = new Account(a.getOwner(), a.getBalance()); // ensure instance
        // simulate id being set by repository
        // prepare findById
        when(repo.findById(1L)).thenReturn(Optional.of(a));
        // make save return the entity passed
        when(repo.save(any(Account.class))).thenAnswer(inv -> inv.getArgument(0));

        Account res = service.creditOptimistic(1L, new BigDecimal("50.00"));

        assertNotNull(res);
        assertEquals(0, res.getBalance().compareTo(new BigDecimal("150.00")));
        verify(repo, times(1)).save(any(Account.class));
    }

    @Test
    public void testDebitOptimistic_insufficientFunds() {
        Account a = new Account("Bob", new BigDecimal("20.00"));
        when(repo.findById(2L)).thenReturn(Optional.of(a));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> {
            service.debitOptimistic(2L, new BigDecimal("50.00"));
        });

        assertTrue(ex.getMessage().toLowerCase().contains("insufficient"));
        verify(repo, never()).save(any(Account.class));
    }

    @Test
    public void testTransferOptimistic_success() {
        Account from = new Account("Carol", new BigDecimal("200.00"));
        Account to = new Account("Dave", new BigDecimal("30.00"));
        when(repo.findById(10L)).thenReturn(Optional.of(from));
        when(repo.findById(20L)).thenReturn(Optional.of(to));
        when(repo.save(any(Account.class))).thenAnswer(inv -> inv.getArgument(0));

        service.transferOptimistic(10L, 20L, new BigDecimal("50.00"));

        assertEquals(0, from.getBalance().compareTo(new BigDecimal("150.00")));
        assertEquals(0, to.getBalance().compareTo(new BigDecimal("80.00")));
        verify(repo, times(2)).save(any(Account.class));
    }

    @Test
    public void testTransferPessimistic_success() {
        Account from = new Account("Eve", new BigDecimal("300.00"));
        Account to = new Account("Frank", new BigDecimal("100.00"));
        when(repo.findByIdForUpdate(100L)).thenReturn(Optional.of(from));
        when(repo.findByIdForUpdate(200L)).thenReturn(Optional.of(to));
        when(repo.save(any(Account.class))).thenAnswer(inv -> inv.getArgument(0));

        service.transferPessimistic(100L, 200L, new BigDecimal("75.00"));

        assertEquals(0, from.getBalance().compareTo(new BigDecimal("225.00")));
        assertEquals(0, to.getBalance().compareTo(new BigDecimal("175.00")));
        verify(repo, times(2)).save(any(Account.class));
    }
}
