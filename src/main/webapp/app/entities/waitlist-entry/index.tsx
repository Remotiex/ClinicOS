import React from 'react';
import { Route } from 'react-router';

import ErrorBoundaryRoutes from 'app/shared/error/error-boundary-routes';

import WaitlistEntry from './waitlist-entry';
import WaitlistEntryDeleteDialog from './waitlist-entry-delete-dialog';
import WaitlistEntryDetail from './waitlist-entry-detail';
import WaitlistEntryUpdate from './waitlist-entry-update';

const WaitlistEntryRoutes = () => (
  <ErrorBoundaryRoutes>
    <Route index element={<WaitlistEntry />} />
    <Route path="new" element={<WaitlistEntryUpdate />} />
    <Route path=":id">
      <Route index element={<WaitlistEntryDetail />} />
      <Route path="edit" element={<WaitlistEntryUpdate />} />
      <Route path="delete" element={<WaitlistEntryDeleteDialog />} />
    </Route>
  </ErrorBoundaryRoutes>
);

export default WaitlistEntryRoutes;
