package com.banking.accountservice.service.impl;

import java.math.BigDecimal;
import java.util.UUID;

import java.time.Duration;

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
import com.banking.accountservice.exceptions.AccountAlreadyExistsException;
import com.banking.accountservice.exceptions.AccountDoesNotExistException;
import com.banking.accountservice.exceptions.AccountNotActiveForTransactionsException;
import com.banking.accountservice.exceptions.NotEnoughBalanceException;
import com.banking.accountservice.mapper.Mapper;
import com.banking.accountservice.repository.AccountRepository;
import com.banking.accountservice.service.IAccountService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
//@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
@Transactional
public class AccountService implements IAccountService {

    //TODO: Implement Bloom Filter

    private final AccountRepository accountRepository;
    private final RedisTemplate<String, AccountResponse> accountRedisTemplate;

    @Value("${spring.cache.key-prefix:account:}")
    private String keyPrefix;

    @Value("${spring.cache.account-ttl:5m}")
    private Duration accountTtl;

    private String cacheKey(String accountNumber) {
        return keyPrefix + accountNumber;
    }

    private AccountResponse readFromCache(String accountNumber) {
        try {
            return accountRedisTemplate.opsForValue().get(cacheKey(accountNumber));
        } catch (Exception e) {
            log.warn("Redis GET failed for {}: {}", accountNumber, e.getMessage());
            return null;
        }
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
    public AccountResponse createAccount(AccountRequest accountRequest) {
        log.info("Creating account - Service");

        boolean isAccountExistsByEmail = accountRepository.existsByEmail(accountRequest.getEmail());
        if (isAccountExistsByEmail) {
            throw new AccountAlreadyExistsException("Account with email " + accountRequest.getEmail() + " already exists");
        }

        Account accountDetails = Mapper.toAccount(accountRequest, UUID.randomUUID().toString());
        Account newAccount = accountRepository.save(accountDetails);

        return Mapper.toAccountResponse(newAccount);
    }

    private Long generateAccountNumber() {
        return accountRepository.getNextAccountNumber();
    }

    @Override
    @Transactional(readOnly = true)
    public AccountResponse getAccountDetails(String accountNumber) {
        AccountResponse cached = readFromCache(accountNumber);
        if (cached != null) {
            return cached;
        }
        AccountResponse response = accountRepository.findByAccountNumber(accountNumber).
                map(Mapper::toAccountResponse).
                orElseThrow(() -> new AccountDoesNotExistException("Account not found with given account number"));
        writeToCache(accountNumber, response);
        return response;
    }

    @Override
    public AccountResponse updateAccountDetails(String accountNumber, UpdateAccountRequest updateAccountRequest) {
        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new AccountDoesNotExistException("Account not found with given account number"));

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
        return accountRepository.findByAccountNumber(accountNumber)
                .map(Account::getBalance)
                .orElseThrow(() -> new AccountDoesNotExistException("Account not found with given account number"));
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
        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new AccountDoesNotExistException("Account not found with given account number"));
        if (!account.getAccountStatus().equals(AccountStatus.ACTIVE)) {
            throw new AccountNotActiveForTransactionsException("Account not active for this account");
        }
        if (account.getBalance().compareTo(amount) < 0) {
            throw new NotEnoughBalanceException("Not enough balance for this account");
        }
        account.setBalance(account.getBalance().subtract(amount));
        Account updatedBalanceDetails = accountRepository.save(account);
        evictAfterCommit(accountNumber);
        return updatedBalanceDetails.getBalance();
    }

    @Override
    public BigDecimal creditBalnce(String accountNumber, BigDecimal amount) {
        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new AccountDoesNotExistException("Account not found with given account number"));
        if (!account.getAccountStatus().equals(AccountStatus.ACTIVE)) {
            throw new AccountNotActiveForTransactionsException("Account not active for this account");
        }
        account.setBalance(account.getBalance().add(amount));
        Account updatedBalanceDetails = accountRepository.save(account);
        evictAfterCommit(accountNumber);
        return updatedBalanceDetails.getBalance();
    }

    @Override
    public AccountResponse getAccountDetailsByEmail(String email) {
        return accountRepository.findByEmail(email)
                .map(Mapper::toAccountResponse)
                .orElseThrow(() -> new AccountDoesNotExistException("Account not found with given email"));
    }

}
