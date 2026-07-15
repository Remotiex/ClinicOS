# Frontend Integration Guide — Clinic Onboarding (v1)

How the **Expo client app** and the **in-repo admin dashboard** talk to the ClinicOS backend for the
first feature: clinic owner signup. Phone/OTP verification is deferred — for now signup captures a
temporary password and login uses JHipster's standard JWT endpoint.

Two surfaces (always think in both):
1. **Client API** — the Expo (React Native) app calls these HTTP endpoints.
2. **Admin dashboard** — the internal React back-office in this repo (`/ex/admin/clinics`), for the
   super-admin.

> **Phase 2 — booking & live queue** (patients, shifts, the desk flow, the queue):
> **[`fe-integration-guide-booking-queue.md`](./fe-integration-guide-booking-queue.md)**
> **Phase 3 — money** (checkout, ledger, anti-fraud receipts, settlements, day-close):
> **[`fe-integration-guide-financials.md`](./fe-integration-guide-financials.md)**
> Read this guide first (auth + how to get `clinicId`), then those in order.
>
> 📌 **Wire shapes, field names and the error envelope:**
> **[`api-field-reference.md`](./api-field-reference.md)** — verified against source. If a guide
> disagrees with it, the reference is right and the guide is a bug.

---

## 1. Base URL & auth model

- Dev base URL: `http://localhost:8080`.
- Auth: **JWT bearer**. After login you get an `id_token`; send it on every authenticated request as
  `Authorization: Bearer <id_token>`.
- Signup and login are **public** (no token). Everything else requires the header.

---

## 2. Client API — Onboarding (signup)

### `POST /api/ex/onboarding`  (public)
Creates, atomically: the owner account (`User` + `UserProfile`), the `Clinic`, and the owner
`ClinicMember(OWNER, ACTIVE)`. Also indexes the clinic into Elasticsearch.

**Request body**
```jsonc
{
  "ownerFullName": "Ahmed Hassan",     // required, ≤100
  "ownerPhone": "01001234567",         // required — any common EG format; server normalizes
  "password": "pass1234",              // required, 4–100 (temporary until OTP ships)
  "clinicName": "Nile Clinic",         // required, ≤120
  "specialty": "Internal Medicine",    // optional
  "address": "12 Tahrir St, Cairo",    // optional
  "clinicPhone": "0223456789",         // optional
  "whatsappNumber": "01001234567",     // optional
  "confirmationMode": "APPROVAL",      // optional enum: AUTO | APPROVAL   (default APPROVAL)
  "queuePolicy": "STRICT_NUMBER"       // optional enum: STRICT_NUMBER | ARRIVAL_ORDER (default STRICT_NUMBER)
}
```

**Success — `201 Created`**
```jsonc
{
  "clinicId": 1,
  "clinicSlug": "nile-clinic",
  "login": "201001234567",   // ← use THIS as the username to authenticate
  "userProfileId": 1,
  "clinicMemberId": 1
}
```

**Phone normalization:** the client may send `01001234567`, `+201001234567`, or `00201001234567` —
the server canonicalizes to digits-only `201001234567` and returns it as `login`. Always authenticate
with the returned `login`, not the raw string the user typed.

**Errors — `400`** (JHipster `application/problem+json`):
| `errorKey`     | Meaning |
|----------------|---------|
| `phonerequired`| phone missing |
| `invalidphone` | not a valid Egyptian mobile (010/011/012/015) |
| `phoneexists`  | already registered |
Plus standard field-validation 400s (e.g. blank `clinicName`, short `password`).

### `POST /api/ex/auth/login`  (public) — phone login **(use this for the owner app)**
Accepts a **raw** Egyptian phone (any format) + password, normalizes the phone server-side, and
returns the JWT. This is the endpoint the Expo "log in with your phone" screen should call.
```jsonc
// request
{ "phone": "01001234567", "password": "pass1234", "rememberMe": true }
// response 200
{ "id_token": "eyJhbGciOiJIUzUx..." }
```
- `400 invalidphone` / `400 phonerequired` — bad phone.
- `401 Unauthorized` — wrong phone/password.
Store `id_token` securely (Expo SecureStore) and attach it as `Authorization: Bearer …`.

> The dedicated **verify API** will later gate login behind OTP. For now accounts are created already
> `activated`, so login works immediately with the temporary password.

### `POST /api/authenticate`  (public) — JHipster's generic login (alternative)
The stock endpoint matches `username` against the stored login **exactly**, so it requires the
already-normalized phone (the `login` returned by signup) — it will **not** accept `01001234567`.
Prefer `/api/ex/auth/login` for owners; use this only for the admin (`admin`/`admin`), whose username
isn't a phone.
```jsonc
{ "username": "201001234567", "password": "pass1234", "rememberMe": true }  // → { "id_token": "…" }
```

### `GET /api/ex/me`  (auth) — who am I + which clinics
The JWT carries no clinic claim, so after login call this to get the caller's profile and their clinic
memberships. Persist `clinicId` from signup for the fresh-signup path; use `/api/ex/me` for a
returning owner (and any multi-clinic user).
```jsonc
// GET /api/ex/me  → 200
{
  "userProfileId": 1,
  "fullName": "Ahmed Hassan",
  "phone": "201001234567",
  "memberships": [
    { "clinicId": 1, "clinicName": "Nile Clinic", "clinicSlug": "nile-clinic",
      "clinicMemberId": 3,          // ← the caller's OWN ClinicMember.id in this clinic
      "role": "OWNER", "status": "ACTIVE" }
  ]
}
```
Pick the active membership (usually one) to drive the `/api/ex/clinics/{clinicId}/…` setup calls; if a
user has several, let them choose. `role` tells the FE what to show (OWNER → setup screens).

**`clinicMemberId` is how a doctor reaches his own data.** Doctor-scoped endpoints key off
`ClinicMember.id` — e.g. `GET /clinics/{clinicId}/doctors/{memberId}/settlement`, where a DOCTOR may
read only his own. `GET /staff` (the other source of member ids) is **owner-only**, so without this
field a doctor could never see his own earnings. For a doctor, pass
`memberships[i].clinicMemberId` as `{memberId}`.

### `POST /api/ex/clinics`  (auth) — add another clinic / branch
For an **already-logged-in owner** to create an additional clinic under their existing account (no new
signup). Same clinic fields as signup, minus owner/password. The new clinic is owned by the caller and
appears in `GET /api/ex/me`.
```jsonc
// request
{ "name": "Nile Clinic — Maadi", "specialty": "Internal Medicine", "address": "…",
  "clinicPhone": "…", "whatsappNumber": "…", "confirmationMode": "APPROVAL", "queuePolicy": "STRICT_NUMBER" }
// response 201
{ "clinicId": 2, "clinicSlug": "nile-clinic-maadi", "clinicMemberId": 7 }
```
Each clinic/branch is a **separate tenant** (own staff, price list, shifts, patients, ledger) — there's
no shared data across branches. Use `POST /api/ex/onboarding` only for a brand-new owner account;
use this once the owner exists.

### Example (Expo / React Native, axios)
```ts
import axios from 'axios';
import * as SecureStore from 'expo-secure-store';

const api = axios.create({ baseURL: 'http://localhost:8080' });

async function persistToken(idToken: string) {
  await SecureStore.setItemAsync('id_token', idToken);
  api.defaults.headers.common.Authorization = `Bearer ${idToken}`;
}

export async function signup(form: ClinicSignupForm) {
  const { data } = await api.post('/api/ex/onboarding', form);              // 201
  await login(form.ownerPhone, form.password);                             // auto-login after signup
  return data; // { clinicId, clinicSlug, login, ... }
}

export async function login(phone: string, password: string) {
  const { data } = await api.post('/api/ex/auth/login', { phone, password, rememberMe: true });
  await persistToken(data.id_token);
}
```

**CORS:** browser origins must be listed in `jhipster.cors.allowed-origins`. Dev
(`application-dev.yml`) now allows `http://localhost:8081`, `http://localhost:8082`,
`https://clinicos.remotiex.com` (plus the JHipster defaults `:8100/:9000/:9060`); prod
(`application-prod.yml`) allows `https://clinicos.remotiex.com`. Add any new browser origin there and
restart. Native Expo Go requests are not subject to browser CORS.

---

## 3. Admin dashboard (in this repo)

A super-admin page listing/searching onboarded clinics.

- **Route:** `/ex/admin/clinics` (gated to `ROLE_ADMIN`). Reachable from the **Management** dropdown
  in the navbar (shown only to admins) → *Clinics*.
- **Login:** the seeded platform admin — `admin` / `admin` in dev (login field is `admin`, not a phone).
- **Endpoint it calls:** `GET /api/admin/ex/clinics?query=<optional>` (under `/api/admin/**`, so
  `ROLE_ADMIN`-only). With `query`, results come from **Elasticsearch**; without it, from the DB
  (newest first). Each row includes the clinic + its OWNER's name/phone.

```jsonc
// GET /api/admin/ex/clinics  → 200
[
  {
    "clinicId": 1, "name": "Nile Clinic", "slug": "nile-clinic",
    "specialty": "Internal Medicine", "address": "12 Tahrir St, Cairo",
    "confirmationMode": "APPROVAL", "queuePolicy": "STRICT_NUMBER",
    "ownerFullName": "Ahmed Hassan", "ownerPhone": "201001234567"
  }
]
```

**Navbar:** the **Management** dropdown (`app/ex/menus/management-menu.ex.tsx`) is rendered from
`header.tsx` for admins and links to this page. Add future super-admin pages as more `<MenuItem>`s in
that component — the navbar is safe to edit because JHipster entity generation never touches it.

**Clinic detail (read-only).** Clicking a clinic name opens `/ex/admin/clinics/:clinicId`, a read-only
view of that clinic's full setup — settings, active policy, staff, price list, shifts, and
compensation. It's backed by a **cross-tenant** admin endpoint (the owner setup endpoints in §4 would
`403` for the super-admin, who isn't a clinic member):
```
GET /api/admin/ex/clinics/{clinicId}/overview   (ROLE_ADMIN)
→ { settings, activePolicy|null, staff[], services[], shifts[], compensation[] }
```

---

## 4. Clinic Setup APIs (owner-configured)

All under `/api/ex/clinics/{clinicId}/…`, **JWT required**. Writes require the caller to be the
clinic **OWNER**; reads (`GET`) allow any **ACTIVE member** of that clinic. Wrong role/clinic → `403`.
`{clinicId}` comes from the signup response (`clinicId`). Enums are sent as strings.

### Settings & policy
| Method | Path | Role | Body |
|---|---|---|---|
| GET | `/settings` | member | — |
| PUT | `/settings` | owner | `{ name*, specialty, address, clinicPhone, whatsappNumber, confirmationMode, queuePolicy, firstVisitFeeScope, pendingTtlMinutes, noShowAutoHours }` (full replace) |
| GET | `/policy` | member | — (active policy; `404` if none) |
| PUT | `/policy` | owner | `{ contentJson }` → `201`, new version (previous retired) |

### Staff (doctors & receptionists) — each gets a login (temp password)
| Method | Path | Role | Body |
|---|---|---|---|
| POST | `/staff` | owner | `{ fullName, phone, password, role: "DOCTOR" \| "RECEPTIONIST" }` → `201` `{ memberId, role, status, userProfileId, fullName, phone }` |
| GET | `/staff` | owner | — (doctors + receptionists) |
| PATCH | `/staff/{memberId}/status` | owner | `{ status: "ACTIVE" \| "DEACTIVATED" }` (never deleted) |

Staff then sign in with **their phone + the temp password** via `POST /api/ex/auth/login`.

### Price list (services)
| Method | Path | Role | Body |
|---|---|---|---|
| POST | `/services` | owner | `{ kind: "KASHF"\|"ESTESHARA"\|"PROCEDURE"\|"FILE_FEE"\|"OTHER", nameAr, price, followupWindowDays?, followupPrice?, active?, doctorMemberId? }` (`doctorMemberId` null = clinic-level) |
| GET | `/services?doctorMemberId=` | member | — |
| PUT | `/services/{serviceId}` | owner | same body |

### Compensation (per doctor)
| Method | Path | Role | Body |
|---|---|---|---|
| POST | `/doctors/{memberId}/compensation` | owner | `{ model: "PERCENTAGE"\|"SHIFT_RENT"\|"SALARY"\|"HYBRID", paramsJson, collectionBy?: "CLINIC"\|"DOCTOR", effectiveFrom: "YYYY-MM-DD", effectiveTo? }` — publishing closes the prior open agreement |
| GET | `/doctors/{memberId}/compensation` | owner | — (history, newest first) |

`paramsJson` examples: percentage `{"doctor_pct":60}`, shift rent `{"rent_per_shift":500}`.

### Shift templates (per doctor)
| Method | Path | Role | Body |
|---|---|---|---|
| POST | `/shifts` | owner | `{ doctorMemberId, weekday: 0-6 (0=Sun…6=Sat), startTime: "HH:mm", endTime: "HH:mm", capacity, bookingMode?: "NUMBER"\|"SLOTS", active? }` |
| GET | `/shifts?doctorMemberId=` | member | — |
| PUT | `/shifts/{shiftId}` | owner | same body |

### Copy clinic (branch templating)
| Method | Path | Role | Body |
|---|---|---|---|
| POST | `/{targetClinicId}/copy-from/{sourceClinicId}` | owner of **both** clinics | `{ sections?: ["DETAILS","POLICY","STAFF","SERVICES","SHIFTS","COMPENSATION"] }` (omit/empty = all) |

Seeds a freshly created **empty** clinic from another clinic the same owner already runs — e.g. a
second branch that should start with the same price list, shifts, and staff instead of manual re-entry.
**Not a merge:** every requested section returns `409` if the target clinic already has data there, so
a retried/duplicate request can't double-insert rows — always copy into a brand-new clinic. Sections
are processed in a fixed order **server-side** (STAFF, then SERVICES/SHIFTS/COMPENSATION) no matter
what order is sent, because those three key off the doctor's membership **at the target clinic**.

- **DETAILS** copies only `specialty / confirmationMode / queuePolicy / firstVisitFeeScope /
  pendingTtlMinutes / noShowAutoHours` — **never** `name / address / phone / whatsappNumber`, which
  are location-specific and already entered when the target clinic was created.
- **STAFF** — for each **ACTIVE** doctor/receptionist at the source clinic: if their phone has no
  account yet, creates one and returns a generated `tempPassword` (`status: "CREATED"`) — show it to
  the owner **once**, it can't be retrieved again afterwards. If the phone already has an account
  (e.g. a doctor who already works at the owner's other clinic), attaches that existing account as a
  member of the target clinic instead (`status: "ATTACHED_EXISTING_USER"`, `tempPassword: null`).
  OWNER is never copied — the target clinic already has one from its own creation.
- **SERVICES / SHIFTS / COMPENSATION** are doctor-scoped: a row is counted in `skipped` if its doctor
  wasn't part of the copied STAFF (STAFF section unchecked, or that source member wasn't ACTIVE).
  **COMPENSATION copies only each doctor's currently-open agreement**, not the full history, with
  `effectiveFrom` reset to today — old closed date ranges belong to the source clinic's timeline, not
  the new one's.

**Request**
```jsonc
{ "sections": ["DETAILS", "POLICY", "STAFF", "SERVICES", "SHIFTS", "COMPENSATION"] }
```

**Response — `200`** (a section not requested comes back `null`)
```jsonc
{
  "details": { "copied": true },
  "policy": { "copied": true },
  "staff": [
    { "sourceMemberId": 12, "newMemberId": 45, "fullName": "Dr. Omar Khaled", "phone": "201001234567",
      "status": "CREATED", "tempPassword": "aB3xQ9zK" },
    { "sourceMemberId": 13, "newMemberId": 46, "fullName": "Mona Adel", "phone": "201009876543",
      "status": "ATTACHED_EXISTING_USER", "tempPassword": null }
  ],
  "services": { "copied": 5, "skipped": 1 },
  "shifts": { "copied": 12, "skipped": 2 },
  "compensation": { "copied": 3, "skipped": 0 }
}
```

**Errors**
| Status | Meaning |
|---|---|
| `400 samesource` | `targetClinicId` equals `sourceClinicId` |
| `403` | caller isn't OWNER of the source clinic, the target clinic, or both |
| `404` | either clinic id doesn't exist — or, for POLICY, the source clinic has no active policy |
| `409` | the target clinic already has data in a requested section — copy into an empty clinic |

**Typical concierge flow:** signup → `PUT /settings` (+ `/policy`) → `POST /staff` (doctors) →
`POST /services` → `POST /doctors/{id}/compensation` → `POST /shifts`. For a second branch under the
same owner: `POST /api/ex/clinics` (new empty clinic) → `POST /{newClinicId}/copy-from/{firstClinicId}`
instead of repeating setup by hand.

---

## 5. Elasticsearch

On signup the backend indexes `Clinic`, `UserProfile`, and `ClinicMember` into ES **after the DB
transaction commits** (the index call is async and re-reads by id, so it must run post-commit). The
admin search (`?query=`) reads from the `clinic` index. ES must be running (see the Docker compose
services on their non-default ports).

---

## 6. End-to-end test checklist (for when the Expo FE is ready)

1. Start infra: MySQL + Elasticsearch + Redis (Docker), then `./mvnw` (backend on `:8080`).
2. **Signup**: `POST /api/ex/onboarding` → expect `201` + `login`.
3. **Duplicate**: repeat same phone → expect `400 phoneexists`.
4. **Bad phone**: `ownerPhone: "12345"` → expect `400 invalidphone`.
5. **Login**: `POST /api/ex/auth/login` with `{ phone: "01001234567", password }` (raw phone) → expect
   `id_token`. Also verify a wrong password → `401`.
6. **Admin dashboard**: log into the React app as `admin/admin`, visit `/ex/admin/clinics` → the new
   clinic appears with owner name/phone.
7. **ES search**: type part of the clinic name in the dashboard search → row returned via ES.

### Quick curl smoke test
```bash
curl -s -X POST localhost:8080/api/ex/onboarding -H 'Content-Type: application/json' -d '{
  "ownerFullName":"Ahmed Hassan","ownerPhone":"01001234567","password":"pass1234",
  "clinicName":"Nile Clinic","specialty":"Internal Medicine"}' | jq

# owner logs in with their RAW phone (server normalizes it)
TOKEN=$(curl -s -X POST localhost:8080/api/ex/auth/login -H 'Content-Type: application/json' \
  -d '{"phone":"01001234567","password":"pass1234"}' | jq -r .id_token)

# admin listing (log in as admin/admin to get an admin token for this one)
ADMIN=$(curl -s -X POST localhost:8080/api/authenticate -H 'Content-Type: application/json' \
  -d '{"username":"admin","password":"admin"}' | jq -r .id_token)
curl -s localhost:8080/api/admin/ex/clinics -H "Authorization: Bearer $ADMIN" | jq
```
