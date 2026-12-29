package com.remotiex.clinicos.service.ex;

import com.remotiex.clinicos.domain.enumeration.BookingState;
import com.remotiex.clinicos.domain.enumeration.PaymentMethod;
import com.remotiex.clinicos.domain.enumeration.TransactionKind;

/** The words in an exported file, the same ones the app uses. */
enum ExportTextEx {
    EN,
    AR;

    static ExportTextEx of(String language) {
        return "ar".equals(language) ? AR : EN;
    }

    Object[] patients() {
        return this == EN
            ? new Object[] { "Patient ID", "File number", "Name", "Phone", "Birth year", "Gender", "Blocked", "Block reason" }
            : new Object[] { "كود المريض", "رقم الملف", "الاسم", "الموبايل", "سنة الميلاد", "النوع", "محظور", "سبب الحظر" };
    }

    Object[] visits() {
        return this == EN
            ? new Object[] {
                  "Visit ID",
                  "Date",
                  "Shift start",
                  "Queue number",
                  "Patient",
                  "Phone",
                  "Doctor",
                  "Status",
                  "Services",
                  "Discount",
                  "Total after discount",
                  "Paid",
              }
            : new Object[] {
                  "كود الزيارة",
                  "التاريخ",
                  "بداية الشيفت",
                  "النمرة",
                  "المريض",
                  "الموبايل",
                  "الدكتور",
                  "الحالة",
                  "الخدمات",
                  "الخصم",
                  "الإجمالي بعد الخصم",
                  "المدفوع",
              };
    }

    Object[] payments() {
        return this == EN
            ? new Object[] {
                  "Payment ID",
                  "Visit ID",
                  "Visit date",
                  "Recorded or last corrected",
                  "Patient",
                  "Phone",
                  "Doctor",
                  "Method",
                  "Amount",
                  "Receipt number",
                  "Recorded by",
              }
            : new Object[] {
                  "كود الدفعة",
                  "كود الزيارة",
                  "تاريخ الزيارة",
                  "وقت التسجيل أو آخر تصحيح",
                  "المريض",
                  "الموبايل",
                  "الدكتور",
                  "طريقة الدفع",
                  "المبلغ",
                  "رقم الإيصال",
                  "سجّلها",
              };
    }

    Object[] settlements() {
        return this == EN
            ? new Object[] { "Entry ID", "Time", "Doctor", "Type", "Visit ID", "Clinic owes the doctor", "Doctor owes the clinic", "Note" }
            : new Object[] {
                  "كود الحركة",
                  "الوقت",
                  "الدكتور",
                  "النوع",
                  "كود الزيارة",
                  "للدكتور عند العيادة",
                  "للعيادة عند الدكتور",
                  "ملاحظة",
              };
    }

    String yesNo(Boolean value) {
        boolean yes = Boolean.TRUE.equals(value);
        if (this == EN) {
            return yes ? "Yes" : "No";
        }
        return yes ? "أيوه" : "لأ";
    }

    String gender(String value) {
        return switch (value) {
            case "M" -> this == EN ? "Male" : "ذكر";
            case "F" -> this == EN ? "Female" : "أنثى";
            case null -> null;
            default -> value;
        };
    }

    String state(BookingState state) {
        return switch (state) {
            case PENDING_PAYMENT -> this == EN ? "Awaiting payment" : "في انتظار الدفع";
            case PENDING_APPROVAL -> this == EN ? "Awaiting approval" : "في انتظار الموافقة";
            case CONFIRMED -> this == EN ? "Booked" : "محجوز";
            case CHECKED_IN -> this == EN ? "Arrived" : "وصل";
            case IN_ROOM -> this == EN ? "In room" : "في الكشف";
            case SERVED -> this == EN ? "Served" : "خلص كشف";
            case DONE -> this == EN ? "Done" : "تم";
            case NO_SHOW -> this == EN ? "No-show" : "غاب";
            case CANCELLED_PATIENT -> this == EN ? "Cancelled" : "ملغي";
            case CANCELLED_CLINIC -> this == EN ? "Cancelled by clinic" : "ملغي من العيادة";
            case REJECTED -> this == EN ? "Rejected" : "مرفوض";
            case EXPIRED -> this == EN ? "Expired" : "منتهي";
        };
    }

    String method(PaymentMethod method) {
        return switch (method) {
            case CASH -> this == EN ? "Cash" : "كاش";
            case INSTAPAY -> this == EN ? "InstaPay" : "إنستاباي";
            case WALLET -> this == EN ? "Wallet" : "محفظة";
            case CARD_POS -> this == EN ? "Card" : "كارت";
        };
    }

    String kind(TransactionKind kind) {
        return switch (kind) {
            case VISIT_PAYMENT -> this == EN ? "Visit payment" : "دفعة زيارة";
            case PREPAYMENT -> this == EN ? "Prepayment" : "مقدّم";
            case PREPAYMENT_APPLIED -> this == EN ? "Prepayment applied" : "مقدّم مستخدم";
            case REFUND -> this == EN ? "Refund" : "مبلغ مسترجع";
            case NO_SHOW_FORFEIT -> this == EN ? "No-show forfeit" : "خصم غياب";
            case SHIFT_RENT_ACCRUAL -> this == EN ? "Shift rent" : "إيجار شيفت";
            case SETTLEMENT_PAYOUT -> this == EN ? "Payout" : "مبلغ مسدّد";
            case OWNER_OVERRIDE -> this == EN ? "Owner override" : "تعديل المالك";
            case CORRECTION_REVERSAL -> this == EN ? "Correction" : "تصحيح";
            case SALARY_ACCRUAL -> this == EN ? "Salary" : "مرتب";
        };
    }
}
