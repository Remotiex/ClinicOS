# Patient Fields — what the backend can save

For the FE (Expo app) team. Single source of truth for **every field on a patient** the backend
persists, which surface can write it, its constraints, and how patients are listed/searched/edited.
For endpoint flows (when to call what) see `fe-integration-guide-booking-queue.md` §3.1; for the raw
DTO shapes see `api-field-reference.md`.

## The two entities

A "patient" is really two things (FR-41 family profiles):

- **`PatientAccount`** — the **phone**. One per phone number, per clinic.
- **`PatientProfile`** — the **person**. Several profiles can share one account (a mother booking for
  her kids). Visit history, no-show counts, and `fileNumber` are all **per profile**, not per phone.

Both are **clinic-scoped** — a patient's identity never crosses clinics, even for the same phone number
(Egypt PDPL 151/2020; see the `clinic-multitenancy` rules). There is no cross-clinic patient search.

**Every list/search/lookup endpoint returns ACCOUNTS with their PROFILES nested underneath** — an
account is the unit you page/search over; the family living on it comes along with it. There is no
endpoint that returns a flat list of profiles detached from their account.

## `PatientAccount` fields

| Field | Type | Required | Constraints | Set by |
|---|---|---|---|---|
| `phone` | String | ✅ | max 20 chars. Server **normalizes** any Egyptian format (`01001234567`, `+2010…`, `002010…`) to a canonical form before storing/matching. | Client API (indirectly — see below) |
| `isBlocked` | Boolean | ✅ | defaults to `false` on account creation | **Admin dashboard only** |
| `blockReason` | String | optional | max 255 chars | **Admin dashboard only** |

**The client API never creates or edits a `PatientAccount` directly.** It's always found-or-created as
a side effect of `POST /patients` (a quick-create profile post): if the phone already has an account in
this clinic, that account is reused (and the new profile is attached to it); otherwise one is created
with `isBlocked=false`. There is currently no client-facing way to block a patient, set a
`blockReason`, or move a profile to a **different** account/phone (that would mean merging two
families — not built) — those go through the generated admin CRUD (`/api/patient-accounts`), not the
`Ex` API.

## `PatientProfile` fields

| Field | Type | Required | Constraints | Set by |
|---|---|---|---|---|
| `fullName` | String | ✅ | max 120 chars | Client API (create + edit) |
| `birthYear` | Integer | optional | 1900–2030 | Client API (create + edit) |
| `gender` | String | optional | max 10 chars, **free text**, not an enum (send whatever the UI collects, e.g. `"F"` / `"M"`) | Client API (create + edit) |
| `fileNumber` | String | optional | max 40 chars. **No uniqueness constraint** — see below. | Client API (create + edit) |
| `clientId` | UUID | optional | globally unique if present; offline idempotency key (§5 of the booking-queue guide) — replaying the same `clientId` returns the existing profile instead of creating a duplicate | Client API (device-generated, **create only** — can't be changed by the edit endpoint) |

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
- **Searched, but only via a profile-name/phone match** — see the search behavior below. There's no way
  to search *by* file number yet; if product wants that, it's a follow-up, not assumed here.
- Column: `patient_profile.file_number varchar(40) NULL`. Editable after creation — see below.

## Endpoints — read, search, list, edit

| Endpoint | Returns | Who |
|---|---|---|
| `GET /patients?phone=` | one account + its profiles (`PatientDtoEx`) or `404` | any active member |
| `POST /patients` | account found-or-created, profile added; whole family (`PatientDtoEx`) | OWNER/RECEPTIONIST |
| `GET /patients/search?q=&limit=` | matching accounts, each with **all** its profiles nested (`PatientAccountRowDtoEx[]`, max 25) | any active member |
| `GET /patients/list?page=&size=&sort=` | every account, paginated, same nested shape (`Page<PatientAccountRowDtoEx>`) | any active member |
| `GET /patients/profiles/{profileId}` | one profile's identity + visit history (`PatientRecordDtoEx`) | any active member |
| `PUT /patients/profiles/{profileId}` | edits one profile's own fields, returns `PatientRecordDtoEx` | OWNER/RECEPTIONIST |

### Search and list return ACCOUNTS with profiles nested — not a flat profile list

`PatientAccountRowDtoEx` (added 2026-07-15, replacing the old flat `PatientSearchRowDtoEx`):

```jsonc
{
  "accountId": 12, "phone": "201001234567", "isBlocked": false,
  "profiles": [
    { "profileId": 30, "fullName": "منى حسن", "birthYear": 1990, "gender": "F", "fileNumber": "1204",
      "completedVisits": 4, "noShowCount": 0, "totalBookings": 4, "lastVisitDate": "2026-07-01" },
    { "profileId": 31, "fullName": "يوسف حسن", "birthYear": 2019, "gender": "M", "fileNumber": "1205",
      "completedVisits": 2, "noShowCount": 3, "totalBookings": 5, "lastVisitDate": "2026-06-30" }
  ]
}
```

**Search matches at the account level, then returns the whole family.** `GET /patients/search?q=يوسف`
matches because *one* profile's name matches — but the response includes **both** يوسف and his mother
منى, exactly as if you'd looked her account up by phone. This mirrors how the exact-phone lookup
(`GET /patients?phone=`) already behaves: a hit is never "just the one person," it's "here's the
account and everyone on it," so the receptionist can pick the right family member from one screen.
Matching rule: an account matches if its own `phone` contains `q`, OR any profile on it has a `fullName`
containing `q` (case-insensitive).

`GET /patients/list` is the same shape, paginated, with **no query** — for a plain "browse everyone"
screen. `search` requires `q` and caps at 25 **accounts**; `list` pages through all of them (default
sort `phone` asc, default page size 20). **Pagination counts accounts, not profiles** — a family of 3
occupies one page slot, not three:

```jsonc
{
  "content": [ /* PatientAccountRowDtoEx[] */ ],
  "totalElements": 30, "totalPages": 2, "number": 0, "size": 20, "numberOfElements": 20,
  "first": true, "last": false
}
```

Both are tenant-checked and reject like every other endpoint here: `401` unauthenticated, `403` not a
member of `{clinicId}`.

### Editing a profile

```jsonc
// PUT /api/ex/clinics/{clinicId}/patients/profiles/{profileId}
{ "fullName": "يوسف حسن", "birthYear": 2020, "gender": "M", "fileNumber": "1205" }
```

- Edits **that one profile's own fields only** — `fullName`, `birthYear`, `gender`, `fileNumber`.
- **Cannot move a profile to a different account/phone.** There's no "this number was wrong, it's
  actually a different family" operation — that's a merge, not an edit, and isn't built.
- `fullName` is required (same rule as create). The other three are nullable — send an explicit `null`
  to clear a previously-set value, e.g. clearing a wrong `fileNumber`.
- `clientId` (the offline idempotency key) is **not** editable — it's set once at creation.
- OWNER/RECEPTIONIST only, same as create. `404` if `profileId` doesn't belong to `{clinicId}`.
- Returns the updated `PatientRecordDtoEx` (same shape as the `GET` record) — replace your cached copy
  with the response instead of re-fetching.

## Two API surfaces — same fields, different rules

Per this repo's split (see root `CLAUDE.md`):

1. **Client API** (`/api/ex/clinics/{clinicId}/patients`, what the Expo app calls) — single-tenant,
   scoped to the caller's clinic membership. Can create/read/edit profile fields; **cannot** block a
   patient, set `blockReason`, or move a profile to a different account. This is the surface documented
   above and in the booking-queue guide.
2. **Super-admin dashboard** (generated CRUD at `/api/patient-accounts` / `/api/patient-profiles`) —
   cross-tenant, `ROLE_ADMIN` only, every field editable including `isBlocked`/`blockReason`. Not for
   the Expo app; internal concierge/support tooling only.
