# ClinicOS — project rules for Claude

## What this is

SaaS for **small private clinics in Egypt** — reservations, queueing, and doctor↔owner financial
settlements. **Multi-tenant** (tenant = a Clinic). Arabic-first (Egyptian), RTL, mobile-first.
Domain docs in `docs/`: `project-context.md` (decisions & stack), `clinic-requirements.md` (64 FRs +
RBAC matrix), `clinic-data-model.md` (state machine, ledger, entities), `receptionist-screen-map.md`.
Note: the data-model doc's Postgres/RLS/UUID design predates the **decided** stack below — MySQL,
app-layer tenancy, JHipster `Long` IDs, `clientId` UUID for offline idempotency, `BigDecimal` money.

Stack: JHipster **Spring Boot + MySQL** monolith (backend package `com.remotiex.clinicos`) with a
generated **React** admin dashboard (`src/main/webapp/app`). Schema is generated from `ClinicOS.jdl`.

## This repo = backend + super-admin dashboard. Think in TWO consumers.

The patient/receptionist/doctor app is a **separate Expo (React Native) app** that talks to this
backend over HTTP. So for **every feature**, design for two surfaces:

1. **Client API** — endpoints the Expo app calls, scoped to ONE tenant + the caller's role.
2. **Super-admin dashboard** — the internal React back-office, cross-tenant, for the platform admin.
   Ask "what's the API for the client, and what's the dashboard for the super admin?" before building.

## Skills — load the matching one before you code

- **`jhipster-ex-extensions`** — never edit generated files; add custom code via the `Ex` pattern
  (backend + frontend). Load before writing ANY hand-written code.
- **`clinic-multitenancy`** — tenant isolation + per-tenant roles (OWNER/DOCTOR/RECEPTIONIST) +
  super-admin. Load before any clinic-scoped entity, query, or endpoint. **Security-critical.**
- **`clinic-financials`** — double-entry ledger invariants, settlements, and anti-fraud receipts.
  Load before touching payments, ledger, receipts, or settlements.
- **`booking-lifecycle`** — the 12-state Booking state machine, legal transitions, queueing (atomic
  numbers, skip/return), no-shows, cancellations, substitution. Load before touching booking state,
  the queue, or check-in/next flows.

## Hard invariants (always apply)

- **Tenancy before business logic.** Every clinic-scoped query/endpoint must be constrained to the
  caller's clinic membership. MySQL has no RLS → isolation lives in the app layer. Never write a
  query over a clinic-scoped entity without a tenant constraint. (Details: `clinic-multitenancy`.)
- **Roles are per-tenant.** A user's role comes from `ClinicMember` (OWNER/DOCTOR/RECEPTIONIST) for
  a given Clinic — NOT from Spring authorities. Spring authorities are for the ClinicOS team only: `ROLE_ADMIN`,
  `ROLE_OPS` and `ROLE_MANAGEMENT`, plus `…_PENDING` until a temporary password is replaced
  (`AuthoritiesConstantsEx`).
- **Ledger has one write path.** All ledger writes go through a single `@Transactional` posting
  service that guarantees debits+credits sum to 0. Corrections are reversals, never edits/deletes.
  (Details: `clinic-financials`.)
- **Receipts are system-sent, never tap-to-send.** The receptionist is the audited party; a payment
  receipt is emitted by the system on every recorded payment. Mismatch complaints route to the OWNER.
- **Offline idempotency.** Client writes carry a `clientId` UUID; upserts must be idempotent on it.
- **Arabic/RTL first.** User-facing strings are i18n keys (Egyptian Arabic primary, `ar-ly`); numbers
  are Arabic-Indic in UI. Never hard-code user-facing copy.
- **Money/quantities:** use `BigDecimal`, never floating point.
- **Spec is CLOSED at v1.0** — new ideas go to the backlog, not into scope. Don't gold-plate.

## The "Ex" extension pattern (never edit generated files)

JHipster **overwrites** generated files on entity regeneration. All custom code goes in NEW files
suffixed **`Ex`** (external), named after their generated sibling (types with no counterpart still
get `Ex`, e.g. `AppointmentQueryRepository` → `AppointmentQueryRepositoryEx`):

**New entity: add its name to `.yo-resolve` first, then import the JDL.** Otherwise JHipster generates a REST
endpoint for it that any signed-in user, including a receptionist, can read and write. After editing the JDL or
any file outside `ex`, run `scripts/check-regeneration.sh`: it regenerates in a temporary copy and fails if our
work would be lost. After removing generated code, add its path to `.yo-resolve` so it stays removed.

**Access rules** for `/api/ex` paths that need no sign-in, and for `/api/admin/ex/**`, go in
`config/ex/SecurityConfigurationEx`, never in the generated `SecurityConfiguration`.

**Backend** — don't edit `domain/*`, `repository/XxxRepository`, `service/XxxService`,
`service/XxxQueryService`, `web/rest/XxxResource`, mappers/DTOs.

- `Ex` files in an `ex` sub-package (`repository.ex`, `service.ex`, `web.rest.ex`):
  `BookingRepositoryEx`, `BookingServiceEx`, `BookingResourceEx`.
- Custom controllers use base path `/api/ex/...`; keep custom logic out of `domain/` entities.

**Frontend** — don't edit `app/entities/<entity>/*`, the generated aggregators
(`app/entities/routes.tsx`, `reducers.ts`, `menu.tsx`), or `app/shared/model/*.model.ts`.

- Put custom code under `app/ex/`; name components/types `...Ex` and files `.ex.tsx` / `.ex.ts`.
- Custom API calls hit `/api/ex/...`. Wire via `app/ex/routes.tsx` + `app/ex/reducers.ts`; the ONLY
  generated-file edits allowed are two one-time wiring lines in `app/routes.tsx` and
  `app/shared/reducers/index.ts`.

Full procedure and templates: skill **`jhipster-ex-extensions`**.
