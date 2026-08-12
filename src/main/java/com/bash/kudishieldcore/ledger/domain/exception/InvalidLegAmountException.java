package com.bash.kudishieldcore.ledger.domain.exception;

import java.math.BigDecimal;
import java.util.UUID;

public class InvalidLegAmountException extends RuntimeException {
    public InvalidLegAmountException(UUID accountId, BigDecimal amount) {

        super("leg amount must be greater than zero, got " + amount + " for account " + accountId);
    }
}
