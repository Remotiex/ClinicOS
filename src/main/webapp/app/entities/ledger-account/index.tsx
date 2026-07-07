import React from 'react';
import { Route } from 'react-router';

import ErrorBoundaryRoutes from 'app/shared/error/error-boundary-routes';

import LedgerAccount from './ledger-account';
import LedgerAccountDeleteDialog from './ledger-account-delete-dialog';
import LedgerAccountDetail from './ledger-account-detail';
import LedgerAccountUpdate from './ledger-account-update';

const LedgerAccountRoutes = () => (
  <ErrorBoundaryRoutes>
    <Route index element={<LedgerAccount />} />
    <Route path="new" element={<LedgerAccountUpdate />} />
    <Route path=":id">
      <Route index element={<LedgerAccountDetail />} />
      <Route path="edit" element={<LedgerAccountUpdate />} />
      <Route path="delete" element={<LedgerAccountDeleteDialog />} />
    </Route>
  </ErrorBoundaryRoutes>
);

export default LedgerAccountRoutes;
