package com.bash.kudishieldcore.ledger.domain.enums;

//The accounting classification of an account.
// This decides which side (debit or credit) increases the balance.
public enum AccountCategory {
    ASSET,
    LIABILITY,
    EQUITY,
    REVENUE,
    EXPENSE
}
