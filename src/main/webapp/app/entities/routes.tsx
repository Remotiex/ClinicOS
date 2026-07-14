import React from 'react';
import { Route } from 'react-router';

import ErrorBoundaryRoutes from 'app/shared/error/error-boundary-routes';

import AuditLog from './audit-log';
import Booking from './booking';
import BookingEvent from './booking-event';
import BookingLine from './booking-line';
import Clinic from './clinic';
import ClinicMember from './clinic-member';
import ClinicMessage from './clinic-message';
import ClinicPolicy from './clinic-policy';
import CompensationAgreement from './compensation-agreement';
import DayClose from './day-close';
import ExternalLocation from './external-location';
import LedgerAccount from './ledger-account';
import LedgerEntry from './ledger-entry';
import LedgerTransaction from './ledger-transaction';
import Operation from './operation';
import PatientAccount from './patient-account';
import PatientProfile from './patient-profile';
import Payment from './payment';
import PaymentComplaint from './payment-complaint';
import Receipt from './receipt';
import ServiceItem from './service-item';
import ShiftInstance from './shift-instance';
import ShiftTemplate from './shift-template';
import SubstitutionOffer from './substitution-offer';
import UserProfile from './user-profile';
import WaitlistEntry from './waitlist-entry';
/* jhipster-needle-add-route-import - JHipster will add routes here */

export default () => {
  return (
    <div>
      <ErrorBoundaryRoutes>
        {/* prettier-ignore */}
        <Route path="/user-profile/*" element={<UserProfile />} />
        <Route path="/clinic/*" element={<Clinic />} />
        <Route path="/clinic-member/*" element={<ClinicMember />} />
        <Route path="/patient-account/*" element={<PatientAccount />} />
        <Route path="/patient-profile/*" element={<PatientProfile />} />
        <Route path="/shift-template/*" element={<ShiftTemplate />} />
        <Route path="/shift-instance/*" element={<ShiftInstance />} />
        <Route path="/booking/*" element={<Booking />} />
        <Route path="/booking-event/*" element={<BookingEvent />} />
        <Route path="/waitlist-entry/*" element={<WaitlistEntry />} />
        <Route path="/substitution-offer/*" element={<SubstitutionOffer />} />
        <Route path="/service-item/*" element={<ServiceItem />} />
        <Route path="/booking-line/*" element={<BookingLine />} />
        <Route path="/compensation-agreement/*" element={<CompensationAgreement />} />
        <Route path="/ledger-account/*" element={<LedgerAccount />} />
        <Route path="/ledger-transaction/*" element={<LedgerTransaction />} />
        <Route path="/ledger-entry/*" element={<LedgerEntry />} />
        <Route path="/day-close/*" element={<DayClose />} />
        <Route path="/payment/*" element={<Payment />} />
        <Route path="/receipt/*" element={<Receipt />} />
        <Route path="/payment-complaint/*" element={<PaymentComplaint />} />
        <Route path="/clinic-policy/*" element={<ClinicPolicy />} />
        <Route path="/clinic-message/*" element={<ClinicMessage />} />
        <Route path="/external-location/*" element={<ExternalLocation />} />
        <Route path="/operation/*" element={<Operation />} />
        <Route path="/audit-log/*" element={<AuditLog />} />
        {/* jhipster-needle-add-route-path - JHipster will add routes here */}
      </ErrorBoundaryRoutes>
    </div>
  );
};
