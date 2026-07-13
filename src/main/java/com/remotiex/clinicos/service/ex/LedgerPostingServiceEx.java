package com.remotiex.clinicos.service.ex;

import com.remotiex.clinicos.domain.Booking;
import com.remotiex.clinicos.domain.Clinic;
import com.remotiex.clinicos.domain.LedgerAccount;
import com.remotiex.clinicos.domain.LedgerEntry;
import com.remotiex.clinicos.domain.LedgerTransaction;
import com.remotiex.clinicos.domain.ShiftInstance;
import com.remotiex.clinicos.domain.UserProfile;
import com.remotiex.clinicos.domain.enumeration.TransactionKind;
import com.remotiex.clinicos.repository.ex.LedgerEntryRepositoryEx;
import com.remotiex.clinicos.repository.ex.LedgerTransactionRepositoryEx;
import com.remotiex.clinicos.repository.search.LedgerEntrySearchRepository;
import com.remotiex.clinicos.repository.search.LedgerTransactionSearchRepository;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * THE ONLY WRITE PATH INTO THE LEDGER. Nothing else may create a {@link LedgerTransaction} or a
 * {@link LedgerEntry} — not a controller, not a generated CRUD service, not an ad-hoc query.
 *
 * <p>Invariants enforced here, so they hold for every caller:
 * <ul>
 *   <li><b>Sum = 0.</b> A transaction's entries must balance exactly (MySQL can't enforce this).</li>
 *   <li><b>Append-only.</b> Posted entries are never mutated or deleted — a correction is a
 *       {@link #reverse} that posts the negation and links back via {@code reversesTransaction}.</li>
 *   <li><b>Override needs a reason</b> (FR-47), stored on the transaction.</li>
 * </ul>
 */
@Service
public class LedgerPostingServiceEx {

    private static final Logger LOG = LoggerFactory.getLogger(LedgerPostingServiceEx.class);

    private final LedgerTransactionRepositoryEx transactionRepositoryEx;
    private final LedgerEntryRepositoryEx entryRepositoryEx;
    private final LedgerTransactionSearchRepository transactionSearchRepository;
    private final LedgerEntrySearchRepository entrySearchRepository;
    private final AfterCommitExecutorEx afterCommit;

    public LedgerPostingServiceEx(
        LedgerTransactionRepositoryEx transactionRepositoryEx,
        LedgerEntryRepositoryEx entryRepositoryEx,
        LedgerTransactionSearchRepository transactionSearchRepository,
        LedgerEntrySearchRepository entrySearchRepository,
        AfterCommitExecutorEx afterCommit
    ) {
        this.transactionRepositoryEx = transactionRepositoryEx;
        this.entryRepositoryEx = entryRepositoryEx;
        this.transactionSearchRepository = transactionSearchRepository;
        this.entrySearchRepository = entrySearchRepository;
        this.afterCommit = afterCommit;
    }

    /** One signed line of a posting. Positive = debit, negative = credit; they must sum to zero. */
    public record PostingLine(LedgerAccount account, BigDecimal amount, String memo) {}

    /** Everything a posting needs. {@code booking}/{@code shiftInstance}/{@code clientId} are optional. */
    public record PostingRequest(
        Clinic clinic,
        TransactionKind kind,
        List<PostingLine> lines,
        Booking booking,
        ShiftInstance shiftInstance,
        UserProfile createdBy,
        String overrideReason,
        UUID clientId
    ) {}

    @Transactional
    public LedgerTransaction post(PostingRequest req) {
        validate(req);

        LedgerTransaction tx = new LedgerTransaction()
            .clinic(req.clinic())
            .kind(req.kind())
            .booking(req.booking())
            .shiftInstance(req.shiftInstance())
            .createdBy(req.createdBy())
            .overrideReason(req.overrideReason())
            .clientId(req.clientId())
            .at(Instant.now());
        transactionRepositoryEx.save(tx);

        List<LedgerEntry> entries = new ArrayList<>();
        for (PostingLine line : req.lines()) {
            LedgerEntry entry = new LedgerEntry()
                .clinic(req.clinic())
                .transaction(tx)
                .account(line.account())
                .amount(line.amount())
                .memo(line.memo());
            entryRepositoryEx.save(entry);
            entries.add(entry);
        }

        afterCommit.run(() -> {
            transactionSearchRepository.index(tx);
            entries.forEach(entrySearchRepository::index);
        });

        LOG.debug("Posted {} tx {} with {} entries", req.kind(), tx.getId(), entries.size());
        return tx;
    }

    /**
     * Correct a posting by REVERSING it — never by editing or deleting entries. Posts the exact
     * negation of the original, linked back to it, so the audit trail stays intact.
     */
    @Transactional
    public LedgerTransaction reverse(LedgerTransaction original, UserProfile actor, String reason) {
        List<LedgerEntry> originalEntries = entryRepositoryEx.findByTransaction_Id(original.getId());
        if (originalEntries.isEmpty()) {
            throw new IllegalStateException("Cannot reverse a transaction with no entries: " + original.getId());
        }

        LedgerTransaction reversal = new LedgerTransaction()
            .clinic(original.getClinic())
            .kind(TransactionKind.CORRECTION_REVERSAL)
            .booking(original.getBooking())
            .shiftInstance(original.getShiftInstance())
            .reversesTransaction(original)
            .createdBy(actor)
            .overrideReason(reason)
            .at(Instant.now());
        transactionRepositoryEx.save(reversal);

        List<LedgerEntry> entries = new ArrayList<>();
        for (LedgerEntry orig : originalEntries) {
            LedgerEntry entry = new LedgerEntry()
                .clinic(original.getClinic())
                .transaction(reversal)
                .account(orig.getAccount())
                .amount(orig.getAmount().negate())
                .memo("reversal of #" + original.getId() + (reason != null ? " — " + reason : ""));
            entryRepositoryEx.save(entry);
            entries.add(entry);
        }

        afterCommit.run(() -> {
            transactionSearchRepository.index(reversal);
            entries.forEach(entrySearchRepository::index);
        });
        return reversal;
    }

    /** The invariant. Every posting passes through here. */
    private void validate(PostingRequest req) {
        if (req.lines() == null || req.lines().size() < 2) {
            throw new IllegalArgumentException("A ledger transaction needs at least two entries");
        }
        BigDecimal sum = BigDecimal.ZERO;
        for (PostingLine line : req.lines()) {
            if (line.amount() == null) {
                throw new IllegalArgumentException("Ledger entry amount must not be null");
            }
            sum = sum.add(line.amount());
        }
        if (sum.compareTo(BigDecimal.ZERO) != 0) {
            // compareTo, not equals — 0.00 and 0 must both pass.
            throw new IllegalStateException("Ledger transaction does not balance: entries sum to " + sum + ", expected 0");
        }
        if (req.kind() == TransactionKind.OWNER_OVERRIDE && (req.overrideReason() == null || req.overrideReason().isBlank())) {
            throw new IllegalArgumentException("An owner override requires a reason (FR-47)");
        }
    }
}
