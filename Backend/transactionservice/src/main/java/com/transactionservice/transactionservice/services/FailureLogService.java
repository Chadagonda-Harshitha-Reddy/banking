package com.transactionservice.transactionservice.services;

import com.transactionservice.transactionservice.entity.*;
import com.transactionservice.transactionservice.repositories.TransactionRepository;
import com.transactionservice.transactionservice.repositories.TransferRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
public class FailureLogService {

    private final TransactionRepository transactionRepository;
    private final TransferRepository transferRepository;

    public FailureLogService(TransactionRepository transactionRepository,
                             TransferRepository transferRepository) {
        this.transactionRepository = transactionRepository;
        this.transferRepository = transferRepository;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void logFailedTransfer(Account fromAcc, Account toAcc, BigDecimal amount) {
        Transfer failedTransfer = new Transfer(fromAcc, toAcc, amount);
        failedTransfer.setStatus(TransferStatus.FAILED);
        transferRepository.save(failedTransfer);

        Transaction failedTxn = new Transaction(fromAcc, TransactionType.TRANSFER, amount);
        failedTxn.setStatus(TransactionStatus.FAILED);
        transactionRepository.save(failedTxn);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void logFailedWithdraw(Account acc, BigDecimal amount) {
        Transaction failedTxn = new Transaction(acc, TransactionType.WITHDRAW, amount);
        failedTxn.setStatus(TransactionStatus.FAILED);
        transactionRepository.save(failedTxn);
    }
}