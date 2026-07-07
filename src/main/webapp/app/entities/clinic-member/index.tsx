import React from 'react';
import { Route } from 'react-router';

import ErrorBoundaryRoutes from 'app/shared/error/error-boundary-routes';

import ClinicMember from './clinic-member';
import ClinicMemberDeleteDialog from './clinic-member-delete-dialog';
import ClinicMemberDetail from './clinic-member-detail';
import ClinicMemberUpdate from './clinic-member-update';

const ClinicMemberRoutes = () => (
  <ErrorBoundaryRoutes>
    <Route index element={<ClinicMember />} />
    <Route path="new" element={<ClinicMemberUpdate />} />
    <Route path=":id">
      <Route index element={<ClinicMemberDetail />} />
      <Route path="edit" element={<ClinicMemberUpdate />} />
      <Route path="delete" element={<ClinicMemberDeleteDialog />} />
    </Route>
  </ErrorBoundaryRoutes>
);

export default ClinicMemberRoutes;
