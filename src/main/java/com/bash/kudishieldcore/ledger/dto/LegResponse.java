package com.bash.kudishieldcore.ledger.dto;

import com.bash.kudishieldcore.ledger.domain.enums.Currency;
import com.bash.kudishieldcore.ledger.domain.enums.EntryType;
import com.bash.kudishieldcore.ledger.domain.model.LedgerEntry;

import java.math.BigDecimal;
import java.util.UUID;

public record LegResponse(
        UUID id,
        UUID accountId,
        EntryType entryType,
        BigDecimal amount,
        Currency currency
) {
    public static LegResponse fromEntity(LedgerEntry ledgerEntry) {
        return new LegResponse(
                ledgerEntry.getId(),
                ledgerEntry.getAccount().getId(),
                ledgerEntry.getEntryType(),
                ledgerEntry.getAmount(),
                ledgerEntry.getCurrency()
        );
    }
}
