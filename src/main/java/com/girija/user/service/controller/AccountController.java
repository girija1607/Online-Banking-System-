package com.girija.user.service.controller;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.*;
import com.girija.user.service.entity.Account;
import com.girija.user.service.entity.Customer;
import com.girija.user.service.entity.Transaction;
import com.girija.user.service.repository.AccountRepository;
import com.girija.user.service.repository.CustomerRepository;
import com.girija.user.service.repository.TransactionRepository;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDateTime;
import java.util.List;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/api/accounts")
public class AccountController {

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private TransactionRepository transactionRepository;

    // 0) Get all accounts (for frontend table)
    @GetMapping
    public List<Account> getAllAccounts() {
        return accountRepository.findAll();
    }

    // 1) Create new account for a customer
    @PostMapping
    public Account createAccount(@RequestParam Long customerId,
                                 @RequestParam String accountType,
                                 @RequestParam double initialBalance) {

        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new RuntimeException("Customer not found"));

        Account account = new Account();
        account.setAccountNumber("ACC" + System.currentTimeMillis());
        account.setAccountType(accountType);
        account.setBalance(initialBalance);
        account.setCustomer(customer);

        Account saved = accountRepository.save(account);

        // initial transaction
        if (initialBalance > 0) {
            Transaction t = new Transaction();
            t.setType("INITIAL_DEPOSIT");
            t.setAmount(initialBalance);
            t.setTimestamp(LocalDateTime.now());
            t.setAccount(saved);
            transactionRepository.save(t);
        }

        return saved;
    }

    // 2) Get account details
    @GetMapping("/{id}")
    public Account getAccount(@PathVariable Long id) {
        return accountRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Account not found"));
    }

    // 3) Deposit money
    @PostMapping("/{id}/deposit")
    public Account deposit(@PathVariable Long id,
                           @RequestParam double amount) {

        Account account = accountRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Account not found"));

        if (amount <= 0) {
            throw new RuntimeException("Amount must be positive");
        }

        account.setBalance(account.getBalance() + amount);
        Account updated = accountRepository.save(account);

        Transaction t = new Transaction();
        t.setType("DEPOSIT");
        t.setAmount(amount);
        t.setTimestamp(LocalDateTime.now());
        t.setAccount(updated);
        transactionRepository.save(t);

        return updated;
    }

    // 4) Withdraw money
    @PostMapping("/{id}/withdraw")
    public Account withdraw(@PathVariable Long id,
                            @RequestParam double amount) {

        Account account = accountRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Account not found"));

        if (amount <= 0) {
            throw new RuntimeException("Amount must be positive");
        }

        if (account.getBalance() < amount) {
            throw new RuntimeException("Insufficient balance");
        }

        account.setBalance(account.getBalance() - amount);
        Account updated = accountRepository.save(account);

        Transaction t = new Transaction();
        t.setType("WITHDRAW");
        t.setAmount(amount);
        t.setTimestamp(LocalDateTime.now());
        t.setAccount(updated);
        transactionRepository.save(t);

        return updated;
    }

    // 5) Transaction history for an account
    @GetMapping("/{id}/transactions")
    public List<Transaction> getTransactions(@PathVariable Long id) {
        return transactionRepository.findByAccountIdOrderByTimestampDesc(id);
    }
    // 6) Transfer money between two accounts
    @PostMapping("/transfer")
    public String transfer(
            @RequestParam Long fromAccountId,
            @RequestParam Long toAccountId,
            @RequestParam double amount) {

        if (amount <= 0) {
            throw new RuntimeException("Amount must be positive");
        }

        if (fromAccountId.equals(toAccountId)) {
            throw new RuntimeException("Source and destination account cannot be same");
        }

        Account fromAcc = accountRepository.findById(fromAccountId)
                .orElseThrow(() -> new RuntimeException("From-account not found"));

        Account toAcc = accountRepository.findById(toAccountId)
                .orElseThrow(() -> new RuntimeException("To-account not found"));

        if (fromAcc.getBalance() < amount) {
            throw new RuntimeException("Insufficient balance in source account");
        }

        // Deduct from source
        fromAcc.setBalance(fromAcc.getBalance() - amount);
        accountRepository.save(fromAcc);

        // Add to destination
        toAcc.setBalance(toAcc.getBalance() + amount);
        accountRepository.save(toAcc);

        // Transactions for history
        Transaction debitTxn = new Transaction();
        debitTxn.setType("TRANSFER_OUT");
        debitTxn.setAmount(amount);
        debitTxn.setTimestamp(LocalDateTime.now());
        debitTxn.setAccount(fromAcc);
        transactionRepository.save(debitTxn);

        Transaction creditTxn = new Transaction();
        creditTxn.setType("TRANSFER_IN");
        creditTxn.setAmount(amount);
        creditTxn.setTimestamp(LocalDateTime.now());
        creditTxn.setAccount(toAcc);
        transactionRepository.save(creditTxn);

        return "Transfer successful";
    }

}
