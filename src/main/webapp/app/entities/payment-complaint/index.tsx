import React from 'react';
import { Route } from 'react-router';

import ErrorBoundaryRoutes from 'app/shared/error/error-boundary-routes';

import PaymentComplaint from './payment-complaint';
import PaymentComplaintDeleteDialog from './payment-complaint-delete-dialog';
import PaymentComplaintDetail from './payment-complaint-detail';
import PaymentComplaintUpdate from './payment-complaint-update';

const PaymentComplaintRoutes = () => (
  <ErrorBoundaryRoutes>
    <Route index element={<PaymentComplaint />} />
    <Route path="new" element={<PaymentComplaintUpdate />} />
    <Route path=":id">
      <Route index element={<PaymentComplaintDetail />} />
      <Route path="edit" element={<PaymentComplaintUpdate />} />
      <Route path="delete" element={<PaymentComplaintDeleteDialog />} />
    </Route>
  </ErrorBoundaryRoutes>
);

export default PaymentComplaintRoutes;
