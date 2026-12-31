# FE Integration Guide — Money (Phase 3)

Checkout, the double-entry ledger, **anti-fraud receipts**, settlements, and day-close.
Companion to `fe-integration-guide.md` (auth, setup) and `fe-integration-guide-booking-queue.md` (desk).

Everything is under `/api/ex/clinics/{clinicId}/…` with a **JWT**, except the **public receipt link**
(§4), which the patient opens with no account at all.

> **This is the product.** The pilot has to prove one thing above all: *"the settlement number is
> trusted by both owner and doctor."* Every rule below exists to protect that.

---

## 1. The five rules that govern all of this

**1. The ledger is the truth. There are no balance columns.**
Every balance, settlement and day-close figure is a **query over ledger entries**. You will never
`PATCH` a balance, because there is nothing to patch.

**2. Every posting sums to zero.**
Money moves *between* accounts. A payment doesn't "add 400" — it moves 400 from the patient into
clinic cash, and splits it between the clinic's revenue and the doctor's payable. Debits + credits = 0,
always. The server refuses anything else.

**3. Nothing is ever edited or deleted — corrections are REVERSALS.**
Editing a payment posts the exact negation of the original, then posts the corrected one. Both stay in
the ledger forever. This is why the dispute pack can always be produced.

**4. Receipts are system-sent. There is no "send receipt" button, and there never will be.**
The receptionist is the party being **audited** — she cannot choose whether the patient is told what
was recorded. Recording a payment *is* what sends the receipt. (The `ReceiptDelivery` enum has no
tap-to-send value; the data model makes it unrepresentable.)
**Do not build a send button. Do not build a "skip receipt" option.**

**5. The queue never waits for money.**
`serve` advances the queue with no payment. A patient who walks out without paying still reaches
`DONE` — the unpaid remainder becomes a **receivable** on their profile, not a stuck queue row.

---

## 2. The bill

A visit's cost is a list of **lines**. The line for the visit type (كشف/استشارة) is created
automatically when you book with a `visitTypeServiceId` — **the price is frozen at that moment**, so a
later price-list change never rewrites an open bill (and you can quote the price at booking, FR-57).

### ⚠️ Every chargeable thing must be its OWN line. This is not cosmetic.

The clinic/doctor split is computed **per line**, from each line's `ServiceKind`. Different kinds split
differently — most importantly, the **file-opening fee (فتح ملف) is 100% clinic** (it pays for admin),
while a كشف might be 60% doctor.

**So: never fold one charge into another's price.**

| ✅ Do this | ❌ Never this |
|---|---|
| line 1: `KASHF` 400<br>line 2: `FILE_FEE` 50 | one `KASHF` line at 450 |
| → doctor 240, clinic 210 | → doctor **270** — he just took 60% of the admin fee |

That second row is a real money bug (FR-64: the file fee *"must never silently ride inside the كشف
split"*). The server cannot detect it — from its side, a 450 KASHF line **is** a 450 كشف. **Only the FE
can prevent it**, by adding the fee as a separate line from a `FILE_FEE` service in the price list.

Same rule for a procedure added mid-visit: its own line, its own kind, its own split (FR-44).

### `GET /bookings/{bookingId}/bill` — the checkout screen
```jsonc
{
  "bookingId": 501,
  "patientName": "يوسف حسن",
  "lines": [
    { "id": 9, "serviceItemId": 14, "serviceName": "كشف", "kind": "KASHF",
      "priceAtTime": 400.00, "discount": 0.00, "discountReason": null, "net": 400.00 }
  ],
  "totalDue": 400.00,
  "totalPaid": 0.00,
  "balance": 400.00     // what's still owed
}
```

### `POST /bookings/{bookingId}/lines` — mid-visit addition (FR-44)
"كشف + an injection decided in the room." Owner/Receptionist, or the **treating doctor** (the doctor of the
visit's shift). Returns the updated bill.
```jsonc
{ "serviceItemId": 22, "discount": 50, "discountReason": "ذمة", "clientId": "…uuid" }
```
Rejected on a closed visit (`400 visitclosed`). For a doctor also:
- another doctor's visit, or any `discount` → `403`
- a patient who isn't `IN_ROOM` or `SERVED` → `400 notcalledin`
- a service that belongs to another doctor → `400 invalidservice`

Payments and closing the visit stay Owner/Receptionist. The desk may have the bill open while the doctor adds to
it, so **refetch it whenever the checkout screen is opened or focused**.

### `DELETE /bookings/{bookingId}/lines/{lineId}`
Same roles and the same limits for a doctor.
Only while the visit is open (`400 visitclosed` otherwise) and **nothing has been paid** (`400 alreadypaid` otherwise) — once money moved, you must
**edit the payment** instead, so a corrected receipt goes out.

---

## 3. Taking payment

### `POST /bookings/{bookingId}/payments` → `201`
Owner/Receptionist. **One call does three things atomically:** posts the ledger, saves the payment, and
**sends the receipt**.
```jsonc
{ "method": "CASH",          // CASH | INSTAPAY | WALLET | CARD_POS
  "amount": 400.00,
  "screenshotUrl": "…",      // transfer proof for INSTAPAY/WALLET
  "clientId": "…uuid" }      // offline idempotency — replay returns the original
```
```jsonc
// 201
{ "paymentId": 77, "bookingId": 501, "method": "CASH", "amount": 400.00,
  "transactionId": 310,
  "receiptId": 55, "receiptNo": 1042, "receiptVersion": 1,
  "receiptStatus": "QUEUED",   // the patient has not been sent it: no message provider yet
  "clientId": null }
```
You may pay **less than the total** — the rest stays as `balance`. Partial payments are normal.

**What the server posted.** The split is computed **per line**, from the compensation agreement
**effective on the visit date** (never today's — changing a percentage next month can't rewrite last
month's settlement).

Bill = كشف 400 + فتح ملف 50, paid 450, doctor on 60%:
```
  كشف      400 × 60%  = 240 → doctor
  فتح ملف   50 ×  0%  =   0 → doctor     (100% clinic — FR-64)

CLINIC_CASH      +450      ← CLINIC_BANK for InstaPay, wallet and card payments
CLINIC_REVENUE   −210
DOCTOR_PAYABLE   −240      ← negative = the clinic owes the doctor
```
A **partial payment** is spread across the lines pro-rata, so each kind keeps its own rate. Owners can
override a rate per kind via the agreement's `paramsJson`:
`{"doctor_pct": 60, "by_kind": {"procedure": 70, "file_fee": 50}}`.

**Paying after `DONE`.** Checkout already split the unpaid balance and booked it as the patient's debt,
so a later payment only clears that debt; the doctor is not credited twice. A 300 balance paid later:
`CLINIC_CASH +300`, `PATIENT_CREDIT −300`. Correcting a payment follows the same rule.

### `PUT /payments/{paymentId}` — edit or **void** (FR-59)
```jsonc
{ "amount": 500.00, "reason": "wrong amount entered" }   // amount: 0 ⇒ VOID
```
Reverses the original posting, posts the corrected one, and **re-sends a corrected receipt** at the
**same receipt number, next version** ("تم تعديل الإيصال #1042"). Silent edits are impossible — don't
build a UI that implies otherwise.

### Errors
> The key arrives in **`message`** as `"error.<key>"`, not in an `errorKey` field. See
> **[`api-field-reference.md`](./api-field-reference.md) §2** for the exact envelope.

| Status | key (in `message`) | Meaning |
|---|---|---|
| `400` | `visitnotbillable` | Visit is cancelled / no-show |
| `400` | `selfcollected` | This doctor rents the room and **collects his own fees** (`collectionBy=DOCTOR`) — the clinic records **no payment**, only rent. Hide the payment UI for these doctors. |
| `400` | `noagreement` | No compensation agreement effective on the visit date — the owner must set one |
| `400` | `unsupportedcompmodel` | SALARY/HYBRID aren't billable in pilot (PERCENTAGE + SHIFT_RENT only) |

---

## 4. Receipts & the complaint channel (the anti-fraud loop) 🔒

This is the killer feature. It catches *"the doctor said 500, the receptionist recorded 400."*

**How it works:** recording a payment emits a receipt to the patient over a **system-controlled
channel**, containing **official price → discount → paid**. If the number is wrong, the patient taps
one button and the complaint goes **directly and only to the OWNER**.

### Public — no auth. The unguessable token IS the credential.
```
GET  /api/ex/public/receipts/{token}                → the digital receipt
POST /api/ex/public/receipts/{token}/complaints     → "المبلغ غير صحيح"
```
```jsonc
// GET → 200
{ "receiptNo": 1042, "version": 1, "clinicName": "Nile Clinic",
  "amount": 400.00,
  "linesJson": "{\"lines\":[{\"service\":\"كشف\",\"price\":400,\"discount\":0,\"net\":400}],\"paid\":400}",
  "deliveredAt": null,           // empty until a provider confirms delivery
  "superseded": false }   // true ⇒ a corrected version exists; show "this receipt was updated"

// POST complaint body
{ "claimedAmount": 500.00, "note": "دفعت ٥٠٠" }
```

### Owner-only — the receptionist must NEVER see these
```
GET  /clinics/{id}/complaints?status=OPEN     // status optional: OPEN | RESOLVED_ADJUSTED | DISMISSED
POST /clinics/{id}/complaints/{complaintId}/resolve
```
```jsonc
// GET → 200  (array; newest first)
[{
  "id": 4,                          // ← the complaint id (NOT "complaintId")
  "receiptId": 55,
  "receiptNo": 1042,
  "recordedAmount": 400.00,         // what the receptionist recorded
  "claimedAmount": 500.00,          // what the patient says they paid
  "note": "دفعت ٥٠٠",
  "status": "OPEN",                 // OPEN | RESOLVED_ADJUSTED | DISMISSED
  "resolutionTransactionId": null   // set once resolved by ADJUST
}]
```
The owner's screen is `recordedAmount` vs `claimedAmount`, side by side — that difference *is* the
suspected skim.
```jsonc
// POST resolve  → returns the updated ComplaintDto (same shape as above)
{ "action": "ADJUST", "adjustedAmount": 500.00, "reason": "patient was right" }
// or
{ "action": "DISMISS", "reason": "receipt matches the drawer" }
```
`ADJUST` reverses the payment, re-posts it as an **OWNER_OVERRIDE** (reason mandatory, FR-47), and
**re-sends a corrected receipt**. Both actions are audit-logged.

> **FE rule:** complaints live in the **owner's** app only. A receptionist calling these gets `403`.
> Do not surface complaint counts anywhere a receptionist can see them.

---

## 5. Settlement — "مين له عند مين"

### `GET /doctors/{memberId}/settlement?from=2026-07-01&to=2026-07-31`
Owner may read **any** doctor's. A **doctor may read only his own** (`403` otherwise) — he never sees
clinic totals or another doctor's money.

```jsonc
{
  "doctorMemberId": 3, "doctorName": "Dr. Sara",
  "from": "2026-07-01", "to": "2026-07-31",
  "net": -2500.00,                       // the SIGN is the direction
  "direction": "CLINIC_OWES_DOCTOR",     // or DOCTOR_OWES_CLINIC | SETTLED
  "amountOwed": 2500.00,                 // always positive — display this
  "byKind": [
    { "kind": "VISIT_PAYMENT", "total": -3000.00 },
    { "kind": "SHIFT_RENT_ACCRUAL", "total": 500.00 }
  ],
  "entries": [                            // ← the DISPUTE PACK (FR-46)
    { "entryId": 900, "transactionId": 310, "kind": "VISIT_PAYMENT",
      "amount": -240.00, "memo": "doctor share", "at": "…", "bookingId": 501 }
  ]
}
```

**A doctor with no earnings yet returns `200`, not an error.** Before his first payment he has no ledger
account, so you get a zeroed report — `net: 0`, `direction: "SETTLED"`, `byKind: []`, `entries: []`.
Render "لا يوجد مستحقات"; **do not treat it as a failure**.

**Render `direction` + `amountOwed`, never the raw sign.**
- `CLINIC_OWES_DOCTOR` → "ليك عند العيادة ٢٬٥٠٠"
- `DOCTOR_OWES_CLINIC` → "العيادة ليها عندك ٦٠٠"

This is **bidirectional by design** (FR-53): a renting doctor whose collections the clinic held ends up
*owed* money; one who collected himself *owes* rent. The same endpoint covers both.

`entries[]` **is** the dispute pack — every visit, payment, deduction, reversal and override behind the
number, each linked to its `bookingId`. Build the "explain this number" drill-down straight from it.

### `POST /doctors/{memberId}/settlement/payout` — owner hands over the money
```jsonc
{ "amount": 2500.00,
  "fromDrawer": true,           // required. Cash from the drawer: the day close expects less in it
  "note": "July settlement" }
```
Posts `DOCTOR_PAYABLE +2500 | CLINIC_CASH −2500` (`CLINIC_BANK` when `fromDrawer` is false) and returns the refreshed settlement.

---

## 6. Owner dashboard (F1: FR-22, FR-51)

### `GET /clinics/{clinicId}/dashboard?from=2026-07-01&to=2026-07-14`
**Owner only** — `403` for DOCTOR/RECEPTIONIST. This is the clinic P&L layer, strictly more sensitive
than a single doctor's own settlement (§5); it's one call for the whole owner home screen.

```jsonc
{
  "from": "2026-07-14", "to": "2026-07-14",
  "clinicRevenue": 160.00,          // the clinic's OWN earned share for the period (−CLINIC_REVENUE movement)
  "visits": 1, "noShows": 0,
  "noShowRate": 0.0000,             // noShows / (visits + noShows), 0 if nothing happened yet
  "byDoctor": [
    { "doctorMemberId": 5, "doctorName": "Dr Ahmed",
      "days": [                     // dense — one entry per day in [from, to], zero-filled
        { "date": "2026-07-14", "visits": 1, "gross": 400.00, "clinicShare": 160.00 }
      ] }
  ],
  "rentsDue": [                     // SHIFT_RENT doctors only — STANDING balance, NOT period-filtered
    { "doctorMemberId": 8, "doctorName": "Dr Sara", "balance": 500.00 }  // + doctor owes clinic, − clinic owes doctor
  ],
  "collectionByMethod": [ { "method": "CASH", "total": 400.00 } ],
  "dayCloseDiscrepancies": [ { "date": "2026-07-13", "expectedCash": 5500.00, "countedCash": 5400.00, "discrepancy": -100.00 } ],
  "overrideCount": 0,               // OWNER_OVERRIDE transactions in the period — count only, no dollar total
  "pendingComplaints": 3,           // OPEN complaints RIGHT NOW — not period-filtered, they need action today
  "complaintsByReceptionist": [ { "userProfileId": 12, "fullName": "Mona", "complaintCount": 2 } ]
}
```

**Read carefully — three different anchoring rules in one payload:**
- Everything **visit-shaped** (`visits`, `noShows`, `byDoctor`, `collectionByMethod`,
  `complaintsByReceptionist`) is bucketed by the **visit's shift date** — i.e. `[from, to]` are
  clinic-local calendar days, same as `day-close`.
- `clinicRevenue` and `overrideCount` are clinic-wide **ledger** totals for the period (same
  Cairo-day-boundary rule as §8 below).
- **`rentsDue` and `pendingComplaints` ignore `from`/`to` entirely.** They're "what's true right now,"
  not period totals — a rent balance and an open complaint both need action regardless of when they
  originated. Don't put a date-range empty-state on these two.

**`byDoctor` is a daily trend, not a single total** — a doctor with literally zero activity all period
is simply **absent** from the array (not a zero row), but a doctor who worked even one day gets a full
zero-filled `days[]` across the whole range, so you can plot a line chart with no gaps.

**`collectionByMethod` stands in for FR-51's "prepaid vs. desk cash."** Prepayment (the public booking
link, FR-32–39) isn't built yet — see §10 — so this shows the CASH/INSTAPAY/WALLET/CARD_POS mix
instead, which is the real, available "how is money coming in" answer today. When prepay ships, expect
a `prepaid` figure to be added alongside this, not a reshape.

`from > to` → `400 invalidrange`.

---

## 7. End of day (FR-20)

### `GET /day-close/preview?date=2026-07-13` — **S-07: see the discrepancy BEFORE closing**
Owner/Receptionist. **Writes nothing** — no rent accrues, no shift closes, no row is created. Safe to
call as often as you like. Compute `discrepancy = countedCash − expectedCash` live as she types.
```jsonc
// 200
{ "date": "2026-07-13",
  "expectedCash": 5500.00,      // the day's CLINIC_CASH movement: no transfers, wallet or card payments
  "alreadyClosed": false,       // true ⇒ POST would 400 alreadyclosed; show the closed state instead
  "shiftsToClose": 2,
  "pendingRentAccruals": 1 }    // renting doctors whose rent will be accrued on close
```
`expectedCash` is computed by the **same code path** as the close, so the previewed figure is the one
you'll get. (Rent accrual touches `DOCTOR_PAYABLE`/`RENT_INCOME`, never `CLINIC_CASH` — so closing
cannot move the number you previewed.)

### `POST /day-close`
Owner/Receptionist. **Does three things:** accrues shift rent for renting doctors who worked that day,
reconciles the drawer, and closes the day's shifts.
```jsonc
// request
{ "date": "2026-07-13", "countedCash": 5400.00, "note": "…" }

// 201
{ "id": 12, "date": "2026-07-13",
  "expectedCash": 5500.00,      // the day's CLINIC_CASH movement: no transfers, wallet or card payments
  "countedCash": 5400.00,
  "discrepancy": -100.00,       // counted − expected. Negative = short. FLAG THIS to the owner.
  "shiftsClosed": 2, "rentAccruals": 1 }
```
`GET /day-close?date=…` returns it (`404` if not closed yet). **A day closes once** — a second attempt
gives `400 alreadyclosed` (this is what stops rent being accrued twice).

---

## 8. Roles

| | Owner | Receptionist | Doctor |
|---|:--:|:--:|:--:|
| View bill · add/remove lines · take payment · edit/void payment | ✅ | ✅ | ❌ |
| Day-close | ✅ | ✅ | ❌ |
| **Complaints (list/resolve)** | ✅ | **❌ never** | ❌ |
| Settlement — own | ✅ | ❌ | ✅ |
| Settlement — any doctor · payout | ✅ | ❌ | ❌ |
| **Owner dashboard** | ✅ | ❌ | ❌ |

---

## 9. Timezone — render everything in **Africa/Cairo** ⚠️

The server buckets money by the **clinic's** day (`Africa/Cairo`), but stores timestamps as **UTC
instants**. If the FE renders those instants in device-local or UTC time, the UI will contradict the
server:

> A payment at **01:00 Cairo on 14 Jul** is stored as `2026-07-13T22:00Z`.
> Rendered in UTC it reads **13 Jul** — but the server counts it in the **14 Jul** day-close.
> The dispute pack would visibly disagree with the totals it's supposed to explain.

**Rules:**
- Format **every** `Instant` (`entries[].at`, `deliveredAt`, …) in **`Africa/Cairo`** — not UTC, not the
  device's zone. A receptionist's phone set to another timezone must still see the clinic's day.
- Compute **"today"** (for day-close, the shift calendar, default date pickers) in **`Africa/Cairo`**.
- `LocalDate` fields (`date`, `from`, `to`, `effectiveFrom`, …) are plain `YYYY-MM-DD` **clinic-local
  dates** — send and read them as-is, never via a UTC conversion.

---

## 10. Offline

`POST /payments` and `POST /lines` take a **`clientId`** UUID you generate on the device. Replaying the
same `clientId` returns the original record — a payment sent twice because the network flapped will
**not** post to the ledger twice.

---

## 11. Known limits in this phase (be honest in the UI)

- **No SMS/WhatsApp transport is wired yet.** The aggregator hasn't been picked. Receipts, receipt rows,
  message rows and metering are all created correctly and the message is **QUEUED** — but nothing
  physically leaves the building yet. When the aggregator lands it's a drop-in, and the queued messages
  can be replayed. **The invariant (receptionist cannot skip a receipt) is already enforced.**
- **Prepayments / refunds / no-show forfeits** — the ledger kinds exist, the flows come with the public
  booking link (fast-follow). The owner dashboard's `collectionByMethod` (§6) is the pilot stand-in for
  "prepaid vs. desk cash" until then.
- **SALARY / HYBRID** compensation → `400 unsupportedcompmodel`. Pilot is PERCENTAGE + SHIFT_RENT.
- **PDF export** of the settlement report / dispute pack isn't generated server-side — the JSON above
  has everything needed to render and share it from the client.
