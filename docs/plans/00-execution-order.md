# Execution order

Written 2026-12-28 from the code at `71cabbc` (backend) and `66c48f9` (client). All steps are built on one
branch, `feature/admin-billing-plan`, in both repositories.

| Plan | File |
|---|---|
| 1. Admin console | [01-admin-console.md](01-admin-console.md) |
| 2. Subscriptions and Paymob | [02-subscriptions-paymob.md](02-subscriptions-paymob.md) |
| 3. Unbuilt features that need no provider | [03-unbuilt-features.md](03-unbuilt-features.md) |

The three plans depend on each other, so they run interleaved. Sizes are relative: S, M, L.

ClinicOS is not in production, so no step handles old data or older app versions.

| Step | Work | Plan | Size | Why here |
|---|---|---|---|---|
| 1 (built) | Make regeneration safe, then remove registration and JHipster branding | 1, phases A and A2 | M | Today a forced regeneration breaks public sign-in. Every later step adds entities. |
| 2 (built) | Fix the money bugs; hide salary and hybrid pay | 3, wave A | M | Wrong money and missing audit entries should not wait for new features. |
| 3 (built) | Add the missing timestamps | 1, phase B | S | Dates not recorded today cannot be recovered later. |
| 4 (built) | Console shell, roles, clinics list and clinic page | 1, phase C | L | Billing needs somewhere for your team to work. |
| 5 (built) | Doctor adds services; total on the queue; follow-up price fields | 3, wave B | M | Independent of 3 and 4, so it can run in parallel. |
| 6 (built) | Subscription core with manual payments | 2, phase A | L | You can sell and record InstaPay or cash before Paymob is wired. |
| 7 (built) | Paymob checkout, saved cards, renewals and retries | 2, phases B and C | L | Needs invoices from step 6. |
| 8 (built) | In-app notices and CSV export | 3, wave C, items 1 and 2 | M | Clinics must be warned, and able to export, before anything locks. |
| 9 (built) | Turn on read-only for unpaid clinics | 2, phase D | S | Needs step 8. The app's offline queue must keep rejected items first (plan 2, phase D). |
| 10 (built) | Management dashboard with revenue | 1, phase D | M | Needs real subscription data. |
| 11 (built) | Remaining features | 3, rest of C, then D | L | Ordered inside plan 3. |

## Decisions

Work can start without these: steps 1 to 5 don't depend on them. The default applies unless you change it.

| # | Question | Default | Needed by |
|---|---|---|---|
| 1 | Do 499 and 999 EGP include 14% VAT? | No, VAT is added on top, as in OnSite. The landing page must then say so. | Step 6 |
| 2 | Trial length, and is a card needed? | 14 days, no card, one trial per owner | Step 6 |
| 3 | Clinics with more than 3 doctors? | A custom plan your team sets per clinic | Step 6 |
| 4 | Same Paymob merchant account as OnSite, or a new one? | Same account; the callback URL is set per payment | Step 7 |
| 5 | How long after a missed payment before read-only? | 7 days | Step 9 |
| 6 | What does "hybrid pay" mean? The spec says salary plus a percentage above a threshold; the app collects a percentage plus shift rent. | The spec's version | Wave C |
