---
name: booking-lifecycle
description: The ClinicOS booking/visit state machine — the 12 BookingState values, their legal transitions, terminal states, and the rules around queueing (atomic queue numbers, skip/return), no-shows, cancellations, substitution, and the booking_events audit trail. Use before writing any code that reads or changes a Booking's state, assigns queue numbers, checks patients in, advances the queue, or handles cancellations/no-shows/waitlist/substitution. Full narrative: docs/clinic-data-model.md §2 and docs/clinic-requirements.md §3.3/3.5.
---

# ClinicOS Booking Lifecycle

A booking **and** its visit are one row (`Booking`) moving through states — there is no
booking→visit handoff. Getting a transition wrong corrupts the queue, the audit trail, or the money
(checkout posts the ledger). `BookingState` enum (exact values):

`PENDING_PAYMENT, PENDING_APPROVAL, CONFIRMED, CHECKED_IN, IN_ROOM, SERVED, DONE, NO_SHOW,
CANCELLED_PATIENT, CANCELLED_CLINIC, REJECTED, EXPIRED`

## Legal transitions
```
PENDING_PAYMENT ─(screenshot uploaded + verified)→ PENDING_APPROVAL
PENDING_PAYMENT ─(expire)→ EXPIRED
PENDING_APPROVAL ─(approve)→ CONFIRMED
PENDING_APPROVAL ─(reject)→ REJECTED
PENDING_APPROVAL ─(expire)→ EXPIRED
CONFIRMED ─(check-in)→ CHECKED_IN
CONFIRMED ─(patient cancels)→ CANCELLED_PATIENT
CONFIRMED ─(clinic/doctor cancels)→ CANCELLED_CLINIC
CONFIRMED ─(shift ends, never checked in)→ NO_SHOW
CHECKED_IN ─(doctor taps "next")→ IN_ROOM      // skip/return stays in CHECKED_IN (position changes)
IN_ROOM ─(taps "next", NEVER blocked by payment)→ SERVED
SERVED ─(checkout recorded, or closed with balance due)→ DONE
```
- **Entry points:** receptionist/auto/waitlist-promotion bookings enter at `CONFIRMED`; public-link
  bookings enter at `PENDING_PAYMENT` (prepay) or `PENDING_APPROVAL` (approval mode) or straight to
  `CONFIRMED` (auto-confirm). Confirmation mode is per-clinic and independent of prepayment.
- **Terminal (no transitions out):** `DONE, NO_SHOW, CANCELLED_PATIENT, CANCELLED_CLINIC, REJECTED,
  EXPIRED`.
- Do not invent transitions not listed here. Guard every state change against the legal set.

## Core rules
1. **Clinical flow never waits for money.** `IN_ROOM → SERVED` is triggered by "next" alone, so the
   doctor can see the next patient while this one pays at the desk. `SERVED → DONE` records payment
   **or** closes with an outstanding balance (posted as a receivable — see `clinic-financials`).
   Shift close **warns** on any `SERVED` visit without checkout. Never gate the queue on payment.
2. **Every transition writes a `BookingEvent`** (`fromState`, `toState`, actor, `actorKind` ∈
   user|patient|system, reason, timestamp). This *is* the booking audit trail — no silent state
   changes. `actorKind=patient` for link actions, `system` for expiry/auto-no-show.
3. **Queue number vs. position.** `queueNumber` is assigned once and **fixed**; `queuePosition` is
   **mutable** (skip/return, arrival-order). Skip/return keeps the booking in `CHECKED_IN` and only
   changes `queuePosition`; a returner gets priority next (per-clinic `QueuePolicy`:
   `STRICT_NUMBER | ARRIVAL_ORDER`).
4. **Atomic queue-number assignment** (race-free across link/receptionist/walk-in) — single native
   UPDATE, never read-then-write:
   ```sql
   UPDATE shift_instance SET next_queue_number = next_queue_number + 1
   WHERE id = :id AND next_queue_number <= capacity
   -- 0 rows updated ⇒ shift full ⇒ offer waitlist
   ```
   Enforce the composite unique `booking(shift_instance_id, queue_number)` (Liquibase). Offline
   bookings get provisional numbers (`queueNumber` null + client ordering), assigned at sync;
   conflicts surface in the queue screen for one-tap reorder.
5. **No-show** is proposed automatically at shift close for never-checked-in `CONFIRMED` bookings,
   confirmed by the receptionist (or auto after `noShowAutoHours` per clinic).
6. **Cancellations.** `CANCELLED_CLINIC` covers doctor shift-cancel, capacity cut, and
   substitution-declined; `cancellationReason` distinguishes them because refunds differ
   (**clinic-cancelled ⇒ always full refund/credit choice**). `CANCELLED_PATIENT` = patient-initiated.
7. **Substitution is NOT a state.** The booking stays `CONFIRMED`; a `SubstitutionOffer` row tracks
   the patient's `stay | cancel` response. "cancel" → `CANCELLED_CLINIC` with full refund regardless
   of the normal cancellation window. Settlement attributes the visit to the substitute doctor's comp
   model.
8. **Waitlist promotion** of an accepted offer creates/confirms a booking at `CONFIRMED` (only when a
   number frees via cancel/reject/expiry/no-show).
9. **`isOverbook`** bookings bypass the capacity check but are flagged and logged.

## First-visit detection (FR-64)
"First visit" = the profile (per profile, not per phone) has **no** prior `DONE` booking within the
configured scope (clinic-level or doctor-level). Prior no-shows/cancellations still count as
first-time. Drives the auto first-visit fee (a separate ledger line — see `clinic-financials`).

## Where this lives (Ex pattern)
State-transition logic, queue assignment, check-in/next, no-show/cancellation handling go in
`service.ex` (e.g. `BookingWorkflowServiceEx`, `QueueServiceEx`) + `repository.ex` for the native
atomic UPDATE — never in generated `BookingService`. All clinic-scoped → obey `clinic-multitenancy`.

## Checklist
- [ ] Is the state change one of the legal transitions above? Guarded, not free-form?
- [ ] Does it write a `BookingEvent` with actor + actorKind + reason?
- [ ] Queue number assigned via the atomic native UPDATE (not read-then-increment)?
- [ ] Does the queue advance without depending on payment (`SERVED` semantics respected)?
- [ ] Cancellation sets the right `cancellationReason` and refund path?
- [ ] Clinic-scoped: membership verified, queries constrained by `clinicId`?
