# Patient Fields — what the backend can save

For the FE (Expo app) team. Single source of truth for **every field on a patient** the backend
persists, which surface can write it, and its constraints. For endpoint flows (when to call what) see
`fe-integration-guide-booking-queue.md` §3.1; for the raw DTO shapes see `api-field-reference.md`.

## The two entities

A "patient" is really two things (FR-41 family profiles):

- **`PatientAccount`** — the **phone**. One per phone number, per clinic.
- **`PatientProfile`** — the **person**. Several profiles can share one account (a mother booking for
  her kids). Visit history, no-show counts, and `fileNumber` are all **per profile**, not per phone.

Both are **clinic-scoped** — a patient's identity never crosses clinics, even for the same phone number
(Egypt PDPL 151/2020; see the `clinic-multitenancy` rules). There is no cross-clinic patient search.

## `PatientAccount` fields

| Field | Type | Required | Constraints | Set by |
|---|---|---|---|---|
| `phone` | String | ✅ | max 20 chars. Server **normalizes** any Egyptian format (`01001234567`, `+2010…`, `002010…`) to a canonical form before storing/matching. | Client API (indirectly — see below) |
| `isBlocked` | Boolean | ✅ | defaults to `false` on account creation | **Admin dashboard only** |
| `blockReason` | String | optional | max 255 chars | **Admin dashboard only** |

**The client API never creates or edits a `PatientAccount` directly.** It's always found-or-created as
a side effect of `POST /patients` (a quick-create profile post): if the phone already has an account in
this clinic, that account is reused (and the new profile is attached to it); otherwise one is created
with `isBlocked=false`. There is currently no client-facing way to block a patient or set a
`blockReason` — that's an owner/admin action (FR-39), done through the generated admin CRUD
(`/api/patient-accounts`), not the `Ex` API.

## `PatientProfile` fields

| Field | Type | Required | Constraints | Set by |
|---|---|---|---|---|
| `fullName` | String | ✅ | max 120 chars | Client API |
| `birthYear` | Integer | optional | 1900–2030 | Client API |
| `gender` | String | optional | max 10 chars, **free text**, not an enum (send whatever the UI collects, e.g. `"F"` / `"M"`) | Client API |
| `fileNumber` | String | optional | max 40 chars. **No uniqueness constraint** — see below. | Client API |
| `clientId` | UUID | optional | globally unique if present; offline idempotency key (§5 of the booking-queue guide) — replaying the same `clientId` returns the existing profile instead of creating a duplicate | Client API (device-generated) |

### `fileNumber` — the clinic's own patient file/registry number

Added 2026-07-15. This is the clinic's pre-existing paper-file or internal registry number
(**رقم الملف**) — plumbing for clinics that already number their patients and want that number to
show up next to the digital record, not a system-generated ID.

- **Optional.** Many profiles will have `fileNumber: null`, especially early in a clinic's onboarding
  or for patients who never had a paper file.
- **No DB-level uniqueness.** Two different clinics can both have a patient numbered `"1"` (they're
  different tenants), and — deliberately — the same clinic isn't blocked from reusing a number either
  (a pre-existing paper backlog may not be cleanly numbered). If a clinic wants "no duplicates" enforced
  in the UI, that validation currently belongs on the **FE** (e.g. warn-on-duplicate in the create form),
  not the server.
- **Not searched.** `GET /patients/search?q=` matches name or phone only; it does **not** match on
  `fileNumber` yet. If product wants "search by file number" that's a follow-up, not assumed here.
- Column: `patient_profile.file_number varchar(40) NULL`.

## Where each field is visible (read side)

| DTO | Returned by | Has `fileNumber`? |
|---|---|---|
| `PatientDtoEx` (→ `ProfileDtoEx[]`) | `GET /patients?phone=`, `POST /patients` | ✅ |
| `PatientSearchRowDtoEx` | `GET /patients/search?q=`, `GET /patients/list` | ✅ |
| `PatientRecordDtoEx` | `GET /patients/profiles/{profileId}` | ✅ |

### `GET /patients/list` — paginated browse (added 2026-07-15)

There was no way to page through **every** patient in a clinic — `search` requires a query and caps out
at 25 rows, and `lookup` needs an exact phone. `list` is for a plain "all patients" screen (e.g. an
alphabetical browse with no query typed yet). Any active clinic member.

```
GET /api/ex/clinics/{clinicId}/patients/list?page=0&size=20&sort=fullName,asc
```

Standard Spring Data pagination — `page` / `size` / `sort` query params, default sort `fullName` asc,
default `size=20`. Returns a `Page<PatientSearchRowDtoEx>` (embedded JSON, not `Link` headers):

```jsonc
{
  "content": [ { "profileId": 31, "fullName": "يوسف حسن", "fileNumber": "1205", /* …same shape as
                 PatientSearchRowDtoEx… */ } ],
  "totalElements": 3, "totalPages": 1, "number": 0, "size": 20, "numberOfElements": 3,
  "first": true, "last": true
}
```

Each row carries the same no-show badge / completed-visit counts as `search` — same row component can
render both screens. Tenant-checked and rejects like every other endpoint here: `401` unauthenticated,
`403` not a member of `{clinicId}`.

All three are clinic-scoped and require an ACTIVE `ClinicMember` (any role) for the target clinic — see
`clinic-multitenancy`. None of them expose fields beyond what's listed above and in
`api-field-reference.md`; there is no hidden/internal patient data.

## Two API surfaces — same fields, different rules

Per this repo's split (see root `CLAUDE.md`):

1. **Client API** (`/api/ex/clinics/{clinicId}/patients`, what the Expo app calls) — single-tenant,
   scoped to the caller's clinic membership. Can create/read; **cannot** block a patient or set
   `blockReason`. This is the surface documented above and in the booking-queue guide.
2. **Super-admin dashboard** (generated CRUD at `/api/patient-accounts` / `/api/patient-profiles`) —
   cross-tenant, `ROLE_ADMIN` only, every field editable including `isBlocked`/`blockReason`. Not for
   the Expo app; internal concierge/support tooling only.

## Sending `fileNumber` from the client

```jsonc
// POST /api/ex/clinics/{clinicId}/patients
{
  "phone": "01001234567",
  "fullName": "يوسف حسن",
  "birthYear": 2019,
  "gender": "M",
  "fileNumber": "1205",        // optional — omit or send null if the clinic hasn't assigned one
  "clientId": "3f2b…-uuid"     // optional, offline idempotency
}
```

There is currently **no update endpoint** for an existing profile in the client API (only quick-create
+ read). If a clinic needs to attach a `fileNumber` to a patient created before this field existed, that
has to go through the admin dashboard until an edit endpoint is built.
