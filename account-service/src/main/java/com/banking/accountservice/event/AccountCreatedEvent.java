package com.banking.accountservice.event;

public record AccountCreatedEvent(
        String accountHolderId,
        String accountHolderUserName,
        String accountHolderEmail
        ) {
}
