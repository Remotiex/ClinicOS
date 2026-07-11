# Clinic Management Platform — Requirements Document (v1.0)

**Author role:** Product Owner, written from the stakeholder perspective of Egyptian private clinic owners
**Status:** v1.0 — spec closed; scope changes go through change control
**Date:** July 2026

---

## 1. Stakeholder Narrative (the world we're building for)

I am Dr. Ahmed, an internal medicine consultant. I own a clinic in a residential neighborhood. I see my own patients three evenings a week. On the other days, two colleagues use my clinic: a dermatologist who pays me a fixed amount per shift, and a young pediatrician who works under my clinic's name and splits her revenue with me 60/40.

My clinic has:
- **One receptionist (secretary)** who runs everything from **her personal Android phone**. There is no PC and no fixed internet — she uses mobile data.
- **A paper notebook** where she writes bookings, arrival order, and cash collected.
- **A WhatsApp number** (hers, or a clinic SIM) where patients send "عايز احجز كشف امتى في ميعاد؟"

My problems, in the order they hurt:
1. **I don't trust the notebook.** End of the month, I sit with the secretary and reconcile cash against scribbles. Disputes with my colleagues about "how many patients did you actually see on my shifts" are awkward.
2. **Chaos at the door.** Patients show up, ask "أنا نمرة كام؟", call the secretary while she's handling someone else, and get angry when I arrive late and the queue slips.
3. **No-shows and cancellations.** When I cancel a shift (hospital emergency), the secretary spends an hour calling 25 patients one by one.

I will not buy software that requires a computer, training courses, or English. I *will* pay for something that works on the secretary's phone, speaks Arabic, and gives me a truthful end-of-day number.

---

## 2. Actors & Roles (RBAC)

| Role | Who | Device | Sees / Does |
|---|---|---|---|
| **Owner** | The doctor who owns the clinic | Mobile + Web | Everything: all doctors' schedules, all financials, settlement reports, user management, price lists, clinic settings |
| **Doctor** | A doctor working in the clinic (owner may also be a Doctor) | Mobile | Own schedule, own queue (live), own patients' visit history, **own** earnings/settlement only. Cannot see other doctors' money |
| **Receptionist** | Secretary; the primary daily user | Mobile (Android, low/mid-range) | Bookings, queue management, check-in, record payments, mark no-shows, send WhatsApp notifications. **Cannot** see settlement splits, doctor compensation terms, or reports |
| **Assistant/Nurse** *(Phase 2)* | Prep room staff | Mobile | Queue view only, mark patient "prepped" |
| **Patient** *(Phase 2 app; MVP via WhatsApp only)* | — | WhatsApp / later app | Book, confirm, cancel, receive queue updates |

**RBAC principles:**
- Permissions are **per clinic** (a doctor may be Owner of clinic A and visiting Doctor at clinic B).
- Money visibility is the sharpest boundary: receptionist records payments but never sees splits; doctors see only their own.
- Every money-touching action is **audit-logged** (who, when, what changed) — this is a trust product before it is a software product.

---

## 3. Functional Requirements

### 3.1 Clinic & Schedule Setup
- FR-01: Owner creates clinic profile: name, address, phone, WhatsApp number, specialties, working days.
- FR-02: Owner adds doctors with a **compensation model** (see 3.4) and per-doctor service price list.
- FR-03: Shifts are defined per doctor per weekday (e.g., Dr. Sara — Sat/Tue 11:00–14:00) with a **patient capacity** per shift and a booking mode:
  - **Number-based (نمرة)** — default. Patients get a sequence number, not a clock time.
  - **Time-slotted** — optional, for clinics that want fixed appointment times.
- FR-04: Visit types per doctor: **كشف** (new), **استشارة** (follow-up — free or discounted within a configurable window, e.g., 14 days, linked to the original visit), **إجراء/جلسة** (procedure/session, own price).

### 3.2 Reservation
- FR-05: Receptionist books in ≤ 15 seconds: patient phone number → existing patient auto-found or quick-create (name + phone only mandatory) → doctor → shift → visit type → number assigned.
- FR-06: Booking channels in MVP: receptionist entry (phone call / walk-in / WhatsApp message she reads). Patient self-booking is Phase 2.
- FR-07: Walk-ins get the next number in the same flow; walk-in vs pre-booked is flagged.
- FR-08: Overbook/emergency insert: receptionist can add a patient beyond capacity or inject at a priority position; action is logged.
- FR-09: Duplicate protection: same phone + same shift warns before double-booking.
- FR-10: Booking confirmation sent via WhatsApp: doctor, date, number, expected arrival window, clinic location pin.

### 3.3 Queueing (day-of-visit)
- FR-11: Live queue screen per shift: ordered list with states — **booked → checked-in → in-room → done / no-show / cancelled**.
- FR-12: Check-in on arrival (one tap). Queue position is by check-in reality, not just booking order — configurable policy: strict number order vs. arrival order among checked-in.
- FR-13: "Now serving" number visible to receptionist and doctor; doctor taps "next" from their own phone.
- FR-14: WhatsApp queue nudges: "دورك بعد ٣ مرضى — اتفضل توجه للعيادة" (configurable threshold).
- FR-15: Doctor-delayed broadcast: one tap sends "الدكتور هيتأخر ٤٥ دقيقة" to all remaining booked patients of the shift.
- FR-16: Skip/return: a checked-in patient who steps out can be skipped and re-inserted without losing their record.

### 3.4 Financials
- FR-17: **Payment recording** at the desk: amount auto-filled from price list, editable with reason (discount, ذمة/courtesy). Methods: cash, Instapay/wallet, card (recorded, not processed, in MVP).
- FR-18: **Compensation models** (per doctor, per clinic), rule-based from day one:
  - Percentage split (e.g., doctor 60% / clinic 40%), optionally different per visit type.
  - Fixed shift rent (clinic charges doctor X EGP per shift regardless of revenue).
  - Fixed salary per month.
  - Hybrid: salary + percentage above a threshold.
- FR-19: Every payment produces **ledger entries** (immutable transactions), not editable balance fields. Corrections are reversal entries.
- FR-20: **End-of-day close**: receptionist confirms cash drawer total vs. system total; discrepancy is recorded and flagged to owner.
- FR-21: **Settlement report** per doctor per period (day/week/month): visits count by type, gross collected, clinic share, doctor share, shift rents due, net payable — exportable/shareable as PDF via WhatsApp.
- FR-22: Owner dashboard (web + mobile): today's revenue, visits, no-show rate, per-doctor comparison over time.
- FR-23: Expenses (rent, salaries, supplies) — *Phase 2*, but ledger design must accommodate.

### 3.5 Cancellations, No-shows, Refunds
- FR-24: Patient cancellation (via call/WhatsApp → receptionist marks it): frees the number, logged with timestamp and channel.
- FR-25: **Doctor cancels a shift**: one action → all bookings notified by WhatsApp broadcast → each patient offered next available shift (receptionist confirms reschedules from replies) → queue rebuilt.
- FR-26: No-show marking (auto-suggest at shift close for never-checked-in). No-show count visible on the patient record ("this patient no-showed 3 of last 5").
- FR-27: Refunds: MVP is cash-at-desk, so a "refund" is a recorded reversal entry (rare). When online prepayment arrives (Phase 2, Paymob/Instapay), policy engine: full refund ≥ N hours before shift; clinic-credit otherwise; doctor-initiated cancellation ⇒ always full refund automatically.

### 3.6 WhatsApp Integration (per clinic)
- FR-28: Each clinic connects **its own WhatsApp number**. Two tiers:
  - **Tier 1 (MVP-pragmatic):** "tap-to-send" — the app composes the message and opens WhatsApp on the receptionist's phone with text + recipient prefilled. Zero API cost, works with any number, keeps the human in the loop.
  - **Tier 2 (per-clinic opt-in):** WhatsApp Business API (Cloud API) for automated confirmations, reminders (24h + 3h before), queue nudges, and broadcast on shift cancellation. Template messages pre-approved in Arabic.
- FR-29: Message templates configurable per clinic (clinic name, tone, location pin).
- FR-30: Inbound (patients booking by WhatsApp text) stays manual in MVP; auto-parse/booking bot is Phase 3.
- FR-31: **Messaging cost model:** SMS and WhatsApp API costs are not absorbed in the base subscription. They are sold as an **add-on package or pay-as-you-go** (per-message metering with a monthly statement per clinic). The platform tracks message consumption per clinic per channel; clinics on Tier 1 (tap-to-send) incur no messaging charges.

### 3.7 Patient Self-Booking Link & Upfront Payment
- FR-32: **Public booking link per clinic** (e.g., `app.tld/{clinic-slug}`): mobile web page, no install, works inside the WhatsApp in-app browser. Receptionist (or clinic social media) shares it with one tap.
- FR-33: Patient flow: choose doctor → available day → shift (shows remaining numbers, or time slots in slotted mode) → visit type → name + phone → **phone verification via OTP** (SMS or WhatsApp code) → **clinic policy displayed and explicitly accepted** (FR-34) → booking created.
- FR-34: **Clinic booking policy, shown before confirmation and per-clinic configurable.** A structured, Arabic-first policy card the patient must accept (checkbox + timestamp logged with the booking):
  - Upfront payment required? amount (fixed or % of visit price).
  - No-show consequence: deposit forfeited fully / deduct Y EGP / blocked after N no-shows.
  - Cancellation terms: free cancellation until N hours before the shift; after that, deduction or credit-only.
  - Refund method and timeframe (e.g., transfer back within 48h) and doctor-cancellation guarantee (always full refund/credit choice).
  - Arrival rule (e.g., "your number is forfeited 15 minutes after being called").
  - Policy text is versioned; each booking stores the policy version accepted — disputes are settled against what the patient actually saw.
- FR-35: **Confirmation mode per clinic (independent of payment):**
  - **Auto-confirm:** link bookings confirm instantly (payment-free clinics that trust the flow).
  - **Receptionist approval:** every link booking lands as `pending_approval` in the receptionist queue regardless of prepayment; she confirms or rejects (with reason). Combined with prepayment, the flow is `pending_payment → pending_approval → confirmed` (screenshot verification and approval may be one tap).
  - Pending bookings of either kind **auto-expire** after a configurable window (default 2 hours) and release the slot.
- FR-36: **Upfront payment (عربون / full prepay), per clinic per doctor configurable:**
  - Confirmation screen shows the clinic's Instapay handle / wallet number and the required amount per the policy.
  - Patient transfers and **uploads the transfer screenshot** on the same page.
  - Receptionist verifies the screenshot against the actual transfer notification on the clinic's phone before confirming. Reject path with reason (wrong amount, unreadable, fake) notifies the patient and allows one re-upload before expiry.
  - When gateway integration (Paymob/Instapay API) arrives, it automates the payment leg; approval mode and the state machine are unchanged.
- FR-37: Prepaid amounts enter the ledger as patient credit on booking confirmation and are applied to the visit at check-in; the settlement report distinguishes prepaid vs. desk-collected. **No-show deductions** (per policy) post as ledger entries splitting the forfeited amount between clinic/doctor per the compensation rules.
- FR-38: **Refunds for prepaid bookings** (manual in MVP): recorded as a ledger reversal with the outgoing transfer screenshot attached, amount computed from the accepted policy version (full / minus deduction / credit-only). **Doctor-cancelled shift ⇒ patient chooses full refund or credit**, prompted automatically in the cancellation broadcast.
- FR-39: Anti-abuse: max active pending bookings per phone number; repeated expired-pending or rejected-screenshot phones can be blocked per clinic.

### 3.8 Patient Record (thin EMR)
- FR-40: MVP record: identity, phone, visit history (dates, doctor, type, amount), free-text note per visit by doctor. **Not** a full EMR — no prescriptions, labs, or ICD codes in MVP. The record exists to power follow-up pricing, no-show history, and continuity.
- FR-41: **Family profiles.** One phone number can hold multiple patient profiles (e.g., a mother booking for herself and her children). Booking flows (receptionist and public link) prompt "لمين الحجز؟" with existing profiles + quick-add (name, birth year, gender optional). Visit history, follow-up windows, and no-show counts are **per profile**; policy acceptance and OTP verification are per phone. Pediatric clinics are a primary segment — this is a day-one requirement, not an enhancement.

### 3.9 Extended Operational Scenarios
- FR-42: **Waitlist.** When a shift is full, patients can join a waitlist (via link or receptionist). When a cancellation, rejection, expiry, or no-show frees a number, the first waitlisted patient is auto-notified via WhatsApp ("اتفتح مكان — أكد حجزك خلال ساعة") with a confirmation link; unconfirmed offers cascade to the next in line. Waitlist position visible to the receptionist.
- FR-43: **Doctor substitution.** If a covering doctor takes over a shift, bookings are not silently transferred: each booked patient receives a prompt — "د. فلان هيكون بديل النهارده — تحب تكمل ولا تلغي باسترداد كامل؟" Continue keeps the booking (repriced if the substitute's price differs, with the difference shown); cancel triggers full refund/credit regardless of the normal cancellation window. Settlement attributes these visits to the substitute doctor's compensation model.
- FR-44: **Mid-visit service addition.** The receptionist (or doctor) can add services to an open visit before checkout (e.g., كشف + injection decided in the room). Each added service prices from the doctor's price list and splits per its own compensation rule in the ledger. Checkout collects one total.
- FR-45: **Mid-shift capacity cut (manual + assisted notify).** If the doctor reduces capacity mid-shift, the receptionist manually cancels the affected bookings, but the system provides a **bulk-select + one-action notification** (WhatsApp/SMS per the clinic's messaging tier) informing the affected patients, offering the next available shift, and applying refund/credit per policy. No automated bumping logic in MVP.
- FR-46: **Settlement dispute pack.** From any settlement report, one tap exports the full evidence behind the number: every visit, payment, prepayment, deduction, reversal, and override with timestamps and actor — shareable as PDF via WhatsApp. Doctors' trust in the monthly number is the product's core promise.
- FR-47: **Owner override.** The owner can override any policy-computed outcome (e.g., refund a forfeited deposit when the doctor was also late) with a **mandatory reason**; overrides post as ledger entries and appear distinctly in settlement reports and the audit log.
- FR-48: **Concurrency safety.** Slot assignment is atomic: simultaneous confirmations of the last number result in exactly one success; the loser is offered the waitlist (FR-42). Applies across all booking channels (link, receptionist, walk-in).
- FR-49: **Staff offboarding.** Deactivating a receptionist (or any user) preserves all records and audit history under the clinic. Onboarding guidance strongly recommends a **clinic-owned SIM/WhatsApp number** rather than staff personal numbers, so the patient communication channel survives staff turnover.
- FR-50: **Seasonal schedules (MVP: manual).** Owners edit shift definitions directly for Ramadan/summer changes; edits to future shifts with existing bookings trigger the affected-patient notification flow (as FR-45). Named schedule templates with one-tap switching are Phase 2.

### 3.10 Doctor Financial Views (per role, per compensation model)
- FR-51: **Owner doctor** sees the clinic P&L layer: today/period revenue across all doctors, per-doctor breakdown (visits, gross, clinic share), shift rents due, prepaid vs. desk cash, end-of-day discrepancies, overrides, and pending complaints (FR-58). If the owner also practices, his own practice earnings appear as one more doctor row — the two hats are visually separate.
- FR-52: **Percentage-split doctor** sees: his visits (count by type), gross collected on his patients, his percentage, deductions/forfeits credited to him, and **net payable to date** with settlement history ("clinic paid you 12,400 EGP on July 1"). He never sees clinic totals or other doctors.
- FR-53: **Renting doctor (fixed shift rent)** — settlement is **bidirectional** and must be computed as such: if the clinic's receptionist collects his patients' cash, the clinic owes him (collections − rent); if he collects himself, he owes the clinic (rent only, visits recorded for the queue but flagged self-collected). Per-doctor config: `collection_by = clinic | doctor`. His view: shifts used, rent accrued, collections held by clinic, **net direction and amount** ("العيادة ليها عندك ٦٠٠" or "ليك عند العيادة ٣٬٤٠٠").
- FR-54: **Salaried doctor** sees visits and schedule but money view shows salary status only (paid/pending per month); per-visit amounts are hidden unless the owner enables transparency.
- FR-55: **Multi-clinic doctor identity.** A doctor has **one account** with per-clinic roles and compensation models. Strict isolation: clinic A's owner sees nothing about the doctor's activity at clinic B. The doctor himself gets a **personal consolidated dashboard** across all his clinics — total earnings this month by clinic, upcoming shifts everywhere, and per-clinic settlement statuses — visible to him alone. Settlements never net across clinics (clinic A's debt to him and his rent debt to clinic B are unrelated).

### 3.11 Payment Receipts & Anti-Fraud
- FR-56: **System-sent payment receipt on every recorded payment.** The moment the receptionist records a payment, the patient automatically receives: "شكراً — تم تسجيل دفع ٤٠٠ ج لكشف د. أحمد، إيصال رقم #1042" with a link to a digital receipt. **This message must be system-originated (SMS or WhatsApp API), never tap-to-send** — the receptionist is the party being audited, so she cannot be the one who chooses whether the receipt goes out. Receipt messaging is metered per the pay-as-you-go model (FR-31) but is on by default and owner-controlled, not receptionist-controlled.
- FR-57: **Price transparency upstream.** The booking confirmation (link or receptionist-created) already states the official price for the visit type. The patient knows the doctor's price *before* arriving, shrinking the room for verbal inflation at the desk. Any discount recorded shows on the receipt as official price → discount → paid.
- FR-58: **Mismatch complaint channel.** The receipt includes: "لو المبلغ غير صحيح اضغط هنا" — one tap opens a complaint (expected amount + optional note) that routes **directly and only to the owner**, invisible to the receptionist. The owner sees the complaint beside the recorded payment and the audit trail, and resolves it (adjustment entry with reason, or dismissal). Complaint counts per receptionist appear in the owner dashboard.
- FR-59: **Payment edits notify too.** Any modification or void of a recorded payment triggers a corrected receipt to the patient ("تم تعديل الإيصال #1042: المبلغ ٥٠٠ ج"). Silent edits are impossible; every version is retained in the ledger.

### 3.12 Doctor Personal Calendar (clinics + operations)
- FR-60: **Unified personal calendar per doctor** (day/week/month views): all his clinic shifts across every clinic on the platform, plus **operations** and other personal medical commitments — each entry showing the **location** (clinic name or hospital). This lives in the doctor's personal space (FR-55), visible to him alone.
- FR-61: **Operation entries.** The doctor (from his own app) creates operations: hospital/location, date & time, expected duration, operation type, patient name (free text — hospital patients are not platform patient records), and notes. Hospitals are **external locations** the doctor manages in a personal list (name + area); they are not platform tenants and require nothing from the hospital's side.
- FR-62: **Conflict detection.** An operation overlapping one of his clinic shifts triggers a warning at creation, with shortcuts to the existing flows: cancel the shift (FR-25 broadcast), arrange a substitute (FR-43), or cut capacity (FR-45). The calendar visually flags unresolved conflicts.
- FR-63: **Operation fee (optional, personal).** The doctor may record a fee per operation for his own income tracking. These amounts are **personal records only** — they never enter any clinic's ledger or settlements — but appear in his consolidated dashboard as a separate income stream (clinic earnings vs. operations). Detailed surgical income features (assistant fees, hospital cuts) are out of scope.

### 3.13 First-Visit / File-Opening Fee (رسم فتح ملف)
- FR-64: **One-time first-visitor fee, separate from كشف/استشارة**, configurable at two scopes:
  - **Clinic-level** (file opening for the clinic) or **doctor-level** (first visit to this specific doctor) — clinics differ; both must be supported, per-clinic choice.
  - **Auto-applied**: the system detects that the patient profile (per FR-41 — per profile, not per phone) has no prior completed visit within the configured scope and adds the fee to the visit total automatically. Receptionist can waive it with a reason (logged).
  - **Own split rule**: the fee is a distinct service in the ledger with its own allocation — typically 100% clinic (it pays for the file/admin), but configurable like any service (a doctor-level fee may split differently). It must never silently ride inside the كشف split.
  - **Transparent upstream**: the booking link and confirmation show it to first-time patients ("كشف ٤٠٠ + فتح ملف ٥٠ = ٤٥٠") per FR-57, and it appears as a separate line on the receipt (FR-56).
  - Edge case: a returning patient whose only prior visits were no-shows or cancellations still counts as first-time (no completed visit = fee applies).

---

## 4. Non-Functional Requirements

- NFR-01 **Mobile-first, Android-first.** The receptionist's mid/low-range phone is the primary device. Web app is for the owner (reports, setup) and works on mobile browsers too.
- NFR-02 **Offline tolerance.** Mobile data drops constantly. The receptionist app must keep the current shift's queue and bookings usable offline and sync when back — at minimum: view queue, check-in, record payment, queue actions. Conflict resolution: last-write-wins with audit trail; bookings created offline get provisional numbers.
- NFR-03 **Arabic-first, full RTL.** English is secondary. All patient-facing messages in Egyptian Arabic.
- NFR-04 **Speed of the desk.** Core receptionist flows (book, check-in, take payment) each ≤ 3 taps / ≤ 15 seconds. This is the adoption make-or-break.
- NFR-05 **Multi-tenancy** with strict clinic-level isolation; a user holds different roles across clinics.
- NFR-06 **Auditability.** Immutable log for every booking change, queue reorder, payment, and settlement action.
- NFR-07 **Low data usage & small APK.** Target smooth performance on 2–3 GB RAM devices.
- NFR-08 **Privacy.** Patient data minimization; align with Egypt's Personal Data Protection Law (No. 151/2020). Doctors' financial terms encrypted at rest and role-gated.
- NFR-09 **Egyptian e-Receipt readiness** *(Phase 2)*: architecture should not block later ETA e-Receipt integration — competitors market this as a moat.

---

## 5. Release Plan: Pilot Cut → Fast-Follow → Phase 2

### 5.1 Pilot Cut (build first — target: 3 clinics live in 6–8 weeks)

The pilot must prove exactly two claims: **the desk is faster than the notebook**, and **the settlement number is trusted by both owner and doctor**. Everything in this cut serves one of those.

- Clinic & shift setup (FR-01–04), concierge-onboarded (see 5.4)
- Receptionist booking with family profiles (FR-05–09, FR-41)
- Live queue: check-in, states, now-serving, skip/return (FR-11–13, FR-16)
- WhatsApp Tier 1 tap-to-send for confirmations and delay broadcasts (FR-10, FR-15, FR-28–29)
- Payment recording + mid-visit service addition (FR-17, FR-44)
- **System-sent payment receipt + mismatch complaint channel + corrected-receipt-on-edit (FR-56–59)** — the anti-fraud spine ships day one
- Percentage-split + shift-rent settlement incl. bidirectional rent and collection_by (FR-18–19, FR-53), settlement report PDF + dispute pack (FR-21, FR-46)
- End-of-day close (FR-20), owner dashboard basics (FR-22, FR-51–52)
- Cancellations, no-show tracking, doctor shift-cancel broadcast (FR-24–26)
- Owner override with reason (FR-47), audit log (NFR-06)
- RBAC Owner/Doctor/Receptionist (Section 2), Arabic RTL (NFR-03), offline-tolerant queue (NFR-02), atomic slots (FR-48)
- First-visit fee: **manual** — receptionist adds it as a service line; auto-detection (FR-64) is fast-follow

### 5.2 Fast-Follow Releases (spec'd above; shipped as visible momentum to pilot clinics)

1. **Public booking link**: OTP, policy card, approval modes, screenshot prepayment, expiry, anti-abuse (FR-32–39)
2. **Waitlist** with cascading offers (FR-42) + **capacity-cut bulk notify** (FR-45)
3. **Doctor substitution prompt** (FR-43)
4. **Doctor personal space**: multi-clinic consolidated dashboard (FR-55), personal calendar + operations + conflict detection (FR-60–63)
5. **First-visit fee auto-detection** (FR-64), salaried/hybrid comp UI (FR-54)
6. **WhatsApp Business API tier** as the paid messaging add-on (FR-28 Tier 2, FR-31)

### 5.3 Phase 2+

Native patient app, payment gateway integration (Paymob/Instapay API), session packages / prepaid bundles (derma & physio segments deferred), named seasonal schedule templates, time-slotted mode, expenses, full EMR, e-Receipt integration, assistant role, advanced analytics.

### 5.4 Operational Requirements (added at spec close)

- OR-01 **Concierge onboarding for pilots.** Initial setup (doctors, comp models, price lists, shifts) is done *with* the owner in a single sit-down session by our team, not self-serve. Self-serve onboarding wizard is a post-pilot requirement.
- OR-02 **Authentication.** Phone number + OTP login for all roles (no passwords to forget or share). Session persists on the device. Device change: re-OTP. Lost receptionist phone: owner deactivates the user remotely (FR-49); sessions revoke server-side.
- OR-03 **Platform billing (blocks launch, not pilot).** Pilots are free in exchange for weekly feedback. Commercial model to define before public launch: base subscription per clinic + metered messaging (FR-31) with a monthly consumption statement; trial period; grace/dunning behavior when a clinic stops paying (read-only mode, never data hostage).
- OR-04 **Data export & exit.** Owner can export the clinic's patients, visits, and ledger as CSV at any time. Stated plainly in onboarding — it buys trust and answers the "لو سبت المنصة؟" question before it's asked.
- OR-05 **Support channel.** Pilot support runs through a dedicated WhatsApp number (deliberately, not accidentally through the founder's personal number) with an in-app "بلّغ عن مشكلة" shortcut that attaches clinic + user + screen context.

---

## 6. Success Metrics (pilot, first 3 clinics)

- Receptionist completes a booking in ≤ 15s by week 2 without help.
- ≥ 90% of visits in the system have a recorded payment (vs. notebook leakage).
- End-of-day cash discrepancy visible daily; owner checks the dashboard ≥ 4 days/week.
- Doctor shift cancellation handled (all patients notified) in ≤ 5 minutes.
- Owner agrees settlement report replaces the monthly notebook reconciliation session.

---

## 7. Open Questions for Pilot Validation

1. Strict-number vs. arrival-order queue policy — which do clinics actually enforce?
2. Follow-up (استشارة) window: is 14 days the norm, or per-doctor chaos?
3. Will visiting doctors accept the owner seeing their patient counts in real time? (Political, not technical.)
4. Is the receptionist's *personal* WhatsApp acceptable to owners, or do they want a clinic SIM? (Affects Tier 1 vs Tier 2 urgency.)
5. Do any target clinics take deposits (عربون) for procedures? If yes, prepayment moves up the roadmap.
