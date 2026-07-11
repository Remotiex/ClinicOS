---
name: clinic-multitenancy
description: How to enforce tenant isolation and per-tenant roles in ClinicOS. The tenant is a Clinic; MySQL has no RLS so isolation is enforced in the app layer. Use before creating or querying any clinic-scoped entity, writing any endpoint that reads/writes clinic data, or doing any role/authorization check. Security-critical — a missing tenant constraint leaks one clinic's data to another.
---

# ClinicOS Multi-Tenancy & Per-Tenant Roles

**Tenant = a `Clinic`.** A patient's data, bookings, payments, ledger, staff — all belong to exactly
one clinic. MySQL gives us **no Row-Level Security**, so tenant isolation is entirely the
application's responsibility. Getting this wrong leaks one clinic's data to another — treat every
clinic-scoped query as security-critical.

## The identity model (already in the schema)
- `User` (JHipster built-in) ↔ `UserProfile` — one human, one login (phone+OTP).
- `ClinicMember` links a `UserProfile` to a `Clinic` with:
  - `role: MemberRole` ∈ { **OWNER, DOCTOR, RECEPTIONIST** }
  - `status: MemberStatus` ∈ { ACTIVE, DEACTIVATED }
- A user can be a member of **many** clinics (a doctor works across clinics), with a **different role
  per clinic**. So "who are you" is not enough — it's always "who are you **in this clinic**".

### Two distinct authorization layers — do not conflate them
1. **Platform layer (Spring authorities):** `ROLE_ADMIN` = ClinicOS **super-admin** (the internal
   React dashboard operator / concierge). `ROLE_USER` = any authenticated app user. This is what
   `@PreAuthorize("hasAuthority('ROLE_ADMIN')")` and `AuthoritiesConstants` control.
2. **Tenant layer (ClinicMember.role):** OWNER / DOCTOR / RECEPTIONIST **within a specific clinic**.
   This is domain data, NOT a Spring authority. Never model tenant roles as Spring authorities.

## Clinic-scoped entities (must always be tenant-filtered)
Any entity with a `Clinic` relationship, and anything reachable only through them. Currently:
`Booking, BookingLine, BookingEvent, Payment, Receipt, PaymentComplaint, LedgerAccount,
LedgerTransaction, LedgerEntry, ClinicMember, ServiceItem, ShiftTemplate, ShiftInstance,
CompensationAgreement, ClinicPolicy, ClinicMessage, WaitlistEntry, SubstitutionOffer, DayClose,
AuditLog, PatientAccount, PatientProfile`.
(Non-scoped / global: `Clinic` itself, `User`, `UserProfile`, `ExternalLocation` (doctor-owned),
`Authority`.)

**Patient identity is per-clinic by design** (privacy + Egypt PDPL 151/2020): there is no
cross-clinic patient graph. Never join patients across clinics.

## Rule 1 — the two request shapes
- **Client API (Expo app):** always operates in the context of exactly ONE clinic that the caller is
  an ACTIVE member of. Resolve the clinic from the request (path/header) and **verify membership**
  before doing anything. Every read/write is constrained to that `clinicId`.
- **Super-admin dashboard (`ROLE_ADMIN`):** may operate **cross-tenant** (concierge onboarding,
  support, platform reports). These endpoints bypass the per-member clinic scope but must be gated
  with `hasAuthority('ROLE_ADMIN')` and audited. Keep them under distinct `/api/admin/...` (or the
  generated admin endpoints) — never let a client-API endpoint silently read across clinics.

## Rule 2 — enforce tenancy in the data layer, before business logic
Preferred mechanism (to build if not present — this is a Week-1 checklist item): a Hibernate
**`@Filter("clinicFilter")`** defined on every clinic-scoped entity and **enabled per request** from
the caller's membership, so ordinary queries are automatically constrained.

```java
// on each clinic-scoped @Entity
@FilterDef(name = "clinicFilter", parameters = @ParamDef(name = "clinicId", type = Long.class))
@Filter(name = "clinicFilter", condition = "clinic_id = :clinicId")

// enabled once per request (e.g. a servlet Filter / interceptor / aspect), AFTER resolving
// and verifying the caller's membership for the target clinic:
session.enableFilter("clinicFilter").setParameter("clinicId", currentClinicId);
```

Enable the filter **before** any business logic runs. Do not rely on remembering to add
`where clinic = ?` in each query — that is the failure mode this exists to prevent.

## Rule 3 — custom queries (the `Ex` pattern) must STILL be tenant-safe
The Hibernate filter does not apply to native queries or to `clinicId` you accept from the client.
In any `...RepositoryEx` / `...ServiceEx`:
- Never trust a `clinicId` from the request body/param as authorization — verify the caller has an
  ACTIVE `ClinicMember` for it first.
- For native/`@Query` SQL, include the `clinic_id = :clinicId` predicate explicitly.
- Bulk/aggregate/report queries are the easiest place to leak — double-check the tenant predicate.

## Rule 4 — role checks (per-tenant). Money visibility is the sharpest boundary.
Authorize on the caller's `MemberRole` **for the target clinic**, plus `MemberStatus = ACTIVE`.
Precise data boundaries (from requirements §2 + data-model §4 RLS sketch — implement in the app layer
since there's no MySQL RLS):

- **OWNER** — everything *within the clinic*: all doctors' schedules, all financials/ledger,
  settlement reports, complaint resolution, overrides (mandatory reason), price lists, clinic
  settings, staff management (deactivate, never delete). If the owner also practices, his own
  earnings appear as one more doctor row, visually separated.
- **RECEPTIONIST** — desk ops only: bookings, queue, check-in, record payments, mark no-shows, send
  notifications. **Explicitly blocked from:** `CompensationAgreement`, settlement/split views, doctor
  comp terms, and `PaymentComplaint` (owner-only). May write `Payment`/ledger via her posting actions
  but **cannot read** the resulting splits. She is the **audited party** — cannot self-send receipts
  and cannot see complaints filed against her (see `clinic-financials`).
- **DOCTOR** — own shifts, own queue, own patients' visit history, and **own money only**: his
  `LedgerAccount(type=DOCTOR_PAYABLE, doctor_member_id = his membership)` and settlement. Must
  **never** see clinic totals or another doctor's payables. Filter every financial read to his own
  `doctorMemberId`.
- **Super-admin (`ROLE_ADMIN`)** — platform ops only (concierge onboarding, support, cross-tenant
  reports). Not a clinic role; never a substitute for a membership check on client-API endpoints.

Put role/membership checks in the `...ServiceEx` (or a small authorization helper), not scattered in
controllers. **Deny by default.** Every money-touching action is audit-logged (NFR-06).

## Rule 5 — the doctor's personal space is NOT clinic-scoped
`ExternalLocation` (doctor-owned hospitals) and `Operation` (personal surgeries) have **no clinic**
and are keyed by the owning user, not a tenant. Isolate them by **owner user**, not `clinicFilter`:
- A doctor's consolidated dashboard reads each clinic's `DOCTOR_PAYABLE` **under his own membership**
  — it never crosses another clinic's isolation, and settlements never net across clinics.
- Operation fees are personal income records only — they **never** enter any clinic ledger.
- Clinic A's owner must see **nothing** about the doctor's activity at clinic B or his operations.

## Checklist before shipping a clinic-scoped feature
- [ ] Which surface — client API (single-tenant) or admin dashboard (cross-tenant)? Endpoint path
      and guard match that choice (`/api/ex/...` vs `/api/admin/...`).
- [ ] Caller's ACTIVE `ClinicMember` for the target clinic is verified before any data access.
- [ ] Every query on a clinic-scoped entity is constrained by `clinicId` (via `clinicFilter` or an
      explicit predicate in native/custom SQL).
- [ ] Authorization uses `MemberRole` for THAT clinic, not a Spring authority (except super-admin).
- [ ] No cross-clinic patient join; no `clinicId` trusted from the client without a membership check.
- [ ] Sensitive actions (overrides, cross-tenant admin reads, deactivations) are written to `AuditLog`.
