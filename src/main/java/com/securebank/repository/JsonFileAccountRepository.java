package com.securebank.repository;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.securebank.model.Account;
import com.securebank.model.Transaction;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

/**
 * JSON file-backed implementation of AccountRepository using Jackson.
 * Drop-in replacement for InMemoryAccountRepository without changing any calling code.
 */
@Repository
public class JsonFileAccountRepository implements AccountRepository {

    private final File storageFile;
    private final ObjectMapper objectMapper;
    private final Map<Integer, Account> accounts = new HashMap<>();
    private final Map<String, List<Integer>> customerNameIndex = new HashMap<>();
    private int nextId = 1;

    @Autowired
    public JsonFileAccountRepository() {
        this("accounts.json");
    }

    public JsonFileAccountRepository(String filePath) {
        this.storageFile = new File(filePath);
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());
        this.objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        this.objectMapper.enable(SerializationFeature.INDENT_OUTPUT);
        loadFromFile();
    }

    @Override
    public Account save(Account account) {
        boolean isNew = account.getId() == 0;
        if (isNew) {
            account.setId(nextId++);
        }
        accounts.put(account.getId(), account);

        if (isNew && account.getCustomerName() != null) {
            String key = normalizeName(account.getCustomerName());
            customerNameIndex.computeIfAbsent(key, k -> new ArrayList<>()).add(account.getId());
        }

        persistToFile();
        return account;
    }

    @Override
    public Optional<Account> findById(int id) {
        return Optional.ofNullable(accounts.get(id));
    }

    @Override
    public List<Account> findByCustomerName(String customerName) {
        if (customerName == null || customerName.trim().isEmpty()) {
            return Collections.emptyList();
        }
        List<Integer> ids = customerNameIndex.getOrDefault(normalizeName(customerName), Collections.emptyList());
        List<Account> result = new ArrayList<>(ids.size());
        for (int id : ids) {
            Account account = accounts.get(id);
            if (account != null) {
                result.add(account);
            }
        }
        return result;
    }

    @Override
    public List<Account> findAll() {
        return new ArrayList<>(accounts.values());
    }

    @Override
    public void deleteById(int id) {
        Account removed = accounts.remove(id);
        if (removed != null && removed.getCustomerName() != null) {
            String key = normalizeName(removed.getCustomerName());
            List<Integer> ids = customerNameIndex.get(key);
            if (ids != null) {
                ids.remove(Integer.valueOf(id));
                if (ids.isEmpty()) {
                    customerNameIndex.remove(key);
                }
            }
        }
        persistToFile();
    }

    private void loadFromFile() {
        if (!storageFile.exists() || storageFile.length() == 0) {
            return;
        }
        try {
            List<Account> loaded = objectMapper.readValue(storageFile, new TypeReference<List<Account>>() {});
            int maxId = 0;
            long maxSequence = 0;

            for (Account account : loaded) {
                accounts.put(account.getId(), account);
                if (account.getId() > maxId) {
                    maxId = account.getId();
                }
                if (account.getCustomerName() != null) {
                    String key = normalizeName(account.getCustomerName());
                    customerNameIndex.computeIfAbsent(key, k -> new ArrayList<>()).add(account.getId());
                }
                for (Transaction tx : account.getTransactions()) {
                    if (tx.getSequence() > maxSequence) {
                        maxSequence = tx.getSequence();
                    }
                }
            }

            this.nextId = maxId + 1;
            Transaction.syncSequenceGenerator(maxSequence);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to load accounts from " + storageFile.getAbsolutePath(), e);
        }
    }

    private void persistToFile() {
        try {
            File parent = storageFile.getParentFile();
            if (parent != null && !parent.exists()) {
                parent.mkdirs();
            }
            objectMapper.writeValue(storageFile, new ArrayList<>(accounts.values()));
        } catch (IOException e) {
            throw new IllegalStateException("Failed to save accounts to " + storageFile.getAbsolutePath(), e);
        }
    }

    private String normalizeName(String name) {
        return name.trim().toLowerCase();
    }
}
