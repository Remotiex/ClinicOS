# Clinic Management Platform — Data Model (v1.0)

Companion to the Requirements Document v1.0. PostgreSQL, multi-tenant with Row-Level Security. All money in EGP as `NUMERIC(12,2)`. All tables carry `created_at`, `updated_at`; tenant tables carry `clinic_id` under RLS unless marked **[personal]** (doctor-owned, no clinic).

---

## 1. Design Principles

1. **The ledger is append-only truth.** No balance columns anywhere. Every financial fact is an immutable double-entry transaction; corrections are reversals. Balances and settlements are queries.
2. **Allocation happens at posting time.** When a payment is recorded, the doctor/clinic split is computed from the compensation agreement *effective that day* and written into the ledger entries immediately. Changing an agreement later never rewrites history.
3. **One state machine, one entity.** A booking and its visit are the same row moving through states — no booking→visit handoff to lose data in.
4. **Two worlds, one login.** Clinic data (RLS by clinic) and the doctor's personal space (operations, external locations — keyed by user, no clinic) never join except in the doctor's own consolidated views.
5. **Offline-born rows carry client UUIDs.** Every mutable-from-mobile table has `client_id UUID UNIQUE` for idempotent sync.

---

## 2. Booking State Machine

```
                              ┌────────────────┐
 (link, prepay required) ──▶  │ pending_payment │──expire──▶ expired
                              └───────┬────────┘
                                      │ screenshot uploaded + verified
                              ┌───────▼─────────┐
 (link, approval mode) ────▶  │ pending_approval │──reject──▶ rejected
                              └───────┬─────────┘──expire──▶ expired
                                      │ approve
 (receptionist / auto) ───▶   ┌───────▼───┐
                              │ confirmed │◀──────── waitlist promotion (accepted offer)
                              └───┬───────┘
        patient cancels ◀─────────┤
   (cancelled_patient)            │ check-in
        clinic/doctor cancels ◀───┤
   (cancelled_clinic)         ┌───▼────────┐
                              │ checked_in │──── skip/return stays here (queue_position changes)
                              └───┬────────┘
                                  │ doctor taps next
                              ┌───▼─────┐
                              │ in_room │
                              └───┬─────┘
                                  │ doctor/receptionist taps "next" (never blocked by payment)
                              ┌───▼────┐
                              │ served │   patient out of the room; payment happens at the desk
                              └───┬────┘   in parallel with the next patient's in_room
                                  │ checkout recorded (or closed with balance due)
                              ┌───▼──┐
                              │ done │
                              └──────┘
   confirmed ──shift ends, never checked in──▶ no_show
```

**States:** `pending_payment`, `pending_approval`, `confirmed`, `checked_in`, `in_room`, `served`, `done`, `no_show`, `cancelled_patient`, `cancelled_clinic`, `rejected`, `expired`.

**Rules:**
- Terminal: `done`, `no_show`, `cancelled_*`, `rejected`, `expired`.
- **Clinical flow never waits for money:** `in_room → served` is triggered by "next" alone. Checkout (`served → done`) records payment — or closes with an outstanding balance (visit payment posted against `patient_credit` as a receivable), so a patient who leaves without paying shows as debt on his profile and in end-of-day close, not as a stuck queue row. Shift close warns on any `served` visits without checkout.
- Every transition writes `booking_events` (actor, from, to, reason, timestamp) — this *is* the audit trail for bookings.
- `cancelled_clinic` covers doctor shift-cancel, capacity cut, and substitution-declined; `cancellation_reason` distinguishes them because refund policy differs (clinic-cancelled ⇒ always full refund/credit).
- Substitution (FR-43) is **not** a state: the booking stays `confirmed`, a `substitution_offers` row tracks the patient's stay/cancel response; "cancel" transitions to `cancelled_clinic`.
- No-show is proposed automatically at shift close, confirmed by receptionist (or auto after N hours, per clinic config).

---

## 3. Entity Catalog

### 3.1 Identity & Tenancy

```sql
users (
  id UUID PK, phone TEXT UNIQUE NOT NULL,        -- OTP login (OR-02)
  full_name TEXT, is_platform_admin BOOL DEFAULT false
)

clinics (
  id UUID PK, name TEXT, slug TEXT UNIQUE,       -- public link /{slug}
  address TEXT, phone TEXT, whatsapp_number TEXT,
  settings JSONB          -- queue_policy: strict_number|arrival_order,
)                         -- confirmation_mode: auto|approval, pending_ttl_minutes,
                          -- no_show_auto_hours, first_visit_fee_scope: clinic|doctor|none

clinic_members (
  id UUID PK, clinic_id FK, user_id FK,
  role TEXT CHECK (role IN ('owner','doctor','receptionist')),
  status TEXT CHECK (status IN ('active','deactivated')),   -- FR-49: deactivate, never delete
  UNIQUE (clinic_id, user_id, role)
)
```
A user holds different roles across clinics (FR-55). A doctor is `clinic_members(role='doctor')` + a `compensation_agreements` row.

### 3.2 Patients

```sql
patient_accounts (           -- the phone: OTP, policy acceptance, blocking
  id UUID PK, clinic_id FK, phone TEXT NOT NULL,
  is_blocked BOOL DEFAULT false, block_reason TEXT,
  UNIQUE (clinic_id, phone)
)

patient_profiles (           -- the person (FR-41): history is per profile
  id UUID PK, clinic_id FK, account_id FK,
  full_name TEXT NOT NULL, birth_year INT, gender TEXT,
  client_id UUID UNIQUE      -- offline quick-create
)
```
Patient identity is **per clinic** (privacy: no cross-clinic patient graph). First-visit detection (FR-64): `NOT EXISTS (bookings WHERE profile_id = X AND state = 'done' AND <scope filter>)`.

### 3.3 Scheduling & Queue

```sql
shift_templates (            -- "Dr. Sara — Sat & Tue 11:00–14:00, cap 20"
  id UUID PK, clinic_id FK, doctor_member_id FK,
  weekday INT, start_time TIME, end_time TIME,
  capacity INT, booking_mode TEXT DEFAULT 'number',   -- number | slots (Phase 2)
  active BOOL
)

shift_instances (            -- materialized per date, on first booking or day-open
  id UUID PK, clinic_id FK, template_id FK, doctor_member_id FK,
  date DATE, start_time TIME, end_time TIME,
  capacity INT,              -- copied; mid-shift cut edits this + manual cancels (FR-45)
  status TEXT CHECK (status IN ('scheduled','open','closed','cancelled')),
  replaced_doctor_id FK NULL,                         -- FR-43: who was planned; doctor_member_id is who treats
  next_queue_number INT DEFAULT 1,                    -- atomic assignment (FR-48)
  UNIQUE (template_id, date)
)

bookings (
  id UUID PK, clinic_id FK, shift_instance_id FK,
  profile_id FK, account_id FK,
  state TEXT NOT NULL,                                -- section 2
  queue_number INT, queue_position INT,               -- number fixed; position mutable (skip/return, FR-16)
  visit_type_service_id FK,                           -- كشف / استشارة / procedure
  parent_booking_id FK NULL,                          -- استشارة → its كشف (FR-04)
  source TEXT CHECK (source IN ('receptionist','link','walk_in','waitlist')),
  is_overbook BOOL DEFAULT false,                     -- FR-08, logged
  policy_version_id FK NULL,                          -- what the patient accepted (FR-34)
  expires_at TIMESTAMPTZ NULL,                        -- pending TTL
  client_id UUID UNIQUE,
  UNIQUE (shift_instance_id, queue_number)
)

booking_events (
  id BIGSERIAL PK, clinic_id FK, booking_id FK,
  from_state TEXT, to_state TEXT, actor_user_id FK NULL,  -- NULL = patient via link / system
  actor_kind TEXT CHECK (actor_kind IN ('user','patient','system')),
  reason TEXT, meta JSONB, at TIMESTAMPTZ
)

waitlist_entries (
  id UUID PK, clinic_id FK, shift_instance_id FK, profile_id FK,
  position INT, status TEXT CHECK (status IN ('waiting','offered','accepted','declined','expired')),
  offer_expires_at TIMESTAMPTZ, UNIQUE (shift_instance_id, profile_id)
)

substitution_offers (        -- FR-43
  id UUID PK, clinic_id FK, booking_id FK, shift_instance_id FK,
  substitute_member_id FK, price_delta NUMERIC(12,2),
  response TEXT CHECK (response IN ('pending','stay','cancel')), responded_at TIMESTAMPTZ
)
```

**Atomic number assignment (FR-48):**
```sql
UPDATE shift_instances SET next_queue_number = next_queue_number + 1
WHERE id = $1 AND next_queue_number <= capacity
RETURNING next_queue_number - 1 AS my_number;   -- 0 rows ⇒ full ⇒ offer waitlist
```
Single-statement, race-free across all channels. Offline receptionist bookings get provisional numbers (`queue_number NULL` + client ordering) and are assigned real numbers at sync; conflicts surface in the queue screen for one-tap reorder.

### 3.4 Services & Pricing

```sql
services (
  id UUID PK, clinic_id FK, doctor_member_id FK NULL,  -- NULL = clinic-level (e.g. file fee)
  kind TEXT CHECK (kind IN ('kashf','esteshara','procedure','file_fee','other')),
  name_ar TEXT, price NUMERIC(12,2),
  followup_window_days INT NULL,                       -- on kashf: how long استشارة applies
  followup_price NUMERIC(12,2) NULL,                   -- 0 = free follow-up
  active BOOL
)

booking_services (           -- lines on a visit (FR-44 mid-visit additions)
  id UUID PK, clinic_id FK, booking_id FK, service_id FK,
  price_at_time NUMERIC(12,2),                         -- frozen copy
  discount NUMERIC(12,2) DEFAULT 0, discount_reason TEXT,
  added_by_user_id FK, client_id UUID UNIQUE
)
```

### 3.5 Compensation

```sql
compensation_agreements (
  id UUID PK, clinic_id FK, doctor_member_id FK,
  model TEXT CHECK (model IN ('percentage','shift_rent','salary','hybrid')),
  params JSONB NOT NULL,
  -- percentage: {"doctor_pct": 60, "by_kind": {"procedure": 70}}
  -- shift_rent: {"rent_per_shift": 500, "collection_by": "clinic"|"doctor"}   -- FR-53
  -- salary:     {"monthly": 8000, "show_per_visit": false}                     -- FR-54
  -- hybrid:     {"monthly": 4000, "doctor_pct_above": {"threshold": 20000, "pct": 30}}
  effective_from DATE NOT NULL, effective_to DATE NULL,
  UNIQUE (clinic_id, doctor_member_id, effective_from)
)
```
Time-sliced: the agreement in force on the visit date drives posting-time allocation (Principle 2).

### 3.6 Ledger (double-entry)

```sql
ledger_accounts (
  id UUID PK, clinic_id FK,
  type TEXT CHECK (type IN (
    'clinic_cash',           -- physical drawer + clinic wallets
    'clinic_revenue',        -- clinic's earned share
    'doctor_payable',        -- owed to/by a doctor (per doctor; sign = direction, FR-53)
    'patient_credit',        -- prepayments & credits (per account)
    'rent_income'            -- shift rents earned by clinic
  )),
  doctor_member_id FK NULL, patient_account_id FK NULL,
  UNIQUE (clinic_id, type, doctor_member_id, patient_account_id)
)

ledger_transactions (
  id UUID PK, clinic_id FK,
  kind TEXT CHECK (kind IN (
    'visit_payment','prepayment','prepayment_applied','refund',
    'no_show_forfeit','shift_rent_accrual','settlement_payout',
    'owner_override','correction_reversal','salary_accrual'
  )),
  booking_id FK NULL, shift_instance_id FK NULL,
  reverses_transaction_id FK NULL,                     -- reversals point at the original
  override_reason TEXT NULL,                           -- FR-47: mandatory when kind=owner_override
  created_by_user_id FK, at TIMESTAMPTZ,
  client_id UUID UNIQUE
)

ledger_entries (
  id BIGSERIAL PK, clinic_id FK, transaction_id FK, account_id FK,
  amount NUMERIC(12,2) NOT NULL,      -- signed; SUM(amount) per transaction MUST = 0 (enforced by trigger)
  memo TEXT
)
```

**Worked examples**

*Visit payment, 400 EGP cash, doctor on 60%:*
```
clinic_cash        +400
clinic_revenue     −160
doctor_payable     −240      (clinic owes doctor 240)
```

*Prepayment 200 via Instapay screenshot, later applied at check-in:*
```
prepayment:          clinic_cash +200 | patient_credit −200
prepayment_applied:  patient_credit +200 | clinic_revenue −80 | doctor_payable −120
```

*Shift rent 500, collection_by = clinic (clinic collected 3,000 of the renting doctor's visits that day):*
```
visit payments post: clinic_cash +3000 | doctor_payable −3000   (100% his)
rent accrual:        doctor_payable +500 | rent_income −500
⇒ doctor_payable balance −2500: clinic owes doctor 2,500        (FR-53 direction)
```

*No-show forfeit 100 (policy: split 50/50):*
```
patient_credit +100 | clinic_revenue −50 | doctor_payable −50
```

*Settlement payout (owner hands doctor 12,400):*
```
doctor_payable +12400 | clinic_cash −12400
```

Settlement report (FR-21) = entries on `doctor_payable(doctor)` over the period, grouped by transaction kind; the dispute pack (FR-46) is the same query joined to bookings and receipts. End-of-day close (FR-20) compares counted cash to `clinic_cash` movement for the day, discrepancy stored in `day_closes`.

```sql
day_closes (
  id UUID PK, clinic_id FK, date DATE UNIQUE(clinic_id,date),
  expected_cash NUMERIC(12,2), counted_cash NUMERIC(12,2),
  discrepancy NUMERIC(12,2), closed_by FK, note TEXT
)
```

### 3.7 Payments, Receipts, Complaints

```sql
payments (                   -- the operational act; each posts one ledger transaction
  id UUID PK, clinic_id FK, booking_id FK, transaction_id FK,
  method TEXT CHECK (method IN ('cash','instapay','wallet','card_pos')),
  amount NUMERIC(12,2), proof_key TEXT NULL,           -- transfer screenshot in the private S3 bucket
  verified_by_user_id FK NULL, client_id UUID UNIQUE
)

receipts (                   -- FR-56/59: versioned, numbered, patient-facing
  id UUID PK, clinic_id FK, payment_id FK,
  receipt_no BIGINT,                                   -- per-clinic sequence
  version INT DEFAULT 1, supersedes_receipt_id FK NULL,
  amount NUMERIC(12,2), lines JSONB,                   -- price → discount → paid, per service
  public_token TEXT UNIQUE,                            -- unguessable URL for patient view
  delivery TEXT CHECK (delivery IN ('sms','whatsapp_api')),   -- NEVER tap-to-send
  delivered_at TIMESTAMPTZ, message_id FK
)

payment_complaints (         -- FR-58: owner-only visibility (RLS: role = owner)
  id UUID PK, clinic_id FK, receipt_id FK,
  claimed_amount NUMERIC(12,2), note TEXT,
  status TEXT CHECK (status IN ('open','resolved_adjusted','dismissed')),
  resolved_by FK NULL, resolution_transaction_id FK NULL
)
```

### 3.8 Policy & Messaging

```sql
clinic_policies (            -- FR-34: versioned, structured
  id UUID PK, clinic_id FK, version INT,
  content JSONB,   -- {prepay: {required, amount|pct}, no_show: {forfeit_full|deduct},
                   --  cancel: {free_before_hours, after: deduct|credit_only},
                   --  refund: {method, within_hours}, arrival: {grace_minutes}}
  active BOOL, UNIQUE (clinic_id, version)
)
-- bookings.policy_version_id + booking_events record acceptance (checkbox + timestamp)

messages (                   -- FR-31: every outbound = a metered row
  id UUID PK, clinic_id FK,
  channel TEXT CHECK (channel IN ('sms','whatsapp_api','tap_to_send')),
  purpose TEXT,              -- receipt | booking_confirm | queue_nudge | broadcast | otp | waitlist_offer ...
  to_phone TEXT, template_key TEXT, params JSONB,
  status TEXT CHECK (status IN ('composed','queued','sent','delivered','failed')),
  cost NUMERIC(12,4) DEFAULT 0,                        -- 0 for tap_to_send
  booking_id FK NULL
)
```
Monthly messaging statement (OR-03) = `SUM(cost) GROUP BY channel, purpose`.

### 3.9 Doctor Personal Space **[personal — no clinic_id, RLS by owner_user_id]**

```sql
external_locations (id UUID PK, owner_user_id FK, name TEXT, area TEXT)          -- hospitals (FR-61)

operations (                 -- FR-60..63
  id UUID PK, owner_user_id FK, external_location_id FK,
  starts_at TIMESTAMPTZ, duration_min INT,
  operation_type TEXT, patient_name TEXT,              -- free text, never a platform patient
  fee NUMERIC(12,2) NULL,                              -- personal record only, no ledger
  notes TEXT, client_id UUID UNIQUE
)
```
Personal calendar = union of `operations` + the doctor's `shift_instances` across clinics (read via his memberships). Conflict flag (FR-62): time-overlap query at write time + nightly job. Consolidated dashboard (FR-55) reads each clinic's `doctor_payable` balance under his own membership — never crossing clinics' RLS for anyone else.

### 3.10 Audit

```sql
audit_log (                  -- NFR-06: money & config mutations beyond booking_events
  id BIGSERIAL PK, clinic_id FK, actor_user_id FK,
  entity TEXT, entity_id UUID, action TEXT, before JSONB, after JSONB, at TIMESTAMPTZ
)
```

---

## 4. RLS Sketch

- Every tenant table: `clinic_id IN (SELECT clinic_id FROM clinic_members WHERE user_id = auth.uid() AND status='active')`.
- Role predicates on top: receptionist blocked from `compensation_agreements`, `ledger_*` reads except her own posting actions, `payment_complaints`, settlement views; doctor's `ledger_*` reads filtered to `doctor_member_id = his membership`; owner sees all within the clinic.
- Personal tables: `owner_user_id = auth.uid()`. Patient-facing surfaces (booking link, receipt view) use scoped tokens, not user sessions.

## 5. Sync Model (NFR-02, summary)

Mobile keeps today's shift instances, queue, profiles-by-recent, and price list in a local store. Mutations queue with `client_id`; server upserts idempotently. Conflict policy: last-write-wins on scalar fields + `booking_events`/`audit_log` retain every attempt; provisional queue numbers resolved at sync (3.3). Payments recorded offline post their ledger transaction at sync time with the agreement effective on the **visit date**, not sync date.

## 6. Open Items for Engineering Design (not blocking)

1. Receipt/OTP sender infrastructure choice (SMS aggregator vs WhatsApp Cloud API onboarding per clinic).
2. File storage for screenshots (S3-compatible; signed URLs; retention policy).
3. Whether `shift_instances` materialize on booking-demand or nightly cron (lean: on-demand with advisory lock).
4. Settlement "statement" snapshot table vs pure query (lean: snapshot on payout for immutability of what was shown).
