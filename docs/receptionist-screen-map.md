# Receptionist App — Screen Map (v1.0)

Companion to Requirements v1.0 and Data Model v1.0. The receptionist app is the pilot's make-or-break surface: every screen below is judged against **booking in ≤15 seconds / ≤3 taps** (NFR-04) on a mid-range Android phone, one-handed, Arabic RTL.

**Navigation shell:** bottom nav with 4 tabs — **اليوم** (queue), **حجز** (new booking, center prominent), **بحث** (patients), **المزيد** (everything else). The receptionist lives in اليوم; every other screen is ≤2 taps away.

---

## Pilot-cut screens

### S-01 · اليوم — Queue (home screen)
The desk's command center. FR-11–16, FR-20.
- **Shift header:** doctor name, shift time, booked/capacity (١٨/٢٠), shift switcher chip when multiple shifts today.
- **Now-serving ticket:** oversized نمرة, patient name, "التالي ◀" advances the queue (doctor can do the same from his app — both write the same transition).
- **Queue list:** each row = ticket-number chip + name + visit-type chip (كشف/استشارة/إجراء) + state. Primary action per state: محجوز → **وصل** (check-in); وصل → (waits); في الكشف → **الدفع** (opens S-03). Overflow: تخطّي/رجوع (skip/return, FR-16), إلغاء.
- **Offline banner** when connectivity drops — queue keeps working, provisional numbers marked (NFR-02).
- **Footer actions:** إعلان تأخير (delay broadcast, FR-15) · إقفال اليوم (S-07).

### S-02 · حجز جديد — New booking flow
The 15-second promise. FR-05–10, FR-41, FR-64. Three steps, each one screen:
1. **رقم الموبايل** — number pad first; on match, existing account's **profiles** appear instantly (أم كريم، كريم، لينا) + "فرد جديد" quick-add (name only). New number → name field appears inline. *(Tap 1: profile.)*
2. **نوع الزيارة** — big buttons with live prices: كشف ٤٠٠ · استشارة مجاني (only enabled when a كشف exists inside the follow-up window — auto-linked, FR-04) · إجراء. First-time profile shows "+ فتح ملف ٥٠" line automatically (manual in pilot). *(Tap 2: type.)*
3. **تأكيد** — summary card; confirming reveals the **نمرة** full-screen (the moment the receptionist reads aloud to the patient on the phone) + "إرسال واتساب" tap-to-send with the composed confirmation (FR-10). *(Tap 3: confirm.)*
Walk-in uses the same flow; shift defaults to the currently open one. Duplicate warning inline (FR-09); full shift → offer waitlist (fast-follow) or overbook with reason (FR-08).

### S-03 · الدفع — Checkout sheet
Slides over the queue. FR-17, FR-44, FR-56–57.
- Service lines with frozen prices; **+ إضافة خدمة** for mid-visit additions (FR-44); discount per line with reason (خصم — السبب).
- Total, payment-method chips (كاش / إنستاباي / محفظة / كارت).
- **سجّل الدفع** → posts payment + ledger, fires the **system receipt** — confirmation toast: "تم إرسال إيصال #١٠٤٣ للمريض" (FR-56). The receptionist cannot suppress it; the toast tells her it happened.
- Prepaid credit (fast-follow) appears as an auto-applied line.

### S-04 · الأسبوع — Weekly schedule
The answer to "امتى د. سارة؟" — the second most common phone question after "عايز احجز". Vertical day list (السبت→الجمعة), each day's shifts as cards: doctor, specialty, time, booked/capacity with a fill bar (green→amber→red). Tap an open shift → booking flow targeted at it (future bookings don't touch today's queue); full shifts show مكتمل → waitlist (fast-follow). Also where the receptionist visually verifies schedule changes after the owner edits shifts (FR-50).

### S-05 · بحث — Patients
Search by phone or name → account card with its profiles; per profile: visit history, no-show count badge (FR-26), upcoming bookings, "احجز" shortcut into S-02 step 2.

### S-06 · إعلانات — Broadcast composer
FR-15, FR-25, FR-45. Pick scope (remaining in shift / all booked / selected), pick template (تأخير / إلغاء شيفت / تغيير), preview, send — tap-to-send loop in pilot (opens WhatsApp per recipient with prefilled text, checklist tracks progress), API tier automates later. Shift-cancel additionally transitions all bookings and queues the refund/credit prompts.

### S-07 · إقفال اليوم — End-of-day close
FR-20. System total by method vs. **counted cash input**; discrepancy computed and shown before confirming; note field; "أقفل اليوم" locks the day's edits (owner can still override with reason).

### S-08 · المزيد
Profile, language, clinic info, support shortcut ("بلّغ عن مشكلة", OR-05), sync status. **No prices, no settlements, no compensation anywhere in this app** — RBAC by absence.

## Fast-follow screens (spec'd, not in pilot build)
- **S-09 · طلبات الحجز — Approvals inbox:** link bookings pending approval/payment; screenshot viewer side-by-side with amount due; موافقة / رفض (سبب) (FR-34–36).
- **S-10 · قائمة الانتظار — Waitlist** per shift with offer status (FR-42).
- **S-11 · Substitution responses** tracker (FR-43).

## Next surfaces after receptionist (separate maps)
- **Owner:** dashboard (revenue, discrepancies, complaints), settlement reports + dispute pack, overrides, staff & price management.
- **Doctor:** my queue ("التالي" button), my earnings per comp model, personal calendar + operations.

---

**Prototype:** `receptionist-prototype.html` implements S-01 → S-02 → S-03 end-to-end with live state, so the ≤3-tap claim can be tested with a real receptionist.
