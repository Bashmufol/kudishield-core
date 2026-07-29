package com.bash.kudishieldcore.ledger.domain.exception;


import java.math.BigDecimal;

// Thrown when a journal entry's debits and credits don't add up
public class UnbalancedJournalEntryException extends RuntimeException {
    public UnbalancedJournalEntryException(BigDecimal totalDebits, BigDecimal totalCredits) {
        super("journal entry is unbalanced: debits=" + totalDebits + ", credits=" + totalCredits);
    }
}
