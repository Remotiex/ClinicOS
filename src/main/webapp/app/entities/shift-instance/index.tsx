import React from 'react';
import { Route } from 'react-router';

import ErrorBoundaryRoutes from 'app/shared/error/error-boundary-routes';

import ShiftInstance from './shift-instance';
import ShiftInstanceDeleteDialog from './shift-instance-delete-dialog';
import ShiftInstanceDetail from './shift-instance-detail';
import ShiftInstanceUpdate from './shift-instance-update';

const ShiftInstanceRoutes = () => (
  <ErrorBoundaryRoutes>
    <Route index element={<ShiftInstance />} />
    <Route path="new" element={<ShiftInstanceUpdate />} />
    <Route path=":id">
      <Route index element={<ShiftInstanceDetail />} />
      <Route path="edit" element={<ShiftInstanceUpdate />} />
      <Route path="delete" element={<ShiftInstanceDeleteDialog />} />
    </Route>
  </ErrorBoundaryRoutes>
);

export default ShiftInstanceRoutes;
