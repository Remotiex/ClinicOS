import auditLog from 'app/entities/audit-log/audit-log.reducer';
import booking from 'app/entities/booking/booking.reducer';
import bookingEvent from 'app/entities/booking-event/booking-event.reducer';
import waitlistEntry from 'app/entities/waitlist-entry/waitlist-entry.reducer';
import substitutionOffer from 'app/entities/substitution-offer/substitution-offer.reducer';
import serviceItem from 'app/entities/service-item/service-item.reducer';
import bookingLine from 'app/entities/booking-line/booking-line.reducer';
import clinic from 'app/entities/clinic/clinic.reducer';
import clinicMember from 'app/entities/clinic-member/clinic-member.reducer';
import compensationAgreement from 'app/entities/compensation-agreement/compensation-agreement.reducer';
import ledgerEntry from 'app/entities/ledger-entry/ledger-entry.reducer';
import dayClose from 'app/entities/day-close/day-close.reducer';
import payment from 'app/entities/payment/payment.reducer';
import receipt from 'app/entities/receipt/receipt.reducer';
import paymentComplaint from 'app/entities/payment-complaint/payment-complaint.reducer';
import clinicPolicy from 'app/entities/clinic-policy/clinic-policy.reducer';
import clinicMessage from 'app/entities/clinic-message/clinic-message.reducer';
import externalLocation from 'app/entities/external-location/external-location.reducer';
import ledgerAccount from 'app/entities/ledger-account/ledger-account.reducer';
import ledgerTransaction from 'app/entities/ledger-transaction/ledger-transaction.reducer';
import operation from 'app/entities/operation/operation.reducer';
import patientAccount from 'app/entities/patient-account/patient-account.reducer';
import patientProfile from 'app/entities/patient-profile/patient-profile.reducer';
import shiftInstance from 'app/entities/shift-instance/shift-instance.reducer';
import shiftTemplate from 'app/entities/shift-template/shift-template.reducer';
import userProfile from 'app/entities/user-profile/user-profile.reducer';
/* jhipster-needle-add-reducer-import - JHipster will add reducer here */

const entitiesReducers = {
  userProfile,
  clinic,
  clinicMember,
  patientAccount,
  patientProfile,
  shiftTemplate,
  shiftInstance,
  booking,
  bookingEvent,
  waitlistEntry,
  substitutionOffer,
  serviceItem,
  bookingLine,
  compensationAgreement,
  ledgerAccount,
  ledgerTransaction,
  ledgerEntry,
  dayClose,
  payment,
  receipt,
  paymentComplaint,
  clinicPolicy,
  clinicMessage,
  externalLocation,
  operation,
  auditLog,
  /* jhipster-needle-add-reducer-combine - JHipster will add reducer here */
};

export default entitiesReducers;
