package com.bash.kudishieldcore.ledger.factory;


//Builds a fully formed JournalEntry, with all its legs attached, out of a request and the accounts it points to.

import com.bash.kudishieldcore.ledger.domain.model.Account;
import com.bash.kudishieldcore.ledger.domain.model.JournalEntry;
import com.bash.kudishieldcore.ledger.domain.model.LedgerEntry;
import com.bash.kudishieldcore.ledger.dto.JournalEntryRequest;
import com.bash.kudishieldcore.ledger.dto.LegRequest;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.UUID;

@Component
public class JournalEntryFactory {

    public JournalEntry build(JournalEntryRequest request, Map<UUID, Account> accountsById){
        JournalEntry journalEntry = new JournalEntry(request.referenceCode(), request.description());

        for (LegRequest leg : request.legs()) {
            Account account = accountsById.get(leg.accountId());
            LedgerEntry ledgerEntry = new LedgerEntry(account, leg.entryType(), leg.amount());
            journalEntry.addLedgerEntry(ledgerEntry);
        }

        return journalEntry;
    }
}
//sdgsdhfsgjhfsg
//gdzfhdjhfj
//        srhdajstfjfsj
//rhjftgjhdrwegra
//                ehetjrtjtykety
