import React from 'react';
import { Route } from 'react-router';

import ErrorBoundaryRoutes from 'app/shared/error/error-boundary-routes';

import ClinicPolicy from './clinic-policy';
import ClinicPolicyDeleteDialog from './clinic-policy-delete-dialog';
import ClinicPolicyDetail from './clinic-policy-detail';
import ClinicPolicyUpdate from './clinic-policy-update';

const ClinicPolicyRoutes = () => (
  <ErrorBoundaryRoutes>
    <Route index element={<ClinicPolicy />} />
    <Route path="new" element={<ClinicPolicyUpdate />} />
    <Route path=":id">
      <Route index element={<ClinicPolicyDetail />} />
      <Route path="edit" element={<ClinicPolicyUpdate />} />
      <Route path="delete" element={<ClinicPolicyDeleteDialog />} />
    </Route>
  </ErrorBoundaryRoutes>
);

export default ClinicPolicyRoutes;
