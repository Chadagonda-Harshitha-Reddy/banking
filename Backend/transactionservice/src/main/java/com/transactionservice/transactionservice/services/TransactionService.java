package com.transactionservice.transactionservice.services;

import com.transactionservice.transactionservice.clients.AuthClient;
import com.transactionservice.transactionservice.dto.StatementItem;
import com.transactionservice.transactionservice.entity.*;
import com.transactionservice.transactionservice.exceptions.*;
import com.transactionservice.transactionservice.repositories.AccountRepository;
import com.transactionservice.transactionservice.repositories.TransactionRepository;
import com.transactionservice.transactionservice.repositories.TransferRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Service
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final TransferRepository transferRepository;
    private final AccountRepository accountRepository;
    private final AuthClient authClient;
    private final FailureLogService failureLogService;

    public TransactionService(TransactionRepository transactionRepository,
                              TransferRepository transferRepository,
                              AccountRepository accountRepository,
                              AuthClient authClient,
                              FailureLogService failureLogService) {
        this.transactionRepository = transactionRepository;
        this.transferRepository = transferRepository;
        this.accountRepository = accountRepository;
        this.authClient = authClient;
        this.failureLogService = failureLogService;
    }

    // =========================
    // CRUD: Transactions
    // =========================

    public List<Transaction> getAllTransactions() {
        return this.transactionRepository.findAll();
    }

    public Transaction getOneTransaction(Long id) {
        Optional<Transaction> txnOp = transactionRepository.findById(id);
        if (txnOp.isPresent()) {
            return txnOp.get();
        } else {
            throw new TransactionNotFoundException("Transaction with id " + id + " not found");
        }
    }

    public Transaction save(Transaction t) {
        if (t.getTxnid() != null && transactionRepository.existsById(t.getTxnid())) {
            throw new RuntimeException("Transaction already exists in database");
        } else {
            return transactionRepository.save(t);
        }
    }

    public Transaction updateTransaction(Transaction t) {
        if (t.getTxnid() == null || !transactionRepository.existsById(t.getTxnid())) {
            throw new TransactionNotFoundException("Transaction not found");
        } else {
            return transactionRepository.save(t);
        }
    }

    public void deleteTransaction(Long id) {
        if (transactionRepository.existsById(id)) {
            transactionRepository.deleteById(id);
        } else {
            throw new TransactionNotFoundException("Transaction with id " + id + " not found");
        }
    }

    public Transaction partialUpdate(Long id, Transaction partialTxn) {
        Transaction targetTxn = transactionRepository.findById(id)
                .orElseThrow(() -> new TransactionNotFoundException("Transaction not found"));

        if (partialTxn.getTxntype() != null) {
            targetTxn.setTxntype(partialTxn.getTxntype());
        }
        if (partialTxn.getAmount() != null) {
            targetTxn.setAmount(partialTxn.getAmount());
        }
        if (partialTxn.getStatus() != null) {
            targetTxn.setStatus(partialTxn.getStatus());
        }
        if (partialTxn.getAccount() != null) {
            targetTxn.setAccount(partialTxn.getAccount());
        }

        return transactionRepository.save(targetTxn);
    }

    // =========================
    // Deposit / Withdraw (ID + Number supported)
    // =========================

    @Transactional
    public Transaction deposit(Long accountId, BigDecimal amount) {
        return deposit(resolveAccountById(accountId), amount);
    }

    @Transactional
    public Transaction deposit(String accountNumber, BigDecimal amount) {
        return deposit(resolveAccountByNumber(accountNumber), amount);
    }

    private Transaction deposit(Account acc, BigDecimal amount) {
        validateAmount(amount);
        validateAccountActive(acc);

        acc.setBalance(acc.getBalance().add(amount));
        accountRepository.save(acc);

        Transaction txn = new Transaction(acc, TransactionType.DEPOSIT, amount);
        txn.setStatus(TransactionStatus.SUCCESS);
        return transactionRepository.save(txn);
    }

    @Transactional
    public Transaction withdraw(Long accountId, BigDecimal amount) {
        return withdraw(resolveAccountById(accountId), amount);
    }

    @Transactional
    public Transaction withdraw(String accountNumber, BigDecimal amount) {
        return withdraw(resolveAccountByNumber(accountNumber), amount);
    }

    private Transaction withdraw(Account acc, BigDecimal amount) {
        validateAmount(amount);
        validateAccountActive(acc);

        if (acc.getBalance().compareTo(amount) < 0) {
            Transaction failedTxn = new Transaction(acc, TransactionType.WITHDRAW, amount);
            failedTxn.setStatus(TransactionStatus.FAILED);
            transactionRepository.save(failedTxn);
            throw new InsufficientBalanceException("Insufficient balance");
        }

        acc.setBalance(acc.getBalance().subtract(amount));
        accountRepository.save(acc);

        Transaction txn = new Transaction(acc, TransactionType.WITHDRAW, amount);
        txn.setStatus(TransactionStatus.SUCCESS);
        return transactionRepository.save(txn);
    }

    // =========================
    // ✅ TRANSFER (WITH PASSWORD ONLY)
    // =========================

    @Transactional
    public Transfer transfer(String fromAccountNumber, String toAccountNumber, BigDecimal amount,
                             Long userid, String password) {

        // ✅ Password validation first
        authClient.verifyOrThrow(userid, password);

        validateAmount(amount);

        if (fromAccountNumber == null || toAccountNumber == null ||
                fromAccountNumber.isBlank() || toAccountNumber.isBlank()) {
            throw new RuntimeException("fromAccountNumber and toAccountNumber are required");
        }
        if (fromAccountNumber.equals(toAccountNumber)) {
            throw new RuntimeException("fromAccountNumber and toAccountNumber cannot be same");
        }

        Account fromAcc = resolveAccountByNumber(fromAccountNumber);
        Account toAcc = resolveAccountByNumber(toAccountNumber);

        return doTransfer(fromAcc, toAcc, amount);
    }

    @Transactional
    public Transfer transfer(Long fromAccountId, Long toAccountId, BigDecimal amount,
                             Long userid, String password) {

        // ✅ Password validation first
        authClient.verifyOrThrow(userid, password);

        validateAmount(amount);

        if (fromAccountId == null || toAccountId == null) {
            throw new RuntimeException("fromAccountId and toAccountId are required");
        }
        if (fromAccountId.equals(toAccountId)) {
            throw new RuntimeException("fromAccountId and toAccountId cannot be same");
        }

        Account fromAcc = resolveAccountById(fromAccountId);
        Account toAcc = resolveAccountById(toAccountId);

        return doTransfer(fromAcc, toAcc, amount);
    }

    private Transfer doTransfer(Account fromAcc, Account toAcc, BigDecimal amount) {
        validateAccountActive(fromAcc);
        validateAccountActive(toAcc);

        if (fromAcc.getBalance().compareTo(amount) < 0) {
            if (fromAcc.getBalance().compareTo(amount) < 0) {
                failureLogService.logFailedTransfer(fromAcc, toAcc, amount);
                throw new InsufficientBalanceException("Insufficient balance for transfer");
            }

        }

        fromAcc.setBalance(fromAcc.getBalance().subtract(amount));
        toAcc.setBalance(toAcc.getBalance().add(amount));
        accountRepository.save(fromAcc);
        accountRepository.save(toAcc);

        Transfer tr = new Transfer(fromAcc, toAcc, amount);
        tr.setStatus(TransferStatus.SUCCESS);
        Transfer savedTransfer = transferRepository.save(tr);

        Transaction debitTxn = new Transaction(fromAcc, TransactionType.TRANSFER, amount);
        debitTxn.setStatus(TransactionStatus.SUCCESS);
        transactionRepository.save(debitTxn);

        Transaction creditTxn = new Transaction(toAcc, TransactionType.TRANSFER, amount);
        creditTxn.setStatus(TransactionStatus.SUCCESS);
        transactionRepository.save(creditTxn);

        return savedTransfer;
    }

    // =========================
    // Statement (supports accountId OR accountNumber)
    // =========================

    public List<StatementItem> getStatementByAccountId(Long accountId, LocalDateTime from, LocalDateTime to) {

        List<Transaction> txns = transactionRepository
                .findByAccount_AccountidAndTxntimestampBetween(accountId, from, to);

        List<Transfer> transfers = transferRepository
                .findByAccountInEitherSide(accountId, from, to);

        return buildStatement(accountId, null, txns, transfers);
    }

    public List<StatementItem> getStatementByAccountNumber(String accountNumber, LocalDateTime from, LocalDateTime to) {

        List<Transaction> txns = transactionRepository
                .findByAccount_AccountnumberAndTxntimestampBetween(accountNumber, from, to);

        List<Transfer> transfers = transferRepository
                .findByAccountNumberInEitherSide(accountNumber, from, to);

        return buildStatement(null, accountNumber, txns, transfers);
    }

    private List<StatementItem> buildStatement(Long accountId, String accountNumber,
                                               List<Transaction> txns, List<Transfer> transfers) {
        List<StatementItem> result = new ArrayList<>();

        for (Transaction t : txns) {
            StatementItem item = new StatementItem();
            item.setTimestamp(t.getTxntimestamp());
            item.setType(t.getTxntype().name());
            item.setStatus(t.getStatus().name());
            item.setRefId(t.getTxnid());

            if (t.getTxntype() == TransactionType.DEPOSIT) {
                item.setCredit(t.getAmount());
                item.setDebit(BigDecimal.ZERO);
                item.setDescription("Deposit");
            } else if (t.getTxntype() == TransactionType.WITHDRAW) {
                item.setCredit(BigDecimal.ZERO);
                item.setDebit(t.getAmount());
                item.setDescription("Withdraw");
            } else {
                item.setDescription("Transfer");
            }
            result.add(item);
        }

        for (Transfer tr : transfers) {
            StatementItem item = new StatementItem();
            item.setTimestamp(tr.getTxntimestamp());
            item.setType("TRANSFER");
            item.setStatus(tr.getStatus().name());
            item.setRefId(tr.getTransferid());

            String fromNo = tr.getFromAccount().getAccountnumber();
            String toNo = tr.getToAccount().getAccountnumber();

            boolean isDebitSide;
            if (accountNumber != null) {
                isDebitSide = fromNo != null && fromNo.equals(accountNumber);
            } else {
                isDebitSide = tr.getFromAccount().getAccountid().equals(accountId);
            }

            if (isDebitSide) {
                item.setDebit(tr.getAmount());
                item.setCredit(BigDecimal.ZERO);
                item.setDescription("Transfer to A/C " + toNo);
            } else {
                item.setCredit(tr.getAmount());
                item.setDebit(BigDecimal.ZERO);
                item.setDescription("Transfer from A/C " + fromNo);
            }

            result.add(item);
        }

        result.sort(Comparator.comparing(StatementItem::getTimestamp));
        return result;
    }

    // =========================
    // Helpers
    // =========================

    private Account resolveAccountById(Long accountId) {
        if (accountId == null) {
            throw new RuntimeException("accountId is required");
        }
        return accountRepository.findById(accountId)
                .orElseThrow(() -> new AccountNotFoundException("Account with id " + accountId + " not found"));
    }

    private Account resolveAccountByNumber(String accountNumber) {
        if (accountNumber == null || accountNumber.isBlank()) {
            throw new RuntimeException("accountNumber is required");
        }
        return accountRepository.findByAccountnumber(accountNumber)
                .orElseThrow(() -> new AccountNotFoundException("Account with number " + accountNumber + " not found"));
    }

    private void validateAmount(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidAmountException("Amount must be greater than 0");
        }
    }

    private void validateAccountActive(Account acc) {
        if (acc.getStatus() == null || acc.getStatus() == AccountStatus.INACTIVE) {
            throw new AccountInactiveException("Account is INACTIVE");
        }
    }
}
