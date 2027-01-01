# API Field Reference (verified against source)

The integration guides drifted from reality three times. This file is the **single source of truth for
wire shapes**: every record below is transcribed from the actual DTOs in
`src/main/java/com/remotiex/clinicos/service/ex/dto/`. If a guide disagrees with this file, **this file
is right** — and the guide is a bug, please report it.

> ⚠️ **Field naming is NOT consistent.** Some DTOs expose `id`, others expose `<entity>Id`. This is an
> inherited inconsistency and we are **not** renaming them (the FE is already coded against several).
> The table in §1 tells you exactly which is which. Do not guess.

---

## 1. The `id` vs `<entity>Id` map — read this before typing a field name

| Endpoint returns | The identifier field is |
|---|---|
| `ServiceItemDtoEx` (price list) | **`id`** ← *not* `serviceId` |
| `ShiftTemplateDtoEx` (weekly shift) | **`id`** ← *not* `shiftId` |
| `ShiftInstanceDtoEx` (dated shift) | **`id`** ← *not* `shiftInstanceId` |
| `BookingLineDtoEx` (bill line) | **`id`** |
| `ComplaintDtoEx` | **`id`** ← *not* `complaintId` |
| `DayCloseDtoEx` | **`id`** |
| `ClinicPolicyDtoEx` | **`id`** |
| `BookingDtoEx` | **`bookingId`** |
| `PaymentDtoEx` | **`paymentId`** |
| `StaffDtoEx` | **`memberId`** |
| `PatientDtoEx` / `PatientAccountRowDtoEx` | **`accountId`** (profiles inside use **`profileId`**) |
| `PatientRecordDtoEx` | **`profileId`** |
| `SettlementEntryDtoEx` | **`entryId`** |
| `CompensationDtoEx` | **`id`** (+ `doctorMemberId`) |

---

## 2. The error envelope ⚠️ (this is where the guides were wrong)

There are **two** error shapes. Both are `application/problem+json`.

### 2a. Domain errors — `400`, carrying an error key
Thrown as `BadRequestAlertException`. **The error key arrives in `message`, prefixed with `error.`** —
NOT in a field called `errorKey`. The human-readable message is in **`title`**.
```jsonc
{
  "type":   "https://www.jhipster.tech/problem/problem-with-message",
  "title":  "This patient already has a live booking in this shift",   // human message
  "status": 400,
  "message": "error.duplicatebooking",   // ← THE KEY. strip the "error." prefix
  "params":  "booking"                   // the entity name
}
```
**Read it like this:**
```ts
const key = problem.message?.startsWith('error.') ? problem.message.slice(6) : undefined;
// key === 'duplicatebooking'
```

### 2b. Status errors — `401 / 403 / 404 / 409 / 500`
Thrown as `ResponseStatusException`. **No domain key.** The reason is in **`detail`**; `message` is a
generic `error.http.<status>`.
```jsonc
{
  "type":   "https://www.jhipster.tech/problem/problem-with-message",
  "title":  "Forbidden",
  "status": 403,
  "detail": "Not a member of this clinic",   // ← the reason
  "message": "error.http.403",               // generic, not a domain key
  "path":   "/api/ex/clinics/1/settings"
}
```
*(Shape confirmed from a real `500` observed in this project: it carried exactly `detail`, `title`,
`status`, `message: "error.http.500"`, `path`.)*

### Rule of thumb
```ts
if (problem.message?.startsWith('error.http.')) useDetail(problem.detail);  // status error
else if (problem.message?.startsWith('error.'))  useKey(problem.message.slice(6)); // domain error
```

### 2c. Unpaid clinic — `402`, with the key `subscriptionreadonly`
Any change under `/clinics/{clinicId}/` while the clinic's `/me` membership says `readOnly`. Reading, exports, paying,
staff status, day close, resolving complaints and marking notices as read still work. **Don't throw the request away**:
keep it and send it again once `readOnly` is false.

---

## 3. Domain error keys (from `BadRequestAlertException` call sites)

| Key (in `message` as `error.<key>`) | Where |
|---|---|
| `phonerequired`, `invalidphone` | phone normalization (any endpoint taking a phone) |
| `phoneexists` | signup / add staff |
| `invalidrole` | add staff (only DOCTOR/RECEPTIONIST) |
| `cannotchangeowner` | staff status |
| `invaliddoctor` | services / compensation / shifts / settlement |
| `noagreement` | payment — no comp agreement effective on the visit date |
| `unsupportedcompmodel` | compensation, payment — SALARY/HYBRID are refused until they are built |
| `badparams` | compensation `paramsJson` malformed |
| `duplicatebooking` | booking — same patient, same shift (retry with `allowDuplicate:true`) |
| `shiftnotopen` | booking into a CLOSED/CANCELLED shift |
| `invalidprofile`, `invalidservice` | booking — id not in this clinic |
| `invalidparent`, `parentprofilemismatch` | booking — استشارة parent (FR-04) |
| `illegaltransition` | queue — illegal state change |
| `slotrequired`, `slotnotsupported`, `invalidslot` | booking — SLOTS vs NUMBER mode mismatch |
| `overbooknotsupportedforslots` | booking — a slot holds exactly one patient |
| `notslotted`, `shiftnotslottable` | `/slots` on a NUMBER shift · capacity too high to slot the window |
| `notcheckedin`, `notskipped` | queue — skip/return preconditions |
| `patientblocked` | booking — the phone number is blocked in this clinic |
| `visitclosed`, `alreadypaid` | bill lines |
| `discountreasonrequired`, `discounttoohigh` | adding a bill line — a discount needs a reason and can't exceed the price |
| `visitnotbillable`, `selfcollected` | payment |
| `alreadyresolved`, `missingamount` | complaint resolve |
| `alreadyclosed` | day-close (a day closes once) |

| `notinpackage` | add a doctor, reactivate one, copy staff — the clinic's plan has no room or lacks the feature, named in `params` (`DOCTORS`). Never before the clinic has paid |
| `planinuse`, `sameplan`, `stafftoomany` | owner choosing a ClinicOS plan |
| `invalidperiod` | CSV export — no period, or longer than 366 days |
| `samesource` | copy clinic — `targetClinicId == sourceClinicId` |

**Not a `400` key** — `subscriptionreadonly` is a **`402`** (§2c). The rest are status errors (§2b): shift **full** on booking is **`409`** (offer the
waitlist); a **slot just taken** is also **`409`** (re-fetch `/slots`); wrong role / not a member is
**`403`**; unknown id is **`404`**; **copy clinic into a target section that already has data** is
also **`409`** (copy into an empty clinic — it's not a merge).

### ⚠️ Fields whose meaning depends on `bookingMode`
| Field | NUMBER | SLOTS |
|---|---|---|
| `Booking.queueNumber` | the نمرة (sequential) | the **slot index** → render as a **time** |
| | never null | **null once cancelled** (the slot is released) |
| `ShiftInstance.booked` | **seats taken** — cancel/no-show **frees** one, so this can go **down** | **seats taken** — cancel **frees** the slot |
| `ShiftInstance.nextQueueNumber` | next نمرة. **May exceed `capacity`** (numbers are never reused, so cancellations push it past the cap). **Never infer fullness from it** — ask `remaining`. | **meaningless — ignore** |
| `ShiftInstance.slotMinutes` | `null` | minutes per appointment |

---

## 4. Verified DTO shapes

Transcribed from source. Java `Long`/`Integer` → JSON number; `BigDecimal` → JSON number;
`LocalDate` → `"YYYY-MM-DD"`; `Instant` → ISO-8601; enums → strings; `UUID` → string.

```jsonc
MeDtoEx              { userProfileId, fullName, phone, memberships: [
  MembershipDtoEx    { clinicId, clinicName, clinicSlug, clinicMemberId, role, status, readOnly,
                       doctor,         // has shifts and prices: a doctor, or an owner who treats patients
                       setupDone } ] } // owner only: a patient can be booked and their payment recorded

ClinicSignupResultEx { clinicId, clinicSlug, login, userProfileId, clinicMemberId }
ClinicCreatedDtoEx   { clinicId, clinicSlug, clinicMemberId }

ClinicSettingsDtoEx  { clinicId, name, slug, specialty, address, phone, whatsappNumber,
                       confirmationMode, queuePolicy, firstVisitFeeScope,
                       pendingTtlMinutes, noShowAutoHours }
ClinicPolicyDtoEx    { id, version, contentJson, active }
StaffDtoEx           { memberId, role, status, userProfileId, fullName, phone, doctor }
                       // PUT /staff/me/treats-patients { treatsPatients } → StaffDtoEx (owner)
SetupProgressDtoEx   { ownerTreats, otherDoctors, doctors, prices, pay, workingDays, ready,
                       receptionist, contact, policy, booked, paid }
                       // GET /setup (owner). ready = the first five that apply; the rest is the checklist

// No sign-in: GET /api/ex/public/app-version, headers X-App-Platform: IOS|ANDROID|WEB, X-App-Version: 1.3.0
AppVersionDtoEx      { status, newestVersion }   // CURRENT | UPDATE_AVAILABLE | UPDATE_REQUIRED
ServiceItemDtoEx     { id, kind, nameAr, price, followupWindowDays, followupPrice, active,
                       doctorMemberId, doctorName }
CompensationDtoEx    { id, doctorMemberId, model, paramsJson, collectionBy, effectiveFrom, effectiveTo }
ShiftTemplateDtoEx   { id, doctorMemberId, doctorName, weekday, startTime, endTime, capacity,
                       bookingMode, active }

CopyClinicResultEx   { details: CopySectionResultEx|null, policy: CopySectionResultEx|null,
                       staff: [CopyStaffRowEx]|null,       // null when that section wasn't requested
                       services: CopyCountResultEx|null, shifts: CopyCountResultEx|null,
                       compensation: CopyCountResultEx|null }
CopySectionResultEx { copied }                              // boolean — DETAILS / POLICY
CopyCountResultEx   { copied, skipped }                      // ints — SERVICES / SHIFTS / COMPENSATION
CopyStaffRowEx      { sourceMemberId, newMemberId, fullName, phone,
                       status,          // CREATED | ATTACHED_EXISTING_USER
                       tempPassword }   // set only when status is CREATED, else null

PatientDtoEx         { accountId, phone, isBlocked, blockReason, profiles: [
  ProfileDtoEx       { profileId, fullName, birthYear, gender, fileNumber, clientId } ] }
                       // returned by GET /patients?phone=, POST /patients, PUT .../profiles/{id} response uses PatientRecordDtoEx instead
PatientAccountRowDtoEx{ accountId, phone, isBlocked, profiles: [
  ProfileRowDtoEx    { profileId, fullName, birthYear, gender, fileNumber,
                       completedVisits, noShowCount, totalBookings, lastVisitDate } ] }
                       // 🔴 BREAKING (2026-07-15): replaces the old flat PatientSearchRowDtoEx.
                       //   GET /patients/search and GET /patients/list BOTH return this now — an
                       //   ACCOUNT with its family PROFILES nested underneath, not one row per profile.
                       //   A search hit surfaces the WHOLE family, not just the matching profile.
PatientRecordDtoEx   { profileId, fullName, birthYear, gender, fileNumber, accountId, phone, isBlocked,
                       blockReason, completedVisits, noShowCount, totalBookings, lastVisitDate,
                       visits: [
  VisitDtoEx         { bookingId, date, doctorName, visitTypeName, visitTypeServiceId,
                       state, queueNumber } ] }
                       // returned by GET .../profiles/{id} AND (new) PUT .../profiles/{id}
                       // fileNumber: the clinic's own patient file/registry number (رقم الملف).
                       //   Optional, clinic-assigned, no uniqueness enforced. See patient-fields.md.

ShiftInstanceDtoEx   { id, templateId, doctorMemberId, doctorName, date, startTime, endTime,
                       capacity, status,
                       bookingMode,        // NUMBER | SLOTS  ← branch the UI on this
                       nextQueueNumber,    // NUMBER only; meaningless for SLOTS.
                                           //   a ticket number, NOT a seat count — may exceed capacity
                       booked,             // ⚠️ RENAMED from "issued" (2026-07-14).
                                           //   SEATS taken, not numbers issued — goes DOWN on cancel
                       remaining,          // capacity - booked. THE ONLY "can I book?" field.
                                           //   goes UP on cancel; negative possible via overbook
                       slotMinutes }       // SLOTS only (window / capacity); null for NUMBER
SlotDtoEx            { slotIndex, startTime, endTime, taken, bookingId, patientName }
BookingDtoEx         { bookingId, shiftInstanceId, state, queueNumber, queuePosition, isSkipped,
                       isOverbook, source, cancellationReason, profileId, patientName, patientPhone,
                       visitTypeServiceId, visitTypeName, parentBookingId, clientId,
                       totalDue, totalPaid }   // the bill; filled by GET …/queue only, else null

BookingLineDtoEx     { id, serviceItemId, serviceName, kind, priceAtTime, discount,
                       discountReason, net }
BillSummaryDtoEx     { bookingId, patientName, lines: [BookingLineDtoEx], totalDue, totalPaid, balance }
PaymentDtoEx         { paymentId, bookingId, method, amount, transactionId,
                       receiptId, receiptNo, receiptVersion,
                       receiptStatus,   // QUEUED = not sent to the patient yet
                       clientId }
PublicReceiptDtoEx   { receiptNo, version, clinicName, amount, linesJson, deliveredAt, superseded }
ComplaintDtoEx       { id, receiptId, receiptNo, recordedAmount, claimedAmount, note, status,
                       resolutionTransactionId }

SettlementDtoEx      { doctorMemberId, doctorName, from, to, net, direction, amountOwed,
                       byKind:  [ KindTotalDtoEx      { kind, total } ],
                       entries: [ SettlementEntryDtoEx{ entryId, transactionId, kind, amount,
                                                        memo, at, bookingId } ] }

DayCloseDtoEx        { id, date, expectedCash, countedCash, discrepancy, note,
                       shiftsClosed, rentAccruals }
DayClosePreviewDtoEx { date, expectedCash, alreadyClosed, shiftsToClose, pendingRentAccruals }

// What the clinic pays ClinicOS (owner only): GET /subscription, PUT /subscription/plan { planId }
SubscriptionDtoEx    { status, plan, price, coveredUntil, daysLeft, graceUntil, cancelAtPeriodEnd, nextPlan,
                       nextPlanFrom, doctors, canChangePlan, plans[], fitting[], suggested, wanted, invoices[],
                       onlinePayment, cards[], lastAttempt }
                       plan and price are null until the owner has chosen; no invoice comes before that.
                       fitting = ids of the plans with room now, cheapest first; suggested = the first of them;
                       wanted = the plan clicked on the website before signing up
SubscriptionPlanDtoEx { id, code, nameAr, nameEn, billingInterval, price, total, maxDoctors }
                       one version of a plan, and id is the version's; price is before VAT, total includes it;
                       a null maximum = no limit
// No sign-in: GET /api/ex/public/offer → { trialDays }. POST /api/ex/onboarding takes an optional plan code.
// GET /api/ex/me: each membership has features[], what the clinic may use now: DOCTORS, BRANCHES,
// ALL_BRANCHES_DASHBOARD, BRANCH_MANAGER
SubscriptionInvoiceDtoEx { id, number, kind, status, plan, firstDay, lastDay, netAmount, vatRate, vatAmount,
                       totalAmount, issuedAt, paidAt, paymentMethod, paymentReference }   lastDay is inclusive
SubscriptionCardDtoEx { id, lastFour, brand, isDefault }
PaymobAttemptDtoEx   { id, purpose, status, invoiceId, startedAt, cardSaved }
PaymobPageDtoEx      { url }     send the browser there; read the subscription again when it comes back
                       POST /subscription/invoices/{id}/checkout → PaymobPageDtoEx
PaymobCardFormDtoEx  { url, publicKey, clientSecret, amount }   for Paymob's card form in our own page, where the card
                       is always saved; url is Paymob's hosted page for the same order; amount in EGP
                       POST /subscription/cards → PaymobCardFormDtoEx
                       POST /subscription/invoices/{id}/card-payment, PUT /subscription/cards/{id}/default,
                       DELETE /subscription/cards/{id} → SubscriptionDtoEx

// From ClinicOS, any member: GET /notices, PUT /notices/{id}/read → 204
NoticesDtoEx         { billing { reason, day } | null, notices[] }   billing: owners only, nothing due = null.
                       reason: TRIAL_ENDING, CHOOSE_PACKAGE, NO_PACKAGE, PACKAGE_CHANGES (day = its start),
                       PAYMENT_DUE, UNPAID, CARD_DECLINED, ENDING, ENDED
NoticeDtoEx          { id, kind, titleAr, titleEn, bodyAr, bodyEn, publishedAt, read }   read = in any clinic

// CSV, owner only: GET /exports/{PATIENTS|VISITS|PAYMENTS|SETTLEMENTS}?from&to&lang=ar|en → text/csv
//                  both days inclusive, at most 366 days; PATIENTS ignores them

// Super-admin only
AdminClinicRowEx     { clinicId, name, slug, specialty, address, confirmationMode, queuePolicy,
                       ownerFullName, ownerPhone }
AdminClinicOverviewDtoEx { settings, activePolicy, staff[], services[], shifts[], compensation[] }
```

---

## 5. Enums (exact strings)

```
MemberRole        OWNER | DOCTOR | RECEPTIONIST
MemberStatus      ACTIVE | DEACTIVATED
ConfirmationMode  AUTO | APPROVAL
QueuePolicy       STRICT_NUMBER | ARRIVAL_ORDER
FirstVisitFeeScope NONE | CLINIC | DOCTOR
ServiceKind       KASHF | ESTESHARA | PROCEDURE | FILE_FEE | OTHER
CompModel         PERCENTAGE | SHIFT_RENT | SALARY | HYBRID     (pilot bills the first two only)
CollectionBy      CLINIC | DOCTOR
BookingMode       NUMBER | SLOTS
ShiftStatus       SCHEDULED | OPEN | CLOSED | CANCELLED
BookingState      PENDING_PAYMENT | PENDING_APPROVAL | CONFIRMED | CHECKED_IN | IN_ROOM | SERVED |
                  DONE | NO_SHOW | CANCELLED_PATIENT | CANCELLED_CLINIC | REJECTED | EXPIRED
BookingSource     RECEPTIONIST | LINK | WALK_IN | WAITLIST
PaymentMethod     CASH | INSTAPAY | WALLET | CARD_POS
TransactionKind   VISIT_PAYMENT | PREPAYMENT | PREPAYMENT_APPLIED | REFUND | NO_SHOW_FORFEIT |
                  SHIFT_RENT_ACCRUAL | SETTLEMENT_PAYOUT | OWNER_OVERRIDE | CORRECTION_REVERSAL |
                  SALARY_ACCRUAL
LedgerAccountType CLINIC_CASH | CLINIC_BANK | CLINIC_REVENUE | DOCTOR_PAYABLE | PATIENT_CREDIT | RENT_INCOME
ComplaintStatus   OPEN | RESOLVED_ADJUSTED | DISMISSED
ReceiptDelivery   SMS | WHATSAPP_API          ← no tap-to-send value exists, by design
SubscriptionStatus TRIALING | ACTIVE | COMPED | PAST_DUE | READ_ONLY     (changes answer 402, §2c)
BillingInterval   MONTHLY | YEARLY
SubscriptionInvoiceKind   RENEWAL | UPGRADE
SubscriptionInvoiceStatus OPEN | PAID | VOIDED     (an owner never gets VOIDED)
SubscriptionPaymentMethod INSTAPAY | CASH | BANK_TRANSFER | CARD | WALLET     (the last two only through Paymob)
PaymobPurpose      CHECKOUT | SAVE_CARD | CARD_CHARGE
PaymobStatus       PENDING | SUCCEEDED | DECLINED | NOT_SENT | REFUNDED

// Copy-clinic request/response only (not JDL entity enums)
CopyClinicVM.Section   DETAILS | POLICY | STAFF | SERVICES | SHIFTS | COMPENSATION
CopyStaffRowEx.Status  CREATED | ATTACHED_EXISTING_USER
```

---

## 6. Caveat

Shapes here are verified against **source**, not against a running server — the backend has not yet been
booted against MySQL. Serialization is standard Jackson (records → flat objects), so these should hold,
but **confirm with curl on first boot** and report any mismatch so this file gets fixed rather than the
knowledge staying in someone's head.
