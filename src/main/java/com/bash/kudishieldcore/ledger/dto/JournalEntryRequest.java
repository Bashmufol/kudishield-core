package com.bash.kudishieldcore.ledger.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

// What the client sends us to create a new journal
public record JournalEntryRequest(
        @NotBlank(message = "referenceCode is required")
        String referenceCode,

        String description,

        @NotNull(message = "legs is required")
        @Size(min = 2, message = "a journal entry needs at least two legs")
        @Valid
        List<LegRequest> legs
) {
}
