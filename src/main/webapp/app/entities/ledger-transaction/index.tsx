import React from 'react';
import { Route } from 'react-router';

import ErrorBoundaryRoutes from 'app/shared/error/error-boundary-routes';

import LedgerTransaction from './ledger-transaction';
import LedgerTransactionDeleteDialog from './ledger-transaction-delete-dialog';
import LedgerTransactionDetail from './ledger-transaction-detail';
import LedgerTransactionUpdate from './ledger-transaction-update';

const LedgerTransactionRoutes = () => (
  <ErrorBoundaryRoutes>
    <Route index element={<LedgerTransaction />} />
    <Route path="new" element={<LedgerTransactionUpdate />} />
    <Route path=":id">
      <Route index element={<LedgerTransactionDetail />} />
      <Route path="edit" element={<LedgerTransactionUpdate />} />
      <Route path="delete" element={<LedgerTransactionDeleteDialog />} />
    </Route>
  </ErrorBoundaryRoutes>
);

export default LedgerTransactionRoutes;
