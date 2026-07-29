package com.bash.kudishieldcore.ledger.dto;

import com.bash.kudishieldcore.ledger.domain.enums.EntryType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.util.UUID;

//One leg (a debit or a credit) inside a journal entry request. A journal must need at least two of these.
public record LegRequest(
        @NotNull(message = "accountId is required")
        UUID accountId,

        @NotNull(message = "entryType is required")
        EntryType entryType,

        @NotNull(message = "amount is required")
        @Positive(message = "amount must be greater than zero")
        BigDecimal amount

) {
}
