# Plan 2: Subscriptions and Paymob

**Scope: clinics paying us for using ClinicOS.** The payer is the clinic owner and the money goes to our
Paymob account. Patients paying their clinic or doctor is not part of this plan.

Our own subscription module, with no Lago. Payments follow OnSite's Paymob code (the `civora` repo).

## What to take from OnSite

| OnSite | Here |
|---|---|
| `PaymobServiceImpl`, `PaymobProperties`, `PaymobHmacVerifier`, callback parsing | Port with their tests |
| Saved cards, one-time payment, automatic charge, retries | Port, replacing the Lago invoice ID with a link to our invoice |
| `ExternalSystemsGuard` | Port. Paymob has no test account for automatic charges, so outside production only listed clinics may be charged. |
| `SchedulerJobLock` | Port. Up to 2 app tasks can run, so jobs need a lock. |
| Lago client, sync, webhooks, catalogue, "tell Lago it was paid" retries | Drop. The invoice is ours, so payment and invoice update in one database transaction. |

**Improve while porting.** Found by reading OnSite's code, not by testing it:

1. **A later result can be ignored.** Callbacks are deduplicated on type and transaction ID. If Paymob
   sends "pending" and then "succeeded" for one transaction, the second is dropped. Include the outcome in
   the key.
2. **Failed callbacks are not picked up again.** They are stored for a sweep, but I found no sweep. Add one.
3. **Card tokens are stored as plain text**, printed by `toString()`, and present in stored callback bodies.
   Encrypt the token, redact the body, and refer to a card by ID in transactions.
4. **An unknown charge result can be retried after 30 minutes.** Ask Paymob for the transaction's status
   first. Confirm the lookup API in their documentation.
5. **There is no refund call.** Phase C records refunds made in Paymob's dashboard.

## Data model

New JDL entities, each added to `.yo-resolve` first. `BillingServiceEx` already means patient bills, so
everything here is named `Subscription…`.

| Entity | Holds |
|---|---|
| `SubscriptionPlan` | Code, names, monthly or yearly, price, doctor and receptionist limits, public or custom |
| `ClinicSubscription` | One per clinic: plan, status, agreed price, period dates, trial and grace dates, next plan, cancel at period end |
| `SubscriptionInvoice` | Number, period, net, VAT rate and amount, total, status. Unique per subscription, period and kind. |
| `SubscriptionEvent` | Append-only history of every change, and who made it |
| `SubscriptionPayment` | One attempt or manual entry: method, amount, status, Paymob IDs, reason for failure |
| `PaymobSavedCard`, `PaymobIntention`, `PaymobCallback` | As in OnSite, with the improvements above |

Rules:

- Amounts are `BigDecimal`. Convert to piastres only when calling Paymob.
- Subscription money **never** enters a clinic's ledger. That ledger is the clinic's own cash.
- Price changes apply to new subscriptions. Existing ones keep their agreed price until moved.

## Plans and limits

From the landing page: **Solo** at 499 EGP (1 doctor, 2 receptionists) and **Clinic** at 999 EGP (3 doctors,
more than 2 receptionists). Each clinic or branch has its own subscription.

Limits are checked in three places: adding staff, reactivating staff, and copying staff from another clinic.
Owners don't count.

## Status

```
TRIALING ──pays──► ACTIVE ──renewal unpaid──► PAST_DUE ──grace ends──► READ_ONLY
    └──trial ends unpaid────────────────────────►┘                        │
ACTIVE ◄───────────────────────── pays ───────────────────────────────────┘
COMPED: free until a date, set by your team
```

- **Cancel** keeps access until the period ends, then `READ_ONLY`. OnSite falls back to a free plan; there
  isn't one here.
- **Upgrade** creates an invoice for the price difference over the remaining days, and applies when paid.
- **Downgrade** applies at the period end, and only if the current staff fit the smaller plan.
- Periods are counted from the original start day, so 31 January leads to 28 February and then 31 March.

## Phase A: core with manual payments (built)

What exists, and where it differs from the sections above:

- **Signup starts a 14-day trial on Solo.** An owner's further clinics get no trial: they start unpaid, on the
  plan of the owner's last clinic, so its staff can be copied.
- **`SubscriptionJobEx` runs every hour**, not once a day, because midnight is skipped when Egypt's clocks go
  forward. It issues an invoice 7 days before the paid or free time ends, then moves unpaid clinics to
  `PAST_DUE` and, 7 days later, to `READ_ONLY`.
- **No job lock was ported.** Each clinic's row is locked while it is processed and an invoice's period key is
  unique, so two servers running the job together can't invoice twice.
- **Paying late:** in the days of grace the period stays as invoiced. Once read-only, a new period starts on the
  day of payment.
- **Owner:** `GET /api/ex/clinics/{id}/subscription` and `PUT …/plan`. They choose a public plan only while
  nothing is paid for; after that the team changes it.
- **Team:** `/api/admin/ex/clinics/{id}/subscription/**`, shown on the clinic's Subscription tab. Management
  can only read. Unpaid clinics in grace also appear under "Needs attention".
- **Voiding** works for upgrade invoices only. A renewal invoice is replaced or voided by changing the plan,
  cancelling, or giving free time.
- **Staff limits are enforced**, for active doctors and receptionists. Owners don't count: they can't have
  shifts today. With a downgrade scheduled, both plans' limits apply.
- **Nothing else is blocked** when a clinic doesn't pay. That is phase D.
- The invoice number is `SUB-` and the invoice's ID.

Not there yet: undoing a payment recorded by mistake.

## Phases B and C: Paymob checkout, saved cards, renewals and retries (built)

Off until the Paymob settings are filled in (`deploy/README.md`). Tested against a stand-in for Paymob, never against
the real one: make a test payment with Paymob's test keys first.

- **Code:** `PaymobServiceEx` (payments, cards, charges), `PaymobCallbackServiceEx` (what Paymob reports),
  `PaymobClientEx` (the two calls), `PaymobSignatureEx`, `CardTokenCipherEx`.
- **Each payment is a `PaymobAttempt`,** saved before Paymob is called. No database lock is held while Paymob
  answers.
- **Paying:** on Paymob's page by card or wallet, from the web app only. The browser coming back proves nothing;
  Paymob's signed callback to `/api/ex/public/paymob/callback` marks the invoice paid.
- **Callbacks are stored, then processed.** One that fails on our side is repeated by the hourly job for 7 days. A
  repeated one changes nothing.
- **Money that pays for nothing** (a second payment, a wrong amount, a voided invoice) is marked for a refund and
  shown under "Needs attention". The team refunds it in Paymob, and Paymob's report clears it.
- **Saving a card** uses Paymob's card form (Pixel) inside the web app, because on Paymob's hosted page the owner can
  pay without saving the card. It costs 5 EGP, which the screen says first. It isn't taken off an invoice or given
  back. Card tokens are encrypted, and are deleted with the card. A card typed only to pay an invoice is not kept.
- **Renewals:** the hourly job charges the default card once the new period has begun, during the 7 days of grace.
  Upgrade invoices and read-only clinics are never charged automatically.
- **Retries:** 24 hours apart, 4 declined charges per card and invoice, and a new card starts a new count. An owner
  can pay with the card themselves an hour after the last try. A charge that never reached Paymob is tried again
  after an hour.
- **No readable answer:** the charge stays pending and blocks every other payment of that invoice in the app. After an
  hour it is under "Needs attention", where Admin or Operations settle it from Paymob's dashboard.
- **The last card** can't be removed while a paid plan renews. The team has to cancel the plan first.
- **Outside production, a live key** charges saved cards only for listed clinics.

Different from the first plan: no receipt is sent, because there is no channel for it; the paid invoice in the app
serves as one. Failed renewals show on the subscription page, in the console and, since step 8, as a warning on Today.

Before adding a payment link to the phone apps, check the App Store and Google Play rules of that day.

## Slack messages for the team (built)

`TeamNotifierEx` posts to one Slack channel: new clinics, first payments, renewals, upgrades, declined payments, invoices
due without a saved card, saved cards, voided invoices, cancellations, clinics that become read-only, payments to refund
in Paymob, and charges Paymob never confirmed. A message names the clinic, never its owner's phone, staff or patients.
It is off until `SLACK_WEBHOOK_URL` is set (see `deploy/README.md`). A failed message never stops a payment and isn't kept.

## Phase D: read-only for unpaid clinics (built, step 9)

`ReadOnlyInterceptorEx` guards `/api/ex/clinics/{clinicId}/**` and refuses writes with `402 subscriptionreadonly`.
A new endpoint is refused unless `ReadOnlyConfigurationEx` lets it through; `ReadOnlyInterceptorExIT` calls every
write there is and compares them with the list. Still allowed:

- all reading, and CSV export
- paying, saved cards and choosing a plan
- activating and deactivating staff, because a smaller plan can need fewer active staff first
- day close, resolving a patient's complaint, and marking a notice as read
- patient receipts and complaints, which aren't under a clinic

The ClinicOS team's console isn't affected.

**In the app.** The offline queue keeps a clinic's items on `402`, in order, and sends them once it is paid; other
clinics' items still go out. It also keeps them when the sign-in ran out or the server was restarting, which used to
delete them. An item refused for any other reason stays on the device too, on a screen that gives the reason and lets
staff retry or remove it. The one exception is a queue action that no longer applies because the visit has moved on:
that is dropped. `GET /me` says which clinics are read-only; the app asks again every minute while one is.

**When it starts.** With the first hourly job after the clinic's midnight. A clinic that works past midnight on that
night is stopped mid-shift.

**Dates.** A payment held in the queue is posted on the day it is sent, not the day the cash was taken.

## Later

- **Egyptian e-invoices.** OnSite files them through its own signing service. ClinicOS subscriptions are sales
  by the same company, so ask your accountant whether filing must start with the first paid invoice.
- Yearly plans (the model supports them), coupons, and message charges once a provider exists.

## Copy to change when live

`terms.sections.billing.body`, `privacy.sections.yourRights.body`, both dates, and the landing page if VAT is
added on top. Both languages.
