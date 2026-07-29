package com.bash.kudishieldcore.ledger.dto;

import com.bash.kudishieldcore.ledger.domain.enums.AccountCategory;
import com.bash.kudishieldcore.ledger.domain.enums.AccountType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

// What the client sends us to open a new account
public record CreateAccountRequest(
        @NotBlank(message = "account code is required")
        String accountCode,

        @NotNull(message = "account category is required")
        AccountCategory accountCategory,

        @NotNull(message = "account type is required")
        AccountType accountType,

        @NotBlank(message = "account name is required")
        String accountName
) {
}
