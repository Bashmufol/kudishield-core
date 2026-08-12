package com.bash.kudishieldcore.ledger.domain.model;

import com.bash.kudishieldcore.ledger.domain.enums.AccountCategory;
import com.bash.kudishieldcore.ledger.domain.enums.AccountStatus;
import com.bash.kudishieldcore.ledger.domain.enums.AccountType;
import com.bash.kudishieldcore.ledger.domain.enums.Currency;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;


@Entity
@Table(name = "accounts")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Account {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "account_code", nullable = false, unique = true, length = 64)
    private String accountCode;

//    Decides which side (debit or credit) grows this account's balance
    @Enumerated(EnumType.STRING)
    @Column(name = "account_category", nullable = false, length = 20)
    private AccountCategory accountCategory;

//    who this account belongs to (system, a user, a vendor, etc).
    @Enumerated(EnumType.STRING)
    @Column(name = "account_type", nullable = false, length = 20)
    private AccountType accountType;

    @Setter
    @Column(name = "owner_reference", length = 64)
    private String ownerReference;

    @Setter
    @Column(name = "account_name", nullable = false, length =150)
    private String accountName;

    @Enumerated(EnumType.STRING)
    @Column(name = "currency", nullable = false, length = 3)
    private Currency currency;

    @Setter
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private AccountStatus status;

//    Since db fills these through triggers and defaukts, hibernate should only read them, never write them
    @Column(name = "created_at", insertable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", insertable = false, updatable = false)
    private Instant updatedAt;

    public Account(String accountCode, AccountCategory accountCategory, AccountType accountType, String accountName){
        this.accountCode = accountCode;
        this.accountCategory = accountCategory;
        this.accountType = accountType;
        this.accountName = accountName;
        this.currency = Currency.NGN;
        this.status = AccountStatus.ACTIVE;
    }

}
