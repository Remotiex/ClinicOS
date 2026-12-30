# Plan 3: Unbuilt features

## The filter

| Feature                                                    | Needs a provider?                                                     | Where   |
| ---------------------------------------------------------- | --------------------------------------------------------------------- | ------- |
| Doctor adds services; queue total; free amount             | No                                                                    | Wave B  |
| Full audit log                                             | No                                                                    | Wave A  |
| In-app notices of changed terms                            | Yes, step 8                                                           | Wave C  |
| CSV export                                                 | Yes, step 8                                                           | Wave C  |
| Screenshot upload (built, step 11)                         | No. Only an S3 bucket in your own AWS account.                        | Wave C  |
| Salary and hybrid pay (built, step 11)                     | No                                                                    | Wave C  |
| Patients accepting the policy (built, step 11)             | No, using a link in the WhatsApp message staff already send           | Wave C  |
| Automatic no-shows (built, step 11)                        | No                                                                    | Wave C  |
| Waitlist, substitute doctors (built, step 11)              | Partly. Staff can run them by phone; automatic offers need messaging. | Wave D  |
| Doctor view across clinics, PDF reports (built, step 11)   | No                                                                    | Wave D  |
| Subscriptions and read-only accounts (built, steps 6 to 9) | Paymob                                                                | Plan 2  |
| **Sending receipts to patients**                           | **Yes, SMS or WhatsApp API**                                          | Blocked |
| **Automatic booking messages and reminders**               | **Yes**                                                               | Blocked |
| **One-time codes**                                         | **Yes**                                                               | Blocked |
| **Patients booking online**                                | **Yes.** The spec requires a verified phone.                          | Blocked |
| **Patients paying online**                                 | **Yes.** Each clinic would need its own payment account.              | Blocked |
| **Message charges**                                        | **Yes**                                                               | Blocked |

Receipts must not use the WhatsApp link as a shortcut. The receptionist is the person the receipt checks, so
they can't be the one who sends it.

## Wave A: money fixes (M) — built

Items 1, 2, 5, 6 and 7 were not in your list. The text below describes each problem as it was; `PaymentServiceExIT`
and `BillingServiceExIT` cover the fixes. As built:

- **Item 5:** only the server is fixed. The app has no field for the follow-up price or window, and its booking
  screen shows the normal price, so both move to wave B.
- **Item 6:** the owner or a receptionist blocks a phone number, with a reason, from the patient's page.
- **Item 8:** the server refuses both models too.

1. **A paid visit's line can be deleted.** `BillingServiceEx.removeLine` checks payments on the visit in the
   URL, but finds the line by clinic only. Calling it with an unpaid visit's ID and a paid visit's line ID
   deletes the paid line. Check that the line belongs to the visit, and refuse closed visits.
2. **A doctor's share is wrong when a service is added after a payment.** Each payment is split across all
   lines, including those already paid. Example: 400 paid for a visit at 60%, then a 100 procedure at 70% is
   added and paid. The doctor should get 240 + 70 = 310 but gets 240 + 62 = 302. Split the running total, then
   subtract what was already posted. Wave B makes this case common, so fix it first.
3. **Audit gaps.** Log adding a line, removing a line and discounts, with before and after values.
4. **Discounts.** Require a reason, and refuse a discount above the price (nothing stops a negative bill now).
5. **Follow-up price is ignored.** The clinic can set `followupPrice` and a window, but the server bills the
   normal price. The app checks the window; the server doesn't.
6. **Blocked patients can still book**, and no clinic endpoint can block one. Add block and unblock, and
   check it when booking.
7. **Receipts are stamped as delivered when only queued.** `deliveredAt` is set on creation. Leave it empty
   until a provider confirms, and return the message status with the payment. Checkout can then stop saying
   "sent".
8. **Hide salary and hybrid** in compensation setup until wave C. Today a clinic can choose them and then
   can't take payments for that doctor.

## Wave B: billing from the doctor's room (M) — built

As built:

- **Item 1:** a doctor can't give a discount or add another doctor's service. Adding a service, taking a payment
  and closing the visit lock the visit, so two phones can't change it at the same moment.
- **Item 3:** the row shows "Paid" or what is left once a payment exists. Before that it shows only the total,
  because some rent doctors collect their own fees and the clinic records no payment.
- **Item 4 (step 11):** only while nothing is paid. A doctor on a salary who doesn't see amounts can't set a price.
- **Item 5:** the booking screen uses the shift's date and the chosen service's own window, as the server does.

1. Doctors can add and remove services on **their own** patients' visits while in the room or just served.
   Payments stay with the desk.
2. A "Services" button on the doctor's queue.
3. The receptionist's queue shows the total and whether it is paid. Checkout refreshes when opened or focused.
4. Free amount: the owner or the treating doctor may set a price above or below the list, with a reason. The
   receipt shows both prices and the change is audited. The receptionist keeps discounts only.
5. Follow-up price: fields for the price and window in the price list, and the price that will be billed on the
   booking screen.

Done when: the doctor adds a service on one phone, and the desk sees the new total on its next refresh, takes
payment, and the settlement matches a hand calculation.

## Wave C (order matters)

| #         | Feature               | What to build                                                                                                                                                                            | Size |
| --------- | --------------------- | ---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | ---- |
| 1 (built) | In-app notices        | Notice and read-receipt tables, a console page to publish, a banner in the app. Also used for billing warnings and terms changes.                                                        | M    |
| 2 (built) | CSV export            | Owner only: patients, visits, payments, settlements. Streamed, audited, Arabic opens correctly in Excel, and cells starting with `=`, `+`, `-` or `@` are neutralised.                   | M    |
| 3         | Audit log for owners  | Read endpoint and screen                                                                                                                                                                 | S    |
| 4 (built) | Screenshot upload     | Private S3 bucket, short-lived upload and view links, size and type limits, deletion after a set time. The app's AWS role has no S3 access today. Works when the photo is taken offline. | M    |
| 5 (built) | Automatic no-shows    | At day close, list confirmed patients who never arrived and let staff confirm in one tap                                                                                                 | S    |
| 6 (built) | Policy acceptance     | A private booking page at `/b/{token}`, linked from the WhatsApp message staff already send. It shows the policy and price, and stores the accepted version and time.                    | M    |
| 7 (built) | Salary and hybrid pay | Monthly salary accrual once per doctor per month, settlement view, hidden visit amounts (FR-54). The app saves `amount`, the data model says `monthly`: pick one. Needs decision 7.      | L    |

**Notices as built (step 8).** Admin and Operations publish in the console, in Arabic and English, to owners or to
everyone in a clinic. A published notice can't be edited, only withdrawn. A clinic doesn't see notices from before it
joined. Billing warnings are worked out from the subscription each time, not stored, so they go away once paid.

**CSV export as built (step 8).** On the website only. The file is built in memory, not streamed as planned: a file cut
off halfway would look complete. That is why a period is at most 366 days. Each export is in the audit log with its
period and number of rows, never its contents.

A policy acceptance through this link proves that someone holding the link accepted, not that the phone number
is theirs.

**The rest of wave C as built (step 11).**

- **Screenshots:** staff add the picture after recording a payment, not while recording it, and it needs a connection.
  JPEG, PNG, WebP or HEIC, up to 5 MB. The app sends it straight to a private S3 bucket with a link that works for 5
  minutes. Off until the bucket is set up (`deploy/README.md`). Deleted after 365 days.
- **No-shows:** the day-close screen lists the day's confirmed patients who never checked in. Nobody is marked without
  a tap.
- **Policy:** the page at `/b/{token}` names the clinic, doctor, time, price and policy, but never the patient, because
  links get forwarded.
- **Salary and hybrid:** terms are `{"monthly":8000}` and
  `{"monthly":3000,"doctor_pct_above":{"threshold":20000,"pct":30}}`. A month is posted once it is over. If an agreement
  covers part of a month, salary and threshold count by day. Salaried doctors don't see visit amounts unless the owner
  allows it. The dashboard shows salaries next to the clinic's share, not deducted from it.
  The settlement's headline is everything still owed, so a month that wasn't paid out stays payable in the next one.

## Wave D — built (step 11)

- **Substitute:** only before anyone in the shift is in the room, seen or has paid. Staff call each patient and note
  "stays" or "doesn't want it", which cancels the booking.
- **Waitlist:** only for a full shift. When a seat frees up, Today tells the desk; nothing is sent to the patient.
- **After Done:** the desk can add a service, never remove one.
- **Across clinics:** the coming 7 days and this month's earnings per clinic. A doctor gets into a second clinic only when
  one owner copies their staff to it. Adding someone whose phone is already registered is still refused, so a doctor who
  works for two owners can't use one account yet (FR-55).
- **PDF:** the settlement opens the browser's print window, where it can be saved as a PDF. Website only.

**Found while testing, fixed after:** the day close expected InstaPay, wallet and card payments to be in the cash
drawer. They are now posted to `CLINIC_BANK`, and the owner says whether a payout comes from the drawer.

The original list:

1. Substitute doctor: staff reassign a shift, settlement follows the substitute, and staff call the patients. (M)
2. Waitlist run by staff: add to a list, and prompt the desk when a seat frees up. (M)
3. Add a service after Done, posted as a separate ledger entry. (M)
4. Doctor's view across clinics, visible only to that doctor. (L)
5. PDF reports: start with a print-ready settlement page. (S)

## Start now: the provider

Receipts, reminders, codes and online booking all wait on one choice of SMS or WhatsApp provider. Approval of
sender names and message templates takes outside time, so start it alongside step 1. The code has one place to
plug it in, `MessageSenderEx`.

## Rules for each feature

- Follow your copy table: update `en.ts` and `ar.ts` with the same keys, only when the feature is live.
- Update the date on the privacy or terms page whenever its text changes, and have a lawyer review it.
- New entity: `.yo-resolve` first.
- Every clinic query goes through `TenantContextEx`, with a test that another clinic is refused.
