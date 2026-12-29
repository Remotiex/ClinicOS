---
name: clinic-financials
description: Invariants for ClinicOS money — the double-entry ledger, doctor↔owner settlements, compensation models, and anti-fraud system-sent receipts. Use before touching payments, the ledger (LedgerAccount/LedgerTransaction/LedgerEntry), receipts, complaints, settlements, day-close, or any code that computes or moves money. The settlement layer is the product's core differentiator — correctness here is the product.
---

# ClinicOS Financials — Ledger, Settlements & Receipts

The doctor↔owner **settlement layer** is ClinicOS's core differentiator ("مين له عند مين" — who owes
whom). Two pilot claims ride on this being right: (a) the desk is trusted, (b) the settlement number
is trusted by both owner and doctors. Treat every money path as audited and reversible.

Use `BigDecimal` for all amounts — never floating point.

## Double-entry ledger — the invariants
Entities: `LedgerAccount` (per clinic), `LedgerTransaction` (a posting event), `LedgerEntry` (the
individual debit/credit lines). Account types (`LedgerAccountType`):
`CLINIC_CASH, CLINIC_BANK, CLINIC_REVENUE, DOCTOR_PAYABLE, PATIENT_CREDIT, RENT_INCOME, SALARY_EXPENSE`.
`CLINIC_CASH` is the drawer. Money that never was in it (InstaPay, wallet, card, a payout by transfer) goes to
`CLINIC_BANK`: use `LedgerAccountProvisionerEx.moneyAccount`. "Collected" means both.

1. **Sum = 0.** Every `LedgerTransaction`'s entries must sum to zero (debits = credits). This is a
   hard invariant, enforced in code (MySQL can't).
2. **One write path.** There is exactly **one** `@Transactional` posting service method that creates
   a transaction + its balanced entries. ALL ledger writes go through it. Never insert `LedgerEntry`
   rows from a controller, a generated CRUD service, or an ad-hoc query. If you're writing ledger
   rows anywhere else, stop and route through the posting service.
3. **Allocation at posting time** from the `CompensationAgreement` **effective on the visit date**
   (not today's agreement). The split is computed when the transaction is posted and frozen into the
   entries.
4. **Corrections are reversals, not edits or deletes.** To fix a posting, post a reversing
   transaction (and then the correct one). Never mutate or delete posted entries — the audit trail
   must be intact.
5. **Overrides require a mandatory reason** (stored) and are written to `AuditLog`.

### The 4 compensation models (`CompModel`)
- **Percentage** — clinic/doctor split, with per-`ServiceKind` overrides.
- **Shift rent** — `CollectionBy = CLINIC | DOCTOR` drives **bidirectional** settlement direction
  (doctor pays clinic rent, or clinic collects for doctor and owes them). This bidirectionality is
  the whole point of the `DOCTOR_PAYABLE` sign convention — respect the sign.
- **Salary** — a visit's money is all the clinic's; `SalaryServiceEx` posts each finished month once as
  `SALARY_ACCRUAL`. Unless `show_per_visit` is true, the doctor sees no visit amounts (FR-54).
- **Hybrid** — a salary plus a percentage of what the doctor's visits bring in above a monthly threshold.

First-visit fee (فتح ملف) is a **separate service line** with its own split rule — it never rides
inside the كشف (consultation) split. Typically 100% clinic, but configurable per service. Auto-applied
when the profile has no prior `DONE` visit in scope (see `booking-lifecycle`); receptionist waive
needs a logged reason.

## Transaction kinds & worked postings
`TransactionKind` (each `LedgerTransaction` carries one; entries are signed and sum to 0):
`visit_payment, prepayment, prepayment_applied, refund, no_show_forfeit, shift_rent_accrual,
settlement_payout, owner_override, correction_reversal, salary_accrual`. Reversals set
`reversesTransactionId`; `owner_override` requires `overrideReason`.

Canonical postings (memorize the signs — `DOCTOR_PAYABLE` negative = clinic owes the doctor):
```
Visit payment 400 cash, doctor 60%:
  CLINIC_CASH +400 | CLINIC_REVENUE −160 | DOCTOR_PAYABLE −240

Prepayment 200 (Instapay), then applied at check-in:
  prepayment:         CLINIC_BANK +200      | PATIENT_CREDIT −200
  prepayment_applied: PATIENT_CREDIT +200   | CLINIC_REVENUE −80 | DOCTOR_PAYABLE −120

Shift rent 500, collection_by=CLINIC (clinic collected 3000 of the renting doctor's visits):
  visit payments: CLINIC_CASH +3000 | DOCTOR_PAYABLE −3000   (100% his)
  rent accrual:   DOCTOR_PAYABLE +500 | RENT_INCOME −500
  ⇒ DOCTOR_PAYABLE −2500  → clinic owes doctor 2500  (bidirectional direction via sign)

No-show forfeit 100, policy split 50/50:
  PATIENT_CREDIT +100 | CLINIC_REVENUE −50 | DOCTOR_PAYABLE −50

Settlement payout (owner hands doctor 12,400):
  DOCTOR_PAYABLE +12400 | CLINIC_CASH −12400   (CLINIC_BANK if not from the drawer)
```
Balances are **always queries over entries** — there are no balance columns anywhere. A settlement
report = entries on `DOCTOR_PAYABLE(doctor)` over a period, grouped by kind; the dispute pack is the
same query joined to bookings + receipts. End-of-day `DayClose` compares counted cash to `CLINIC_CASH`
movement for the day and stores the discrepancy.

## Anti-fraud receipts — the killer feature. Non-negotiable rules.
The receptionist is the **audited party**. The fraud being caught: "doctor said 500, receptionist
recorded 400 and pocketed 100."

1. **System-sent, ALWAYS. Never tap-to-send.** On every recorded payment the **system** emits the
   receipt to the patient over a system-controlled channel (`ReceiptDelivery` / `MessageChannel`).
   The receptionist must never have a "send receipt" button they can skip — that would defeat the
   control. (Contrast: confirmations/broadcasts MAY be tap-to-send in pilot; **receipts may not**.)
2. **Mismatch complaint routes to the OWNER only** — never to the receptionist who took the payment.
   (`PaymentComplaint` → owner; `ComplaintStatus` lifecycle.)
3. **Edit a payment ⇒ corrected receipt is re-sent** automatically, and the ledger is corrected by
   reversal (see above). The patient always holds the current truth.

Receipt facts: `receiptNo` is a **per-clinic sequence**; receipts are **versioned** (`version`,
`supersedesReceiptId`) so every edit produces a new version, none deleted. `lines` (JSON) show
official price → discount → paid **per service** (price transparency: the visit price is already known
from booking confirmation, shrinking room for verbal inflation at the desk). A `publicToken` gives the
patient an unguessable receipt URL. `delivery` ∈ `SMS | WHATSAPP_API` — the enum has **no**
tap-to-send value, by design. `PaymentComplaint.status` ∈ `OPEN | RESOLVED_ADJUSTED | DISMISSED`;
resolution posts an adjustment transaction (with reason) or dismisses.

## SERVED — clinical flow never blocks on payment
`BookingState` includes `SERVED`: the patient can be seen and the queue advances ("التالي") **before**
payment. A walkout-without-paying = the visit is done **with a balance-due receivable** (a
`PATIENT_CREDIT`/receivable posting), not a blocked booking. Never gate serving the next patient on
payment settlement.

## Settlements, day-close, disputes
- Settlement = the net of `DOCTOR_PAYABLE` (and `RENT_INCOME`) for a period, drilled down to
  contributing transactions. Must reconcile to the ledger exactly (it IS the ledger, summarized).
- **Report PDF + dispute pack**: a settlement must be explainable line-by-line back to visits — build
  reads off ledger entries, not recomputed from bookings, so the number always ties out.
- `DayClose` snapshots end-of-day cash position per clinic.

## Where this code lives (with the `Ex` pattern)
Generated `PaymentService`, `LedgerEntryService`, `ReceiptService`, etc. are CRUD and get
regenerated. Put the posting service, settlement calculators, and receipt orchestration in
`service.ex` (e.g. `LedgerPostingServiceEx`, `SettlementServiceEx`, `ReceiptDispatchServiceEx`) and
custom queries in `repository.ex`. All of it is **clinic-scoped** → also obey `clinic-multitenancy`
(verify membership, constrain by `clinicId`).

## Checklist before shipping money code
- [ ] Does this write to the ledger? → It goes through the single `@Transactional` posting service.
- [ ] Do the transaction's entries sum to exactly 0?
- [ ] Is allocation taken from the comp agreement effective on the **visit date**?
- [ ] Is a fix implemented as a **reversal**, never an edit/delete of posted entries?
- [ ] Does recording a payment trigger a **system-sent** receipt (no manual/skippable send)?
- [ ] Do payment edits re-send a corrected receipt AND post a correcting reversal?
- [ ] Do complaints route to the OWNER, never the receptionist involved?
- [ ] `BigDecimal` throughout; override actions carry a stored reason + `AuditLog` entry?
- [ ] Clinic-scoped: membership verified and queries constrained by `clinicId`?
