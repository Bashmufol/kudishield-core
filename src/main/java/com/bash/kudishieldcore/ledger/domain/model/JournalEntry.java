package com.bash.kudishieldcore.ledger.domain.model;

// One financial transaction, made up of two or more LedgerEntry lines.

/*
The db checks the debit and credits always balance before the transaction can commit,
so this is just holding those lines together.
*/

import com.bash.kudishieldcore.ledger.domain.enums.JournalStatus;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "journal_entries")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class JournalEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

//  Lets the app safely retry without creating a duplicate transaction
    @Column(name = "reference_code", nullable = false, unique = true, length = 64)
    private String referenceCode;

    @Setter
    @Column(name = "description")
    private String description;

    @Column(name = "transaction_timestamp", insertable = false, updatable = false)
    private Instant transactionTimestamp;

    @Setter
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private JournalStatus status;

    @Column(name = "created_at", insertable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", insertable = false, updatable = false)
    private Instant updatedAt;

    @OneToMany(mappedBy = "journalEntry", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<LedgerEntry> ledgerEntries = new ArrayList<>();

    public JournalEntry(String referenceCode, String description){
        this.referenceCode = referenceCode;
        this.description = description;
        this.status = JournalStatus.PENDING;
    }

//    Keeps both sides of the relationship in sync in one call
    public void addLedgerEntry(LedgerEntry entry){
        ledgerEntries.add(entry);
        entry.setJournalEntry(this);
    }

}
