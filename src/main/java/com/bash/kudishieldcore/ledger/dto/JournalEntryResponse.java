package com.bash.kudishieldcore.ledger.dto;

import com.bash.kudishieldcore.ledger.domain.enums.JournalStatus;
import com.bash.kudishieldcore.ledger.domain.model.JournalEntry;

import java.util.List;
import java.util.UUID;

public record JournalEntryResponse(
        UUID id,
        String referenceCode,
        String description,
        JournalStatus status,
        List<LegResponse> legs
) {
    public static JournalEntryResponse fromEntity(JournalEntry journalEntry) {
        List<LegResponse> legResponses = journalEntry.getLedgerEntries().stream()
                .map(LegResponse::fromEntity)
                .toList();

        return new JournalEntryResponse(
                journalEntry.getId(),
                journalEntry.getReferenceCode(),
                journalEntry.getDescription(),
                journalEntry.getStatus(),
                legResponses
        );
    }
}
