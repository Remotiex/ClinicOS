# Clinic Management Platform ("ClinicOS") — Project Context Export
*Session handoff document — import into a new project alongside the four artifact files. Updated: July 9, 2026.*

## 1. What this project is

A SaaS platform for **small private clinics in Egypt** handling three pillars: **reservations, queueing, and financials** (doctor↔owner settlements). Built by Mazen (10+ yrs SWE) as product owner + tech lead. Strategy: **no pre-MVP field research** — build for the known 80% case, pilot with 3 clinics, iterate from real feedback. The pilot clinics ARE the research.

**Core product bets:**
- The receptionist's smartphone is the clinic's only infrastructure (mostly no PC). Mobile-first, Arabic-first (Egyptian), RTL, offline-tolerant.
- Two claims to prove in pilot: (a) the desk is faster than the paper notebook, (b) the settlement number is trusted by both owner and doctors.
- Anti-fraud receipts are the killer feature: system-sent payment receipt to the patient on every recorded payment (NEVER tap-to-send — the receptionist is the audited party), with a mismatch complaint button routing to the owner only. Catches the "doctor said 500, receptionist recorded 400" skim.
- The doctor's personal app (multi-clinic consolidated earnings + operations calendar) is the acquisition wedge — doctors push their other clinics to adopt.

## 2. Artifacts produced (add these files to the project)

1. **clinic-requirements.md** — Requirements v1.0, CLOSED. 64 FRs + 5 ORs, stakeholder narrative (Dr. Ahmed persona), RBAC matrix, NFRs, 3-tier release plan (Pilot Cut → Fast-Follow → Phase 2), success metrics, open questions.
2. **clinic-data-model.md** — Data Model v1.0. 12-state booking state machine (incl. `served` — clinical flow never waits for payment), double-entry ledger (5 account types, sum=0, worked examples), ~25 entities, sync model, atomic queue-number assignment.
3. **receptionist-screen-map.md** — Screen map S-01..S-11 with FR traceability (S-01 queue, S-02 3-step booking, S-03 checkout, S-04 weekly calendar, S-05 search; fast-follow: approvals inbox, waitlist, substitution).
4. **receptionist-prototype.html** — Single-file interactive Arabic RTL prototype (mobile-sized, ~430px): registration/onboarding wizard (7 steps, all 4 comp models, live policy preview, invited-user path), receptionist view (queue with skip/return, weekly calendar with per-shift booking lists, 3-tap booking with family profiles, checkout with receipt toast), owner view (7-day revenue bars, complaint resolution flow, discrepancy alert, settlements with drill-down + payout). Design system: pharmacy-green teal #0C6B58, amber #DD8E1E for in-room/money, ticket-notch "now serving" card, Cairo 900 numerals, IBM Plex Sans Arabic, Arabic-Indic numerals.
5. **ClinicOS.jdl** — JHipster JDL: 24 entities, 20 enums, all relationships, application block (baseName ClinicOS, MySQL, JWT, monolith, react client kept as internal back-office).

## 3. Key decisions log (chronological, with rationale)

- **Skip field research pre-MVP**; design data model flexibly instead (ledger not fields, state machines, follow-up linkage).
- **Booking = visit, one entity**, 12 states: PENDING_PAYMENT → PENDING_APPROVAL → CONFIRMED → CHECKED_IN → IN_ROOM → SERVED → DONE (+NO_SHOW, CANCELLED_PATIENT, CANCELLED_CLINIC, REJECTED, EXPIRED). `SERVED` added after review: "التالي" never blocks on payment; walkout-without-paying = done with balance-due receivable.
- **Double-entry ledger**, allocation at posting time from the compensation agreement effective on the *visit date*. Accounts: CLINIC_CASH (the drawer), CLINIC_BANK (all other clinic money), CLINIC_REVENUE, DOCTOR_PAYABLE (sign = direction), PATIENT_CREDIT, RENT_INCOME. Corrections are reversals; overrides need mandatory reason.
- **4 compensation models**: percentage (per-kind override), shift rent (with `collectionBy = CLINIC|DOCTOR` → bidirectional settlement "مين له عند مين"), salary, hybrid. Pilot ships percentage + rent; salary/hybrid schema-ready, UI later.
- **Patient identity per clinic** (no cross-clinic patient graph — privacy + Egypt PDPL 151/2020). **Family profiles**: multiple patient profiles per phone (pediatrics!), history/no-shows per profile, OTP/policy per phone.
- **First-visit fee (فتح ملف)**: separate service, clinic- or doctor-scope, auto-detect on "no completed visit", own split rule (never rides inside كشف split), shown upfront. Pilot: manual line; auto-detect fast-follow.
- **Public booking link** per clinic slug: OTP verify → versioned policy card accepted (checkbox+timestamp stored) → confirmation mode per clinic (AUTO | APPROVAL, independent of prepay) → optional prepay via Instapay transfer + screenshot upload, receptionist verifies vs. real notification → auto-expire pendings. Gateway (Paymob) later automates the payment leg only.
- **Cancellations**: clinic-cancelled ⇒ always full refund/credit choice. Doctor shift-cancel = one-tap broadcast. Substitution (FR-43) = offer per patient (stay at possibly different price / cancel with full refund), booking stays CONFIRMED meanwhile. Capacity cut = manual cancels + bulk-notify assist. No-show deductions split per comp rules into the ledger.
- **Waitlist in MVP** (cascading offers, confirm-within-window). Session packages + derma/physio segment EXCLUDED for now. Seasonal (Ramadan) schedules: manual shift edits in MVP.
- **Skip/return on queue**: number fixed, position mutable; returner gets priority next ("لما يرجع يدخل على طول") — flag: some clinics may want strict order → per-clinic setting, open question.
- **Messaging economics**: SMS/WhatsApp API metered per message, sold as add-on/pay-as-you-go (FR-31). Tap-to-send (free) for confirmations/broadcasts in pilot; receipts REQUIRE system-sent channel from day one. WhatsApp Business API = first paid upsell (waitlist offers + substitution prompts made it load-bearing).
- **Doctor personal space**: one account, per-clinic roles, strict isolation, consolidated dashboard (his eyes only), personal calendar = clinic shifts across clinics + operations at ExternalLocations (hospitals = doctor-owned list, not tenants; operation patients free-text; fees personal-only, never clinic ledger; conflict detection → shortcuts to cancel/substitute/cut flows).
- **Prototype conventions**: today's live shift's booking list = the queue screen (one source of truth); nav اليوم/الأسبوع/[+]/بحث/المزيد.

## 4. Tech stack (DECIDED)

- **Backend**: Spring Boot + **JHipster** (kicked off from ClinicOS.jdl), monolith, JWT, Maven. React admin app kept as internal back-office/concierge tool (custom pages under `/ex`; the generated entity screens, REST, services and DTOs were removed, see `.yo-resolve`).
- **DB**: **MySQL** (team standard). ⚠️ Consequences vs. original Postgres design:
  1. **No RLS** → tenancy in app layer: Hibernate `@Filter("clinicFilter")` on every clinic-scoped entity, enabled per-request from JWT memberships. Do this BEFORE business logic.
  2. **Ledger sum=0** → service-layer invariant: single `@Transactional` posting method is the only ledger write path.
  3. **Composite uniques via Liquibase** (JDL can't): booking(shift_instance_id, queue_number); patient_account(clinic_id, phone); shift_instance(template_id, date); ledger_account(clinic_id, type, doctor_member_id, patient_account_id).
  - JSONB → TextBlob JSON strings (paramsJson, contentJson, linesJson).
  - Atomic queue number: single UPDATE `next_queue_number = next_queue_number + 1 WHERE id=? AND next_queue_number <= capacity` (native query), 0 rows = full → waitlist.
- **Frontend**: React Native + **Expo** exporting Android, iOS, and web. Offline: outbox queue + `clientId UUID` idempotent upserts (scope: today's shift only) — no sync framework.
- **Deploy**: AWS. RDS MySQL, S3 for screenshots, but Egyptian SMS aggregator (not SNS) for OTP/receipts.
- Entity naming in JDL: `ServiceItem` (catalog), `BookingLine` (visit lines) — avoids `BookingServiceService` codegen; `UserProfile` ↔ built-in User via builtInEntity.

## 5. Pilot cut (build target: 3 clinics in 6–8 weeks)

Auth (phone+OTP) & tenancy → clinic/shift setup (concierge-onboarded) → receptionist booking w/ family profiles → live queue (check-in, next, skip/return, served) → weekly calendar w/ per-shift booking lists → payments + mid-visit add + ledger → system receipts + complaint channel + corrected-receipt-on-edit → percentage & rent settlements (bidirectional) + report PDF + dispute pack → end-of-day close → cancellations/no-shows + shift-cancel broadcast → owner dashboard + override w/ reason → audit log → Arabic RTL → offline queue → atomic slots. First-visit fee manual.

**Fast-follow order**: 1) public booking link + screenshot prepay, 2) waitlist + capacity-cut notify, 3) substitution prompts, 4) doctor personal space (multi-clinic dashboard + operations calendar), 5) fee auto-detect + salary/hybrid UI, 6) WhatsApp Business API paid tier.

**Operational (OR-01..05)**: concierge onboarding; OTP auth + remote deactivation; billing = free pilots → base sub + metered messaging, read-only on non-payment (never data hostage); CSV export promise; dedicated support WhatsApp.

## 6. Market context (researched July 2026)

Patient booking: Vezeeta dominant; Ekshef, Clinido, Altibbi, Doctorak. Clinic SaaS competitors: ClinicGateway, Clintee, Tag PM, Clinica, Veeyra — differentiators they market: ETA e-Receipt integration, Arabic, local insurance. **Gap we attack: doctor↔owner settlement layer — nobody does it well.** Price anchors: specialist كشف ≥500 EGP, consultant 1,000+; ~20% of doctors raised prices early 2026. e-Receipt readiness = Phase 2 NFR (don't block it architecturally).

## 7. Immediate next steps (where we left off)

1. Mazen runs `jhipster jdl ClinicOS.jdl` (was kicking off same day).
2. Week-1 checklist: Hibernate tenancy filter, ledger posting service (sum=0), Liquibase composite uniques, S3 bucket, SMS aggregator pick, staging env.
3. Pending artifacts (not yet produced): Liquibase changelog for composite constraints; full pilot backlog (epics→tickets with FR-mapped acceptance criteria); doctor-view prototype tab (سارة's "مستحق لك" + multi-clinic consolidated view); pilot one-pager agreement + concierge onboarding checklist.
4. Sales motion: demo prototype (register → configure → run desk → read money; complaint-resolution sheet is the strongest 30 seconds) to candidate pilots — ideally one solo-owner clinic, one percentage-doctors clinic, one renting-doctor clinic. Pilots free for weekly feedback.

## 8. Open questions / watch-list

- Queue return policy (priority vs. strict order) → per-clinic setting.
- استشارة window norm (14 days default, per-doctor config).
- Will visiting doctors accept owner seeing live patient counts? (political)
- Receptionist personal WhatsApp vs. clinic SIM (onboarding recommends clinic SIM).
- عربون prevalence for procedures → if common, prepayment urgency rises.
- Scope-creep guard: spec is CLOSED at v1.0; new ideas go to backlog, not the spec.
