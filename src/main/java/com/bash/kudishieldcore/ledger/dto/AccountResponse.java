package com.bash.kudishieldcore.ledger.dto;

import com.bash.kudishieldcore.ledger.domain.enums.AccountCategory;
import com.bash.kudishieldcore.ledger.domain.enums.AccountStatus;
import com.bash.kudishieldcore.ledger.domain.enums.AccountType;
import com.bash.kudishieldcore.ledger.domain.enums.Currency;
import com.bash.kudishieldcore.ledger.domain.model.Account;

import java.util.UUID;

public record AccountResponse(
        UUID id,
        String accountCode,
        AccountCategory accountcategory,
        AccountType accountType,
        String accountName,
        Currency currency,
        AccountStatus status
) {
    public static AccountResponse fromEntity(Account account){
        return new AccountResponse(
                account.getId(),
                account.getAccountCode(),
                account.getAccountCategory(),
                account.getAccountType(),
                account.getAccountName(),
                account.getCurrency(),
                account.getStatus()
        );
    }
}
