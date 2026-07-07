import React from 'react';
import { Route } from 'react-router';

import ErrorBoundaryRoutes from 'app/shared/error/error-boundary-routes';

import DayClose from './day-close';
import DayCloseDeleteDialog from './day-close-delete-dialog';
import DayCloseDetail from './day-close-detail';
import DayCloseUpdate from './day-close-update';

const DayCloseRoutes = () => (
  <ErrorBoundaryRoutes>
    <Route index element={<DayClose />} />
    <Route path="new" element={<DayCloseUpdate />} />
    <Route path=":id">
      <Route index element={<DayCloseDetail />} />
      <Route path="edit" element={<DayCloseUpdate />} />
      <Route path="delete" element={<DayCloseDeleteDialog />} />
    </Route>
  </ErrorBoundaryRoutes>
);

export default DayCloseRoutes;
