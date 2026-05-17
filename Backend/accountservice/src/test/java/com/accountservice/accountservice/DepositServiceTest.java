package com.accountservice.accountservice;
import com.accountservice.accountservice.entity.Account;
import com.accountservice.accountservice.entity.FixedDeposit;
import com.accountservice.accountservice.entity.RecurringDeposit;
import com.accountservice.accountservice.exceptions.AccountNotFoundException;
import com.accountservice.accountservice.exceptions.DepositNotFoundException;
import com.accountservice.accountservice.repositories.AccountRepository;
import com.accountservice.accountservice.repositories.FixedDepositRepository;
import com.accountservice.accountservice.repositories.RecurringDepositRepository;
import com.accountservice.accountservice.services.DepositService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
        import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DepositServiceTest {

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private FixedDepositRepository fixedDepositRepository;

    @Mock
    private RecurringDepositRepository recurringDepositRepository;

    @InjectMocks
    private DepositService depositService;

    @Test
    void createFixedDeposit_success() {
        Account acc = new Account();
        FixedDeposit fd = new FixedDeposit();

        when(accountRepository.findById(1L)).thenReturn(Optional.of(acc));
        when(fixedDepositRepository.save(fd)).thenReturn(fd);

        assertNotNull(depositService.createFixedDeposit(1L, fd));
    }

    @Test
    void createFixedDeposit_accountNotFound() {
        when(accountRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(AccountNotFoundException.class,
                () -> depositService.createFixedDeposit(1L, new FixedDeposit()));
    }

    @Test
    void getFixedDeposit_notFound() {
        when(fixedDepositRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(DepositNotFoundException.class,
                () -> depositService.getFixedDeposit(1L));
    }

    @Test
    void createRecurringDeposit_success() {
        Account acc = new Account();
        RecurringDeposit rd = new RecurringDeposit();

        when(accountRepository.findById(1L)).thenReturn(Optional.of(acc));
        when(recurringDepositRepository.save(rd)).thenReturn(rd);

        assertNotNull(depositService.createRecurringDeposit(1L, rd));
    }

    @Test
    void getRecurringDeposits_success() {
        when(recurringDepositRepository.findByAccount_Accountid(1L))
                .thenReturn(List.of(new RecurringDeposit()));

        assertEquals(1, depositService.getRecurringDeposits(1L).size());
    }
}