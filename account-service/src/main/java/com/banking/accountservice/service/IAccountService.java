package com.banking.accountservice.service;

import com.banking.accountservice.dto.request.AccountRequest;
import com.banking.accountservice.dto.request.UpdateAccountRequest;
import com.banking.accountservice.dto.response.AccountResponse;
import jakarta.validation.Valid;

import java.math.BigDecimal;
import java.util.concurrent.CompletableFuture;

public interface IAccountService {
    AccountResponse createAccount(@Valid AccountRequest accountRequest);

    CompletableFuture<AccountResponse> getAccountDetails(@Valid String accountNumber);

    AccountResponse updateAccountDetails(String accountNumber, @Valid UpdateAccountRequest updateAccountRequest);

    Void deleteAccount(String accountNumber);

    BigDecimal getAccountBalance(String accountNumber);

    Boolean blockAccount(String accountNumber);

    BigDecimal deductBalance(String accountNumber, BigDecimal amount);

    BigDecimal creditBalance(String accountNumber, BigDecimal amount);

	AccountResponse getAccountDetailsByEmail(@Valid String email);
}
