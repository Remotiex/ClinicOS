# FE Integration Guide — Booking & Live Queue (Phase 2)

The operational core: the receptionist desk. Companion to `fe-integration-guide.md` (signup, auth,
clinic setup) — read that first for auth and how to get `clinicId`.

Everything here lives under `/api/ex/clinics/{clinicId}/…`, requires a **JWT** (`Authorization: Bearer …`),
and is **tenant-scoped**: the caller must be an ACTIVE member of that clinic, or you get `403`.

---

## 1. The mental model (read this before coding)

Four ideas drive every screen. Get them right and the rest falls out.

### 1.1 Template → Instance → Booking
- A **`ShiftTemplate`** is a *recurring rule*: "Dr. Sara, every Tuesday 11:00–14:00, capacity 20."
- A **`ShiftInstance`** is a *dated occurrence* of that rule: "Dr. Sara, **Tue 15 Jul 2026**, 11:00–14:00, cap 20."
- **Bookings attach to instances, never to templates** — the instance is what holds capacity and the queue counter.

Instances are created **on demand**: the first time anyone asks for a day/week, the server materializes
it. So **`GET /shift-instances` before you book** — that call is what brings the day into existence.
It's idempotent; calling it repeatedly is free.

### 1.2 Number ≠ Position  ⚠️ the one that trips people up
- **`queueNumber`** — the patient's نمرة. Assigned **once**, **never changes**. It's what the patient is told.
- **`queuePosition`** — the *serving order*. **Mutable.** Skip/return reorder this, not the number.

**Render the queue in the order the server returns it. Do NOT re-sort it client-side.**
The serving order is *state-aware* — someone who has checked in outranks someone who hasn't arrived,
even if their number is higher. A single numeric sort cannot express that (and it's exactly what
`ARRIVAL_ORDER` means). `queuePosition` is the tiebreaker *within* the waiting group, not a global key.

### 1.3 The clinical flow never waits for money
`IN_ROOM → SERVED` is triggered by **"next" alone**. `SERVED` means *"the patient left the room; the
doctor already has the next one."* Payment happens afterwards at the desk, in parallel — at
`SERVED → DONE`.

So: **never gate the "next" button on payment.** A patient who walks out without paying is still
`DONE` (with a balance due — that lands in the financials phase).

### 1.4 Every change is audited
Every state change writes a `BookingEvent` (actor, from → to, reason, timestamp). You don't call
anything extra — it's automatic. It's why there are explicit action endpoints instead of a generic
"PATCH state".

---

## 2. The state machine

The server enforces this. Illegal moves → `400 illegaltransition`. Use it to decide **which buttons to show**.

```
CONFIRMED ──check-in──▶ CHECKED_IN ──call──▶ IN_ROOM ──serve──▶ SERVED ──done──▶ DONE
    │                        │
    │                        └── skip / return  (stays CHECKED_IN, only position moves)
    ├── cancel  ──▶ CANCELLED_PATIENT | CANCELLED_CLINIC
    └── no-show ──▶ NO_SHOW
```

| Current state | Buttons to show |
|---|---|
| `CONFIRMED` | Check in · Cancel · No-show |
| `CHECKED_IN` (`isSkipped=false`) | Call in · Skip · Cancel* |
| `CHECKED_IN` (`isSkipped=true`) | **Return** · Call in |
| `IN_ROOM` | Serve (= "next") |
| `SERVED` | Done (checkout) |
| `DONE` / `NO_SHOW` / `CANCELLED_*` / `REJECTED` / `EXPIRED` | *(terminal — no actions)* |

\* Cancel is only legal from `CONFIRMED` per the spec's state machine. Hide it once checked in.

Booking-link states (`PENDING_PAYMENT`, `PENDING_APPROVAL`, `REJECTED`, `EXPIRED`) exist in the enum
but belong to the **public booking link** (fast-follow) — you won't produce them yet.

---

## 3. Endpoints

### 3.1 Patients — the phone is the account, the people are profiles

**FR-41 family profiles:** one phone can hold several patients (a mother books for her kids —
pediatrics is a day-one segment). History and no-shows are **per profile**, not per phone.

#### `GET /patients?phone=01001234567`
Desk step 1. Any active member.
```jsonc
// 200 — existing patient
{
  "accountId": 12, "phone": "201001234567", "isBlocked": false, "blockReason": null,
  "profiles": [
    { "profileId": 30, "fullName": "منى حسن", "birthYear": 1990, "gender": "F",
      "fileNumber": "1204", "clientId": null },
    { "profileId": 31, "fullName": "يوسف حسن", "birthYear": 2019, "gender": "M",
      "fileNumber": null, "clientId": null }
  ]
}
// 404 — no such patient in this clinic ⇒ show quick-create
```
Send the phone in **any** Egyptian format (`01001234567`, `+2010…`, `002010…`) — the server normalizes.

#### `POST /patients` → `201`
Quick-create. OWNER/RECEPTIONIST. The **account is found-or-created**, then the profile is added — so
adding a second child is just another POST with the **same phone, different name**.
```jsonc
{ "phone": "01001234567", "fullName": "يوسف حسن", "birthYear": 2019, "gender": "M",
  "fileNumber": "1205",        // optional: the clinic's own file/registry number (رقم الملف)
  "clientId": "3f2b…-uuid" }   // optional, see §5 offline
```
Returns the **whole family** (same shape as the GET), so you can immediately render the "لمين الحجز؟" picker.

#### `GET /patients/search?q=منى&limit=25`  — **S-05 search by name or phone**
Any active member. Clinic-scoped. `q` matches an account's **own phone**, OR **any profile on that
account by name** (partial, case-insensitive). Default/max 25 **accounts**. A hit returns the **whole
family nested underneath the account** — not just the profile that matched — same as the exact-phone
lookup. Each profile already carries the **no-show badge** counts, so the results render in **one call**.

> 🔴 **BREAKING (2026-07-15):** this used to return a flat list of one row per matching **profile**.
> It now returns accounts with `profiles[]` nested. If you searched "يوسف" you used to get one row; now
> you get his account with **both** him and his mother inside `profiles[]`.

```jsonc
// 200
[{
  "accountId": 12, "phone": "201001234567", "isBlocked": false,
  "profiles": [
    { "profileId": 30, "fullName": "منى حسن", "birthYear": 1990, "gender": "F", "fileNumber": "1204",
      "completedVisits": 4, "noShowCount": 0, "totalBookings": 4, "lastVisitDate": "2026-07-01" },
    { "profileId": 31, "fullName": "يوسف حسن", "birthYear": 2019, "gender": "M", "fileNumber": "1205",
      "completedVisits": 2,        // DONE visits
      "noShowCount": 3,            // FR-26 → render the badge: "٣ غياب"
      "totalBookings": 5,          // → "no-showed 3 of last 5"
      "lastVisitDate": "2026-06-30" }
  ]
}]
```
> **`completedVisits == 0` on a profile means it has never completed a visit** ⇒ it's a **first visit**
> ⇒ the file-opening fee (فتح ملف) applies (FR-64). Prior no-shows/cancellations do **not** count as a
> completed visit. Use this to prompt the receptionist. Check per-profile — a first-time kid can be on
> the same account as a returning mother.

#### `GET /patients/list?page=0&size=20&sort=phone,asc` — **browse all patients, paginated**
Any active member. Clinic-scoped. For a plain "all patients" screen with **no query typed yet** —
`search` requires a `q` and caps at 25; this pages through every **account** (family), same nested
shape as `search`. Default sort `phone` asc, default page size 20.
```jsonc
// 200
{
  "content": [
    { "accountId": 12, "phone": "201001234567", "isBlocked": false,
      "profiles": [
        { "profileId": 30, "fullName": "منى حسن", "birthYear": 1990, "gender": "F", "fileNumber": "1204",
          "completedVisits": 4, "noShowCount": 0, "totalBookings": 4, "lastVisitDate": "2026-07-01" },
        { "profileId": 31, "fullName": "يوسف حسن", "birthYear": 2019, "gender": "M", "fileNumber": "1205",
          "completedVisits": 2, "noShowCount": 3, "totalBookings": 5, "lastVisitDate": "2026-06-30" }
      ] }
  ],
  "totalElements": 30, "totalPages": 2, "number": 0, "size": 20, "numberOfElements": 20,
  "first": true, "last": false
}
```
`totalElements`/pagination count **accounts**, not profiles — a family of 3 is one page slot, not three.

#### `GET /patients/profiles/{profileId}` — **the patient record** (FR-40)
Any active member. Identity + **visit history** + counts, **per profile** (not per phone).
```jsonc
// 200
{
  "profileId": 31, "fullName": "يوسف حسن", "birthYear": 2019, "gender": "M", "fileNumber": "1205",
  "accountId": 12, "phone": "201001234567", "isBlocked": false, "blockReason": null,
  "completedVisits": 2, "noShowCount": 3, "totalBookings": 5, "lastVisitDate": "2026-06-30",
  "visits": [                                  // newest first
    { "bookingId": 501, "date": "2026-06-30", "doctorName": "Dr. Sara",
      "visitTypeName": "كشف", "visitTypeServiceId": 14,
      "state": "DONE", "queueNumber": 3 }
  ]
}
```
This is a **thin record**, not an EMR. It exists to power three things:
1. **Follow-up pricing** — find the patient's last `DONE` كشف to book an استشارة against it (see `parentBookingId` in §3.3).
2. **First-visit fee detection** — `completedVisits == 0`.
3. **The no-show badge** — trust signal at the desk.

#### `PUT` / `DELETE /patients/accounts/{accountId}/block` → `204` — **block or unblock a phone number** (FR-39)
Owner and receptionist. `PUT` needs `{ "reason": "…" }`. It applies to everyone on the number, stops new
bookings only, and is written to the audit log.

#### `PUT /patients/profiles/{profileId}` → `200` — **edit a patient's own fields** *(new 2026-07-15)*
OWNER/RECEPTIONIST. Edits `fullName`/`birthYear`/`gender`/`fileNumber` **on that one profile**. Does
**not** move the profile to a different phone/account — there is no "merge families" operation.
`fullName` is required (same as create); the others are nullable — send `null` to clear one.
```jsonc
{ "fullName": "يوسف حسن", "birthYear": 2020, "gender": "M", "fileNumber": "1205" }
```
Returns the updated `PatientRecordDtoEx` (same shape as the `GET` above) — replace your cached record
with the response, no need to re-fetch. `404` if `profileId` isn't in this clinic.

---

### 3.2 Shift instances — the day & week calendars

#### `GET /shift-instances?date=2026-07-15`  ·  `GET /shift-instances?from=2026-07-12&to=2026-07-18`
Any active member. **Materializes** the dates on demand. No params → today (the **clinic's** today).

> ⚠️ **Compute "today" in `Africa/Cairo`, not the device's timezone.** At 01:00 Cairo a phone set to UTC
> would compute "today" as *yesterday* and show the wrong shifts. Dates on the wire are plain
> `YYYY-MM-DD` clinic-local dates — never derive them via a UTC conversion.

> 🔴 **BREAKING (2026-07-14):** `issued` was **renamed to `booked`**, and `bookingMode` + `slotMinutes`
> were added. Update your model.

```jsonc
[{
  "id": 88, "templateId": 5,
  "doctorMemberId": 3, "doctorName": "Dr. Sara",
  "date": "2026-07-15", "startTime": "11:00", "endTime": "14:00",
  "capacity": 20, "status": "SCHEDULED",
  "bookingMode": "NUMBER",   // ← NUMBER | SLOTS. BRANCH YOUR UI ON THIS. See §3.5
  "nextQueueNumber": 6,      // NUMBER only — the نمرة the next booking gets. Ignore for SLOTS.
                             //   a ticket number, NOT a seat count: it MAY EXCEED capacity.
                             //   never test fullness with it — see the box below §3.4
  "booked": 5,               // SEATS taken (was called "issued"). Goes DOWN when someone cancels.
  "remaining": 15,           // capacity - booked. ← the ONLY field that answers "can I book?"
                             //   goes UP on cancellation; can go NEGATIVE via overbook
  "slotMinutes": null        // SLOTS only: minutes per appointment. Null for NUMBER.
}]
```
`status`: `SCHEDULED | OPEN | CLOSED | CANCELLED`. Booking into `CLOSED`/`CANCELLED` → `400 shiftnotopen`.

#### `GET /shift-instances/{id}` — one shift.
#### `GET /shift-instances/{id}/queue` — **the queue screen** (see §3.4).

---

### 3.3 Create a booking

#### `POST /bookings` → `201`
OWNER/RECEPTIONIST. The server assigns the queue number **atomically** — never send one.
```jsonc
{
  "shiftInstanceId": 88,
  "profileId": 31,               // WHO (the person, not the phone)
  "visitTypeServiceId": 14,      // optional: كشف / استشارة / procedure, from the price list
  "parentBookingId": 501,        // optional: FR-04 — for an استشارة, the كشف it follows from
  "source": "RECEPTIONIST",      // optional: RECEPTIONIST | LINK | WALK_IN | WAITLIST
  "isOverbook": false,           // optional: true bypasses capacity (FR-08, logged)
  "allowDuplicate": false,       // optional: see the duplicate flow below
  "clientId": "9c1a…-uuid"       // optional: offline idempotency
}
```
Returns a `BookingDto` (§3.4) in state `CONFIRMED` with its `queueNumber`.

**Booking an استشارة (follow-up):** get the patient's last `DONE` كشف from
`GET /patients/profiles/{id}` → `visits[]`, and pass its `bookingId` as **`parentBookingId`**. The server
validates it belongs to the **same patient** (`400 parentprofilemismatch` otherwise). This link is what
the follow-up window/price is computed from: inside `followupWindowDays` of a completed كشف the visit is billed
at the service's `followupPrice`, otherwise at its normal `price`.

**Two errors you MUST handle:**

| Response | Meaning | What the FE should do |
|---|---|---|
| **`409 Conflict`** | **Shift is full** — someone took the last number | Offer the **waitlist** (fast-follow) or another shift. *Do not retry blindly.* |
| **`400` `duplicatebooking`** | This **profile already has a live booking in this shift** (FR-09) | Show "already booked — book anyway?" → re-POST with `"allowDuplicate": true` |

Other: `400 patientblocked` (the phone number is blocked in this clinic), `400 invalidprofile` / `invalidservice` (not in this clinic), `400 shiftnotopen`.

> **Why 409 can happen even when `remaining` looked > 0:** capacity is enforced by a single atomic
> `UPDATE` at the moment of booking. Two receptionists racing for the last slot → exactly one wins, the
> other gets `409`. Your `remaining` may just be a few seconds stale. This is correct and by design.

---

### 3.4 The live queue

#### `GET /shift-instances/{id}/queue`
Any active member. Returns bookings **already sorted by `queuePosition`** — render in that order.
```jsonc
[{
  "bookingId": 501, "shiftInstanceId": 88,
  "state": "CHECKED_IN",
  "queueNumber": 3,        // the نمرة — never changes
  "queuePosition": 1,      // serving order — MUTABLE (sort by this!)
  "isSkipped": false,
  "isOverbook": false,
  "source": "RECEPTIONIST",
  "cancellationReason": null,
  "profileId": 31, "patientName": "يوسف حسن", "patientPhone": "201001234567",
  "visitTypeServiceId": 14, "visitTypeName": "كشف",
  "parentBookingId": null,   // set when this is an استشارة following a كشف
  "clientId": null,
  "totalDue": 400.00,        // the visit's bill — filled HERE only; null from every other endpoint
  "totalPaid": 0.00
}]
```

#### Queue actions — all `POST`, all return the updated `BookingDto`

| Action | Endpoint | Transition | Who |
|---|---|---|---|
| Check in | `/bookings/{id}/check-in` | `CONFIRMED → CHECKED_IN` | Owner, Receptionist |
| Call in ("التالي") | `/bookings/{id}/call` | `CHECKED_IN → IN_ROOM` | Owner, Receptionist, **Doctor** |
| Serve (patient out) | `/bookings/{id}/serve` | `IN_ROOM → SERVED` | Owner, Receptionist, **Doctor** |
| Done (checkout) | `/bookings/{id}/done` | `SERVED → DONE` | Owner, Receptionist |
| Skip | `/bookings/{id}/skip` | stays `CHECKED_IN` | Owner, Receptionist |
| Return | `/bookings/{id}/return` | stays `CHECKED_IN` | Owner, Receptionist |
| No-show | `/bookings/{id}/no-show` | `CONFIRMED → NO_SHOW` | Owner, Receptionist |
| Cancel | `/bookings/{id}/cancel` | `CONFIRMED → CANCELLED_*` | Owner, Receptionist |

The **doctor can advance the queue from their own phone** (FR-13) — that's why `call`/`serve` allow DOCTOR.

**Cancel** takes a body; the distinction matters because a clinic-side cancellation always entitles the
patient to a full refund/credit:
```jsonc
{ "byPatient": true, "reason": "patient called to cancel" }   // → CANCELLED_PATIENT
{ "byPatient": false, "reason": "doctor cancelled shift" }    // → CANCELLED_CLINIC
```

#### Skip / return semantics (FR-16)
- **Skip** — patient stepped out. State stays `CHECKED_IN`, `isSkipped=true`, `queuePosition` → **back of the queue**. **The number is untouched.**
- **Return** — they're back. `isSkipped=false`, `queuePosition` → **ahead of everyone still waiting** ("لما يرجع يدخل على طول").

Render skipped patients distinctly (greyed / a "رجع" button) — they're still in the shift, just parked.

---

### 3.5 Booking modes & queue policy — **two settings that change the whole desk UI**

Two independent knobs. Read both before building the queue or booking screens.

| Setting | Where | Values | What it changes |
|---|---|---|---|
| **`bookingMode`** | per **shift** (from its template) — on `ShiftInstanceDto` | `NUMBER` · `SLOTS` | *What the patient gets:* a **نمرة** or an **appointment time** |
| **`queuePolicy`** | per **clinic** — on clinic settings | `STRICT_NUMBER` · `ARRIVAL_ORDER` | *Who gets seen first* once people arrive |

---

#### `bookingMode: NUMBER` — the نمرة (default)
The server assigns the next sequential number. **Never send `slotIndex`** (→ `400 slotnotsupported`).
Overbooking is allowed (`isOverbook: true`), which is why `remaining` can go negative.

> 🔴 **CHANGED (2026-07-14) — the number is spent, but the seat is not.**
> Previously a cancellation permanently burnt its seat: a cap-20 shift with one cancellation held 19
> patients and could **never** take a 20th again. That was a bug — it is fixed.
>
> Now a cancellation or no-show **hands the seat back**. The cancelled patient's نمرة, however, is *not*
> recycled — numbers come off a one-way counter, so nobody ever inherits ticket ٧ and the next caller
> gets a fresh number. Two things follow, and both will bite a UI that assumes the old behaviour:
>
> 1. **`booked` can go DOWN and `remaining` can go UP** with nothing deleted. Don't treat them as
>    monotonic, don't cache them across a cancellation, and don't recompute them client-side from a
>    booking list — re-read the shift.
> 2. **`nextQueueNumber` can be LARGER than `capacity`** on a shift that still has free seats. A cap-20
>    shift with 3 cancellations legitimately issues نمرة ٢١، ٢٢، ٢٣. If you gate the Book button on
>    `nextQueueNumber > capacity`, you will wrongly show "full" on a shift with room. **Gate on
>    `remaining > 0`.** That is the only field that answers "can I book?".

#### `bookingMode: SLOTS` — a fixed appointment time (FR-03)
The patient **picks a time**. Slots are derived from the shift itself — **window ÷ capacity** — so
"11:00–14:00, capacity 20" = twenty **9-minute** slots. There is no separate slot-duration setting; to
change slot length, change the shift's capacity or hours.

**`GET /shift-instances/{id}/slots`** — any active member. `400 notslotted` on a NUMBER shift.
```jsonc
// 200
[
  { "slotIndex": 1, "startTime": "11:00", "endTime": "11:09",
    "taken": false, "bookingId": null, "patientName": null },
  { "slotIndex": 2, "startTime": "11:09", "endTime": "11:18",
    "taken": true,  "bookingId": 512,  "patientName": "منى حسن" }
]
```
Then book with the chosen index:
```jsonc
POST /bookings  { "shiftInstanceId": 88, "profileId": 31, "slotIndex": 2, ... }
```
The chosen `slotIndex` comes back as the booking's **`queueNumber`** — same field, different meaning.
Render it as the **time** (`slotMinutes` lets you compute it, or just re-read `/slots`).

**Rules that differ from NUMBER mode:**
- `slotIndex` is **required** (→ `400 slotrequired` if missing) and must be `1..capacity` (→ `400 invalidslot`).
- **Overbooking is impossible** (→ `400 overbooknotsupportedforslots`) — a slot holds exactly one patient.
- **Two receptionists racing for 11:09 → exactly one wins**; the loser gets **`409`**. Re-fetch `/slots`
  and let them pick again. (Guaranteed by a DB unique index, not by hope.)
- **Cancelling RELEASES the slot** (FR-24 "frees the number") — the time becomes `taken: false` and is
  re-bookable. ⚠️ **The cancelled booking's `queueNumber` becomes `null`** — don't assume it's non-null on
  a cancelled slot booking. (The released slot is preserved in the audit trail.)

---

#### `queuePolicy: STRICT_NUMBER` (default)
Serve strictly by نمرة. Arriving early buys nothing — number 3 is seen before number 12 regardless of
who walked in first.

#### `queuePolicy: ARRIVAL_ORDER` (FR-12)
Serve by **who actually turned up**. Check-in appends the patient to the back of the line, so number 12
arriving before number 3 **is seen first**. The **نمرة never changes** — only the serving order does.

> **This is why you must not re-sort the queue.** The server returns true serving order:
> **in the room → waiting (by position) → not yet arrived (by number) → closed.**
> Sorting client-side by `queuePosition` or `queueNumber` will silently break `ARRIVAL_ORDER`, because a
> checked-in patient must outrank a not-yet-arrived one *whatever* their numbers are.

**Nothing else changes:** skip/return, check-in/call/serve/done all behave identically under both
policies. The policy only decides the position a patient gets **at check-in**.

---

## 4. The desk flow (the ≤15s booking, FR-05)

```
1. GET  /shift-instances?date=today          → pick shiftInstanceId   (also materializes the day)
2. GET  /patients?phone=01001234567
      ├─ 200 → show family profiles → user picks one   → profileId
      └─ 404 → POST /patients {phone, fullName}        → profileId  (quick-create)
3. POST /bookings {shiftInstanceId, profileId, visitTypeServiceId}
      ├─ 201 → show the number: "نمرتك ٣"
      ├─ 409 → shift full → offer another shift / waitlist
      └─ 400 duplicatebooking → "already booked, book anyway?" → retry allowDuplicate:true
4. GET  /shift-instances/{id}/queue          → the live queue screen
```

Day-of, the queue screen drives everything:
`check-in` on arrival → doctor taps `call` → doctor taps `serve` (queue advances immediately) →
desk takes payment → `done`.

### The S-05 search flow (patient has no phone to hand / walk-in)
```
1. GET /patients/search?q=منى          → rows with no-show badge + completedVisits
2. Tap a row → GET /patients/profiles/{profileId}   → full visit history
3. "احجز" → POST /bookings {shiftInstanceId, profileId, visitTypeServiceId}
      └─ booking an استشارة? pass parentBookingId = the last DONE كشف from visits[]
```
Two prompts the receptionist needs, both derivable from step 1 without extra calls:
- `noShowCount` / `totalBookings` → the **no-show badge** ("غاب ٣ من آخر ٥").
- `completedVisits == 0` → **first visit** ⇒ add the file-opening fee (فتح ملف) line manually (pilot).

---

## 5. Offline & idempotency (NFR-02)

Mobile data drops constantly. Both **`POST /patients`** and **`POST /bookings`** accept a **`clientId`**
(a UUID **you generate on the device**).

- Generate it **once**, when the user hits the button — **not** on retry.
- Queue the request in your outbox; replay it until it succeeds.
- **Replaying the same `clientId` returns the original record instead of creating a second one.** That's
  the whole point: a booking sent twice because the network flapped will not produce two numbers.

Persist `clientId` with the queued mutation so a retry after an app restart still de-dupes.

---

## 6. Roles quick reference

| | Owner | Receptionist | Doctor |
|---|:--:|:--:|:--:|
| Look up / **search** patients · **browse patient list** · **view patient record** · view shifts · view queue | ✅ | ✅ | ✅ |
| Create patient profile · **edit patient profile** · Book · Check-in · Skip/Return · Cancel · No-show · Done | ✅ | ✅ | ❌ |
| Call in · Serve (advance the queue) | ✅ | ✅ | ✅ |

Wrong role → `403`. Read the caller's role per clinic from `GET /api/ex/me` → `memberships[].role`.

---

## 7. Errors cheat-sheet

> ⚠️ **The error key does NOT arrive in a field called `errorKey`.** It arrives in **`message`**, as
> `"error.<key>"` (e.g. `"error.duplicatebooking"`); the human message is in `title`. Status errors
> (403/404/409) have no key — read `detail`. Full envelope: **[`api-field-reference.md`](./api-field-reference.md) §2**.

| Status | key (in `message` as `error.<key>`) | Handle by |
|---|---|---|
| `409` | Shift full | Offer waitlist / another shift |
| `400` | `duplicatebooking` | Confirm → retry with `allowDuplicate: true` |
| `400` | `illegaltransition` | Bug in your button logic — re-read state from the queue |
| `400` | `shiftnotopen` | Shift is CLOSED/CANCELLED |
| `409` | *(slot taken)* | Someone just took that slot — re-fetch `/slots` and pick again |
| `400` | `slotrequired` | SLOTS shift but no `slotIndex` sent |
| `400` | `slotnotsupported` | NUMBER shift but a `slotIndex` was sent |
| `400` | `invalidslot` | `slotIndex` outside `1..capacity` |
| `400` | `overbooknotsupportedforslots` | Can't overbook a time-slotted shift |
| `400` | `notslotted` | Asked for `/slots` on a NUMBER shift |
| `400` | `shiftnotslottable` | Capacity too high to slot the window (owner must fix the shift) |
| `400` | `invalidprofile` / `invalidservice` | The id isn't in this clinic |
| `400` | `invalidparent` | `parentBookingId` isn't in this clinic |
| `400` | `parentprofilemismatch` | The parent كشف belongs to a **different patient** |
| `400` | `invalidphone` / `phonerequired` | Bad Egyptian mobile (010/011/012/015) |
| `403` | Not a member / insufficient role | Re-check `GET /api/ex/me` |
| `404` | Not found (incl. patient lookup ⇒ quick-create) | — |

---

## 8. Smoke test (curl)

Requires the backend up **with MySQL running**. `$T` = a receptionist/owner JWT, `$C` = clinicId.

```bash
# 1. Materialize + list today's shifts
curl -s -H "Authorization: Bearer $T" \
  "localhost:8889/api/ex/clinics/$C/shift-instances?date=$(date +%F)" | jq

# 2. Look up patient (404 ⇒ create)
curl -s -H "Authorization: Bearer $T" \
  "localhost:8889/api/ex/clinics/$C/patients?phone=01001234567" | jq

# 2b. S-05: search by name, then open the record (P=profileId)
curl -s -H "Authorization: Bearer $T" \
  "localhost:8889/api/ex/clinics/$C/patients/search?q=%D9%8A%D9%88%D8%B3%D9%81" | jq
curl -s -H "Authorization: Bearer $T" \
  "localhost:8889/api/ex/clinics/$C/patients/profiles/$P" | jq

# 2c. browse all patients, paginated (no query typed yet)
curl -s -H "Authorization: Bearer $T" \
  "localhost:8889/api/ex/clinics/$C/patients/list?page=0&size=20" | jq

# 2d. edit a profile's fields
curl -s -X PUT -H "Authorization: Bearer $T" -H 'Content-Type: application/json' \
  -d '{"fullName":"يوسف حسن","birthYear":2020,"gender":"M","fileNumber":"1205"}' \
  "localhost:8889/api/ex/clinics/$C/patients/profiles/$P" | jq

curl -s -X POST -H "Authorization: Bearer $T" -H 'Content-Type: application/json' \
  -d '{"phone":"01001234567","fullName":"يوسف حسن","birthYear":2019}' \
  "localhost:8889/api/ex/clinics/$C/patients" | jq

# 3. Book (SI=shiftInstanceId, P=profileId)
curl -s -X POST -H "Authorization: Bearer $T" -H 'Content-Type: application/json' \
  -d "{\"shiftInstanceId\":$SI,\"profileId\":$P}" \
  "localhost:8889/api/ex/clinics/$C/bookings" | jq   # → queueNumber

# 4. Queue + run the day
curl -s -H "Authorization: Bearer $T" "localhost:8889/api/ex/clinics/$C/shift-instances/$SI/queue" | jq
for a in check-in call serve done; do
  curl -s -X POST -H "Authorization: Bearer $T" \
    "localhost:8889/api/ex/clinics/$C/bookings/$B/$a" | jq -r .state
done   # → CHECKED_IN, IN_ROOM, SERVED, DONE
```

---

## 9. Not in this phase (so you don't wait for it)

- **Payments, ledger, receipts, settlements, day-close** — next milestone. `done` currently just closes
  the visit; the balance-due/receipt behaviour arrives with financials. **Visit `amount`** is therefore
  not yet on the patient record's `visits[]` — it lands with payments.
- **Doctor's free-text note per visit** (FR-40) — not exposed yet.
- **Waitlist** — `409` tells you a shift is full; the waitlist offer/cascade is fast-follow.
- **Public booking link** (`PENDING_PAYMENT` / `PENDING_APPROVAL` states), **substitution prompts**,
  **shift-cancel broadcast** — fast-follow.
- **Auto no-show at shift close** — today `no-show` is a manual action.
