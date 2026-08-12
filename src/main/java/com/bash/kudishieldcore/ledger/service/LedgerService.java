package com.bash.kudishieldcore.ledger.service;


import com.bash.kudishieldcore.ledger.domain.enums.EntryType;
import com.bash.kudishieldcore.ledger.domain.exception.AccountNotFoundException;
import com.bash.kudishieldcore.ledger.domain.exception.InvalidLegAmountException;
import com.bash.kudishieldcore.ledger.domain.exception.UnbalancedJournalEntryException;
import com.bash.kudishieldcore.ledger.domain.model.Account;
import com.bash.kudishieldcore.ledger.domain.model.JournalEntry;
import com.bash.kudishieldcore.ledger.dto.JournalEntryRequest;
import com.bash.kudishieldcore.ledger.dto.JournalEntryResponse;
import com.bash.kudishieldcore.ledger.dto.LegRequest;
import com.bash.kudishieldcore.ledger.factory.JournalEntryFactory;
import com.bash.kudishieldcore.ledger.repository.AccountRepository;
import com.bash.kudishieldcore.ledger.repository.JournalEntryRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;


//Handles the core ledger business rules.
@Service
@AllArgsConstructor
public class LedgerService {

    private final AccountRepository accountRepository;
    private final JournalEntryRepository journalEntryRepository;
    private final JournalEntryFactory journalEntryFactory;

/*    Creates a new journal entry from the given request. Checks the legs balance before touching the database at all.
      The db also checks this again on commit through a trigger, so this check here is mainly to fail fast with a clear error.
 */
    @Transactional
    public JournalEntryResponse createJournalEntry(JournalEntryRequest request) {
        checkAmountsArePositive(request);
        checkBalanced(request);

        Map<UUID, Account> accountsById = loadAccounts(request);
        JournalEntry journalEntry = journalEntryFactory.build(request, accountsById);
        JournalEntry saved = journalEntryRepository.save(journalEntry);
        return JournalEntryResponse.fromEntity(saved);
    }

    private void checkAmountsArePositive(JournalEntryRequest request) {
        for (LegRequest leg : request.legs()){
            BigDecimal amount = leg.amount();
            if(amount == null || amount.compareTo(BigDecimal.ZERO) <= 0){
                throw new InvalidLegAmountException(leg.accountId(), amount);
            }
        }
    }

    private void checkBalanced(JournalEntryRequest request) {
        BigDecimal totalDebits = BigDecimal.ZERO;
        BigDecimal totalCredits = BigDecimal.ZERO;

        for (LegRequest leg : request.legs()){
            if (leg.entryType() == EntryType.DEBIT){
                totalDebits = totalDebits.add(leg.amount());
            } else {
                totalCredits = totalCredits.add(leg.amount());
            }
        }

        if (totalDebits.compareTo(totalCredits) != 0){
            throw new UnbalancedJournalEntryException(totalDebits, totalCredits);
        }
    }


//    Looks up every account mentioned in the request once, even if the same account shows up in more than one leg.
    private Map<UUID, Account> loadAccounts(JournalEntryRequest request) {
        Map<UUID, Account> accountsById = new HashMap<>();

        for (LegRequest leg : request.legs()){
            UUID accountId = leg.accountId();

            if (!accountsById.containsKey(accountId)){
                Account account = accountRepository.findById(accountId)
                        .orElseThrow(() -> new AccountNotFoundException(accountId));

                accountsById.put(accountId, account);
            }
        }

        return accountsById;
    }
}
