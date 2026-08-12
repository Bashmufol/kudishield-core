package com.bash.kudishieldcore.ledger.service;

import com.bash.kudishieldcore.ledger.domain.enums.AccountCategory;
import com.bash.kudishieldcore.ledger.domain.enums.AccountType;
import com.bash.kudishieldcore.ledger.domain.enums.EntryType;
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
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;


//Unit tests for LedgerService

@ExtendWith(MockitoExtension.class)
@SpringBootTest
class LedgerServiceTest {
    @Mock
    private AccountRepository accountRepository;

    @Mock
    private JournalEntryRepository journalEntryRepository;

    private LedgerService ledgerService;

    private Account escrowAccount;
    private Account merchantAccount;

    private UUID escrowAccountId;
    private UUID merchantAccountId;

    private Validator validator;

    @BeforeEach
    void setUp() {
        JournalEntryFactory journalEntryFactory = new JournalEntryFactory();
        ledgerService = new LedgerService(accountRepository, journalEntryRepository, journalEntryFactory);

        escrowAccount = new Account("ESCROW_VAULT", AccountCategory.LIABILITY, AccountType.ESCROW, "Escrow Vault");
        merchantAccount = new Account("MERCHANT_SETTLED", AccountCategory.LIABILITY, AccountType.SYSTEM, "Merchant Settled Funds");

        escrowAccountId = UUID.randomUUID();
        merchantAccountId = UUID.randomUUID();

        validator = Validation.buildDefaultValidatorFactory().getValidator();
    }


    @Test
    void createsJournalEntryWhenCreditsAndDebitsMatch() {
        when(accountRepository.findById(escrowAccountId)).thenReturn(Optional.of(escrowAccount));
        when(accountRepository.findById(merchantAccountId)).thenReturn(Optional.of(merchantAccount));

//        pretend save() worked and just hand back whatever was passed in
        when(journalEntryRepository.save(any(JournalEntry.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        JournalEntryRequest request = new JournalEntryRequest("TXN-001", "Escrow release to merchant",
                List.of(
                        new LegRequest(escrowAccountId, EntryType.DEBIT, new BigDecimal("10000.00")),
                        new LegRequest(merchantAccountId, EntryType.CREDIT, new BigDecimal("10000.00"))
                ));

        JournalEntryResponse response = ledgerService.createJournalEntry(request);

        assertThat(response.referenceCode()).isEqualTo("TXN-001");

        assertThat(response.legs()).hasSize(2);

        verify(journalEntryRepository).save(any(JournalEntry.class));

    }

    @Test
    void throwsUnbalancedJournalEntryExceptionWhenDebitsAndCreditsDoNotMatch(){
        JournalEntryRequest request = new JournalEntryRequest("TXN-002", "Mismatched amounts",
                List.of(
                        new LegRequest(escrowAccountId, EntryType.DEBIT, new BigDecimal("10000.00")),

                        new LegRequest(merchantAccountId, EntryType.CREDIT, new BigDecimal("9000.00"))
                ));

        assertThrows(UnbalancedJournalEntryException.class, () -> ledgerService.createJournalEntry(request));

        // balance check runs first, so the repository should never be touched
        verify(journalEntryRepository, never()).save(any());
    }

    @Test
    void throwsInvalidLegAmountExceptionWhenAmountIsZero(){
        JournalEntryRequest request = new JournalEntryRequest("TXN-003", "Zero amount leg",
                List.of(
                        new LegRequest(escrowAccountId, EntryType.DEBIT, BigDecimal.ZERO),
                        new LegRequest(merchantAccountId, EntryType.CREDIT, BigDecimal.ZERO)
                ));

        assertThrows(InvalidLegAmountException.class, () -> ledgerService.createJournalEntry(request));

        verify(journalEntryRepository, never()).save(any());
    }

    @Test
    void throwsInvalidLegAmountExceptionWhenAmountIsNegative(){
        JournalEntryRequest request = new JournalEntryRequest("TXN-004", "Negative amount leg",
                List.of(
                        new LegRequest(escrowAccountId, EntryType.DEBIT, new BigDecimal("-100.00")),
                        new LegRequest(merchantAccountId, EntryType.CREDIT, new BigDecimal("-100.00"))
                ));

        assertThrows(InvalidLegAmountException.class, () -> ledgerService.createJournalEntry(request));

        verify(journalEntryRepository, never()).save(any());
    }


//    The two tests below check the DTO's own @Positive constraint

    @Test
    void rejectsZeroAmountLeg(){
        LegRequest leg = new LegRequest(escrowAccountId, EntryType.DEBIT, BigDecimal.ZERO);

        Set<ConstraintViolation<LegRequest>> violations = validator.validate(leg);

        assertThat(violations).isNotEmpty();
    }

    @Test
    void rejectNegativeAmountLeg(){
        LegRequest leg = new LegRequest(escrowAccountId, EntryType.DEBIT, new BigDecimal("-500.00"));

        Set<ConstraintViolation<LegRequest>> violations = validator.validate(leg);

        assertThat(violations).isNotEmpty();
    }
}