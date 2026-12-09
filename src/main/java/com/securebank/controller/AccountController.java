package com.securebank.controller;

import java.util.List;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.securebank.dto.AccountDTO;
import com.securebank.dto.AmountRequest;
import com.securebank.dto.CreateAccountRequest;
import com.securebank.dto.TransactionDTO;
import com.securebank.dto.TransferRequest;
import com.securebank.dto.UpdateAccountRequest;
import com.securebank.model.Account;
import com.securebank.model.Transaction;
import com.securebank.service.AccountService;
import com.securebank.service.StatementService;

@RestController
@RequestMapping("/api/accounts")
public class AccountController {

    private final AccountService accountService;
    private final StatementService statementService;

    public AccountController(AccountService accountService, StatementService statementService) {
        this.accountService = accountService;
        this.statementService = statementService;
    }

    @GetMapping
    public ResponseEntity<List<AccountDTO>> getAllAccounts() {
        List<AccountDTO> accounts = statementService.getAccountsSortedById().stream()
                .map(AccountDTO::fromEntity)
                .toList();
        return ResponseEntity.ok(accounts);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AccountDTO> getAccountById(@PathVariable("id") int id) {
        Account account = accountService.getAccountById(id);
        return ResponseEntity.ok(AccountDTO.fromEntity(account));
    }

    @PostMapping
    public ResponseEntity<AccountDTO> createAccount(@Valid @RequestBody CreateAccountRequest request) {
        Account created = accountService.createAccount(request.customerName());
        return ResponseEntity.status(HttpStatus.CREATED).body(AccountDTO.fromEntity(created));
    }

    @PutMapping("/{id}")
    public ResponseEntity<AccountDTO> updateAccount(
            @PathVariable("id") int id,
            @Valid @RequestBody UpdateAccountRequest request) {
        Account updated = accountService.updateCustomerName(id, request.customerName());
        return ResponseEntity.ok(AccountDTO.fromEntity(updated));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAccount(@PathVariable("id") int id) {
        accountService.closeAccount(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/deposit")
    public ResponseEntity<AccountDTO> deposit(
            @PathVariable("id") int id,
            @Valid @RequestBody AmountRequest request) {
        accountService.deposit(id, request.amount());
        return ResponseEntity.ok(AccountDTO.fromEntity(accountService.getAccountById(id)));
    }

    @PostMapping("/{id}/withdraw")
    public ResponseEntity<AccountDTO> withdraw(
            @PathVariable("id") int id,
            @Valid @RequestBody AmountRequest request) {
        accountService.withdraw(id, request.amount());
        return ResponseEntity.ok(AccountDTO.fromEntity(accountService.getAccountById(id)));
    }

    @PostMapping("/transfer")
    public ResponseEntity<Void> transfer(@Valid @RequestBody TransferRequest request) {
        accountService.transfer(request.fromAccountId(), request.toAccountId(), request.amount());
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{id}/reverse")
    public ResponseEntity<TransactionDTO> reverseLastTransaction(@PathVariable("id") int id) {
        Transaction reversed = accountService.reverseLastTransaction(id);
        return ResponseEntity.ok(TransactionDTO.fromEntity(reversed));
    }
}
