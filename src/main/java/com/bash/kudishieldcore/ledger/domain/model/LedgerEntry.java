package com.bash.kudishieldcore.ledger.domain.model;

// A single debit or credit line on a JournalEntry.
// A journal entry needs at least two of these to balance

import com.bash.kudishieldcore.ledger.domain.enums.Currency;
import com.bash.kudishieldcore.ledger.domain.enums.EntryType;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "ledger_entries")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class LedgerEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

//  Package-private setter, only JournalEntry.addLedgerEntry() will call this
    @Setter(AccessLevel.PACKAGE)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "journal_entry_id", nullable = false)
    private JournalEntry journalEntry;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "account_id", nullable = false)
    private Account account;

    @Enumerated(EnumType.STRING)
    @Column(name = "entry_type", nullable = false, length = 6)
    private EntryType entryType;


    @Column(name = "amount", nullable = false, precision = 19, scale = 4)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(name = "currency", nullable = false, length = 3)
    private Currency currency;

    @Column(name = "create_at", insertable = false, updatable = false)
    private Instant createdAt;


    public LedgerEntry(Account account, EntryType entryType, BigDecimal amount) {
        this.account = account;
        this.entryType = entryType;
        this.amount = amount;
        this.currency = Currency.NGN;
    }


}
