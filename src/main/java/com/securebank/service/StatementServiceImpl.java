package com.securebank.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.NavigableMap;
import java.util.Optional;
import java.util.TreeMap;
import java.util.TreeSet;

import com.securebank.exception.AccountNotFoundException;
import com.securebank.model.Account;
import com.securebank.model.Transaction;
import com.securebank.model.TransactionKey;
import com.securebank.repository.AccountRepository;
import org.springframework.stereotype.Service;

@Service
public class StatementServiceImpl implements StatementService {

    private static final Comparator<Account> BALANCE_ASC_COMPARATOR =
            Comparator.comparingDouble(Account::getBalance)
                      .thenComparingInt(Account::getId);

    private final AccountRepository accountRepository;

    public StatementServiceImpl(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    @Override
    public List<Account> getAccountsSortedById() {
        return new ArrayList<>(buildIdTreeMap().values());
    }

    @Override
    public List<Account> getAccountsSortedByBalance(boolean descending) {
        Comparator<Account> comparator = descending
                ? BALANCE_ASC_COMPARATOR.reversed()
                : BALANCE_ASC_COMPARATOR;
        TreeSet<Account> sorted = new TreeSet<>(comparator);
        sorted.addAll(accountRepository.findAll());
        return new ArrayList<>(sorted);
    }

    @Override
    public Optional<Account> findCeilingAccountById(int id) {
        Map.Entry<Integer, Account> entry = buildIdTreeMap().ceilingEntry(id);
        return Optional.ofNullable(entry).map(Map.Entry::getValue);
    }

    @Override
    public Optional<Account> findFloorAccountById(int id) {
        Map.Entry<Integer, Account> entry = buildIdTreeMap().floorEntry(id);
        return Optional.ofNullable(entry).map(Map.Entry::getValue);
    }

    @Override
    public List<Account> getAccountsInIdRange(int fromId, int toId) {
        if (fromId > toId) {
            throw new IllegalArgumentException("fromId must be <= toId");
        }
        return new ArrayList<>(buildIdTreeMap().subMap(fromId, true, toId, true).values());
    }

    @Override
    public List<Transaction> getStatementByDateRange(int accountId, LocalDateTime from, LocalDateTime to) {
        if (from == null || to == null) {
            throw new IllegalArgumentException("Start and end timestamps must not be null");
        }
        if (from.isAfter(to)) {
            throw new IllegalArgumentException("Start timestamp must not be after end timestamp");
        }

        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new AccountNotFoundException(accountId));

        TransactionKey startKey = new TransactionKey(from, Long.MIN_VALUE);
        TransactionKey endKey = new TransactionKey(to, Long.MAX_VALUE);

        return new ArrayList<>(account.getTransactionTree().subMap(startKey, true, endKey, true).values());
    }

    private NavigableMap<Integer, Account> buildIdTreeMap() {
        TreeMap<Integer, Account> map = new TreeMap<>();
        accountRepository.findAll().forEach(account -> map.put(account.getId(), account));
        return map;
    }
}
