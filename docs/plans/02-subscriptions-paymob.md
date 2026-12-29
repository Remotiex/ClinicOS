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

Not there yet: undoing a payment recorded by mistake, and a payment's status and Paymob IDs, which phase B adds.

## Phase B: Paymob checkout (M)

1. The owner pays an invoice on Paymob's page by card or mobile wallet. The card is not saved.
2. Callback at `/api/ex/public/paymob/callback`, which is already public. Verify the signature from the query
   string, store the callback, check amount and currency, then mark the payment and invoice together.
3. The browser returning from Paymob proves nothing. Only the callback marks an invoice paid.
4. A second successful payment on a paid invoice is recorded and flagged to your team for a refund.
5. Follow OnSite in the apps: checkout on the web only, and phone apps show status, behind a flag. Check the
   current App Store and Google Play rules before adding any payment link to them.
6. Accounts have no email and Paymob requires a valid one, so use a real fallback address.

## Phase C: saved cards, renewals and retries (M)

Keep OnSite's rules, which come from real incidents:

- Saving a card charges 5 EGP to verify it, and the screen says so first.
- One collection per invoice at a time, and at least 1 hour between attempts.
- Retry every 24 hours, 4 attempts per card. A new card starts a new count.
- If the reply can't be read, the charge stays pending. It is never marked failed.
- The last card can't be removed while a paid plan renews.
- Send one receipt per payment, claimed in the database first.

There is no SMS or email channel yet, so failures appear as in-app notices (plan 3) and in the console's
"needs attention" page.

## Phase D: read-only for unpaid clinics (S, but risky)

One interceptor on `/api/ex/clinics/{clinicId}/**` refuses writes with `402 subscriptionreadonly`. Still
allowed: all reading, CSV export, paying, day close, patient receipts and complaints.

**The app must change first.** Its offline queue deletes any item the server rejects, showing only a failure
message. A receptionist who recorded payments offline would lose them when the clinic became read-only. The
queue must keep items on `402` and send them after payment. So:

1. Change the queue in the app.
2. Turn enforcement on.

Read-only starts at the clinic's midnight through `ClinicClockEx`, never in the middle of a shift.

## Later

- **Egyptian e-invoices.** OnSite files them through its own signing service. ClinicOS subscriptions are sales
  by the same company, so ask your accountant whether filing must start with the first paid invoice.
- Yearly plans (the model supports them), coupons, and message charges once a provider exists.

## Copy to change when live

`terms.sections.billing.body`, `privacy.sections.yourRights.body`, both dates, and the landing page if VAT is
added on top. Both languages.
