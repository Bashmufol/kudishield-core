package com.bash.kudishieldcore.ledger.domain.exception;

import java.util.UUID;

// Thrown when a journal entry request points at an account that doesn't exist
public class AccountNotFoundException extends RuntimeException {

    public AccountNotFoundException(UUID accountId) {
        super("account not found: " + accountId);
    }
}
