# ClinicOS — Backlog & Known Gaps

Everything known to be **broken, missing, or silently ignored**, in priority order. Maintained honestly:
if it's half-built or stubbed, it says so here rather than looking finished.

**Legend** — 🔴 blocks pilot · 🟡 pilot scope · ⚪ deferred (fast-follow / Phase 2) · 📱 needs an FE-guide update

Last reviewed: 2026-07-14. Spec refs → `clinic-requirements.md` (FR/NFR/OR), `clinic-data-model.md`.

---

## 🔴 P0 — Correctness bugs in money code

These are **not missing features**. They are wrong answers, in the layer whose entire job is to be
trusted. The pilot's core claim is *"the settlement number is trusted by both owner and doctor."*

### ✅ B1. FIXED (2026-07-14) — Settlement 500 for a doctor with no ledger account  *(FE-reported)*
**Was:** `SettlementServiceEx` is `@Transactional(readOnly = true)`, but `report()` called
`LedgerAccountProvisionerEx.doctorAccount(...)` — a **find-or-create** — which issued an `INSERT` on a
read-only connection. Reproduced live: *"Connection is read-only. Queries leading to data modification
are not allowed"*. Any brand-new doctor's earnings page 500'd until his first payment existed.

**Fixed by:**
- Added **read-only, never-creating** lookups to `LedgerAccountProvisionerEx`
  (`findDoctorAccount` / `findClinicAccount`, returning `Optional`).
- `report()` now uses them. **No account ⇒ no money has ever moved ⇒ return an EMPTY settlement**
  (`net = 0`, `direction = "SETTLED"`, `byKind = []`, `entries = []`) instead of crashing. That is the
  correct answer, not an error case.

**Audited every other call site** — all remaining find-or-create calls are in read-**write** paths
(`PaymentServiceEx`, `CheckoutServiceEx`, `DayCloseServiceEx.close()`, `SettlementServiceEx.payout()`).
`DayCloseServiceEx.preview()` is read-only but only touches the non-creating `rentFor()`. ✔

**FE note:** a doctor with no earnings now returns `200` with a zeroed settlement — render "لا يوجد
مستحقات" rather than treating it as an error.

### ✅ B2. FIXED (2026-07-14) — day boundaries were UTC, not clinic-local  *(FE-reported; was broader than reported)*
**Was:** `date.atStartOfDay().toInstant(ZoneOffset.UTC)`, while Cairo is **UTC+2/+3**. Affected **four**
sites, not the one reported:
- **Day-close** — cash taken 00:00–03:00 Cairo fell into the **previous** day → phantom discrepancies in
  *both* days, **permanently** (a day closes once).
- **Settlement** *(missed by the FE report)* — a payment at 01:00 Cairo on the 1st fell into the
  **previous month's** settlement.
- `payout()`'s `LocalDate.now()` and the shift-calendar's default "today" used the **server's** TZ.

**Fixed by:** new **`ClinicClockEx`** — the single source of every day boundary. App-wide zone,
configurable via `clinicos.timezone` (default `Africa/Cairo`, now explicit in `application.yml`).
Uses `atStartOfDay(zone)`, so it's **DST-correct** (Egypt observes DST). Ledger instants stay UTC; only
the *bucketing* is clinic-local. **All 4 sites now route through it** — verified no `ZoneOffset.UTC` or
bare `LocalDate.now()` remains in `service/ex` or `web/rest/ex`.

**Proven, not assumed** — a payment at 01:00 Cairo on 14-Jul stores as `2026-07-13 22:00Z`:
| | window for 14-Jul | payment inside? |
|---|---|---|
| OLD (UTC) | `[07-14 00:00Z, 07-15 00:00Z)` | **false** → landed in 13-Jul ❌ |
| NEW (Cairo) | `[07-13 21:00Z, 07-14 21:00Z)` | **true** ✅ |

**Future:** when a clinic exists outside Cairo, add a `Clinic.timezone` column and resolve it inside
`ClinicClockEx` — **every caller already goes through it**, so no other code changes.

### ✅ B3. FIXED (2026-07-14) — compensation was split as a LUMP SUM; the file fee landed in the doctor's share
**Was:** `CompensationAllocatorEx.split()` applied a single `doctor_pct` to the **whole payment**,
violating three rules: **FR-18** (`by_kind` per-visit-type overrides — never read), **FR-64** (the file
fee "must never silently ride inside the كشف split"), **FR-44** (mid-visit lines split by their own rule).

**Concrete failure:** كشف 400 + فتح ملف 50 → split **450** at 60/40 ⇒ doctor took **270**, i.e. **60% of
the admin fee**.

**Fixed by:** allocation is now **per `BookingLine`** — each line's money is split by its own kind's
percentage and the shares summed:
- `by_kind` overrides honoured (case-tolerant: `procedure` / `PROCEDURE`).
- **`FILE_FEE` defaults to 0% doctor** (100% clinic) unless `by_kind` explicitly says otherwise.
- Partial payments spread **pro-rata** across lines; discounts reduce a line's net before splitting.
- The clinic absorbs rounding drift so `clinicShare + doctorShare == amount` **exactly** — the ledger's
  sum-to-zero invariant depends on it.
- SHIFT_RENT still gives 100% of visit money to the doctor (the clinic earns via rent accrual, FR-53).

**Pinned by `CompensationAllocatorExTest` — 10/10 green**, including the headline
`fileFeeDoesNotRideInsideTheKashfSplit()` (asserts doctor gets **240, not 270**), the exact-sum
invariant, pro-rata partial payments, `by_kind`, discounts, SHIFT_RENT, SALARY/HYBRID rejection, and
"uses the agreement effective on the **visit** date, not today's".

### ✅ B4. FIXED (2026-07-14) — A cancellation permanently burnt its seat (NUMBER mode)
*Not money code, but the same class of defect: a confidently-wrong answer.*

**Was:** capacity was enforced by gating the atomic claim on the counter —
`WHERE next_queue_number <= capacity`. But `next_queue_number` is a number **dispenser**, not a seat
count: it only ever moves forward. So a cap-20 shift that took 20 bookings had its counter at 21, and
**one cancellation left 19 patients and no way to ever take a 20th again** — the shift was bricked for
the rest of the day. Directly contradicts FR-24 ("cancellation frees the number") and makes FR-42's
waitlist unimplementable: there would be nothing to promote the waitlisted patient *into*. SLOTS mode
was never affected (it counts seats, and cancel nulls `queueNumber`).

**Fixed by** separating the two things the counter was conflating:
- **Numbers** still come off `next_queue_number` — monotonic, never reused. Nobody inherits نمرة ٧, and
  numbers may legitimately run **past** capacity (cap 20 + 3 cancellations ⇒ #21, #22, #23).
- **Seats** are now counted: `claimQueueNumberWithinCapacity` gates on
  `(SELECT COUNT(*) FROM booking WHERE shift_instance_id = :id AND state IN (:seatConsuming)) < capacity`.
- New `BookingStateMachineEx.seatConsumingStates()` = `liveStates()` **+ `DONE`**. Reusing `liveStates()`
  here (which omits `DONE`, since it exists for duplicate-protection) would have been the opposite bug —
  capacity silently regrowing as patients finished, letting a cap-20 shift serve 40.
- Seat-**freeing** states are exactly FR-42's list: the four cancel-ish terminals + `NO_SHOW`.
- `ShiftInstanceDtoEx.booked` now counts **seats**, not numbers issued, in **both** modes — so the
  calendar's "3 remaining" is exactly what the server will still accept.

**Race-safety re-verified against real InnoDB, not assumed** (two concurrent sessions, scratch schema):
the `UPDATE` X-locks the shift_instance row so bookers serialize on it, and the subquery over `booking`
is a *current* read — the loser re-evaluates **after** the winner commits, sees the winner's row, and
gets 0 rows ⇒ `409`. FR-48's "exactly one winner for the last seat" still holds. Also proved the
converse: under the old rule a cancelled seat stayed unbookable; under the new one it is bookable again.

**Pinned by `SeatCapacityExTest` — 5/5 green** (every state classified exactly once; `DONE` occupies;
cancel/no-show free; the native-query state names match the enum).

📱 **FE-visible:** `booked` can now go **down** and `remaining` **up**; `nextQueueNumber` may exceed
`capacity` on a shift that still has room. **Gate the Book button on `remaining > 0`, never on
`nextQueueNumber`.**

---

## 🔴 P0 — Stabilization (none of this has ever run)

### ✅ S1. RESOLVED (2026-07-14) — app boots, all changesets applied, schema verified

Verified directly against MySQL, not assumed:
- **App is UP** (`/management/health` → 200), MySQL 9.7 healthy on :3307.
- **All 7 changesets in `DATABASECHANGELOG`.** The risky SQL worked — `ledger_account.doctor_key` /
  `patient_key` exist as `STORED GENERATED coalesce(<fk>, 0)`.
- **All 6 unique indexes physically present**, incl. the load-bearing
  `ux_ledger_account__identity (clinic_id, type, doctor_key, patient_key)` and the FR-48 backstop
  `ux_booking__shift_instance_queue_number`.
- The duplicate-data risk did **not** materialise — the composite uniques applied cleanly to existing rows.
- The split changesets show **MARK_RAN** (preConditions correctly detected the objects already existed
  and skipped re-running). On a *fresh* DB they execute normally. Both paths verified good.

**⇒ S2 (money-invariant tests) and B1/B2/B3 are now unblocked — the DB is finally real.**

<details><summary>Original write-up (kept for context)</summary>
**To be precise** — the changelogs are correctly registered in `master.xml` and Liquibase runs on
startup, so they **will** apply automatically on the next successful boot. Nothing is missing from
config. The risk is that **they have never run, so the SQL is unvalidated**:

- **7 changesets pending** across `20260713000000_ex_composite_uniques.xml` and
  `20260713100000_ex_ledger_account_identity.xml`.
- The riskiest is `ledger_account`'s MySQL `GENERATED ALWAYS AS (COALESCE(...)) STORED` — **load-bearing
  for every balance** (without the unique index, duplicate `CLINIC_CASH` accounts silently split every
  balance in two).
- **Failure mode is a failed startup** — loud, not silent. That's acceptable: you'd know immediately.
- ✅ *Fixed 2026-07-14:* the ledger changeset was **split into two** (columns / index), each with a
  `preConditions … onFail=MARK_RAN` guard. MySQL **auto-commits DDL**, so the original
  two-statements-in-one-changeSet could half-apply and then fail every retry with "duplicate column",
  needing manual `DATABASECHANGELOG` surgery. Now each step is independently re-runnable.

**⚠️ Related risk — the DB is NOT empty.** The app *has* booted before (it served requests, and clinic
ids reached ~1500), so the generated changelogs applied and **real rows exist**. The pending changesets
add **unique constraints to populated tables**. If any existing rows violate one, the `ALTER` fails and
the app won't start. Most exposed: `patient_account(clinic_id, phone)`. **Before first boot, check for
duplicates** (the booking/patient APIs are newer than that data, so it's likely clean — but verify):

```sql
SELECT clinic_id, phone, COUNT(*) FROM patient_account GROUP BY 1,2 HAVING COUNT(*) > 1;
SELECT shift_instance_id, queue_number, COUNT(*) FROM booking
  WHERE queue_number IS NOT NULL GROUP BY 1,2 HAVING COUNT(*) > 1;
SELECT template_id, date, COUNT(*) FROM shift_instance
  WHERE template_id IS NOT NULL GROUP BY 1,2 HAVING COUNT(*) > 1;
```

*(Outcome: applied cleanly — no duplicates existed.)*

</details>

### S2. Zero tests on the money invariants
Must exist before a pilot clinic touches real cash:
- `sum = 0` on every posting
- edit → **reversal** → corrected receipt (same number, next version)
- **bidirectional** rent settlement (clinic-owes-doctor *and* doctor-owes-clinic)
- atomic queue number under concurrency (FR-48)
- `selfcollected` guard
- **B3's** per-line split (file fee stays with the clinic)

### S3. Wire shapes verified against source, not a running server
`api-field-reference.md` is transcribed from the DTOs. Confirm with curl on first boot and fix the
reference where reality disagrees. *(The guides have already drifted from reality three times.)*

---

## 🟡 P1 — Config we STORE but silently IGNORE

Worse than not having the feature: the owner sets it, and the system quietly does something else.
**Precedent to follow:** `CompModel.SALARY|HYBRID` correctly **fails loudly** (`400 unsupportedcompmodel`).

| # | Item | FR | Status |
|---|---|---|---|
| ✅ **C1** | **`BookingMode.SLOTS`** (time-slot reservation) | FR-03 | **IMPLEMENTED 2026-07-14** (not stubbed). Slots derived from `window ÷ capacity` — no schema change. `GET /shift-instances/{id}/slots`; `POST /bookings` takes `slotIndex`. Slot index **is** `queueNumber`, so the existing `unique(shift_instance_id, queue_number)` index makes two receptionists racing for 11:09 produce exactly one winner (loser → `409`). Cancelling **releases** the slot (FR-24), so a freed time is re-bookable. Overbooking rejected (a slot holds one patient). Pinned by `SlotUtilExTest` (6/6). 📱 |
| ✅ **C2** | **`QueuePolicy.ARRIVAL_ORDER`** | FR-12 | **IMPLEMENTED 2026-07-14.** Honoured at **check-in**: `ARRIVAL_ORDER` appends the arriving patient to the back of the line (number 12 arriving before number 3 is seen first); `STRICT_NUMBER` keeps position = نمرة. The نمرة never changes either way. The queue endpoint now returns **true serving order** (in-room → waiting → not-arrived → closed) — a single numeric sort can't express this, so **the FE must stop re-sorting client-side**. 📱 |
| **C3** | **Follow-up (استشارة) window + price** | FR-04 | `followupWindowDays` / `followupPrice` settable, **never enforced or applied**. `parentBookingId` links the visit but nothing computes the discount or validates the window. 📱 |
| **C4** | **`PatientAccount.isBlocked`** | FR-39 | Returned in DTOs, **never checked at booking**. A blocked patient can book. |
| **C5** | **Overbook priority insert** | FR-08 | Capacity bypass ✅; "inject at a priority position" ✗. |

---

## 🟡 P1 — Remaining Pilot Cut features

| # | Item | FR | Notes |
|---|---|---|---|
| ✅ **F1** | **Owner dashboard** | FR-22, 51, 52 | **IMPLEMENTED 2026-07-14.** `GET /api/ex/clinics/{clinicId}/dashboard?from=&to=` — one consolidated, OWNER-only read: `clinicRevenue`, `visits`/`noShows`/`noShowRate`, a **daily** per-doctor trend (`byDoctor[].days[]`, zero-filled, doctor absent if zero activity all period), SHIFT_RENT `rentsDue` (standing balance, not period-filtered), `collectionByMethod` (stands in for FR-51's not-yet-built "prepaid vs desk cash" — prepay is P3), `dayCloseDiscrepancies`, `overrideCount`, and `pendingComplaints`/`complaintsByReceptionist` (FR-58, grouped by `Payment.verifiedBy` — the audited receptionist). Pure read model, no new writes. **Proven, not assumed**: booted the app, ran a full signup→staff→shift→booking→payment lifecycle (كشف 400 EGP, doctor 60%), and the dashboard's `clinicRevenue: 160.00` / `byDoctor[0].gross: 400.00` / `clinicShare: 160.00` tied out **exactly** against the existing settlement endpoint's `net: -240.00`. Confirmed `403` for DOCTOR/RECEPTIONIST callers, `401` unauthenticated, `400 invalidrange` for `from > to`. Pinned by `OwnerDashboardSeriesMergeExTest` (5/5) for the zero-fill/merge + no-show-rate math. 📱 |
| **F2** | **Messaging Tier 1 (tap-to-send)** | FR-10, 14, 15, 28, 29 | Server composes text + `wa.me` deep link, logs `ClinicMessage(TAP_TO_SEND, cost=0)`; the receptionist's phone sends it. Unblocks booking confirmation, queue nudge, delay broadcast. Small surface, high pilot value. 📱 |
| **F3** | **Doctor shift-cancel broadcast** | FR-25 | One action → all bookings `CANCELLED_CLINIC` (⇒ always full refund/credit) + bulk-notify. **Depends on F2.** 📱 |
| **F4** | **Auto no-show at shift close** | FR-26 | Today no-show is manual only. Auto-suggest for never-checked-in `CONFIRMED` at close (or after `noShowAutoHours`). |
| **F5** | **OTP / verify API** | OR-02 | Deferred by decision — auth is still a **temp password**. Spec wants phone+OTP, "no passwords to forget or share". **Depends on P2-X1.** 📱 |
| **F6** | **Audit log read endpoint** | NFR-06 | Written faithfully; **no way to read it**. Owner needs to see it. 📱 |

---

## ⚪ P2 — Carry-forwards & external dependencies

| # | Item | Notes |
|---|---|---|
| **X1** | **Pick the SMS aggregator** → real `MessageSenderEx` | **The biggest external dependency in the pilot.** Today `LoggingMessageSenderEx` marks messages **QUEUED, not SENT** — receipts are created, numbered, versioned and metered correctly, but **nothing physically leaves the building**. The anti-fraud receipt (the killer feature) is not real until this lands. Also gates **F5 (OTP)**. |
| **X2** | `visits[].amount` on the patient record | Now that payments exist, it's a small join. Flagged in the booking-queue guide. 📱 |
| **X3** | Doctor's free-text note per visit | FR-40. Not exposed. |
| **X4** | Settlement PDF | Currently client-rendered from JSON (`entries[]` **is** the dispute pack). Confirm that's acceptable with the FE. |
| **X5** | Elasticsearch reindex of pre-existing rows | New writes index correctly; anything created before indexing existed won't be searchable. |

---

## ⚪ P3 — Explicitly NOT pilot (fast-follow / Phase 2)

Do not let these creep in. **The spec is CLOSED at v1.0** — new ideas go to the backlog, not the scope.

- **Public booking link + prepay** (FR-32–39) — this is what lights up the currently-unused ledger kinds
  `PREPAYMENT`, `PREPAYMENT_APPLIED`, `REFUND`, `NO_SHOW_FORFEIT`.
- **Waitlist** with cascading offers (FR-42) — today a full shift just returns `409`.
- **Substitution prompts** (FR-43) — `ShiftInstance.substituteMember` exists, unused.
- **Doctor personal space** (FR-55, 60–63) — multi-clinic consolidated view, operations calendar.
- **First-visit-fee auto-detect** (FR-64) — pilot adds the fee **manually** as a service line.
- **Salary / hybrid compensation UI** (FR-54) — schema-ready; the allocator **correctly rejects** them.
- **WhatsApp Business API tier** (FR-28 Tier 2) — the first paid upsell.
- **Time-slotted booking** (FR-03) — see **C1**: reject loudly until built.

---

## Suggested order

1. **B1, B2** — small, and B2 permanently corrupts data every day it ships (a day closes once).
2. **S1** — boot it. Nothing else can be trusted until the migrations actually apply.
3. **B3** + its test — the settlement-correctness bug.
4. **S2** — the rest of the money-invariant tests.
5. **C1** (fail loudly on SLOTS) — one-line guard, prevents a misconfigured pilot clinic.
6. **F2 → F3 → F1** — messaging, broadcast, then the dashboard.
7. **C2, C3, C4, F4, F6** — the smaller pilot gaps.
8. **X1 in parallel from today** — it's an external decision with a lead time, and it gates F5 *and*
   makes the receipts real.

## Open decisions needed from the product owner

- **B2:** app-wide `Africa/Cairo` (fast, right for pilot) **or** per-clinic `timezone` column (right long-term)?
- **X1:** which Egyptian SMS aggregator / WhatsApp Cloud API onboarding?
- **X4:** is a client-rendered settlement PDF acceptable, or is server-side generation required?
