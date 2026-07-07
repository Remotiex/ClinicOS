import React from 'react';
import { Route } from 'react-router';

import ErrorBoundaryRoutes from 'app/shared/error/error-boundary-routes';

import PatientProfile from './patient-profile';
import PatientProfileDeleteDialog from './patient-profile-delete-dialog';
import PatientProfileDetail from './patient-profile-detail';
import PatientProfileUpdate from './patient-profile-update';

const PatientProfileRoutes = () => (
  <ErrorBoundaryRoutes>
    <Route index element={<PatientProfile />} />
    <Route path="new" element={<PatientProfileUpdate />} />
    <Route path=":id">
      <Route index element={<PatientProfileDetail />} />
      <Route path="edit" element={<PatientProfileUpdate />} />
      <Route path="delete" element={<PatientProfileDeleteDialog />} />
    </Route>
  </ErrorBoundaryRoutes>
);

export default PatientProfileRoutes;
