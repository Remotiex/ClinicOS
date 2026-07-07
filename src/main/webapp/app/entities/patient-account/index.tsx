import React from 'react';
import { Route } from 'react-router';

import ErrorBoundaryRoutes from 'app/shared/error/error-boundary-routes';

import PatientAccount from './patient-account';
import PatientAccountDeleteDialog from './patient-account-delete-dialog';
import PatientAccountDetail from './patient-account-detail';
import PatientAccountUpdate from './patient-account-update';

const PatientAccountRoutes = () => (
  <ErrorBoundaryRoutes>
    <Route index element={<PatientAccount />} />
    <Route path="new" element={<PatientAccountUpdate />} />
    <Route path=":id">
      <Route index element={<PatientAccountDetail />} />
      <Route path="edit" element={<PatientAccountUpdate />} />
      <Route path="delete" element={<PatientAccountDeleteDialog />} />
    </Route>
  </ErrorBoundaryRoutes>
);

export default PatientAccountRoutes;
