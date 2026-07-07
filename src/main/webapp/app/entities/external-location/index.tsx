import React from 'react';
import { Route } from 'react-router';

import ErrorBoundaryRoutes from 'app/shared/error/error-boundary-routes';

import ExternalLocation from './external-location';
import ExternalLocationDeleteDialog from './external-location-delete-dialog';
import ExternalLocationDetail from './external-location-detail';
import ExternalLocationUpdate from './external-location-update';

const ExternalLocationRoutes = () => (
  <ErrorBoundaryRoutes>
    <Route index element={<ExternalLocation />} />
    <Route path="new" element={<ExternalLocationUpdate />} />
    <Route path=":id">
      <Route index element={<ExternalLocationDetail />} />
      <Route path="edit" element={<ExternalLocationUpdate />} />
      <Route path="delete" element={<ExternalLocationDeleteDialog />} />
    </Route>
  </ErrorBoundaryRoutes>
);

export default ExternalLocationRoutes;
