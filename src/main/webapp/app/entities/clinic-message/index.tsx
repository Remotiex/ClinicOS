import React from 'react';
import { Route } from 'react-router';

import ErrorBoundaryRoutes from 'app/shared/error/error-boundary-routes';

import ClinicMessage from './clinic-message';
import ClinicMessageDeleteDialog from './clinic-message-delete-dialog';
import ClinicMessageDetail from './clinic-message-detail';
import ClinicMessageUpdate from './clinic-message-update';

const ClinicMessageRoutes = () => (
  <ErrorBoundaryRoutes>
    <Route index element={<ClinicMessage />} />
    <Route path="new" element={<ClinicMessageUpdate />} />
    <Route path=":id">
      <Route index element={<ClinicMessageDetail />} />
      <Route path="edit" element={<ClinicMessageUpdate />} />
      <Route path="delete" element={<ClinicMessageDeleteDialog />} />
    </Route>
  </ErrorBoundaryRoutes>
);

export default ClinicMessageRoutes;
