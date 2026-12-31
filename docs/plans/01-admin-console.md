# Plan 1: Admin console

A new back office for the management and operations teams, in this repo's React app. The two existing
pages (`app/ex/clinics-admin`) are replaced; their endpoints are kept and extended.

## What regeneration does today

Tested by running `jhipster jdl ClinicOS.jdl --force` (9.1.0) in a throwaway clone. With the JDL
**unchanged**, 35 files changed. These lose hand-written work:

| File                                  | What is lost                                                                                |
| ------------------------------------- | ------------------------------------------------------------------------------------------- |
| `SecurityConfiguration.java`          | The public rules for signup, login and patient receipts. Nobody could sign in from the app. |
| `application-prod.yml`                | The CORS block that lets the production app call the API                                    |
| `application.yml`                     | `clinicos.timezone`. No effect today, because the code defaults to Cairo                    |
| `application-dev.yml`, `docker/*.yml` | Local ports, the MySQL volume, CORS; the `faker` data context comes back                    |

The rest are harmless: Swagger annotations on entities, an unused interface dropped from ten repositories.

Two more results:

- **`app/ex/**`is never touched.** A hand edit to`app/app.tsx` is overwritten.
- **A new entity gets an open REST endpoint.** A test entity produced `/api/probe-plans` with full
  create, read, update and delete, and `/api/**` only requires a signed-in user. Any receptionist could
  have edited it. Adding its name to `.yo-resolve` **before** regenerating prevented this.

With skip rules in place, the same run left the protected files alone, still generated the entity, its
repository and its Liquibase files, and the backend compiled.

## Phase A: make regeneration safe (S): built

Run `scripts/check-regeneration.sh`. It takes about 15 seconds and is not in CI yet.

1. Move the public and admin rules into a new `SecurityConfigurationEx`: a second filter chain with
   `@Order(1)`, matching only `/api/ex/public/**`, `/api/ex/onboarding`, `/api/ex/auth/login` and
   `/api/admin/ex/**`. The generated file can then be overwritten safely.
2. Add to `.yo-resolve`: `application*.yml`, `src/main/docker/*.yml`, `.gitignore`, `app/app.tsx`. The
   cost is that JHipster upgrades no longer update those files, so compare them by hand on an upgrade.
3. Add a check script that clones the repo to a temp folder, regenerates, and fails if any file outside
   an allowed list changes or a new `*Resource.java` appears. The run took about 8 seconds here, so it
   can run in CI.
4. Put the rule in `CLAUDE.md` and the `jhipster-ex-extensions` skill: **new entity, `.yo-resolve` first.**

Done when: the check passes on `main`, and tests prove login, signup and receipts work without a token
while `/api/admin/ex/**` refuses a normal user.

## Phase A2: remove registration and JHipster branding (M): built

The admin site is for ClinicOS staff only. Clinic owners keep signing up in the ClinicOS app through
`/api/ex/onboarding`, which this phase does not touch.

### Registration

| Where                                     | Change                                                                                        |
| ----------------------------------------- | --------------------------------------------------------------------------------------------- |
| `/account/register`, `/account/activate`  | Delete both modules, their routes and their reducers                                          |
| Account menu, sign-in window, home page   | Remove the "Register" links                                                                   |
| `POST /api/register`, `GET /api/activate` | Refuse in `SecurityConfigurationEx`, so `AccountResource` stays as generated                  |
| `AccountResourceIT`                       | Its registration tests will fail. Replace them with one test that both endpoints are refused. |

Hiding the page is not enough. The application leaves `/api/register` open (in production only the AWS load
balancer blocks it, and `/api/activate` is not blocked), and by reading the code, registering with the
login or email of a **deactivated** account deletes that account first. Not tested; a database link may block it
for clinic staff.

Keep `i18n/*/register.json`: the user management page uses its validation messages.

**How staff get accounts instead.** The current "create user" screen emails a link to set a password, but
production mail is not configured (`localhost:25`). So add an admin-only action that creates a staff account
with a role and a temporary password, changed at first sign-in. Hide "Forgot your password?" until email works.

As built: the roles of phase C are created here. Until the temporary password is replaced, the account holds only
`ROLE_…_PENDING`, which the server refuses everywhere except the "choose your password" call. Someone who
forgets their password needs a new account until phase C adds the reset.

### Landing page

`/` becomes our own page under `app/ex/console/`, replacing the JHipster home page:

- **Signed out:** a ClinicOS sign-in page. Logo, one line saying it is for the ClinicOS team, login, password,
  language switch. No menu, no version number, no register link.
- **Signed in:** straight to the user's start page. Operations go to "Needs attention", management to the
  dashboard, admins to the clinics list.
- **Clinic accounts** (no staff role): a short message pointing to the ClinicOS app.

Arabic and English, right-to-left, phone width. Colours: Ink Teal `#003A48` and Pulse `#08B6AF`.

Today's home page also shows the default logins (`admin/admin`, `user/user`) to every visitor. Production
already replaces or disables those accounts, but the text must go.

### JHipster branding

| Where people see it                                                      | Change                                            |
| ------------------------------------------------------------------------ | ------------------------------------------------- |
| Home page: mascot, "Welcome, Java Hipster!", links                       | Replaced by the landing page                      |
| Header logo, loading screen logo                                         | ClinicOS logo                                     |
| Browser tab icon                                                         | It is JHipster's own file. Use the ClinicOS icon. |
| Installed app icon and name (`manifest.webapp`)                          | ClinicOS icons, name and colours                  |
| `index.html`: title "clinicos", placeholder description                  | "ClinicOS Admin" and a real description           |
| `index.html`: a JHipster help page shown if loading takes over 4 seconds | One line in both languages with a reload button   |
| Footer: "Your footer"                                                    | Remove                                            |
| `home.json`, `global.json`: JHipster and default-login text              | Replace in both languages                         |
| `content/images/jhipster_*`, `logo-jhipster.png`                         | Delete                                            |

Not visible to users, so left alone: the `react-jhipster` library, code comments, `jhipster:` settings, and the
startup banner in the server log. Error responses also contain `jhipster.tech` addresses as type codes; the
screens don't show them, and changing them could break code that compares them.

### Keeping it removed

Add to `.yo-resolve`:

```
src/main/webapp/app/modules/account/{register,activate}/** skip
src/main/webapp/app/modules/{home,login}/** skip
src/main/webapp/app/shared/layout/menus/account*.tsx skip
src/main/webapp/app/shared/layout/footer/** skip
src/main/webapp/{index.html,manifest.webapp,favicon.ico} skip
src/main/webapp/content/css/loading.css skip
src/main/webapp/content/images/{jhipster_,logo-jhipster}* skip
src/main/webapp/i18n/*/{home,global,activate}.json skip
src/test/java/com/remotiex/clinicos/web/rest/AccountResourceIT.java skip
```

`routes.tsx`, `reducers/index.ts` and the header are already listed; phase A adds `app.tsx`. JHipster has no
option to turn off registration alone, so `.yo-rc.json` and `ClinicOS.jdl` need no change.

Tested in a throwaway clone with trial edits: after a forced regeneration, no file under `src/main/webapp`
changed, the deleted files did not return, and the frontend type check passed. A second run
confirmed the footer, `i18n` and `AccountResourceIT` lines the same way. The backend part is not tested.

Done when: the regeneration check passes; both endpoints are refused; signup in the ClinicOS app still works;
and no page, tab, icon or loading screen shows JHipster in either language.

## Phase B: record the missing dates (S) — built

None of these tables had a date, so "new clinics this month" or "messages this month" could not be answered.

| Entity             | Required     | Empty until it happens                    |
| ------------------ | ------------ | ----------------------------------------- |
| `Clinic`           | `createdAt`  |                                           |
| `ClinicMessage`    | `createdAt`  | `sentAt`, set by the provider integration |
| `PaymentComplaint` | `createdAt`  | `resolvedAt`                              |
| `AuditLog`         | `actorLogin` |                                           |

ClinicOS isn't in production, so old rows are not filled in. A database that already has rows in these tables
must be recreated: the new required columns can't be added to it.

`actorLogin` is needed because `AuditLog` can only point at a `UserProfile`, which is the clinic-side
profile. Platform staff need to be recorded too.

Fields go in the JDL and regenerate normally. JHipster also creates `faker` changelogs, which must never
run against real data; phase A keeps that context off.

## Phase C: shell, roles and daily operations (L) — built

`AdminConsoleExIT`, `SecurityConfigurationExIT` and `console-pages.ex.spec.tsx` cover it. As built, where it differs
from the plan below:

- **Layout:** the side menu surrounds the generated admin and account pages too, so there is one way around. It is a
  drawer below 992 px. `Header` is no longer used.
- **Page pieces** in `app/ex/ui/` are written for `react-bootstrap`, not copied: OnSite's depend on its own design
  system. Pages load their data with `useFetchEx`, not the store.
- **Texts** are in the existing `ex-console.json`.
- **Start page:** operations start on "Needs attention", management on the dashboard, admins on the clinics list.
- **Clinic is ready** when it has an active doctor, service, shift and booking policy, and every active doctor has a
  current pay agreement.
- **Payments per day** come from each payment's first receipt. The ledger would count a corrected payment twice.
- **Audit log:** only admins and operations. The console leaves out the recorded values, and the reasons a clinic
  typed, because both can hold a patient's details. Reasons typed by the ClinicOS team are shown.
- **WhatsApp to the owner** is a plain link, with no reason or audit entry: it changes nothing in the clinic.
- **Password reset** is refused for an account that also has a ClinicOS team role. It does not sign out devices that
  are already signed in, because their tokens stay valid until they expire.

**Structure.** Everything is under `app/ex/console/`, with its own layout (side menu, no JHipster header).
Outside that folder this phase needs two hand edits, both in skip-listed files: a route in `routes.tsx` and a
switch in `app.tsx`.
Copy the page patterns from OnSite's console (data table, toolbar, KPI tile, page header, confirm dialog)
into `app/ex/ui/`, restyled with ClinicOS colours. OnSite built some on `reactstrap`; this app has
`react-bootstrap`, so dialogs need adapting. Text goes in new `ex-*.json` files in both languages.
Phone width is a requirement, as in OnSite.

**Roles.** Already created in phase A2; the rules for each page are in `SecurityConfigurationEx`. Enforced on the server, not only in the menu.

| Role              | Sees                                                    | Can do                                        |
| ----------------- | ------------------------------------------------------- | --------------------------------------------- |
| `ROLE_ADMIN`      | Everything                                              | Everything, including creating staff accounts |
| `ROLE_OPS`        | Clinics, setup, activity, problems, subscription status | Support actions                               |
| `ROLE_MANAGEMENT` | Dashboards and revenue                                  | Read only                                     |

**Privacy rule.** The console never shows patient names, phones or visit details, only counts. The privacy
page tells clinics their data stays with them.

**Pages**

| Page                 | Content                                                                      | Data available today?                                           |
| -------------------- | ---------------------------------------------------------------------------- | --------------------------------------------------------------- |
| Clinics              | Search, filters, paging, owner, last activity, setup progress                | Yes. Last activity is the newest `BookingEvent.at`.             |
| Clinic: Overview     | Setup checklist: staff, services, shifts, compensation, policy               | Yes                                                             |
| Clinic: Activity     | Bookings, no-shows, payments and day closes per day                          | Yes. Payment dates come from the first receipt.                 |
| Clinic: Staff        | Members, roles, status                                                       | Yes                                                             |
| Clinic: Audit        | Who changed what                                                             | Yes, once wave A of plan 3 closes the gaps                      |
| Clinic: Subscription | Plan, invoices, payments                                                     | Plan 2                                                          |
| Needs attention      | Setup not finished, no bookings in 7 days, open complaints, cash differences | Yes; complaint age needs phase B                                |
| Messages             | Volume and status per clinic                                                 | Counts only. Every message is `QUEUED` until a provider exists. |

**Support actions**, each with a reason and an audit entry: reset a staff member's password (accounts are
phone-only, so the email reset cannot help them), deactivate a member, open WhatsApp to the owner.

Not included: signing in as a clinic user. It exposes patient data and needs its own decision.

## Phase D: management dashboard (M) — built

`/ex/admin/dashboard`, for admins and management, over the last 7, 30 or 90 days. `AdminDashboardExIT`,
`SecurityConfigurationExIT` and `console-pages.ex.spec.tsx` cover it. Only totals: it names no clinic or patient.
What each figure counts:

| Figure                | Definition                                                                                                                                                                     |
| --------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------ |
| New clinics           | Signed up in the period. "Set up" and "with a booking" are those of them that have got there since: the day a clinic finished setup isn't recorded.                            |
| Active clinics        | Clinics with any booking event. The 12 weekly bars are blocks of seven days ending today.                                                                                      |
| Bookings, visits      | By the day of the visit, up to today. No-show rate = no-shows out of no-shows and finished visits.                                                                             |
| Visits with a payment | Finished visits with a recorded amount above zero. Doctors who collect their own fees have none.                                                                               |
| Recorded by clinics   | Payments by the day of their first receipt, after corrections. Hidden while fewer than 3 clinics recorded any, because it would give one clinic's takings away.                |
| MRR, ARR              | Agreed prices before VAT, by the month and by the year. A clinic counts from its first payment, also in its 7 days of grace, until it becomes read-only or gets a free period. |
| Average per clinic    | MRR divided by the clinics that count in it.                                                                                                                                   |
| Churn                 | Clinics that counted when the period or month began and no longer did when it ended, out of those that counted when it began. MRR lost is what those paid.                     |
| Monthly changes       | The last 12 calendar months. New includes clinics that came back. Worked out from `SubscriptionEvent.annualRevenue`, which every subscription event records.                   |
| Received              | Subscription payments with VAT, without those fully refunded through Paymob. A partial refund isn't deducted.                                                                  |
| Overdue               | Open renewals whose period has begun, from clinics that have paid before.                                                                                                      |
| Trials converted      | First payment ever, after a trial. Not the same clinics as "trials started", so there is no rate.                                                                              |
| Declined payments     | Declined checkouts and card charges, retries included, without the check of a new card.                                                                                        |
| Cancellations         | Cancelled in the period and not resumed.                                                                                                                                       |

An owner's further clinic now starts as `PAST_DUE`, not as a trial of zero days, so that trials can be counted.

**Speed.** Measured with 200 clinics, 300,000 bookings and 200,000 payments on a developer Mac: 0.6 s for 30 days
and 0.9 s for 90, then instant for a minute from the cache. Two indexes that start with the date keep most of it
independent of history. The `db.t4g.micro` will be slower: if the page takes over a second there, move to a nightly
summary table.
