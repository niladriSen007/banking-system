package com.banking.accountservice.service.impl;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.time.Duration;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;

import com.banking.accountservice.constants.Topic;
import com.banking.accountservice.entity.OutboxEvent;
import com.banking.accountservice.event.AccountCreatedEvent;
import com.banking.accountservice.exceptions.*;
import com.banking.accountservice.repository.OutboxEventRepository;
import com.banking.commonlogging.annotation.LogExecution;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import com.banking.accountservice.dto.request.AccountRequest;
import com.banking.accountservice.dto.request.UpdateAccountRequest;
import com.banking.accountservice.dto.response.AccountResponse;
import com.banking.accountservice.entity.Account;
import com.banking.accountservice.entity.AccountStatus;
import com.banking.accountservice.mapper.Mapper;
import com.banking.accountservice.repository.AccountRepository;
import com.banking.accountservice.service.IAccountService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import tools.jackson.databind.ObjectMapper;

@Service
@RequiredArgsConstructor
//@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
@Transactional
public class AccountService implements IAccountService {

    private final AccountRepository accountRepository;
    private final BloomFilterService bloomFilterService;
    private final RedisTemplate<String, AccountResponse> accountRedisTemplate;
    private final ExecutorService virtualThreadExecutor;
    private final ObjectMapper objectMapper;
    private final OutboxEventRepository outboxEventRepository;

    @Value("${spring.cache.key-prefix:account:}")
    private String keyPrefix;

    @Value("${spring.cache.account-ttl:5m}")
    private Duration accountTtl;

    private String cacheKey(String accountNumber) {
        return keyPrefix + accountNumber;
    }

    private CompletableFuture<AccountResponse> readFromCache(String accountNumber) {

        return CompletableFuture.supplyAsync(() -> {
            log.info("Reading account from Redis: {}", accountNumber);

            return accountRedisTemplate.opsForValue().get(cacheKey(accountNumber));
        }, virtualThreadExecutor).exceptionally(ex -> {
            log.warn("Redis GET failed for {}: {}", accountNumber, ex.getMessage());

            return null;
        });
    }

    private void writeToCache(String accountNumber, AccountResponse response) {
        try {
            accountRedisTemplate.opsForValue().set(cacheKey(accountNumber), response, accountTtl);
        } catch (Exception e) {
            log.warn("Redis SET failed for {}: {}", accountNumber, e.getMessage());
        }
    }

    // Evict only after the DB transaction commits so a concurrent reader can't re-cache stale data.
    private void evictAfterCommit(String accountNumber) {
        Runnable evict = () -> {
            try {
                accountRedisTemplate.delete(cacheKey(accountNumber));
            } catch (Exception e) {
                log.warn("Redis DEL failed for {}: {}", accountNumber, e.getMessage());
            }
        };
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    evict.run();
                }
            });
        } else {
            evict.run();
        }
    }

    @Override
    @Transactional
    @LogExecution("CREATE_ACCOUNT")
    public AccountResponse createAccount(AccountRequest accountRequest) {

        // Converting accountHolderUserName to lowercase to check that the username is available or not in the Bloom filter
        String username = accountRequest.getAccountHolderUsername().trim().toLowerCase(Locale.ROOT);

        // Preliminary availability check
        if (!isUsernameAvailable(username)) {
            throw new UserNameAlreadyExistsException("Username already exists");
        }

        boolean isAccountExistsByEmail = accountRepository.existsByEmail(accountRequest.getAccountHolderEmail());
        if (isAccountExistsByEmail) {
            throw new AccountAlreadyExistsException("Account with email " + accountRequest.getAccountHolderEmail() + " already exists");
        }

        Account accountDetails = Mapper.toAccount(accountRequest, UUID.randomUUID().toString());
        Account newAccount = accountRepository.save(accountDetails);

        AccountCreatedEvent accountCreatedEvent = new AccountCreatedEvent(
                newAccount.getAccountHolderId(), newAccount.getAccountHolderUsername(), newAccount.getAccountHolderEmail());

        publishEvent(Topic.ACCOUNT_CREATED_TOPIC, newAccount.getAccountHolderId(), accountCreatedEvent);
        log.info("Post created event published successfully to topic: {}", Topic.ACCOUNT_CREATED_TOPIC);

        return Mapper.toAccountResponse(newAccount);
    }

    private Long generateAccountNumber() {
        return accountRepository.getNextAccountNumber();
    }

    @Override
    @Transactional(readOnly = true)
    public CompletableFuture<AccountResponse> getAccountDetails(String accountNumber) {
        return readFromCache(accountNumber).thenCompose(cachedAccount -> {
            if (cachedAccount != null) {
                log.info("Account found in Redis cache");
                return CompletableFuture.completedFuture(cachedAccount);
            }
            log.info("Cache miss. Fetching from database");
            return CompletableFuture.supplyAsync(() -> accountRepository.findByAccountNumber(accountNumber).map(Mapper::toAccountResponse).orElseThrow(() -> new AccountDoesNotExistException(accountNumber)), virtualThreadExecutor);
        });

    }

    @Override
    public AccountResponse updateAccountDetails(String accountNumber, UpdateAccountRequest updateAccountRequest) {
        Account account = accountRepository.findByAccountNumber(accountNumber).orElseThrow(() -> new AccountDoesNotExistException("Account not found with given account number"));

        if (accountRepository.existsByEmail(updateAccountRequest.getEmail())) {
            throw new AccountAlreadyExistsException("Account with email " + updateAccountRequest.getEmail() + " already exists");
        }

        Account updatedAccountDetails = Mapper.updateAccount(account, updateAccountRequest);
        Account updatedAccount = accountRepository.save(updatedAccountDetails);
        evictAfterCommit(accountNumber);
        return Mapper.toAccountResponse(updatedAccount);
    }

    @Override
    public Void deleteAccount(String accountNumber) {
        int affectedRows = accountRepository.markAccountAsClosed(accountNumber);
        if (affectedRows == 0) {
            throw new AccountDoesNotExistException("Account not found with given account number");
        }
        evictAfterCommit(accountNumber);
        log.info("Account with account number {} has been deleted", accountNumber);
        return null;
    }

    @Override
    @Transactional(readOnly = true)
    public BigDecimal getAccountBalance(String accountNumber) {
        return accountRepository.findByAccountNumber(accountNumber).map(Account::getAccountBalance).orElseThrow(() -> new AccountDoesNotExistException("Account not found with given account number"));
    }

    @Override
    public Boolean blockAccount(String accountNumber) {
        int affectedRows = accountRepository.markAccountAsBlocked(accountNumber);
        if (affectedRows == 0) {
            throw new AccountDoesNotExistException("Account not found with given account number");
        }
        evictAfterCommit(accountNumber);
        log.info("Account with account number {} has been blocked", accountNumber);
        return true;
    }

    @Override
    public BigDecimal deductBalance(String accountNumber, BigDecimal amount) {
        Account account = accountRepository.findByAccountNumber(accountNumber).orElseThrow(() -> new AccountDoesNotExistException("Account not found with given account number"));
        if (!account.getAccountStatus().equals(AccountStatus.ACTIVE)) {
            throw new AccountNotActiveForTransactionsException("Account not active for this account");
        }
        if (account.getAccountBalance().compareTo(amount) < 0) {
            throw new NotEnoughBalanceException("Not enough balance for this account");
        }
        account.setAccountBalance(account.getAccountBalance().subtract(amount));
        Account updatedBalanceDetails = accountRepository.save(account);
        evictAfterCommit(accountNumber);
        return updatedBalanceDetails.getAccountBalance();
    }

    @Override
    public BigDecimal creditBalance(String accountNumber, BigDecimal amount) {
        Account account = accountRepository.findByAccountNumber(accountNumber).orElseThrow(() -> new AccountDoesNotExistException("Account not found with given account number"));
        if (!account.getAccountStatus().equals(AccountStatus.ACTIVE)) {
            throw new AccountNotActiveForTransactionsException("Account not active for this account");
        }
        account.setAccountBalance(account.getAccountBalance().add(amount));
        Account updatedBalanceDetails = accountRepository.save(account);
        evictAfterCommit(accountNumber);
        return updatedBalanceDetails.getAccountBalance();
    }

    @Override
    public AccountResponse getAccountDetailsByEmail(String email) {
        return accountRepository.findByEmail(email).map(Mapper::toAccountResponse).orElseThrow(() -> new AccountDoesNotExistException("Account not found with given email"));
    }

    private boolean isUsernameAvailable(String username) {
        String normalizedUserName = username.trim().toLowerCase(Locale.ROOT);
        // Step 1: Check Bloom Filter
        Boolean isUsernameExists = bloomFilterService.mightContains(normalizedUserName);
        // Step 2: Definitely absent from filter
        /**
         * Username is not in BloomFilter so we can assure that this user_name does not exist in the Database
         */
        if (!isUsernameExists) {
            return true;
        }
        // Step 3: Possibly exists, verify using PostgreSQL
        /**
         * Bloom filter returned that the user_name exists but this is false_positive
         * So we will check in the Database to check if the user_name really exists or not
         */
        return !accountRepository.existsByUsernameIgnoreCase(normalizedUserName);
    }


    /**
     * Outbox pattern is used to ensure that the event is published only after the transaction is committed successfully.
     * The event is stored in the outbox table and then published to the Kafka topic.
     * The outbox table is then cleaned up by a scheduled job.
     * This ensures that the event is published only after the transaction is committed successfully.
     * The outbox table is then cleaned up by a scheduled job.
     */
    private void publishEvent(String topic, String accountId, Object event) {
        try {
            String payload = objectMapper.writeValueAsString(event);

            OutboxEvent outboxEvent = OutboxEvent.builder()
                    .id(UUID.randomUUID())
                    .aggregateType("account")
                    .aggregateId(accountId)
                    .type(topic)
                    .payload(payload)
                    .build();

            outboxEventRepository.save(outboxEvent);
        } catch (Exception e) {
            log.error("Failed to serialize TransactionCompletedEvent", e);
            throw new IllegalStateException(
                    "Failed to serialize transaction completed event",
                    e
            );
        }
    }

}
