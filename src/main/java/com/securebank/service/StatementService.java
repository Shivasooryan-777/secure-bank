package com.securebank.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import com.securebank.model.Account;
import com.securebank.model.Transaction;

public interface StatementService {
    List<Account> getAccountsSortedById();
    List<Account> getAccountsSortedByBalance(boolean descending);
    Optional<Account> findCeilingAccountById(int id);
    Optional<Account> findFloorAccountById(int id);
    List<Account> getAccountsInIdRange(int fromId, int toId);
    List<Transaction> getStatementByDateRange(int accountId, LocalDateTime from, LocalDateTime to);
}
